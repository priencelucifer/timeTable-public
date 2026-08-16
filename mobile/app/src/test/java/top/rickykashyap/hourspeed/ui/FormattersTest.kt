package top.rickykashyap.hourspeed.ui

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test
import top.rickykashyap.hourspeed.data.TimeEntry

class FormattersTest {
    @Test
    fun durationUsesReadableUnits() {
        assertEquals("0s", formatDuration(0))
        assertEquals("5m", formatDuration(300))
        assertEquals("1h 2m", formatDuration(3_720))
        assertEquals("01:02:03", formatDuration(3_723, clock = true))
    }

    @Test
    fun runningTimerAddsElapsedTime() {
        val timer = TimeEntry(
            id = "timer",
            activityId = "activity",
            status = "running",
            startedAt = "2026-08-15T09:00:00Z",
            durationSeconds = 120,
            runningSince = "2026-08-15T10:00:00Z",
        )
        assertEquals(180, effectiveDuration(timer, Instant.parse("2026-08-15T10:01:00Z")))
    }
}
