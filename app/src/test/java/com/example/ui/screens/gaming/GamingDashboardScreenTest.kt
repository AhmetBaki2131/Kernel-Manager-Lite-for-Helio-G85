package com.example.ui.screens.gaming

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.ui.theme.A05BrawlCustomTheme
import java.util.concurrent.atomic.AtomicBoolean
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class GamingDashboardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun dashboardDisplaysDeviceMetricsAndStartsSession() {
        val started = AtomicBoolean(false)
        composeTestRule.setContent {
            A05BrawlCustomTheme {
                GamingDashboardContent(
                    stats = GamingDeviceStats(
                        totalRamMb = 4_096,
                        availableRamMb = 1_024,
                        lowMemory = false,
                        batteryPercent = 75,
                        batteryTemperatureC = 34.5f,
                        batteryStatus = "Charging",
                        thermalStatus = "Moderate"
                    ),
                    elapsedSeconds = 61,
                    sessionActive = false,
                    onStartSession = { started.set(true) },
                    onStopSession = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Gaming device dashboard").assertIsDisplayed()
        composeTestRule.onNodeWithText("00:01:01").assertIsDisplayed()
        composeTestRule.onNodeWithText("3.0 GB / 4.0 GB").assertIsDisplayed()
        composeTestRule.onNodeWithText("75%").assertIsDisplayed()
        composeTestRule.onNodeWithText("Android thermal status").performScrollTo()
        composeTestRule.onNodeWithText("Moderate").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start session").performScrollTo().performClick()
        assertTrue(started.get())
    }
}
