package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.example.data.model.GameItem
import com.example.data.model.GameType
import com.example.data.service.TemperatureUnit
import com.example.ui.screens.GamesPosterGrid
import com.example.ui.theme.FavoritesLayout
import com.example.ui.viewmodel.AddModalSubView
import com.example.ui.viewmodel.MainLibraryTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@OptIn(ExperimentalTestApi::class, ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class FocusAndCutoutLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleApp(id: String, title: String, isFavorite: Boolean = true) = GameItem(
        id = id,
        title = title,
        type = GameType.INSTALLED_APP,
        isGame = false,
        isFavorite = isFavorite,
        packageName = "com.example.$id"
    )

    private fun sampleGame(id: String, title: String) = GameItem(
        id = id,
        title = title,
        type = GameType.GEFORCE_NOW,
        isGame = true,
        gfnCmsId = id
    )

    @Test
    fun `shouldShowFocusEffects stays false on phone and tablet without controller even in Keyboard input mode`() {
        var resolvedPhone = true
        var resolvedWithController = false

        composeRule.setContent {
            val inputModeManager = LocalInputModeManager.current
            LaunchedEffect(Unit) {
                inputModeManager.requestInputMode(InputMode.Keyboard)
            }
            CompositionLocalProvider(LocalControllerConnected provides false) {
                resolvedPhone = shouldShowFocusEffects()
            }
            CompositionLocalProvider(LocalControllerConnected provides true) {
                resolvedWithController = shouldShowFocusEffects()
            }
        }

        composeRule.waitForIdle()
        assertFalse("Phone without controller must not show focus effects", resolvedPhone)
        assertTrue("Connected controller must enable focus effects", resolvedWithController)
    }

    @Test
    @Config(sdk = [34], qualifiers = "w800dp-h1280dp-xhdpi")
    fun `shouldShowFocusEffects stays false on tablet without controller`() {
        var resolvedTablet = true

        composeRule.setContent {
            val inputModeManager = LocalInputModeManager.current
            LaunchedEffect(Unit) {
                inputModeManager.requestInputMode(InputMode.Keyboard)
            }
            CompositionLocalProvider(LocalControllerConnected provides false) {
                resolvedTablet = shouldShowFocusEffects()
            }
        }

        composeRule.waitForIdle()
        assertFalse("Tablet without controller must not show focus effects", resolvedTablet)
    }

    @Test
    fun `sheets and dialogs do not auto-focus items on phone without controller`() {
        val app = sampleApp("app_1", "Browser")
        var showFavoriteActions by mutableStateOf(false)
        var showContextMenu by mutableStateOf(true)
        var showAddModal by mutableStateOf(false)

        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalControllerConnected provides false) {
                    if (showContextMenu) {
                        ItemContextMenuSheet(
                            item = app,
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
                    if (showFavoriteActions) {
                        FavoriteActionsSheet(
                            item = app,
                            onCustomize = {},
                            onOpenAppInfo = {},
                            onEditFavorites = {},
                            onRemoveFavorite = {},
                            onDismiss = {}
                        )
                    }
                    if (showAddModal) {
                        AddContentModal(
                            subView = AddModalSubView.OPTIONS,
                            onNavigateSubView = {},
                            onOpenPlayStore = {},
                            onOpenMoonlight = {},
                            onAddShortcut = { _, _, _ -> },
                            onAddGfnGame = {},
                            onAddLunaGame = {},
                            onAddSystemLauncherShortcut = {},
                            onCreateSystemShortcutResult = { _, _, _ -> },
                            onOpenHomeSettings = {},
                            onDismiss = {}
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("context_menu_move_to_games").assertIsNotFocused()

        composeRule.runOnIdle {
            showContextMenu = false
            showFavoriteActions = true
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("favorite_action_move_to_folder").assertIsNotFocused()

        composeRule.runOnIdle {
            showFavoriteActions = false
            showAddModal = true
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("option_add_luna").assertIsNotFocused()
    }

    @Test
    fun `ItemContextMenuSheet auto-focuses first action when controller is connected on phone`() {
        val app = sampleApp("app_1", "Browser")

        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalControllerConnected provides true) {
                    ItemContextMenuSheet(
                        item = app,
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
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("context_menu_move_to_games").assertIsFocused()
    }

    @Test
    @Config(sdk = [34], qualifiers = "w915dp-h411dp-land-xhdpi")
    fun `compact landscape home grid and top bar stay centered despite asymmetric left camera cutout`() {
        val favorites = (0 until 7).map { i -> sampleApp("fav_$i", "App $i") }
        val asymmetricCutout = WindowInsets(left = 50.dp, right = 0.dp)
        val navBars = WindowInsets(bottom = 24.dp)

        composeRule.setContent {
            MaterialTheme {
                Box(
                    modifier = Modifier
                        .size(width = 915.dp, height = 411.dp)
                        .testTag("root_container")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .symmetricSafeDrawingCutoutPadding(
                                displayCutoutInsets = asymmetricCutout,
                                navigationBarInsets = navBars
                            )
                    ) {
                        TopNavBar(
                            currentTab = MainLibraryTab.APPS,
                            alignEnd = true,
                            showDateWeather = true,
                            weatherEnabled = false,
                            weather = null,
                            temperatureUnit = TemperatureUnit.FAHRENHEIT,
                            showFocusEffects = false,
                            onTabSelected = {},
                            onOpenAddModal = {},
                            onOpenSettings = {}
                        )
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            FavoritesHome(
                                favorites = favorites,
                                focusedItemId = null,
                                layout = FavoritesLayout.ICONS,
                                showFocusEffects = false,
                                onLaunchFavorite = {},
                                onLongPressFavorite = {},
                                onOpenClock = {},
                                onOpenCalendar = {},
                                onPullDown = {}
                            )
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        val firstBounds = composeRule.onNodeWithTag("favorite_app_fav_0").assertIsDisplayed().getUnclippedBoundsInRoot()
        val middleBounds = composeRule.onNodeWithTag("favorite_app_fav_3").assertIsDisplayed().getUnclippedBoundsInRoot()
        val lastBounds = composeRule.onNodeWithTag("favorite_app_fav_6").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertTrue(
            "Leftmost item must clear 50dp left cutout, got left=${firstBounds.left.value}",
            firstBounds.left.value >= 50f
        )
        assertTrue(
            "Rightmost item must maintain symmetric 50dp right clearance, got right=${lastBounds.right.value}",
            lastBounds.right.value <= 915f - 50f
        )
        val middleCenterX = (middleBounds.left.value + middleBounds.right.value) / 2f
        assertEquals("Middle favorite must sit at screen horizontal center (457.5dp)", 457.5f, middleCenterX, 2f)

        val dateBounds = composeRule.onNodeWithTag("topbar_date").getUnclippedBoundsInRoot()
        val settingsBounds = composeRule.onNodeWithTag("topbar_settings_button").getUnclippedBoundsInRoot()
        assertTrue("Top bar date must clear 50dp left cutout", dateBounds.left.value >= 50f)
        assertTrue(
            "Top bar settings must maintain symmetric 50dp right margin",
            settingsBounds.right.value <= 915f - 50f
        )
    }

    @Test
    @Config(sdk = [34], qualifiers = "w915dp-h411dp-land-xhdpi")
    fun `compact landscape list view columns stay centered with asymmetric left cutout`() {
        val favorites = (0 until 7).map { i -> sampleApp("fav_$i", "App $i") }
        val asymmetricCutout = WindowInsets(left = 50.dp, right = 0.dp)
        val navBars = WindowInsets(bottom = 24.dp)

        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(width = 915.dp, height = 411.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .symmetricSafeDrawingCutoutPadding(
                                displayCutoutInsets = asymmetricCutout,
                                navigationBarInsets = navBars
                            )
                    ) {
                        FavoritesHome(
                            favorites = favorites,
                            focusedItemId = null,
                            layout = FavoritesLayout.TEXT,
                            showFocusEffects = false,
                            onLaunchFavorite = {},
                            onLongPressFavorite = {},
                            onOpenClock = {},
                            onOpenCalendar = {},
                            onPullDown = {}
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        val col0 = composeRule.onNodeWithTag("favorite_app_fav_0").assertIsDisplayed().getUnclippedBoundsInRoot()
        val col2 = composeRule.onNodeWithTag("favorite_app_fav_2").assertIsDisplayed().getUnclippedBoundsInRoot()
        val col3 = composeRule.onNodeWithTag("favorite_app_fav_3").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertTrue("First column must clear 50dp cutout", col0.left.value >= 50f)
        assertTrue("Last column must stay inside symmetric 50dp right bound", col3.right.value <= 915f - 50f)
        val gridCenterX = (col0.left.value + col3.right.value) / 2f
        assertEquals("4-column list grid center must sit at 457.5dp", 457.5f, gridCenterX, 2f)
        assertEquals("Column 3 (index 2) must start right at 457.5dp midpoint", 457.5f, col2.left.value, 2f)
    }

    @Test
    @Config(sdk = [34], qualifiers = "w915dp-h411dp-land-xhdpi")
    fun `compact landscape small games list centers horizontally and clears left camera cutout`() {
        val threeGames = (0 until 3).map { i -> sampleGame("g_$i", "Game $i") }
        val asymmetricCutout = WindowInsets(left = 50.dp, right = 0.dp)

        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(width = 915.dp, height = 411.dp)) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        GamesPosterGrid(
                            games = threeGames,
                            focusedItemId = null,
                            showFocusEffects = false,
                            showNsfwPoster = false,
                            gridState = rememberLazyGridState(),
                            rowState = rememberLazyListState(),
                            compactLandscape = true,
                            compactViewportHeight = 340.dp,
                            displayCutoutInsets = asymmetricCutout,
                            onGameClick = {},
                            onGameLongClick = {}
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        val g0 = composeRule.onNodeWithTag("game_poster_g_0").assertIsDisplayed().getUnclippedBoundsInRoot()
        val g1 = composeRule.onNodeWithTag("game_poster_g_1").assertIsDisplayed().getUnclippedBoundsInRoot()
        val g2 = composeRule.onNodeWithTag("game_poster_g_2").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertTrue("First poster must clear left cutout", g0.left.value >= 50f)
        val middleCenterX = (g1.left.value + g1.right.value) / 2f
        val groupCenterX = (g0.left.value + g2.right.value) / 2f
        assertEquals("Middle game poster must sit at horizontal center", 457.5f, middleCenterX, 2f)
        assertEquals("Small games group must sit at horizontal center", 457.5f, groupCenterX, 2f)
    }

    @Test
    @Config(sdk = [34], qualifiers = "w915dp-h411dp-land-xhdpi")
    fun `compact landscape games with connected controller left-aligns focused poster and lets previous poster slide under cutout`() {
        val games = (0 until 9).map { i -> sampleGame("g_$i", "Game $i") }
        val asymmetricCutout = WindowInsets(left = 50.dp, right = 0.dp)

        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalControllerConnected provides true) {
                    Box(
                        modifier = Modifier
                            .size(width = 915.dp, height = 411.dp)
                            .background(Color.Black)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            GamesPosterGrid(
                                games = games,
                                focusedItemId = "g_1",
                                showFocusEffects = true,
                                showNsfwPoster = false,
                                gridState = rememberLazyGridState(),
                                rowState = rememberLazyListState(),
                                compactLandscape = true,
                                compactViewportHeight = 340.dp,
                                displayCutoutInsets = asymmetricCutout,
                                onGameClick = {},
                                onGameLongClick = {}
                            )
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        val rowBounds = composeRule.onNodeWithTag("games_poster_row").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertEquals("Games row viewport should span full screen width", 0f, rowBounds.left.value, 1f)
        assertEquals("Games row viewport should span full screen width", 915f, rowBounds.right.value, 1f)

        val focusedBounds = composeRule.onNodeWithTag("game_poster_g_1").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(
            "Focused poster g_1 left (${focusedBounds.left.value}) must stay clear of 50dp cutout and left-align near 70dp (65.8dp with 1.05x scale)",
            focusedBounds.left.value >= 50f && focusedBounds.left.value <= 72f
        )

        val prevBounds = composeRule.onNodeWithTag("game_poster_g_0").getUnclippedBoundsInRoot()
        assertTrue(
            "Previous poster g_0 (${prevBounds.left.value}..${prevBounds.right.value}) must slide left under the 50dp camera cutout",
            prevBounds.left.value < 50f && prevBounds.right.value > 0f && prevBounds.right.value < focusedBounds.left.value
        )
    }
}
