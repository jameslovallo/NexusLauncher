package com.example.ui.components

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.GameItem
import com.example.data.model.GameType
import com.example.data.repository.GameRepository
import com.example.ui.theme.FavoritesLayout
import com.example.ui.viewmodel.LauncherViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.math.abs

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xhdpi")
class FavoritesGridLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private var createdViewModel: LauncherViewModel? = null

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("nexus_launcher_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val db = AppDatabase.getDatabase(app)
        runBlocking(Dispatchers.IO) { db.clearAllTables() }
    }

    @After
    fun tearDown() {
        createdViewModel?.viewModelScope?.cancel()
        createdViewModel = null
    }

    private fun sampleFavorite(index: Int, isFavorite: Boolean = true) = GameItem(
        id = "fav_$index",
        title = "App $index",
        type = GameType.INSTALLED_APP,
        isGame = false,
        isFavorite = isFavorite,
        favoriteOrder = index,
        packageName = "com.example.app$index"
    )

    private fun awaitCondition(timeoutMs: Long = 5_000L, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            shadowOf(Looper.getMainLooper()).idle()
            if (condition()) return
            Thread.sleep(25L)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `portrait gridview splits 6 favorites into two even rows of 3`() {
        val favorites = (0 until 6).map { sampleFavorite(it) }

        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(width = 411.dp, height = 800.dp)) {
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

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("favorites_icons_grid").assertIsDisplayed()

        val bounds = (0 until 6).map { i ->
            composeRule.onNodeWithTag("favorite_app_fav_$i").assertIsDisplayed().getUnclippedBoundsInRoot()
        }
        val row0Top = bounds[0].top.value
        val row1Top = bounds[3].top.value
        assertTrue(
            "Row 1 (top=$row1Top) must sit below row 0 (top=$row0Top, bottom=${bounds[0].bottom.value})",
            row1Top >= bounds[0].bottom.value && row1Top > row0Top + 20f
        )
        (0..2).forEach { i ->
            assertTrue("Expected fav_$i on row 0 ($row0Top), got ${bounds[i].top.value}", abs(bounds[i].top.value - row0Top) < 1f)
        }
        (3..5).forEach { i ->
            assertTrue("Expected fav_$i on row 1 ($row1Top), got ${bounds[i].top.value}", abs(bounds[i].top.value - row1Top) < 1f)
        }

        val row0Center = (bounds[0].left.value + bounds[2].right.value) / 2f
        val row1Center = (bounds[3].left.value + bounds[5].right.value) / 2f
        assertTrue("Rows should align around container center", abs(row0Center - row1Center) < 2f)
    }

    @Test
    fun `portrait gridview caps rendered items at 12 and splits them into 3 rows of 4`() {
        val favorites = (0 until 15).map { sampleFavorite(it) }

        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(width = 411.dp, height = 800.dp)) {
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

        composeRule.waitForIdle()
        val bounds = (0 until 12).map { i ->
            composeRule.onNodeWithTag("favorite_app_fav_$i").assertIsDisplayed().getUnclippedBoundsInRoot()
        }
        for (extra in 12 until 15) {
            composeRule.onNodeWithTag("favorite_app_fav_$extra").assertDoesNotExist()
        }

        val rowTops = listOf(bounds[0].top.value, bounds[4].top.value, bounds[8].top.value)
        assertTrue(
            "Row 1 top=${rowTops[1]} vs Row 0 bottom=${bounds[0].bottom.value}",
            rowTops[1] >= bounds[0].bottom.value && rowTops[1] > rowTops[0] + 20f
        )
        assertTrue(
            "Row 2 top=${rowTops[2]} vs Row 1 bottom=${bounds[4].bottom.value}",
            rowTops[2] >= bounds[4].bottom.value && rowTops[2] > rowTops[1] + 20f
        )
        (0 until 12).forEach { i ->
            assertTrue(
                "Expected fav_$i on row ${i / 4}",
                abs(bounds[i].top.value - rowTops[i / 4]) < 1f
            )
        }
    }

    @Test
    @Config(sdk = [34], qualifiers = "w915dp-h411dp-land-xhdpi")
    fun `landscape gridview splits 12 favorites evenly into two centered rows of 6`() {
        val favorites = (0 until 12).map { sampleFavorite(it) }

        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(width = 915.dp, height = 340.dp)) {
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

        composeRule.waitForIdle()
        val bounds = (0 until 12).map { i ->
            composeRule.onNodeWithTag("favorite_app_fav_$i").assertIsDisplayed().getUnclippedBoundsInRoot()
        }
        val row0Top = bounds[0].top.value
        val row1Top = bounds[6].top.value
        assertTrue(
            "Row 1 (top=$row1Top) must sit below row 0 (top=$row0Top, bottom=${bounds[0].bottom.value})",
            row1Top >= bounds[0].bottom.value && row1Top > row0Top + 20f
        )
        (0..5).forEach { i ->
            assertTrue("Expected fav_$i on row 0", abs(bounds[i].top.value - row0Top) < 1f)
        }
        (6..11).forEach { i ->
            assertTrue("Expected fav_$i on row 1", abs(bounds[i].top.value - row1Top) < 1f)
        }
        val row0Center = (bounds[0].left.value + bounds[5].right.value) / 2f
        val row1Center = (bounds[6].left.value + bounds[11].right.value) / 2f
        assertTrue("Rows should align around horizontal center", abs(row0Center - 457.5f) < 12f)
        assertTrue("Rows should share the same horizontal center", abs(row0Center - row1Center) < 2f)
    }

    @Test
    fun `gridview D-pad Down moves between balanced rows and opens app list on last row`() {
        val favorites = (0 until 6).map { sampleFavorite(it) }
        var navigatedDown = 0

        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(width = 411.dp, height = 800.dp)) {
                    FavoritesHome(
                        favorites = favorites,
                        focusedItemId = "fav_1",
                        layout = FavoritesLayout.ICONS,
                        showFocusEffects = true,
                        onLaunchFavorite = {},
                        onLongPressFavorite = {},
                        onOpenClock = {},
                        onOpenCalendar = {},
                        onPullDown = {},
                        onNavigateDownToAppList = { navigatedDown++ }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("favorite_app_fav_1").performSemanticsAction(SemanticsActions.RequestFocus)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("favorite_app_fav_1").performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("favorite_app_fav_4").assertIsFocused()

        composeRule.onNodeWithTag("favorite_app_fav_4").performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.waitForIdle()
        assertEquals(1, navigatedDown)
    }

    @Test
    fun `ViewModel blocks adding a 13th favorite and emits limit feedback`() = runBlocking {
        val db = AppDatabase.getDatabase(app)
        val dao = db.gameDao()
        val initialFavorites = (0 until GameRepository.MAX_FAVORITES).map { sampleFavorite(it, isFavorite = true) }
        val extraApp = sampleFavorite(GameRepository.MAX_FAVORITES, isFavorite = false)
        withContext(Dispatchers.IO) {
            dao.insertGames(initialFavorites + extraApp)
        }

        val viewModel = LauncherViewModel(app).also { createdViewModel = it }
        val collectorScope = CoroutineScope(Dispatchers.Unconfined + SupervisorJob())
        collectorScope.launch { viewModel.favoriteApps.collect {} }
        try {
            awaitCondition { viewModel.favoriteApps.value.size == GameRepository.MAX_FAVORITES }

            viewModel.toggleFavorite(extraApp)
            awaitCondition { viewModel.favoritesFeedback.value != null }

            val storedExtra = withContext(Dispatchers.IO) { dao.getGameById(extraApp.id) }
            assertFalse(storedExtra!!.isFavorite)
            assertEquals(GameRepository.MAX_FAVORITES, viewModel.favoriteApps.value.size)
            assertEquals("You can have up to 12 favorites", viewModel.favoritesFeedback.value)
        } finally {
            collectorScope.cancel()
        }
    }

    @Test
    fun `Repository trims legacy favorites down to 12 on initialization`() = runBlocking {
        val db = AppDatabase.getDatabase(app)
        val dao = db.gameDao()
        val legacyFavorites = (0 until 15).map { sampleFavorite(it, isFavorite = true) }
        withContext(Dispatchers.IO) { dao.insertGames(legacyFavorites) }

        val repo = GameRepository.create(app)
        repo.trimExcessFavorites()

        val remainingFavorites = withContext(Dispatchers.IO) { dao.getFavoriteAppsNow() }
        assertEquals(GameRepository.MAX_FAVORITES, remainingFavorites.size)
        val trimmedItem = withContext(Dispatchers.IO) { dao.getGameById("fav_12") }
        assertFalse("Trimmed item should remain in library as non-favorite", trimmedItem!!.isFavorite)
    }
}
