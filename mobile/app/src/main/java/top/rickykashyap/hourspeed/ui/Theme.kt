package top.rickykashyap.hourspeed.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF5B4AD1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5DEFF),
    onPrimaryContainer = Color(0xFF1A075F),
    secondary = Color(0xFF5F5C71),
    secondaryContainer = Color(0xFFE5E0F9),
    tertiary = Color(0xFF7A5267),
    background = Color(0xFFF9F7FC),
    surface = Color(0xFFFFFBFF),
    surfaceVariant = Color(0xFFE7E0EC),
    outline = Color(0xFF79747E),
    error = Color(0xFFBA1A1A),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC8BFFF),
    onPrimary = Color(0xFF2D1B8A),
    primaryContainer = Color(0xFF4432A8),
    onPrimaryContainer = Color(0xFFE5DEFF),
    secondary = Color(0xFFC8C4DC),
    secondaryContainer = Color(0xFF474457),
    tertiary = Color(0xFFEAB8CF),
    background = Color(0xFF131217),
    surface = Color(0xFF1B1B20),
    surfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF938F99),
)

@Composable
fun TimeTableTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = androidx.compose.material3.Typography(),
        content = content,
    )
}
