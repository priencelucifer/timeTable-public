package top.rickykashyap.hourspeed.ui

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import top.rickykashyap.hourspeed.data.TimeEntry

fun formatDuration(seconds: Long, clock: Boolean = false): String {
    val safeSeconds = seconds.coerceAtLeast(0)
    val hours = safeSeconds / 3_600
    val minutes = (safeSeconds % 3_600) / 60
    val remaining = safeSeconds % 60
    if (clock) return "%02d:%02d:%02d".format(Locale.US, hours, minutes, remaining)
    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m"
        else -> "${remaining}s"
    }
}

fun formatChange(seconds: Long): String = when {
    seconds > 0 -> "+${formatDuration(seconds)}"
    seconds < 0 -> "-${formatDuration(-seconds)}"
    else -> "No change"
}

fun effectiveDuration(entry: TimeEntry, now: Instant = Instant.now()): Long {
    if (entry.status != "running" || entry.runningSince == null) return entry.durationSeconds
    val runningSince = runCatching { Instant.parse(entry.runningSince) }.getOrNull() ?: return entry.durationSeconds
    return entry.durationSeconds + (now.epochSecond - runningSince.epochSecond).coerceAtLeast(0)
}

fun formatSessionDate(iso: String): String = runCatching {
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withLocale(Locale.getDefault())
        .withZone(ZoneId.systemDefault())
        .format(Instant.parse(iso))
}.getOrDefault(iso)
