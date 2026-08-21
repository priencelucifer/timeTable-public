package top.rickykashyap.hourspeed.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import top.rickykashyap.hourspeed.AppState
import top.rickykashyap.hourspeed.BuildConfig
import top.rickykashyap.hourspeed.TimeTableViewModel
import top.rickykashyap.hourspeed.data.Activity
import top.rickykashyap.hourspeed.data.ActivityInput
import top.rickykashyap.hourspeed.data.Comparison
import top.rickykashyap.hourspeed.data.TimeEntry

@Composable
fun TodayScreen(state: AppState, viewModel: TimeTableViewModel) {
    var sessionDialog by remember { mutableStateOf(false) }
    val dashboard = state.dashboard
    val timer = dashboard?.timer
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "TODAY",
                title = "Hello, ${state.user?.displayName?.substringBefore(' ') ?: "there"}",
                subtitle = "One focused session at a time.",
                onRefresh = viewModel::refresh,
            )
        }
        dashboard?.let { data ->
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { MetricCard("Today", formatDuration(data.totals.today.currentSeconds), formatChange(data.totals.today.changeSeconds)) }
                    item { MetricCard("This week", formatDuration(data.totals.week.currentSeconds), formatChange(data.totals.week.changeSeconds)) }
                    item { MetricCard("This month", formatDuration(data.totals.month.currentSeconds), formatChange(data.totals.month.changeSeconds)) }
                    item { MetricCard("Lifetime", formatDuration(data.totals.lifetime.seconds), "${data.totals.lifetime.sessions} sessions") }
                }
            }
        }
        if (timer != null) {
            item { ActiveTimerCard(timer, viewModel) }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Your activities", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        if (timer == null) "Choose what you want to focus on" else "Stop the current timer to start another",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(onClick = { sessionDialog = true }, enabled = timer == null) {
                    Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Manual")
                }
            }
        }
        val activeActivities = state.activities.filter { it.archivedAt == null }
        if (activeActivities.isEmpty()) {
            item {
                EmptyCard("No activities yet", "Open Activities and add Japanese, Workout, Study, Work—or anything you want to track.")
            }
        } else {
            items(activeActivities, key = { it.id }) { activity ->
                val summary = dashboard?.activities?.find { it.id == activity.id }
                ActivityStartCard(
                    activity = activity,
                    todaySeconds = summary?.todaySeconds ?: 0,
                    goalPercent = summary?.goal?.percent,
                    enabled = timer == null && !state.busy,
                    onStart = { viewModel.startTimer(activity.id) },
                )
            }
        }
    }
    if (sessionDialog) {
        SessionDialog(
            activities = state.activities.filter { it.archivedAt == null },
            session = null,
            onDismiss = { sessionDialog = false },
            onSave = { activityId, minutes, note ->
                viewModel.createSession(activityId, minutes, note)
                sessionDialog = false
            },
        )
    }
}

@Composable
private fun ActiveTimerCard(timer: TimeEntry, viewModel: TimeTableViewModel) {
    var now by remember(timer.id) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(timer.id, timer.status) {
        while (timer.status == "running") {
            delay(1_000)
            now = System.currentTimeMillis()
        }
    }
    val duration = effectiveDuration(timer, Instant.ofEpochMilli(now))
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(if (timer.status == "running") Color(0xFF2EAD62) else Color(0xFFF0A020)))
                Spacer(Modifier.width(8.dp))
                Text(if (timer.status == "running") "FOCUSING NOW" else "TIMER PAUSED", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(10.dp))
            Text(timer.activity?.name ?: "Activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(formatDuration(duration, clock = true), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = {
                    if (timer.status == "running") viewModel.pauseTimer(timer.id) else viewModel.resumeTimer(timer.id)
                }) {
                    Icon(if (timer.status == "running") Icons.Default.Pause else Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (timer.status == "running") "Pause" else "Resume")
                }
                Button(onClick = { viewModel.stopTimer(timer.id) }) {
                    Icon(Icons.Default.Stop, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Finish")
                }
            }
        }
    }
}

