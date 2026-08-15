package top.rickykashyap.timetable

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import top.rickykashyap.timetable.auth.GoogleAuthManager
import top.rickykashyap.timetable.ui.TimeTableApp

class MainActivity : ComponentActivity() {
    private val viewModel: TimeTableViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val googleAuthManager = GoogleAuthManager(this)
        setContent {
            TimeTableApp(viewModel, googleAuthManager)
        }
    }
}
