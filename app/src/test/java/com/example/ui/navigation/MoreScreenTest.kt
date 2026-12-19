package com.example.ui.navigation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.ui.theme.A05BrawlCustomTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MoreScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun moreToolSelectionReturnsItsRegisteredRoute() {
        var selectedRoute: String? = null
        composeTestRule.setContent {
            A05BrawlCustomTheme {
                MoreScreen(onNavigate = { selectedRoute = it })
            }
        }

        composeTestRule.onNodeWithTag("more_ai_analyzer").performClick()
        assertEquals(Screen.AiAnalyzer.route, selectedRoute)
    }
}
