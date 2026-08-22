package top.rickykashyap.hourspeed

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.TimeZone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import top.rickykashyap.hourspeed.data.Activity
import top.rickykashyap.hourspeed.data.ActivityInput
import top.rickykashyap.hourspeed.data.ApiClient
import top.rickykashyap.hourspeed.data.ApiException
import top.rickykashyap.hourspeed.data.Dashboard
import top.rickykashyap.hourspeed.data.SecureTokenStore
import top.rickykashyap.hourspeed.data.SessionInput
import top.rickykashyap.hourspeed.data.SessionPatchInput
import top.rickykashyap.hourspeed.data.TimeEntry
import top.rickykashyap.hourspeed.data.User
import top.rickykashyap.hourspeed.notifications.SessionReminderScheduler

enum class AppTab { TODAY, INSIGHTS, ACTIVITIES, HISTORY, ACCOUNT }

data class AppState(
    val loading: Boolean = true,
    val busy: Boolean = false,
    val user: User? = null,
    val activities: List<Activity> = emptyList(),
    val dashboard: Dashboard? = null,
    val sessions: List<TimeEntry> = emptyList(),
    val selectedTab: AppTab = AppTab.TODAY,
    val darkMode: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

class TimeTableViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStore = SecureTokenStore(application)
    private var token: String? = tokenStore.load()
    private val preferences = application.getSharedPreferences("settings", 0)
    private val reminderScheduler = SessionReminderScheduler(application)
    private val api = ApiClient(
        tokenProvider = { token },
        onUnauthorized = { clearLocalSession() },
    )
    private val _state = MutableStateFlow(
        AppState(darkMode = preferences.getBoolean("dark_mode", false)),
    )
    val state: StateFlow<AppState> = _state.asStateFlow()

    init {
        bootstrap()
    }

    fun selectTab(tab: AppTab) = _state.update { it.copy(selectedTab = tab) }

    fun clearNotice() = _state.update { it.copy(message = null, error = null) }

    fun reportError(message: String) = _state.update { it.copy(error = message, message = null) }

    fun setDarkMode(enabled: Boolean) {
        preferences.edit().putBoolean("dark_mode", enabled).apply()
        _state.update { it.copy(darkMode = enabled) }
    }

    fun login(email: String, password: String) = runAction {
        acceptAuth(api.login(email, password))
    }

    fun register(email: String, password: String, name: String) = runAction {
        acceptAuth(api.register(email, password, name, timezone()))
    }

    fun google(idToken: String) = runAction {
        acceptAuth(api.google(idToken, timezone()))
    }

    fun refresh() = runAction(showBusy = false) {
        refreshAll()
    }

    fun logout() = runAction {
        runCatching { api.logout() }
        reminderScheduler.cancel()
        clearLocalSession()
        _state.update { AppState(loading = false, darkMode = it.darkMode) }
    }

    fun deleteAccount() = runAction {
        api.deleteAccount()
        reminderScheduler.cancel()
        token = null
        tokenStore.clear()
        _state.update { AppState(loading = false, darkMode = it.darkMode) }
    }

    fun createActivity(input: ActivityInput) = runAction("Activity added") {
        api.createActivity(input)
        refreshAll()
    }

    fun updateActivity(id: String, input: ActivityInput) = runAction("Activity updated") {
        api.updateActivity(id, input)
        refreshAll()
    }

    fun archiveActivity(id: String) = runAction("Activity deleted. You can restore it below.") {
        api.archiveActivity(id)
        refreshAll()
    }

    fun restoreActivity(id: String) = runAction("Activity restored") {
        api.restoreActivity(id)
        refreshAll()
    }

    fun startTimer(activityId: String) = runAction {
        api.startTimer(activityId)
        refreshDashboardAndSessions()
    }

    fun pauseTimer(id: String) = runAction {
        api.pauseTimer(id)
        refreshDashboardAndSessions()
    }

    fun resumeTimer(id: String) = runAction {
        api.resumeTimer(id)
        refreshDashboardAndSessions()
    }

    fun stopTimer(id: String) = runAction("Session saved") {
        api.stopTimer(id)
        refreshDashboardAndSessions()
    }

    fun createSession(activityId: String, minutes: Int, note: String?) = runAction("Session added") {
        val endedAt = Instant.now()
        api.createSession(
            SessionInput(
                activityId = activityId,
                startedAt = endedAt.minus(minutes.toLong(), ChronoUnit.MINUTES).toString(),
                endedAt = endedAt.toString(),
                note = note?.trim()?.ifEmpty { null },
            ),
        )
        refreshDashboardAndSessions()
    }

    fun updateSession(session: TimeEntry, activityId: String, minutes: Int, note: String?) =
        runAction("Session updated") {
            val endedAt = session.endedAt?.let(Instant::parse) ?: Instant.now()
            api.updateSession(
                session.id,
                SessionPatchInput(
                    activityId = activityId,
                    startedAt = endedAt.minus(minutes.toLong(), ChronoUnit.MINUTES).toString(),
                    endedAt = endedAt.toString(),
                    note = note?.trim()?.ifEmpty { null },
                ),
            )
            refreshDashboardAndSessions()
        }

    fun deleteSession(id: String) = runAction("Session removed") {
        api.deleteSession(id)
        refreshDashboardAndSessions()
    }

    private fun bootstrap() = viewModelScope.launch {
        if (token == null) {
            _state.update { it.copy(loading = false) }
            return@launch
        }
        try {
            val user = api.me()
            _state.update { it.copy(user = user) }
            refreshAll()
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            clearLocalSession()
            _state.update { it.copy(loading = false, error = "Please sign in again.") }
        }
    }

    private suspend fun acceptAuth(result: top.rickykashyap.hourspeed.data.AuthResult) {
        token = result.accessToken
        tokenStore.save(result.accessToken)
        _state.update { it.copy(user = result.user, error = null) }
        refreshAll()
    }

    private suspend fun refreshAll() = coroutineScope {
        val activitiesCall = async { api.activities(includeArchived = true) }
        val dashboardCall = async { api.dashboard() }
        val sessionsCall = async { api.sessions() }
        val activities = activitiesCall.await()
        val dashboard = dashboardCall.await()
        val sessions = sessionsCall.await()
        _state.update {
            it.copy(
                activities = activities,
                dashboard = dashboard,
                sessions = sessions,
                loading = false,
            )
        }
        reminderScheduler.sync(dashboard.timer)
    }

    private suspend fun refreshDashboardAndSessions() = coroutineScope {
        val dashboardCall = async { api.dashboard() }
        val sessionsCall = async { api.sessions() }
        val dashboard = dashboardCall.await()
        val sessions = sessionsCall.await()
        _state.update {
            it.copy(
                dashboard = dashboard,
                sessions = sessions,
            )
        }
        reminderScheduler.sync(dashboard.timer)
    }

    private fun runAction(
        successMessage: String? = null,
        showBusy: Boolean = true,
        block: suspend () -> Unit,
    ) = viewModelScope.launch {
        if (showBusy) _state.update { it.copy(busy = true, error = null, message = null) }
        try {
            block()
            _state.update { it.copy(message = successMessage) }
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            val message = if (error is ApiException) error.message else "Something went wrong. Try again."
            _state.update { it.copy(error = message) }
        } finally {
            _state.update { it.copy(busy = false, loading = false) }
        }
    }

    private fun clearLocalSession() {
        reminderScheduler.cancel()
        token = null
        tokenStore.clear()
        _state.update {
            AppState(
                loading = false,
                darkMode = it.darkMode,
                error = "Your session expired. Please sign in again.",
            )
        }
    }

    private fun timezone(): String = TimeZone.getDefault().id
}
