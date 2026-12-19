package com.example.ui.screens.gaming

import android.os.PowerManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GamingDeviceStatsTest {
    @Test
    fun batteryPercentRejectsMissingOrInvalidValuesAndClampsOverflow() {
        assertEquals(75, calculateBatteryPercent(level = 3, scale = 4))
        assertEquals(100, calculateBatteryPercent(level = 120, scale = 100))
        assertNull(calculateBatteryPercent(level = -1, scale = 100))
        assertNull(calculateBatteryPercent(level = 10, scale = 0))
    }

    @Test
    fun ramUsageUsesTotalMinusAvailableAndClampsToValidRange() {
        val stats = GamingDeviceStats(totalRamMb = 4_096, availableRamMb = 1_024)
        assertEquals(3_072L, stats.usedRamMb)
        assertEquals(0.75f, stats.ramUsageFraction!!, 0.001f)
        assertEquals(0L, GamingDeviceStats(totalRamMb = 4_096, availableRamMb = 5_000).usedRamMb)
        assertNull(GamingDeviceStats(totalRamMb = null, availableRamMb = 100).ramUsageFraction)
    }

    @Test
    fun batteryTemperatureAndSessionDurationAreFormattedFromRealUnits() {
        assertEquals(25.0f, rawTemperatureToCelsius(250)!!, 0.001f)
        assertNull(rawTemperatureToCelsius(-1))
        assertEquals("01:01:01", formatDuration(3_661))
        assertEquals("00:00:00", formatDuration(-10))
    }

    @Test
    fun thermalStatusMapsSupportedAndroidValues() {
        assertEquals("Normal", thermalStatusLabel(PowerManager.THERMAL_STATUS_NONE))
        assertEquals("Severe", thermalStatusLabel(PowerManager.THERMAL_STATUS_SEVERE))
    }
}
