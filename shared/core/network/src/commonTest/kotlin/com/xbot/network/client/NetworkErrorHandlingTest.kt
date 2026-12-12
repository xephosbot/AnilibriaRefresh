package com.xbot.network.client

import arrow.core.Either
import com.xbot.common.error.AppError
import com.xbot.common.error.ErrorCode
import com.xbot.network.Constants
import com.xbot.network.api.createAuthApi
import com.xbot.network.api.createCommentsApi
import com.xbot.network.api.createProfileApi
import com.xbot.network.api.createReleasesApi
import com.xbot.network.endpoint.testEndpointRegistry
import com.xbot.network.models.requests.CreateReleaseCommentRequest
import com.xbot.network.models.requests.LoginRequest
import com.xbot.network.security.CertificatePinning
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json

class NetworkErrorHandlingTest {

    private val sessionStorage = FakeSessionStorage(initialToken = "valid-token")
    private val requests = mutableListOf<HttpRequestData>()
    private val delays = mutableListOf<Long>()
    private var responder: MockRequestHandleScope.(
        HttpRequestData
    ) -> HttpResponseData = { respondJson("{}") }

    private val ktorfit = Ktorfit.Builder()
        .baseUrl(Constants.BASE_URL_API)
        .httpClient(
            HttpClient(
                MockEngine { request ->
                    requests += request
                    responder(request)
                }
            ) {
                configureAnilibertyClient(
                    json = Json { ignoreUnknownKeys = true },
                    sessionStorage = lazyOf(sessionStorage),
                    endpoints = testEndpointRegistry(),
                    pinning = CertificatePinning(config = { null }),
                    retryDelay = { delays += it }
                )
            }
        )
        .converterFactories(EitherConverterFactory())
        .build()

    private val releasesApi = ktorfit.createReleasesApi()
    private val authApi = ktorfit.createAuthApi()
    private val profileApi = ktorfit.createProfileApi()
    private val commentsApi = ktorfit.createCommentsApi()

    @Test
    fun validationErrorKeepsFieldMessages() = runTest {
        responder = {
            respondJson(
                """
                {"errors":{
                  "page":["Поле page должно быть целым числом."],
                  "limit":["Поле limit должно быть целым числом."]
                }}
                """.trimIndent(),
                HttpStatusCode.UnprocessableEntity
            )
        }

        val error = releasesApi.getLatestReleasesPage(page = 0, limit = 1).leftOrFail()

        assertEquals(ErrorCode.VALIDATION_FAILED, error.code)
        assertEquals("Поле page должно быть целым числом.", error.message)
        assertEquals(setOf("page", "limit"), error.fieldErrors.keys)
        assertEquals(1, requests.size)
    }

    @Test
    fun wrongPasswordIsInvalidCredentials() = runTest {
        responder = {
            respondJson(
                """{"token":null,"error":"Не удалось авторизоваться. Неправильные логин/пароль"}""",
                HttpStatusCode.Unauthorized
            )
        }

        val error = authApi.login(LoginRequest("user", "wrong")).leftOrFail()

        assertEquals(ErrorCode.INVALID_CREDENTIALS, error.code)
        assertEquals("Не удалось авторизоваться. Неправильные логин/пароль", error.message)
        assertEquals(1, requests.size)
    }

    @Test
    fun rejectedTokenOnOwnAccountClearsSession() = runTest {
        responder =
            {
                respondJson(
                    """{"message":"This action is unauthorized."}""",
                    HttpStatusCode.Forbidden
                )
            }

        val error = profileApi.getProfile().leftOrFail()

        assertEquals(ErrorCode.UNAUTHORIZED, error.code)
        assertEquals("Bearer valid-token", requests.single().headers[HttpHeaders.Authorization])
        assertNull(sessionStorage.token.value)
    }

    @Test
    fun businessCodeIsKeptAndSessionSurvives() = runTest {
        responder = {
            respondJson(
                """{"code":"COMMENTS_ARE_CLOSED","message":"Комментарии закрыты"}""",
                HttpStatusCode.Forbidden
            )
        }

        val error = commentsApi.createComment(7439, CreateReleaseCommentRequest("hi")).leftOrFail()

        assertEquals(ErrorCode.COMMENTS_ARE_CLOSED, error.code)
        assertEquals("Комментарии закрыты", error.message)
        assertEquals("Bearer valid-token", requests.single().headers[HttpHeaders.Authorization])
        assertEquals("valid-token", sessionStorage.token.value)
    }

    @Test
    fun unknownBusinessCodeKeepsRawCode() = runTest {
        responder = {
            respondJson(
                """{"code":"SOMETHING_NEW","message":"Новое правило"}""",
                HttpStatusCode.Conflict
            )
        }

        val error = releasesApi.getRelease("7439").leftOrFail()

        assertEquals(ErrorCode.BUSINESS_RULE_VIOLATED, error.code)
        assertEquals("SOMETHING_NEW", error.serverCode)
        assertEquals("Новое правило", error.message)
    }

