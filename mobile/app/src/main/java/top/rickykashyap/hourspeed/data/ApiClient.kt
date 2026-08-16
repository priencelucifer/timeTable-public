package top.rickykashyap.hourspeed.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import top.rickykashyap.hourspeed.BuildConfig

class ApiException(
    val status: Int,
    val code: String,
    override val message: String,
) : Exception(message)

class ApiClient(
    private val tokenProvider: () -> String?,
    private val onUnauthorized: () -> Unit,
    private val baseUrl: String = BuildConfig.API_BASE_URL,
    private val client: OkHttpClient = OkHttpClient(),
) {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun endpoint(path: String): String {
        val configuredBaseUrl = baseUrl.trim().trimEnd('/')
        if (configuredBaseUrl.isEmpty()) {
            throw ApiException(
                0,
                "API_NOT_CONFIGURED",
                "Set HOURSPEED_API_BASE_URL in your Gradle properties before using the app.",
            )
        }
        return configuredBaseUrl + path
    }

    private suspend inline fun <reified T> get(path: String): T = request(path, "GET", null, true)

    private suspend inline fun <reified T> post(path: String, body: String? = null, authenticated: Boolean = true): T =
        request(path, "POST", body, authenticated)

    private suspend inline fun <reified T> patch(path: String, body: String, authenticated: Boolean = true): T =
        request(path, "PATCH", body, authenticated)

    suspend fun delete(path: String) {
        requestNoContent(path, "DELETE")
    }

    suspend fun login(email: String, password: String): AuthResult =
        post<ApiEnvelope<AuthResult>>(
            "/auth/login",
            json.encodeToString(LoginInput(email.trim().lowercase(), password)),
            authenticated = false,
        ).data

    suspend fun register(email: String, password: String, name: String, timezone: String): AuthResult =
        post<ApiEnvelope<AuthResult>>(
            "/auth/register",
            json.encodeToString(RegisterInput(email.trim().lowercase(), password, name.trim(), timezone)),
            authenticated = false,
        ).data

    suspend fun google(idToken: String, timezone: String): AuthResult =
        post<ApiEnvelope<AuthResult>>(
            "/auth/google",
            json.encodeToString(GoogleAuthInput(idToken, timezone)),
            authenticated = false,
        ).data

    suspend fun me(): User = get<ApiEnvelope<MeData>>("/auth/me").data.user

    suspend fun logout() = requestNoContent("/auth/logout", "POST")

    suspend fun deleteAccount() = requestNoContent("/auth/account", "DELETE")

    suspend fun activities(includeArchived: Boolean = false): List<Activity> =
        get<ApiEnvelope<ActivitiesData>>(
            "/activities${if (includeArchived) "?includeArchived=true" else ""}",
        ).data.activities

    suspend fun createActivity(input: ActivityInput): Activity =
        post<ApiEnvelope<ActivityData>>("/activities", json.encodeToString(input)).data.activity

    suspend fun updateActivity(id: String, input: ActivityInput): Activity =
        patch<ApiEnvelope<ActivityData>>("/activities/$id", json.encodeToString(input)).data.activity

    suspend fun archiveActivity(id: String) = delete("/activities/$id")

    suspend fun restoreActivity(id: String): Activity =
        post<ApiEnvelope<ActivityData>>("/activities/$id/restore").data.activity

    suspend fun dashboard(): Dashboard = get<ApiEnvelope<Dashboard>>("/analytics/dashboard").data

    suspend fun sessions(pageSize: Int = 50): List<TimeEntry> =
        get<ApiEnvelope<SessionsData>>("/sessions?pageSize=$pageSize").data.sessions

    suspend fun startTimer(activityId: String): TimeEntry =
        post<ApiEnvelope<TimerData>>(
            "/timer/start",
            json.encodeToString(TimerStartInput(activityId)),
        ).data.timer ?: error("The API did not return the started timer.")

    suspend fun pauseTimer(id: String): TimeEntry =
        post<ApiEnvelope<TimerData>>("/timer/$id/pause").data.timer
            ?: error("The API did not return the paused timer.")

    suspend fun resumeTimer(id: String): TimeEntry =
        post<ApiEnvelope<TimerData>>("/timer/$id/resume").data.timer
            ?: error("The API did not return the resumed timer.")

    suspend fun stopTimer(id: String): TimeEntry =
        post<ApiEnvelope<SessionData>>("/timer/$id/stop").data.session

    suspend fun createSession(input: SessionInput): TimeEntry =
        post<ApiEnvelope<SessionData>>("/sessions", json.encodeToString(input)).data.session

    suspend fun updateSession(id: String, input: SessionPatchInput): TimeEntry =
        patch<ApiEnvelope<SessionData>>("/sessions/$id", json.encodeToString(input)).data.session

    suspend fun deleteSession(id: String) = delete("/sessions/$id")

    private suspend inline fun <reified T> request(
        path: String,
        method: String,
        body: String?,
        authenticated: Boolean,
    ): T = withContext(Dispatchers.IO) {
        val builder = Request.Builder()
            .url(endpoint(path))
            .header("Accept", "application/json")
            .header("User-Agent", "HourSpeed-Android/${BuildConfig.VERSION_NAME}")

        if (authenticated) {
            tokenProvider()?.let { builder.header("Authorization", "Bearer $it") }
        }

        val requestBody = body?.toRequestBody(jsonMediaType)
        when (method) {
            "GET" -> builder.get()
            "POST" -> builder.post(requestBody ?: ByteArray(0).toRequestBody(null))
            "PATCH" -> builder.patch(requireNotNull(requestBody))
            else -> error("Unsupported HTTP method: $method")
        }

        client.newCall(builder.build()).execute().use { response ->
            val responseText = response.body.string()
            if (!response.isSuccessful) {
                if (response.code == 401 && authenticated) onUnauthorized()
                val error = runCatching { json.decodeFromString<ApiErrorEnvelope>(responseText).error }.getOrNull()
                throw ApiException(
                    response.code,
                    error?.code ?: "REQUEST_FAILED",
                    error?.message ?: "The request could not be completed.",
                )
            }
            json.decodeFromString<T>(responseText)
        }
    }

    private suspend fun requestNoContent(path: String, method: String) = withContext(Dispatchers.IO) {
        val token = tokenProvider()
        val builder = Request.Builder()
            .url(endpoint(path))
            .header("Accept", "application/json")
            .header("User-Agent", "HourSpeed-Android/${BuildConfig.VERSION_NAME}")
        if (token != null) builder.header("Authorization", "Bearer $token")
        if (method == "DELETE") builder.delete() else builder.post(ByteArray(0).toRequestBody(null))

        client.newCall(builder.build()).execute().use { response ->
            val responseText = response.body.string()
            if (!response.isSuccessful) {
                if (response.code == 401) onUnauthorized()
                val error = runCatching { json.decodeFromString<ApiErrorEnvelope>(responseText).error }.getOrNull()
                throw ApiException(
                    response.code,
                    error?.code ?: "REQUEST_FAILED",
                    error?.message ?: "The request could not be completed.",
                )
            }
        }
    }
}
