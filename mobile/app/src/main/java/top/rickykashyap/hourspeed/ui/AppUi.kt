package top.rickykashyap.hourspeed.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import top.rickykashyap.hourspeed.AppState
import top.rickykashyap.hourspeed.AppTab
import top.rickykashyap.hourspeed.TimeTableViewModel
import top.rickykashyap.hourspeed.auth.GoogleAuthManager
import top.rickykashyap.hourspeed.auth.GoogleSignInException

@Composable
fun TimeTableApp(viewModel: TimeTableViewModel, googleAuthManager: GoogleAuthManager) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {}
    LaunchedEffect(state.user?.id, state.dashboard?.timer?.status) {
        val running = state.user != null && state.dashboard?.timer?.status == "running"
        val settings = context.getSharedPreferences("settings", 0)
        if (
            running &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED &&
            !settings.getBoolean("notification_permission_prompted", false)
        ) {
            settings.edit().putBoolean("notification_permission_prompted", true).apply()
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    TimeTableTheme(darkTheme = state.darkMode) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when {
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.user == null -> AuthScreen(state, viewModel, googleAuthManager)
                else -> AppShell(state, viewModel, googleAuthManager)
            }
        }
    }
}

@Composable
private fun AuthScreen(
    state: AppState,
    viewModel: TimeTableViewModel,
    googleAuthManager: GoogleAuthManager,
) {
    var registering by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var googleBusy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Icon(
                Icons.Default.Timer,
                contentDescription = null,
                modifier = Modifier.padding(18.dp).size(42.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "HourSpeed",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "See where your time goes—and keep moving forward.",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(32.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 2.dp,
        ) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    if (registering) "Create your account" else "Welcome back",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                if (registering) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Your name") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Default.Email, null) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, null) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    supportingText = if (registering) ({ Text("Use at least 10 characters") }) else null,
                )
                state.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = {
                        when {
                            !email.contains('@') -> viewModel.reportError("Enter a valid email address.")
                            password.length < 10 -> viewModel.reportError("Password must be at least 10 characters.")
                            registering && name.isBlank() -> viewModel.reportError("Enter your name.")
                            registering -> viewModel.register(email, password, name)
                            else -> viewModel.login(email, password)
                        }
                    },
                    enabled = !state.busy && !googleBusy,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    if (state.busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Text(if (registering) "Create account" else "Sign in")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HorizontalDivider(Modifier.weight(1f))
                    Text("or", Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider(Modifier.weight(1f))
                }
                OutlinedButton(
                    onClick = {
                        googleBusy = true
                        scope.launch {
                            try {
                                viewModel.google(googleAuthManager.signIn())
                            } catch (error: GoogleSignInException) {
                                viewModel.reportError(error.userMessage)
                            } catch (_: Exception) {
                                viewModel.reportError("Google sign-in failed. Please try again.")
                            } finally {
                                googleBusy = false
                            }
                        }
                    },
                    enabled = !state.busy && !googleBusy,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    if (googleBusy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else {
                        Text("G", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(10.dp))
                        Text("Continue with Google")
                    }
                }
                TextButton(
                    onClick = {
                        registering = !registering
                        viewModel.clearNotice()
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(if (registering) "Already have an account? Sign in" else "New here? Create an account")
                }
            }
        }
    }
}

@Composable
private fun AppShell(
    state: AppState,
    viewModel: TimeTableViewModel,
    googleAuthManager: GoogleAuthManager,
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val notice = state.error ?: state.message
    LaunchedEffect(notice) {
        if (notice != null) {
            snackbar.showSnackbar(notice)
            viewModel.clearNotice()
        }
    }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    val selected = state.selectedTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = { Icon(tab.icon(selected), tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (state.selectedTab) {
                AppTab.TODAY -> TodayScreen(state, viewModel)
                AppTab.INSIGHTS -> InsightsScreen(state, viewModel)
                AppTab.ACTIVITIES -> ActivitiesScreen(state, viewModel)
                AppTab.HISTORY -> HistoryScreen(state, viewModel)
                AppTab.ACCOUNT -> AccountScreen(
                    state = state,
                    viewModel = viewModel,
                    onLogout = {
                        scope.launch { runCatching { googleAuthManager.clear() } }
                        viewModel.logout()
                    },
                )
            }
            if (state.busy) {
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                    shape = MaterialTheme.shapes.large,
                    tonalElevation = 8.dp,
                ) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Syncing…", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

private val AppTab.label: String
    get() = when (this) {
        AppTab.TODAY -> "Today"
        AppTab.INSIGHTS -> "Insights"
        AppTab.ACTIVITIES -> "Activities"
        AppTab.HISTORY -> "History"
        AppTab.ACCOUNT -> "Account"
    }

private fun AppTab.icon(selected: Boolean): ImageVector = when (this) {
    AppTab.TODAY -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    AppTab.INSIGHTS -> if (selected) Icons.Filled.BarChart else Icons.Outlined.BarChart
    AppTab.ACTIVITIES -> if (selected) Icons.Filled.Timer else Icons.Outlined.Timer
    AppTab.HISTORY -> if (selected) Icons.Filled.History else Icons.Outlined.History
    AppTab.ACCOUNT -> if (selected) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle
}

fun activityIcon(name: String): ImageVector = when (name.lowercase()) {
    "school", "book", "study" -> Icons.Default.School
    "japanese", "language" -> Icons.Default.MenuBook
    "work", "briefcase" -> Icons.Default.Work
    "workout", "fitness", "dumbbell" -> Icons.Default.FitnessCenter
    "brain", "focus" -> Icons.Default.Psychology
    "check" -> Icons.Default.CheckCircle
    "add" -> Icons.Default.Add
    "time", "more-time" -> Icons.Default.MoreTime
    else -> Icons.Default.Timer
}
