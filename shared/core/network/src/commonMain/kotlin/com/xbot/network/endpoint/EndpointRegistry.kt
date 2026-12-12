package com.xbot.network.endpoint

import co.touchlab.kermit.Logger
import com.xbot.network.security.PinningConfig
import io.ktor.http.Url
import kotlin.concurrent.Volatile
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlinx.atomicfu.atomic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

internal class EndpointRegistry(
    private val storage: EndpointStorage,
    private val verifier: SignedConfigVerifier,
    private val remote: RemoteEndpointSource,
    private val json: Json,
    private val scope: CoroutineScope,
    private val bundled: EndpointConfig = EndpointConfig.Bundled,
    private val refreshInterval: Duration = 6.hours,
    private val retryInterval: Duration = 5.minutes,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) : EndpointProvider {

    private val log = Logger.withTag("Endpoints")
    private val stateMutex = Mutex()
    private val restored = atomic(false)
    private val refreshing = atomic(false)

    @Volatile
    private var config = bundled
    private var signedConfig: String? = null
    private var advertisedApi = emptyList<String>()
    private var refreshedAt = 0L
    private var lastAttemptAt = 0L

    override val endpoints: StateFlow<Endpoints>
        field = MutableStateFlow(bundled.toEndpoints())

    override val activeApiOrigin: StateFlow<String>
        field = MutableStateFlow(bundled.api.first())

    @Volatile
    private var trustedHosts: Set<String> = hostsOf(endpoints.value)

    suspend fun prepare() {
        if (!restored.value) {
            stateMutex.withLock {
                if (!restored.value) {
                    restore()
                    restored.value = true
                }
            }
        }
        val current = now()
        val isStale = current - refreshedAt >= refreshInterval.inWholeMilliseconds &&
            current - lastAttemptAt >= retryInterval.inWholeMilliseconds
        if (isStale && refreshing.compareAndSet(expect = false, update = true)) {
            lastAttemptAt = current
            scope.launch {
                try {
                    refresh()
                } finally {
                    refreshing.value = false
                }
            }
        }
    }

    val pinning: PinningConfig? get() = config.pinning

    fun isTrustedHost(host: String): Boolean = host in trustedHosts

    fun isApiHost(host: String): Boolean = endpoints.value.api.any { Url(it).host == host }

    fun reportConnectionFailure(host: String) {
        val api = endpoints.value.api
        val current = activeApiOrigin.value
        if (api.size < 2 || Url(current).host != host) return
        val next = api[(api.indexOf(current) + 1).mod(api.size)]
        if (activeApiOrigin.compareAndSet(current, next)) {
            log.w { "API mirror $current is unreachable, switching to $next" }
            scope.launch { stateMutex.withLock { persist() } }
        }
    }

    suspend fun refresh() {
        val fetched = remote.signedConfigUrls.firstNotNullOfOrNull { url ->
            remote.fetchSignedConfig(url)?.let { text -> verifier.verify(text)?.let { text to it } }
        }
        val advertised = remote.fetchAdvertisedOrigins()
        if (fetched == null && advertised == null) {
            log.i { "Endpoint refresh failed, keeping ${activeApiOrigin.value}" }
            return
        }
        stateMutex.withLock {
            val isNewConfig = fetched != null && fetched.second.issuedAt > config.issuedAt
            if (isNewConfig) {
                signedConfig = fetched.first
                config = fetched.second
            }
            if (advertised != null) advertisedApi = advertised.mapNotNull(::normalizeOrigin)
            refreshedAt = now()
            // A new signed config starts from its own first mirror; advertised ones are fallbacks.
            publish(preferredActive = if (isNewConfig) null else activeApiOrigin.value)
            persist()
        }
    }

    private suspend fun restore() {
        val state = storage.read()
            ?.let { runCatching { json.decodeFromString<PersistedEndpointState>(it) }.getOrNull() }
            ?: return
        val stored = state.signedConfig?.let { verifier.verify(it) }
        if (stored != null && stored.issuedAt > config.issuedAt) {
            signedConfig = state.signedConfig
            config = stored
        }
        advertisedApi = state.advertisedApi.mapNotNull(::normalizeOrigin)
        refreshedAt = state.refreshedAtMillis
        publish(preferredActive = state.activeApi)
    }

    private fun publish(preferredActive: String?) {
        val resolved = config.toEndpoints(extraApi = advertisedApi)
        trustedHosts = hostsOf(resolved)
        endpoints.value = resolved
        activeApiOrigin.value =
            preferredActive?.takeIf { it in resolved.api } ?: resolved.api.first()
    }

    @Suppress("TooGenericExceptionCaught") // A failed write must not fail the request.
    private suspend fun persist() {
        val state =
            PersistedEndpointState(signedConfig, advertisedApi, activeApiOrigin.value, refreshedAt)
        try {
            storage.write(json.encodeToString(state))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            log.e(e) { "Failed to persist endpoint state" }
        }
    }

    private fun hostsOf(endpoints: Endpoints): Set<String> =
        (endpoints.api + endpoints.images + endpoints.site).mapTo(mutableSetOf()) { Url(it).host }
}