@Composable
private fun ActivityStartCard(
    activity: Activity,
    todaySeconds: Long,
    goalPercent: Double?,
    enabled: Boolean,
    onStart: () -> Unit,
) {
    OutlinedCard(shape = MaterialTheme.shapes.large) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            ActivityAvatar(activity.color, activity.icon)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(activity.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    buildString {
                        append(formatDuration(todaySeconds))
                        append(" today")
                        activity.category?.let { append(" · $it") }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (goalPercent != null) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (goalPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            FilledIconButton(onClick = onStart, enabled = enabled) { Icon(Icons.Default.PlayArrow, "Start ${activity.name}") }
        }
    }
}

@Composable
fun InsightsScreen(state: AppState, viewModel: TimeTableViewModel) {
    val dashboard = state.dashboard
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScreenHeader("INSIGHTS", "Your progress", "Patterns are more useful than perfect days.", viewModel::refresh) }
        if (dashboard == null) {
            item { EmptyCard("No insight data yet", "Finish your first session and your progress will appear here.") }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ComparisonCard("Today vs yesterday", dashboard.totals.today)
                    ComparisonCard("This week vs last week", dashboard.totals.week)
                    ComparisonCard("This month vs last month", dashboard.totals.month)
                }
            }
            item {
                Card(shape = MaterialTheme.shapes.extraLarge) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Last 14 days", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Daily tracked time", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(20.dp))
                        val points = dashboard.last30Days.takeLast(14)
                        val maximum = points.maxOfOrNull { it.seconds }?.coerceAtLeast(1) ?: 1
                        Row(
                            Modifier.fillMaxWidth().height(140.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            points.forEach { point ->
                                Column(
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    verticalArrangement = Arrangement.Bottom,
                                ) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight((point.seconds.toFloat() / maximum).coerceAtLeast(0.02f))
                                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                            .background(MaterialTheme.colorScheme.primary),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(points.firstOrNull()?.date?.takeLast(5) ?: "", style = MaterialTheme.typography.labelSmall)
                            Text("Today", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            item { Text("By activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
            items(dashboard.activities, key = { it.id }) { activity ->
                OutlinedCard {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(parseColor(activity.color)))
                            Spacer(Modifier.width(8.dp))
                            Text(activity.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            Text(formatDuration(activity.lifetimeSeconds), fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Today ${formatDuration(activity.todaySeconds)}", style = MaterialTheme.typography.bodySmall)
                            Text("${activity.lifetimeSessions} sessions", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonCard(title: String, comparison: Comparison) {
    OutlinedCard {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatDuration(comparison.currentSeconds), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            val positive = comparison.changeSeconds >= 0
            AssistChip(
                onClick = {},
                label = { Text(formatChange(comparison.changeSeconds)) },
                leadingIcon = { Icon(if (positive) Icons.Default.PlayArrow else Icons.Default.Pause, null, Modifier.size(16.dp)) },
            )
        }
    }
}

@Composable
fun ActivitiesScreen(state: AppState, viewModel: TimeTableViewModel) {
    var editing by remember { mutableStateOf<Activity?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Activity?>(null) }
    val active = state.activities.filter { it.archivedAt == null }
    val archived = state.activities.filter { it.archivedAt != null }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { ScreenHeader("ACTIVITIES", "What matters to you", "Add, edit, delete, and restore in seconds.", viewModel::refresh) }
            if (active.isEmpty()) item { EmptyCard("Build your list", "Add Japanese, Workout, a school subject, or any habit you want to invest time in.") }
            items(active, key = { it.id }) { activity ->
                ActivityManageCard(activity, onEdit = { editing = activity }, onDelete = { deleting = activity })
            }
            if (archived.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Deleted activities", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                items(archived, key = { it.id }) { activity ->
                    OutlinedCard {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            ActivityAvatar(activity.color, activity.icon)
                            Spacer(Modifier.width(12.dp))
                            Text(activity.name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { viewModel.restoreActivity(activity.id) }) { Icon(Icons.Default.Restore, "Restore") }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { creating = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
        ) { Icon(Icons.Default.Add, "Add activity") }
    }
    if (creating || editing != null) {
        ActivityDialog(
            activity = editing,
            onDismiss = { creating = false; editing = null },
            onSave = { input ->
                editing?.let { viewModel.updateActivity(it.id, input) } ?: viewModel.createActivity(input)
                creating = false
                editing = null
            },
        )
    }
    deleting?.let { activity ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ${activity.name}?") },
            text = {
                Text("It will disappear from your active list, but its time history stays safe and you can restore it later.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.archiveActivity(activity.id)
                        deleting = null
                    },
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ActivityManageCard(activity: Activity, onEdit: () -> Unit, onDelete: () -> Unit) {
    OutlinedCard {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            ActivityAvatar(activity.color, activity.icon)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(activity.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    listOfNotNull(activity.category, activity.targetMinutes?.let { "$it min / ${activity.targetPeriod}" }).joinToString(" · ").ifEmpty { "No goal set" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Delete") }
        }
    }
}

@Composable
fun HistoryScreen(state: AppState, viewModel: TimeTableViewModel) {
    var editing by remember { mutableStateOf<TimeEntry?>(null) }
    var adding by remember { mutableStateOf(false) }
    val completed = state.sessions.filter { it.status == "completed" }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { ScreenHeader("HISTORY", "Your sessions", "Correct mistakes or add time you forgot to start.", viewModel::refresh) }
            if (completed.isEmpty()) item { EmptyCard("No sessions yet", "Start a timer from Today or add a session manually.") }
            items(completed, key = { it.id }) { session ->
                OutlinedCard {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        ActivityAvatar(session.activity?.color ?: "#5B4AD1", session.activity?.icon ?: "clock")
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(session.activity?.name ?: "Activity", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(formatSessionDate(session.startedAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            session.note?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        }
                        Text(formatDuration(session.durationSeconds), fontWeight = FontWeight.Bold)
                        IconButton(onClick = { editing = session }) { Icon(Icons.Default.Edit, "Edit") }
                        IconButton(onClick = { viewModel.deleteSession(session.id) }) { Icon(Icons.Default.Delete, "Delete") }
                    }
                }
            }
        }
        FloatingActionButton(onClick = { adding = true }, modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)) {
            Icon(Icons.Default.Add, "Add session")
        }
    }
    if (adding || editing != null) {
        SessionDialog(
            activities = state.activities.filter { it.archivedAt == null },
            session = editing,
            onDismiss = { adding = false; editing = null },
            onSave = { activityId, minutes, note ->
                editing?.let { viewModel.updateSession(it, activityId, minutes, note) }
                    ?: viewModel.createSession(activityId, minutes, note)
                adding = false
                editing = null
            },
        )
    }
}

@Composable
fun AccountScreen(state: AppState, viewModel: TimeTableViewModel, onLogout: () -> Unit) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScreenHeader("ACCOUNT", "Settings", "Your data stays synced across app and web.", viewModel::refresh) }
        item {
            Card(shape = MaterialTheme.shapes.extraLarge) {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(54.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                        Text(state.user?.displayName?.take(1)?.uppercase() ?: "T", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(state.user?.displayName ?: "HourSpeed user", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(state.user?.email ?: "", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(state.user?.timezone ?: "", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item {
            OutlinedCard {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (state.darkMode) Icons.Default.DarkMode else Icons.Default.LightMode, null)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Dark appearance", fontWeight = FontWeight.SemiBold)
                        Text("Use a darker color palette", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = state.darkMode, onCheckedChange = viewModel::setDarkMode)
                }
            }
        }
        item {
            OutlinedCard {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Cloud connection", fontWeight = FontWeight.SemiBold)
                    Text("Connected", color = Color(0xFF2E8B57), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(BuildConfig.API_BASE_URL, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Sync now")
                    }
                }
            }
        }
        item {
            OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Sign out") }
        }
        item {
            OutlinedCard {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Delete account", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Permanently remove your profile, activities, sessions, and lifetime totals.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = { showDeleteConfirmation = true }) {
                        Icon(Icons.Default.Delete, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Delete my account", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete your HourSpeed account?") },
            text = {
                Text("This permanently deletes your account and all tracked data. This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        viewModel.deleteAccount()
                    },
                ) { Text("Delete permanently", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ScreenHeader(eyebrow: String, title: String, subtitle: String, onRefresh: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(eyebrow, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, "Refresh") }
    }
}

@Composable
private fun MetricCard(label: String, value: String, detail: String) {
    Card(modifier = Modifier.width(170.dp), shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun EmptyCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .45f))) {
        Column(Modifier.fillMaxWidth().padding(22.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ActivityAvatar(color: String, icon: String) {
    Box(
        modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(parseColor(color).copy(alpha = .16f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(activityIcon(icon), null, tint = parseColor(color))
    }
}

private fun parseColor(value: String): Color = runCatching { Color(android.graphics.Color.parseColor(value)) }
    .getOrDefault(Color(0xFF5B4AD1))

@Composable
private fun ActivityDialog(activity: Activity?, onDismiss: () -> Unit, onSave: (ActivityInput) -> Unit) {
    var name by remember(activity?.id) { mutableStateOf(activity?.name ?: "") }
    var category by remember(activity?.id) { mutableStateOf(activity?.category ?: "") }
    var color by remember(activity?.id) { mutableStateOf(activity?.color ?: "#5B4AD1") }
    var icon by remember(activity?.id) { mutableStateOf(activity?.icon ?: "clock") }
    var target by remember(activity?.id) { mutableStateOf(activity?.targetMinutes?.toString() ?: "") }
    var period by remember(activity?.id) { mutableStateOf(activity?.targetPeriod ?: "week") }
    val colors = listOf("#5B4AD1", "#0E8A74", "#D45D3A", "#B2487D", "#2E74B5", "#A47312")
    val icons = listOf("clock", "japanese", "school", "work", "workout", "brain")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (activity == null) "Add activity" else "Edit activity") },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Name") }, singleLine = true)
                OutlinedTextField(category, { category = it }, Modifier.fillMaxWidth(), label = { Text("Category (optional)") }, singleLine = true)
                Text("Color", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { choice ->
                        Box(
                            Modifier
                                .size(if (choice == color) 34.dp else 30.dp)
                                .clip(CircleShape)
                                .background(parseColor(choice))
                                .clickable { color = choice },
                        )
                    }
                }
                Text("Icon", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(icons) { choice ->
                        AssistChip(onClick = { icon = choice }, label = { Icon(activityIcon(choice), choice) })
                    }
                }
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it.filter(Char::isDigit) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Goal minutes (optional)") },
                    singleLine = true,
                    trailingIcon = {
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            TextButton(onClick = { expanded = true }) { Text(period) }
                            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                listOf("day", "week", "month").forEach { option ->
                                    DropdownMenuItem(text = { Text(option) }, onClick = { period = option; expanded = false })
                                }
                            }
                        }
                    },
                )
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && (target.isBlank() || (target.toIntOrNull() ?: 0) > 0),
                onClick = {
                    onSave(
                        ActivityInput(
                            name = name.trim(),
                            category = category.trim().ifEmpty { null },
                            color = color,
                            icon = icon,
                            targetMinutes = target.toIntOrNull(),
                            targetPeriod = if (target.isBlank()) null else period,
                        ),
                    )
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun SessionDialog(
    activities: List<Activity>,
    session: TimeEntry?,
    onDismiss: () -> Unit,
    onSave: (String, Int, String?) -> Unit,
) {
    var activityId by remember(session?.id, activities) { mutableStateOf(session?.activityId ?: activities.firstOrNull()?.id.orEmpty()) }
    val initialMinutes = if (session == null) 30 else (session.durationSeconds / 60).coerceIn(1, 10_080).toInt()
    var hours by remember(session?.id) { mutableStateOf(initialMinutes / 60) }
    var minutes by remember(session?.id) { mutableStateOf(initialMinutes % 60) }
    var note by remember(session?.id) { mutableStateOf(session?.note ?: "") }
    var expanded by remember { mutableStateOf(false) }
    val selected = activities.find { it.id == activityId }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (session == null) "Add a session" else "Edit session") },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(selected?.name ?: "Choose an activity")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        activities.forEach { activity ->
                            DropdownMenuItem(
                                text = { Text(activity.name) },
                                onClick = { activityId = activity.id; expanded = false },
                            )
                        }
                    }
                }
                Text("Duration", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NumberWheel(
                        values = (0..168).toList(),
                        selected = hours,
                        label = "hours",
                        onSelected = { hours = it },
                    )
                    Spacer(Modifier.width(16.dp))
                    NumberWheel(
                        values = (0..59).toList(),
                        selected = minutes,
                        label = "min",
                        onSelected = { minutes = it },
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 1_000) note = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Note (optional)") },
                    minLines = 2,
                    maxLines = 4,
                )
            }
        },
        confirmButton = {
            Button(
                enabled = activityId.isNotBlank() && (hours * 60 + minutes) in 1..10_080,
                onClick = { onSave(activityId, hours * 60 + minutes, note.trim().ifEmpty { null }) },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun NumberWheel(
    values: List<Int>,
    selected: Int,
    label: String,
    onSelected: (Int) -> Unit,
) {
    val itemHeight = 48.dp
    val initialIndex = values.indexOf(selected).coerceAtLeast(0)
    val state = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = state)

    LaunchedEffect(state, values) {
        snapshotFlow {
            val roundedIndex = state.firstVisibleItemIndex +
                if (state.firstVisibleItemScrollOffset >= 24) 1 else 0
            roundedIndex.coerceIn(values.indices)
        }
            .distinctUntilChanged()
            .collect { onSelected(values[it]) }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(92.dp)
                .height(itemHeight * 3),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
            )
            LazyColumn(
                state = state,
                flingBehavior = flingBehavior,
                contentPadding = PaddingValues(vertical = itemHeight),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(values.size) { index ->
                    Box(
                        modifier = Modifier.fillMaxWidth().height(itemHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = values[index].toString().padStart(2, '0'),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = if (values[index] == selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (values[index] == selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
