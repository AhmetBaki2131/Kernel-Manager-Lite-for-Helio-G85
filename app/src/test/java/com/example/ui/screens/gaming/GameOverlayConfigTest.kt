package com.example.ui.screens.gaming

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameOverlayConfigTest {
    @Test
    fun textSizeStaysWithinReadableOverlayBounds() {
        assertEquals(GameOverlayConfig.MIN_TEXT_SIZE_SP, GameOverlayConfig.clampTextSize(4f), 0f)
        assertEquals(GameOverlayConfig.MAX_TEXT_SIZE_SP, GameOverlayConfig.clampTextSize(40f), 0f)
        assertEquals(16f, GameOverlayConfig.clampTextSize(16f), 0f)
    }

    @Test
    fun overlayShowsOnlyRealDeviceValuesAndSessionTime() {
        val content = formatOverlayMetrics(
            GamingDeviceStats(
                totalRamMb = 4_096,
                availableRamMb = 1_024,
                batteryPercent = 75,
                batteryTemperatureC = 35.2f,
                thermalStatus = "Moderate"
            ),
            elapsedSeconds = 65
        )

        assertTrue(content.contains("00:01:05"))
        assertTrue(content.contains("RAM 3.0 GB / 4.0 GB"))
        assertTrue(content.contains("Battery 75%"))
        assertTrue(content.contains("35.2°C"))
        assertTrue(content.contains("Moderate"))
    }
}
