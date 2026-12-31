package com.example.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.GameItem
import com.example.data.model.GameType
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class ContextMenuAlignmentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun app(
        id: String,
        packageName: String = "com.example.app",
        isGame: Boolean = false
    ) = GameItem(
        id = id,
        title = if (isGame) "Test Game" else "Test App",
        type = if (isGame) GameType.MOONLIGHT else GameType.INSTALLED_APP,
        isGame = isGame,
        packageName = if (isGame) null else packageName,
        iconUrl = null
    )

    private fun centerX(tag: String): Dp {
        val bounds = composeRule.onNodeWithTag(tag, useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        return (bounds.left + bounds.right) / 2
    }

    private fun assertCentered(headerTag: String, rowIconTag: String) {
        composeRule.waitForIdle()
        val headerCenter = centerX(headerTag)
        val rowIconCenter = centerX(rowIconTag)
        assertTrue(
            "Expected $rowIconTag center ($rowIconCenter) to match $headerTag center ($headerCenter)",
            abs((headerCenter - rowIconCenter).value) <= 0.5f
        )
    }

    @Test
    fun `app context menu action icons center under the app header icon`() {
        composeRule.setContent {
            MaterialTheme {
                ItemContextMenuSheet(
                    item = app("context_app"),
                    onCustomize = {},
                    onMove = {},
                    onToggleFavorite = {},
                    onRemoveFromRecents = {},
                    onOpenAppInfo = {},
                    onHide = {},
                    onDelete = {},
                    onDismiss = {}
                )
            }
        }

        assertCentered("context_menu_header_icon", "context_menu_move_to_games_icon")
    }

    @Test
    fun `game context menu action icons center under the game poster`() {
        composeRule.setContent {
            MaterialTheme {
                ItemContextMenuSheet(
                    item = app("context_game", isGame = true),
                    onCustomize = {},
                    onMove = {},
                    onToggleFavorite = {},
                    onRemoveFromRecents = {},
                    onOpenAppInfo = {},
                    onHide = {},
                    onDelete = {},
                    onDismiss = {}
                )
            }
        }

        assertCentered("context_menu_header_poster", "context_menu_move_to_apps_icon")
    }

    @Test
    fun `favorite actions sheet action icons center under the header icon`() {
        composeRule.setContent {
            MaterialTheme {
                FavoriteActionsSheet(
                    item = app("favorite_app"),
                    onCustomize = {},
                    onOpenAppInfo = {},
                    onEditFavorites = {},
                    onRemoveFavorite = {},
                    onDismiss = {}
                )
            }
        }

        assertCentered("favorite_context_menu_header_icon", "favorite_action_move_to_folder_icon")
    }
}
