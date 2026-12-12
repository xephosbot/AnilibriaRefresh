package com.xbot.network.di

import co.touchlab.kermit.Logger
import com.xbot.network.Constants
import com.xbot.network.api.AdsApi
import com.xbot.network.api.AppApi
import com.xbot.network.api.AuthApi
import com.xbot.network.api.CatalogApi
import com.xbot.network.api.CollectionApi
import com.xbot.network.api.CommentsApi
import com.xbot.network.api.EpisodesApi
import com.xbot.network.api.FavoritesApi
import com.xbot.network.api.FranchisesApi
import com.xbot.network.api.GenresApi
import com.xbot.network.api.OtpApi
import com.xbot.network.api.ProfileApi
import com.xbot.network.api.PromotionsApi
import com.xbot.network.api.ReleasesApi
import com.xbot.network.api.ScheduleApi
import com.xbot.network.api.SearchApi
import com.xbot.network.api.SessionsApi
import com.xbot.network.api.SettingsApi
import com.xbot.network.api.TeamsApi
import com.xbot.network.api.TorrentsApi
import com.xbot.network.api.VideosApi
import com.xbot.network.api.ViewsApi
import com.xbot.network.api.createAdsApi
import com.xbot.network.api.createAppApi
import com.xbot.network.api.createAuthApi
import com.xbot.network.api.createCatalogApi
import com.xbot.network.api.createCollectionApi
import com.xbot.network.api.createCommentsApi
import com.xbot.network.api.createEpisodesApi
import com.xbot.network.api.createFavoritesApi
import com.xbot.network.api.createFranchisesApi
import com.xbot.network.api.createGenresApi
import com.xbot.network.api.createOtpApi
import com.xbot.network.api.createProfileApi
import com.xbot.network.api.createPromotionsApi
import com.xbot.network.api.createReleasesApi
import com.xbot.network.api.createScheduleApi
import com.xbot.network.api.createSearchApi
import com.xbot.network.api.createSessionsApi
import com.xbot.network.api.createSettingsApi
import com.xbot.network.api.createTeamsApi
import com.xbot.network.api.createTorrentsApi
import com.xbot.network.api.createVideosApi
import com.xbot.network.api.createViewsApi
import com.xbot.network.client.EitherConverterFactory
import com.xbot.network.client.SessionStorage
import com.xbot.network.client.configureAnilibertyClient
import com.xbot.network.client.createPlatformHttpClient
import com.xbot.network.endpoint.EndpointProvider
import com.xbot.network.endpoint.EndpointRegistry
import com.xbot.network.endpoint.EndpointStorage
import com.xbot.network.endpoint.HttpRemoteEndpointSource
import com.xbot.network.endpoint.SignedConfigVerifier
import com.xbot.network.security.CertificatePinning
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

@Module
@Configuration
@ComponentScan("com.xbot.network")
class NetworkModule {

    @Singleton
    internal fun provideJson(): Json = Json {
        isLenient = true
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Singleton
    internal fun provideEndpointRegistry(
        storage: EndpointStorage,
        json: Json,
        client: Lazy<HttpClient>
    ): EndpointRegistry = EndpointRegistry(
        storage = storage,
        verifier = SignedConfigVerifier(json),
        remote = HttpRemoteEndpointSource(client),
        json = json,
        scope = CoroutineScope(
            SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, e ->
                Logger.withTag("Endpoints").e(e) { "Endpoint refresh crashed" }
            }
        )
    )

    @Singleton
    internal fun provideEndpointProvider(registry: EndpointRegistry): EndpointProvider = registry

    @Singleton
    internal fun provideCertificatePinning(endpoints: EndpointRegistry): CertificatePinning =
        CertificatePinning(config = { endpoints.pinning })

    @Singleton
    internal fun createHttpClient(
        sessionStorage: Lazy<SessionStorage>,
        json: Json,
        endpoints: EndpointRegistry,
        pinning: CertificatePinning
    ): HttpClient = createPlatformHttpClient(pinning) {
        configureAnilibertyClient(json, sessionStorage, endpoints, pinning)
    }

    @Singleton
    internal fun provideKtorfit(client: HttpClient): Ktorfit = Ktorfit.Builder()
        .baseUrl(Constants.BASE_URL_API)
        .httpClient(client)
        .converterFactories(EitherConverterFactory())
        .build()

    @Singleton
    internal fun provideAdsApi(ktorfit: Ktorfit): AdsApi = ktorfit.createAdsApi()

    @Singleton
    internal fun provideAppApi(ktorfit: Ktorfit): AppApi = ktorfit.createAppApi()

    @Singleton
    internal fun provideAuthApi(ktorfit: Ktorfit): AuthApi = ktorfit.createAuthApi()

    @Singleton
    internal fun provideCatalogApi(ktorfit: Ktorfit): CatalogApi = ktorfit.createCatalogApi()

    @Singleton
    internal fun provideCollectionApi(ktorfit: Ktorfit): CollectionApi =
        ktorfit.createCollectionApi()

    @Singleton
    internal fun provideCommentsApi(ktorfit: Ktorfit): CommentsApi = ktorfit.createCommentsApi()

    @Singleton
    internal fun provideEpisodesApi(ktorfit: Ktorfit): EpisodesApi = ktorfit.createEpisodesApi()

    @Singleton
    internal fun provideFavoritesApi(ktorfit: Ktorfit): FavoritesApi = ktorfit.createFavoritesApi()

    @Singleton
    internal fun provideFranchisesApi(ktorfit: Ktorfit): FranchisesApi =
        ktorfit.createFranchisesApi()

    @Singleton
    internal fun provideGenresApi(ktorfit: Ktorfit): GenresApi = ktorfit.createGenresApi()

    @Singleton
    internal fun provideOtpApi(ktorfit: Ktorfit): OtpApi = ktorfit.createOtpApi()

    @Singleton
    internal fun provideProfileApi(ktorfit: Ktorfit): ProfileApi = ktorfit.createProfileApi()

    @Singleton
    internal fun providePromotionsApi(ktorfit: Ktorfit): PromotionsApi =
        ktorfit.createPromotionsApi()

    @Singleton
    internal fun provideReleasesApi(ktorfit: Ktorfit): ReleasesApi = ktorfit.createReleasesApi()

    @Singleton
    internal fun provideScheduleApi(ktorfit: Ktorfit): ScheduleApi = ktorfit.createScheduleApi()

    @Singleton
    internal fun provideSearchApi(ktorfit: Ktorfit): SearchApi = ktorfit.createSearchApi()

    @Singleton
    internal fun provideSessionsApi(ktorfit: Ktorfit): SessionsApi = ktorfit.createSessionsApi()

    @Singleton
    internal fun provideSettingsApi(ktorfit: Ktorfit): SettingsApi = ktorfit.createSettingsApi()

    @Singleton
    internal fun provideTeamsApi(ktorfit: Ktorfit): TeamsApi = ktorfit.createTeamsApi()

    @Singleton
    internal fun provideTorrentsApi(ktorfit: Ktorfit): TorrentsApi = ktorfit.createTorrentsApi()

    @Singleton
    internal fun provideVideosApi(ktorfit: Ktorfit): VideosApi = ktorfit.createVideosApi()

    @Singleton
    internal fun provideViewsApi(ktorfit: Ktorfit): ViewsApi = ktorfit.createViewsApi()
}