    @Test
    fun notFoundIsNotRetried() = runTest {
        responder = { respondJson("""{"message":"Not found."}""", HttpStatusCode.NotFound) }

        val error = releasesApi.getRelease("no-such-alias").leftOrFail()

        assertEquals(ErrorCode.NOT_FOUND, error.code)
        assertEquals(404, error.httpStatus)
        assertEquals(1, requests.size)
    }

    @Test
    fun internalServerErrorIsNotRetried() = runTest {
        responder =
            { respondJson("""{"message":"Server Error"}""", HttpStatusCode.InternalServerError) }

        val error = releasesApi.getReleasesList(ids = listOf(1)).leftOrFail()

        assertEquals(ErrorCode.SERVER_ERROR, error.code)
        assertEquals(1, requests.size)
    }

    @Test
    fun unavailableGetIsRetriedThenSucceeds() = runTest {
        responder = {
            if (requests.size < 3) {
                respond("<html>Bad gateway</html>", HttpStatusCode.BadGateway)
            } else {
                respondJson("[]")
            }
        }

        val result = releasesApi.getLatestReleases(limit = 1)

        assertEquals(Either.Right(emptyList()), result)
        assertEquals(3, requests.size)
    }

    @Test
    fun unavailableGetGivesUpAfterTwoRetries() = runTest {
        responder = { respond("<html>Bad gateway</html>", HttpStatusCode.ServiceUnavailable) }

        val error = releasesApi.getLatestReleases(limit = 1).leftOrFail()

        assertEquals(ErrorCode.SERVICE_UNAVAILABLE, error.code)
        assertNull(error.message)
        assertEquals(3, requests.size)
    }

    @Test
    fun unavailablePostIsNotRetried() = runTest {
        responder = { respond("", HttpStatusCode.ServiceUnavailable) }

        val error = authApi.login(LoginRequest("user", "password")).leftOrFail()

        assertEquals(ErrorCode.SERVICE_UNAVAILABLE, error.code)
        assertEquals(1, requests.size)
    }

    @Test
    fun longRateLimitFailsFastWithRetryAfter() = runTest {
        responder =
            {
                respondJson(
                    """{"message":"Too Many Attempts."}""",
                    HttpStatusCode.TooManyRequests,
                    retryAfter = "23"
                )
            }

        val error = releasesApi.getLatestReleases(limit = 1).leftOrFail()

        assertEquals(ErrorCode.RATE_LIMITED, error.code)
        assertEquals(23.seconds, error.retryAfter)
        assertEquals(1, requests.size)
    }

    @Test
    fun shortRateLimitWaitsRetryAfterAndRetries() = runTest {
        responder = {
            if (requests.size == 1) {
                respondJson(
                    """{"message":"Too Many Attempts."}""",
                    HttpStatusCode.TooManyRequests,
                    retryAfter = "2"
                )
            } else {
                respondJson("[]")
            }
        }

        releasesApi.getLatestReleases(limit = 1).fold({ fail("Expected success, got $it") }, {})

        assertEquals(2, requests.size)
        assertTrue(delays.single() >= 2_000, "delay ${delays.single()} must respect Retry-After")
    }

    @Test
    fun malformedBodyIsReportedAsInternal() = runTest {
        responder = { respondJson("""{"oops":true}""") }

        val error = releasesApi.getRelease("7439").leftOrFail()

        assertEquals(ErrorCode.MALFORMED_RESPONSE, error.code)
        assertNotNull(error.cause)
    }

    @Test
    fun connectionFailureIsRetriedForGet() = runTest {
        responder = { throw IOException("Connection reset") }

        val error = releasesApi.getLatestReleases(limit = 1).leftOrFail()

        assertEquals(ErrorCode.NO_CONNECTION, error.code)
        assertTrue(error.isRetryable)
        assertEquals(3, requests.size)
    }

    @Test
    fun connectionFailureIsNotRetriedForPost() = runTest {
        responder = { throw IOException("Connection reset") }

        val error = authApi.login(LoginRequest("user", "password")).leftOrFail()

        assertEquals(ErrorCode.NO_CONNECTION, error.code)
        assertEquals(1, requests.size)
    }

    @Test
    fun publicRequestsCarryNoToken() = runTest {
        responder = { respondJson("[]") }

        releasesApi.getLatestReleases(limit = 1)

        assertNull(requests.single().headers[HttpHeaders.Authorization])
    }

    private fun MockRequestHandleScope.respondJson(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        retryAfter: String? = null
    ): HttpResponseData = respond(
        content = body,
        status = status,
        headers = if (retryAfter == null) {
            headersOf(HttpHeaders.ContentType, "application/json")
        } else {
            headersOf(
                HttpHeaders.ContentType to listOf("application/json"),
                HttpHeaders.RetryAfter to listOf(retryAfter)
            )
        }
    )

    private fun <T> Either<AppError, T>.leftOrFail(): AppError = fold({
        it
    }, { fail("Expected an error, got $it") })
}
