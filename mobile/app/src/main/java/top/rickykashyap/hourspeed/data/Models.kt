package top.rickykashyap.hourspeed.data

import kotlinx.serialization.Serializable

@Serializable
data class ApiEnvelope<T>(val data: T)

@Serializable
data class ApiErrorEnvelope(val error: ApiErrorBody? = null)

@Serializable
data class ApiErrorBody(
    val code: String? = null,
    val message: String? = null,
    val requestId: String? = null,
)

@Serializable
data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val timezone: String,
    val avatarUrl: String? = null,
    val createdAt: String? = null,
)

@Serializable
data class AuthResult(
    val user: User,
    val accessToken: String,
    val expiresAt: String,
)

@Serializable
data class MeData(val user: User)

@Serializable
data class Activity(
    val id: String,
    val name: String,
    val category: String? = null,
    val color: String = "#6C63FF",
    val icon: String = "clock",
    val targetMinutes: Int? = null,
    val targetPeriod: String? = null,
    val goalDays: List<Int>? = null,
    val sortOrder: Int = 0,
    val archivedAt: String? = null,
    val createdAt: String = "",
    val updatedAt: String = "",
)

@Serializable
data class ActivitiesData(val activities: List<Activity>)

@Serializable
data class ActivityData(val activity: Activity)

@Serializable
data class ActivityInput(
    val name: String,
    val category: String? = null,
    val color: String = "#5548D9",
    val icon: String = "clock",
    val targetMinutes: Int? = null,
    val targetPeriod: String? = null,
)

@Serializable
data class TimerActivity(
    val name: String,
    val color: String? = null,
    val icon: String? = null,
)

@Serializable
data class TimeEntry(
    val id: String,
    val activityId: String,
    val activity: TimerActivity? = null,
    val status: String,
    val startedAt: String,
    val endedAt: String? = null,
    val durationSeconds: Long = 0,
    val runningSince: String? = null,
    val note: String? = null,
    val createdAt: String = "",
    val updatedAt: String = "",
)

@Serializable
data class TimerData(val timer: TimeEntry? = null)

@Serializable
data class SessionData(val session: TimeEntry)

@Serializable
data class SessionsData(val sessions: List<TimeEntry>)

@Serializable
data class Comparison(
    val currentSeconds: Long = 0,
    val previousSeconds: Long = 0,
    val changeSeconds: Long = 0,
    val changePercent: Double? = null,
)

@Serializable
data class Lifetime(
    val seconds: Long = 0,
    val sessions: Long = 0,
)

@Serializable
data class DashboardTotals(
    val today: Comparison = Comparison(),
    val week: Comparison = Comparison(),
    val month: Comparison = Comparison(),
    val lifetime: Lifetime = Lifetime(),
)

@Serializable
data class GoalProgress(
    val period: String,
    val targetMinutes: Int,
    val currentSeconds: Long = 0,
    val percent: Double = 0.0,
    val completed: Boolean = false,
)

@Serializable
data class ActivitySummary(
    val id: String,
    val name: String,
    val category: String? = null,
    val color: String = "#5548D9",
    val icon: String = "clock",
    val todaySeconds: Long = 0,
    val yesterdaySeconds: Long = 0,
    val weekSeconds: Long = 0,
    val previousWeekSeconds: Long = 0,
    val monthSeconds: Long = 0,
    val previousMonthSeconds: Long = 0,
    val lifetimeSeconds: Long = 0,
    val lifetimeSessions: Long = 0,
    val goal: GoalProgress? = null,
)

@Serializable
data class DailyPoint(val date: String, val seconds: Long = 0)

@Serializable
data class Dashboard(
    val generatedAt: String,
    val timezone: String,
    val timer: TimeEntry? = null,
    val totals: DashboardTotals = DashboardTotals(),
    val activities: List<ActivitySummary> = emptyList(),
    val last30Days: List<DailyPoint> = emptyList(),
    val note: String = "",
)

@Serializable
data class TimerStartInput(val activityId: String, val note: String? = null)

@Serializable
data class GoogleAuthInput(val credential: String, val timezone: String)

@Serializable
data class LoginInput(val email: String, val password: String)

@Serializable
data class RegisterInput(
    val email: String,
    val password: String,
    val displayName: String,
    val timezone: String,
)

@Serializable
data class SessionInput(
    val activityId: String,
    val startedAt: String,
    val endedAt: String,
    val note: String? = null,
)

@Serializable
data class SessionPatchInput(
    val activityId: String? = null,
    val startedAt: String? = null,
    val endedAt: String? = null,
    val note: String? = null,
)
