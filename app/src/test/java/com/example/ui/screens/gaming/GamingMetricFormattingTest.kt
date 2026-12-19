package com.example.ui.screens.gaming

import org.junit.Assert.assertEquals
import org.junit.Test

class GamingMetricFormattingTest {
    @Test
    fun memoryValuesUseReadableUnitsAndExplicitUnavailableState() {
        assertEquals("3.0 GB", formatMemory(3_072))
        assertEquals("768 MB", formatMemory(768))
        assertEquals("Unavailable", formatMemory(null))
    }
}
