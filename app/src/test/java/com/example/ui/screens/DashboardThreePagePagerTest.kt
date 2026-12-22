package com.example.ui.screens

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.example.MainActivity
import com.example.TvTestApplication
import com.example.data.local.AppDatabase
import com.example.data.model.GameItem
import com.example.data.model.GameType
import com.example.input.ControllerAction
import com.example.ui.viewmodel.LauncherViewModel
import com.example.ui.viewmodel.MainLibraryTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class DashboardThreePagePagerTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun seedDatabase() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.getSharedPreferences("nexus_launcher_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val db = AppDatabase.getDatabase(app)
        runBlocking(Dispatchers.IO) {
            db.clearAllTables()
            val dao = db.gameDao()
            dao.insertGame(
                GameItem(
                    id = "app_test_1",
                    title = "Messages",
                    type = GameType.INSTALLED_APP,
                    isGame = false,
                    isFavorite = true,
                    favoriteOrder = 0,
                    packageName = "com.example.messages"
                )
            )
            dao.insertGame(
                GameItem(
                    id = "game_test_1",
                    title = "Halo",
                    type = GameType.GEFORCE_NOW,
                    isGame = true,
                    gfnCmsId = "cms_1"
                )
            )
        }
    }

    @Test
    fun `dashboard starts on middle Apps page and switches left to Widgets and right to Games`() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[LauncherViewModel::class.java]
        assertEquals(MainLibraryTab.APPS, vm.currentTab.value)
        composeRule.onNodeWithTag("favorites_clock").assertIsDisplayed()

        // Navigate left to Widgets on a non-TV device
        composeRule.onNodeWithTag("tab_widgets").performClick()
        composeRule.waitForIdle()
        assertEquals(MainLibraryTab.TV, vm.currentTab.value)
        composeRule.onNodeWithTag("widgets_page", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("widgets_add_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_recent_page", useUnmergedTree = true).assertDoesNotExist()

        val widgetsBounds = composeRule.onNodeWithTag("tab_widgets").getUnclippedBoundsInRoot()
        val indicatorBounds = composeRule.onNodeWithTag("nav_capsule_indicator").getUnclippedBoundsInRoot()
        assertEquals(
            (widgetsBounds.left.value + widgetsBounds.right.value) / 2f,
            (indicatorBounds.left.value + indicatorBounds.right.value) / 2f,
            2f
        )

        // Controller RB steps Widgets -> APPS -> GAMES, and LB steps GAMES -> APPS -> Widgets
        composeRule.runOnIdle { assertTrue(vm.onControllerAction(ControllerAction.NEXT_TAB_RB)) }
        composeRule.waitForIdle()
        assertEquals(MainLibraryTab.APPS, vm.currentTab.value)

        composeRule.runOnIdle { assertTrue(vm.onControllerAction(ControllerAction.NEXT_TAB_RB)) }
        composeRule.waitForIdle()
        assertEquals(MainLibraryTab.GAMES, vm.currentTab.value)
        composeRule.onNodeWithTag("games_poster_grid", useUnmergedTree = true).assertIsDisplayed()

        composeRule.runOnIdle { assertTrue(vm.onControllerAction(ControllerAction.PREV_TAB_LB)) }
        composeRule.waitForIdle()
        assertEquals(MainLibraryTab.APPS, vm.currentTab.value)

        composeRule.runOnIdle { assertTrue(vm.onControllerAction(ControllerAction.PREV_TAB_LB)) }
        composeRule.waitForIdle()
        assertEquals(MainLibraryTab.TV, vm.currentTab.value)
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-television-xhdpi", application = TvTestApplication::class)
    fun `tv dashboard shows recent content page instead of widgets`() {
        composeRule.waitForIdle()
        val vm = ViewModelProvider(composeRule.activity)[LauncherViewModel::class.java]

        composeRule.onNodeWithTag("tab_tv").performClick()
        composeRule.waitForIdle()
        assertEquals(MainLibraryTab.TV, vm.currentTab.value)
        composeRule.onNodeWithTag("tv_recent_page", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("widgets_page", useUnmergedTree = true).assertDoesNotExist()
    }
}
