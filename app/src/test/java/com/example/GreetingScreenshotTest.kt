package com.example

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.ui.theme.KernelManagerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppThemeSmokeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appThemeRendersContent() {
        composeTestRule.setContent {
            KernelManagerTheme {
                Text("A05 Brawl Custom")
            }
        }

        composeTestRule.onNodeWithText("A05 Brawl Custom").assertIsDisplayed()
    }
}
