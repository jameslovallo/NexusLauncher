package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.down
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.up
import androidx.compose.ui.unit.dp
import com.example.data.model.GameItem
import com.example.data.model.GameType
import com.example.ui.theme.FavoritesLayout
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.roundToInt

/**
 * Coverage for the app-drawer letter rail: tapping a letter must scroll whichever
 * list/grid backs the current layout mode.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xhdpi")
class LetterRailScrollTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleApps(): List<GameItem> = buildList {
        for (letter in 'A'..'Z') {
            for (i in 1..3) {
                val id = "app_${letter}_$i"
                add(
                    GameItem(
                        id = id,
                        title = "$letter App $i",
                        type = GameType.INSTALLED_APP,
                        isGame = false,
                        packageName = "com.example.$id"
                    )
                )
            }
        }
    }

    @Test
    fun `letter rail scrolls the text list to the selected section`() {
        val entries = buildAppListEntries(sampleApps())
        val target = entries.indexOfFirst { it is AppListEntry.Letter && it.letter == "M" }
        val firstSectionIndex = entries.indexOfFirst { it is AppListEntry.Letter && it.letter == "A" }
        val firstRowIndex = entries.indexOfFirst { it is AppListEntry.App }
        lateinit var listState: androidx.compose.foundation.lazy.LazyListState
        var selectedLetter: String? = null
        var threeInPx = 0
        var expectedTopMarginPx = 0
        val testHeight = 800.dp

        composeRule.setContent {
            MaterialTheme {
                val state = rememberLazyListState()
                listState = state
                val gridState = rememberLazyGridState()
                val scope = rememberCoroutineScope()
                threeInPx = with(LocalDensity.current) {
                    LETTER_RAIL_BOTTOM_GAP_DP.dp.toPx().roundToInt()
                }
                expectedTopMarginPx = with(LocalDensity.current) {
                    (testHeight - LETTER_RAIL_BOTTOM_GAP_DP.dp).coerceAtLeast(0.dp)
                        .toPx()
                        .roundToInt()
                }
                Box(modifier = Modifier.size(width = 400.dp, height = testHeight)) {
                    AppsAlphabeticalList(
                        entries = entries,
                        focusedItemId = null,
                        layout = FavoritesLayout.TEXT,
                        showFocusEffects = false,
                        listState = state,
                        gridState = gridState,
                        showAlphabetRail = true,
                        onAppClick = {},
                        onAppLongClick = {},
                        onLetterSelected = { letter ->
                            selectedLetter = letter
                            val index = entries.indexOfFirst {
                                it is AppListEntry.Letter && it.letter == letter
                            }
                            if (index >= 0) scope.launch {
                                // +1 for the rail spacer and +1 for the first app row under
                                // the section header.
                                state.scrollToItem(
                                    index + 2,
                                    letterRailScrollOffset(
                                        state.layoutInfo.viewportSize.height,
                                        threeInPx
                                    )
                                )
                            }
                        }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        val initialFirstRow = listState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == firstRowIndex + 1
        }
        assertTrue("First app row should start at the 3-inch line", initialFirstRow != null)
        val listTopPx = composeRule.onNodeWithTag("apps_list")
            .fetchSemanticsNode().boundsInRoot.top.roundToInt()
        assertEquals(expectedTopMarginPx, listTopPx + initialFirstRow!!.offset)
        val initialHeader = listState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == firstSectionIndex + 1
        }
        assertTrue("A header should sit above the first row", initialHeader != null)
        assertTrue(initialHeader!!.offset < initialFirstRow.offset)
        composeRule.onNodeWithTag("alphabet_rail_letter_M").assertIsDisplayed()
        composeRule.onNodeWithTag("alphabet_rail_letter_M").performTouchInput {
            down(center)
            up()
        }
        composeRule.waitForIdle()

        assertEquals("M", selectedLetter)
        val sectionHeader = listState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == target + 1
        }
        val sectionFirstRow = listState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == target + 2
        }
        assertTrue(
            "M section not visible; first=${listState.firstVisibleItemIndex}, " +
                "offset=${listState.firstVisibleItemScrollOffset}, " +
                "visible=${listState.layoutInfo.visibleItemsInfo.map { it.index }}",
            sectionFirstRow != null
        )
        assertEquals(expectedTopMarginPx, listTopPx + sectionFirstRow!!.offset)
        assertTrue("M header should sit above its first row", sectionHeader != null)
        assertTrue(sectionHeader!!.offset < sectionFirstRow.offset)
        val itemAboveSection = listState.layoutInfo.visibleItemsInfo.lastOrNull {
            it.index in 1..target
        }
        assertTrue("Items above M should remain visible", itemAboveSection != null)
        assertTrue(itemAboveSection!!.offset < sectionHeader.offset)

        composeRule.onNodeWithTag("alphabet_rail_letter_Z").performTouchInput {
            down(center)
            up()
        }
        composeRule.waitForIdle()

        assertEquals("Z", selectedLetter)
        val finalAppIndex = entries.indexOfFirst {
            it is AppListEntry.App && it.item.id == "app_Z_3"
        }
        val finalApp = listState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == finalAppIndex + 1
        }
        assertTrue("The last app must remain reachable", finalApp != null)
        assertTrue(finalApp!!.offset + finalApp.size <= listState.layoutInfo.viewportSize.height)

        composeRule.onNodeWithTag("alphabet_rail_letter_A").performTouchInput {
            down(center)
            up()
        }
        composeRule.waitForIdle()

        assertEquals("A", selectedLetter)
        val firstSection = listState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == firstRowIndex + 1
        }
        assertTrue(
            "A section should be visible; indices=${listState.layoutInfo.visibleItemsInfo.map { it.index }}",
            firstSection != null
        )
        assertEquals(expectedTopMarginPx, listTopPx + firstSection!!.offset)
    }

    @Test
    fun `letter rail keeps late letters tappable in a short window`() {
        val entries = buildAppListEntries(sampleApps())
        var selectedLetter: String? = null

        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.size(width = 400.dp, height = 500.dp)) {
                    AppsAlphabeticalList(
                        entries = entries,
                        focusedItemId = null,
                        layout = FavoritesLayout.TEXT,
                        showFocusEffects = false,
                        listState = rememberLazyListState(),
                        gridState = rememberLazyGridState(),
                        showAlphabetRail = true,
                        onAppClick = {},
                        onAppLongClick = {},
                        onLetterSelected = { selectedLetter = it }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        // The rail compresses its spacing to fit; the final letter must still be reachable.
        composeRule.onNodeWithTag("alphabet_rail_letter_Z").assertIsDisplayed()
        composeRule.onNodeWithTag("alphabet_rail_letter_Z").performTouchInput {
            down(center)
            up()
        }
        composeRule.waitForIdle()

        assertEquals("Z", selectedLetter)
    }

    @Test
    fun `letter rail scrolls the icon grid to the selected section`() {
        val entries = buildAppListEntries(sampleApps())
        val target = entries.indexOfFirst { it is AppListEntry.Letter && it.letter == "M" }
        val firstSectionIndex = entries.indexOfFirst { it is AppListEntry.Letter && it.letter == "A" }
        val firstRowIndex = entries.indexOfFirst { it is AppListEntry.App }
        lateinit var gridState: LazyGridState
        var selectedLetter: String? = null
        var threeInPx = 0
        var expectedTopMarginPx = 0
        val testHeight = 800.dp

        composeRule.setContent {
            MaterialTheme {
                val listState = rememberLazyListState()
                val state = rememberLazyGridState()
                gridState = state
                val scope = rememberCoroutineScope()
                threeInPx = with(LocalDensity.current) {
                    LETTER_RAIL_BOTTOM_GAP_DP.dp.toPx().roundToInt()
                }
                expectedTopMarginPx = with(LocalDensity.current) {
                    (testHeight - LETTER_RAIL_BOTTOM_GAP_DP.dp).coerceAtLeast(0.dp)
                        .toPx()
                        .roundToInt()
                }
                Box(modifier = Modifier.size(width = 400.dp, height = testHeight)) {
                    AppsAlphabeticalList(
                        entries = entries,
                        focusedItemId = null,
                        layout = FavoritesLayout.ICONS,
                        showFocusEffects = false,
                        listState = listState,
                        gridState = state,
                        showAlphabetRail = true,
                        onAppClick = {},
                        onAppLongClick = {},
                        onLetterSelected = { letter ->
                            selectedLetter = letter
                            val index = entries.indexOfFirst {
                                it is AppListEntry.Letter && it.letter == letter
                            }
                            if (index >= 0) scope.launch {
                                state.scrollToItem(
                                    index + 2,
                                    letterRailScrollOffset(
                                        state.layoutInfo.viewportSize.height,
                                        threeInPx
                                    )
                                )
                            }
                        }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        val initialFirstRow = gridState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == firstRowIndex + 1
        }
        assertTrue("First app row should start at the 3-inch line", initialFirstRow != null)
        val gridTopPx = composeRule.onNodeWithTag("apps_grid")
            .fetchSemanticsNode().boundsInRoot.top.roundToInt()
        assertEquals(expectedTopMarginPx, gridTopPx + initialFirstRow!!.offset.y)
        val initialHeader = gridState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == firstSectionIndex + 1
        }
        assertTrue("A header should sit above the first row", initialHeader != null)
        assertTrue(initialHeader!!.offset.y < initialFirstRow.offset.y)
        composeRule.onNodeWithTag("alphabet_rail_letter_M").assertIsDisplayed()
        composeRule.onNodeWithTag("alphabet_rail_letter_M").performTouchInput {
            down(center)
            up()
        }
        composeRule.waitForIdle()

        assertEquals("M", selectedLetter)
        val sectionHeader = gridState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == target + 1
        }
        val sectionFirstRow = gridState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == target + 2
        }
        assertTrue(
            "M section not visible; first=${gridState.firstVisibleItemIndex}, " +
                "offset=${gridState.firstVisibleItemScrollOffset}, " +
                "visible=${gridState.layoutInfo.visibleItemsInfo.map { it.index }}",
            sectionFirstRow != null
        )
        assertEquals(expectedTopMarginPx, gridTopPx + sectionFirstRow!!.offset.y)
        assertTrue("M header should sit above its first row", sectionHeader != null)
        assertTrue(sectionHeader!!.offset.y < sectionFirstRow.offset.y)
        val itemAboveSection = gridState.layoutInfo.visibleItemsInfo.lastOrNull {
            it.index in 1..target
        }
        assertTrue("Items above M should remain visible", itemAboveSection != null)
        assertTrue(itemAboveSection!!.offset.y < sectionHeader.offset.y)

        composeRule.onNodeWithTag("alphabet_rail_letter_Z").performTouchInput {
            down(center)
            up()
        }
        composeRule.waitForIdle()

        assertEquals("Z", selectedLetter)
        val finalAppIndex = entries.indexOfFirst {
            it is AppListEntry.App && it.item.id == "app_Z_3"
        }
        val finalApp = gridState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == finalAppIndex + 1
        }
        assertTrue("The last app must remain reachable", finalApp != null)
        assertTrue(
            finalApp!!.offset.y + finalApp.size.height <= gridState.layoutInfo.viewportSize.height
        )

        composeRule.onNodeWithTag("alphabet_rail_letter_A").performTouchInput {
            down(center)
            up()
        }
        composeRule.waitForIdle()

        assertEquals("A", selectedLetter)
        val firstSection = gridState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.index == firstRowIndex + 1
        }
        assertTrue(
            "A section should be visible; indices=${gridState.layoutInfo.visibleItemsInfo.map { it.index }}",
            firstSection != null
        )
        assertEquals(expectedTopMarginPx, gridTopPx + firstSection!!.offset.y)
    }

    @Test
    fun `letter rail targets the active layout after switching between text and icons`() {
        val entries = buildAppListEntries(sampleApps())
        val target = entries.indexOfFirst { it is AppListEntry.Letter && it.letter == "M" }
        lateinit var listState: androidx.compose.foundation.lazy.LazyListState
        lateinit var gridState: LazyGridState
        val layoutState = mutableStateOf(FavoritesLayout.TEXT)

        composeRule.setContent {
            MaterialTheme {
                val activeLayout = layoutState.value
                val list = rememberLazyListState()
                val grid = rememberLazyGridState()
                listState = list
                gridState = grid
                val scope = rememberCoroutineScope()
                Box(modifier = Modifier.size(width = 400.dp, height = 800.dp)) {
                    AppsAlphabeticalList(
                        entries = entries,
                        focusedItemId = null,
                        layout = activeLayout,
                        showFocusEffects = false,
                        listState = list,
                        gridState = grid,
                        showAlphabetRail = true,
                        onAppClick = {},
                        onAppLongClick = {},
                        // Mimic the dashboard: each layout recomposition supplies a callback
                        // bound to the list or grid active at that time.
                        onLetterSelected = { letter ->
                            val index = entries.indexOfFirst {
                                it is AppListEntry.Letter && it.letter == letter
                            }
                            if (index >= 0) scope.launch {
                                if (activeLayout == FavoritesLayout.TEXT) {
                                    list.scrollToItem(index + 2, 0)
                                } else {
                                    grid.scrollToItem(index + 2, 0)
                                }
                            }
                        }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.runOnIdle { layoutState.value = FavoritesLayout.ICONS }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("alphabet_rail_letter_M").performTouchInput {
            down(center)
            up()
        }
        composeRule.waitForIdle()
        assertEquals(
            "The visible icon grid should jump to M after switching from text",
            target + 2,
            gridState.firstVisibleItemIndex
        )

        composeRule.runOnIdle { layoutState.value = FavoritesLayout.TEXT }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("alphabet_rail_letter_D").performTouchInput {
            down(center)
            up()
        }
        composeRule.waitForIdle()
        val dTarget = entries.indexOfFirst { it is AppListEntry.Letter && it.letter == "D" }
        assertEquals(
            "The visible text list should jump to D after switching back",
            dTarget + 2,
            listState.firstVisibleItemIndex
        )
    }
}
