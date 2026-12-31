package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.example.data.model.GameItem
import com.example.data.model.GameType
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NotificationBadgeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun app(id: String, packageName: String) = GameItem(
        id = id,
        title = "Chat",
        type = GameType.INSTALLED_APP,
        isGame = false,
        packageName = packageName,
        iconUrl = null
    )

    @Test
    fun `app icon tile shows unread badge count from notification badges`() {
        val chat = app("app_chat", "com.example.chat")
        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(
                    LocalNotificationBadges provides mapOf("com.example.chat" to 3)
                ) {
                    Box(modifier = Modifier.size(120.dp)) {
                        AppIconTile(
                            app = chat,
                            isFocused = false,
                            showFocusEffects = false,
                            testTag = "tile_chat",
                            onClick = {},
                            onLongClick = {}
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("app_badge_app_chat", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("3", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `app icon tile has no badge when package has no notifications`() {
        val chat = app("app_chat", "com.example.chat")
        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalNotificationBadges provides emptyMap()) {
                    Box(modifier = Modifier.size(120.dp)) {
                        AppIconTile(
                            app = chat,
                            isFocused = false,
                            showFocusEffects = false,
                            testTag = "tile_chat",
                            onClick = {},
                            onLongClick = {}
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("app_badge_app_chat", useUnmergedTree = true).assertDoesNotExist()
    }
}
