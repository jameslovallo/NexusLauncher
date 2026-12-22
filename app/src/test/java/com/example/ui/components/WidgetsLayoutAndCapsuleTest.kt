package com.example.ui.components

import android.appwidget.AppWidgetProviderInfo
import android.content.ClipData
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Looper
import android.os.SystemClock
import android.view.DragEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.service.PlacedWidget
import com.example.data.service.WIDGET_HORIZONTAL_SNAP_DIVISIONS
import com.example.data.service.WIDGET_RESIZE_GRID_DP
import com.example.data.service.WIDGET_RESIZE_SNAP_DP
import com.example.data.service.WidgetCapabilities
import com.example.data.service.WidgetStore
import com.example.data.service.canResizeWidgetHorizontally
import com.example.data.service.canResizeWidgetVertically
import com.example.data.service.packWidgetsIntoRows
import com.example.data.service.resolveMasonryColumnWidth
import com.example.data.service.resolveMasonryWidgetSize
import com.example.data.service.resolvePhoneWidgetSize
import com.example.data.service.resolveResponsiveWidgetGridColumns
import com.example.data.service.resolveWidgetFractionWidthAtMost
import com.example.data.service.resolveWidgetHorizontalResizeRange
import com.example.data.service.resolveWidgetHorizontalSpanWidthDp
import com.example.data.service.snapWidgetSizeToStepDp
import com.example.data.service.snapWidgetWidthToFractionDp
import com.example.ui.viewmodel.MainLibraryTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.DragEventBuilder

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetsLayoutAndCapsuleTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleWidgets = listOf(
        PlacedWidget(101, "com.example.w1", "WidgetOne", "Compact Widget"),
        PlacedWidget(102, "com.example.w2", "WidgetTwo", "Tall Widget"),
        PlacedWidget(103, "com.example.w3", "WidgetThree", "Fixed Widget")
    )

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `phone stacks widgets full width according to actual height with uniform spacing`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 250.dp,
                minHeightDp = 96.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            102 to WidgetCapabilities(
                minWidthDp = 250.dp,
                minHeightDp = 220.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            103 to WidgetCapabilities(
                minWidthDp = 200.dp,
                minHeightDp = 140.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )

        composeRule.setContent {
            MaterialTheme {
                WidgetsPage(
                    widgets = sampleWidgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        val firstBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val secondBounds = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        val thirdBounds = composeRule.onNodeWithTag("widget_phone_item_103").getUnclippedBoundsInRoot()

        val w1 = firstBounds.right.value - firstBounds.left.value
        val w2 = secondBounds.right.value - secondBounds.left.value
        val h1 = firstBounds.bottom.value - firstBounds.top.value
        val h2 = secondBounds.bottom.value - secondBounds.top.value
        val h3 = thirdBounds.bottom.value - thirdBounds.top.value

        assertEquals(w1, w2, 0.5f)
        assertTrue("Expected full-width widgets (~379dp), got $w1", w1 > 350f)
        assertEquals(96f, h1, 1f)
        assertEquals(220f, h2, 1f)
        assertEquals(140f, h3, 1f)

        val gap12 = secondBounds.top.value - firstBounds.bottom.value
        val gap23 = thirdBounds.top.value - secondBounds.bottom.value
        assertEquals(16f, gap12, 1f)
        assertEquals(gap12, gap23, 1f)
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `phone places narrow widgets side by side and wraps wide widgets to a new row`() {
        val widgets = listOf(
            PlacedWidget(101, "com.example.w1", "WidgetOne", "Narrow One", customWidthDp = 180, customHeightDp = 120),
            PlacedWidget(102, "com.example.w2", "WidgetTwo", "Narrow Two", customWidthDp = 180, customHeightDp = 120),
            PlacedWidget(103, "com.example.w3", "WidgetThree", "Wide")
        )
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 120.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            102 to WidgetCapabilities(
                minWidthDp = 120.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            103 to WidgetCapabilities(
                minWidthDp = 120.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )

        composeRule.setContent {
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        val first = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val second = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        val third = composeRule.onNodeWithTag("widget_phone_item_103").getUnclippedBoundsInRoot()

        assertEquals(first.top.value, second.top.value, 1f)
        assertEquals(180f, first.right.value - first.left.value, 1f)
        assertEquals(180f, second.right.value - second.left.value, 1f)
        assertEquals(16f, second.left.value - first.right.value, 1f)
        assertEquals(first.bottom.value + 16f, third.top.value, 1f)
        assertTrue("Expected the wide widget to fill the row", third.right.value - third.left.value > 350f)
    }

    @Test
    @Config(qualifiers = "sw600dp-w1280dp-h800dp-xhdpi")
    fun `large device masonry rows keep side by side widgets together when columns reflow`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 180.dp,
                minHeightDp = 140.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            102 to WidgetCapabilities(
                minWidthDp = 180.dp,
                minHeightDp = 140.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            103 to WidgetCapabilities(
                minWidthDp = 180.dp,
                minHeightDp = 140.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )
        val widgets = listOf(
            PlacedWidget(101, "com.example.w1", "WidgetOne", "One"),
            PlacedWidget(102, "com.example.w2", "WidgetTwo", "Two"),
            PlacedWidget(103, "com.example.w3", "WidgetThree", "Three")
        )
        var pageWidth by mutableStateOf(1280.dp)

        composeRule.setContent {
            MaterialTheme {
                Box(Modifier.width(pageWidth).height(800.dp)) {
                    WidgetsPage(
                        widgets = widgets,
                        showFocusEffects = false,
                        onAddWidgetClick = {},
                        capabilitiesProvider = { capabilities[it.appWidgetId] },
                        widgetContentSlot = { widget, _ ->
                            Box(Modifier.fillMaxSize()) {
                                Text(widget.label)
                            }
                        }
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val wide101 = composeRule.onNodeWithTag("widget_grid_square_101").getUnclippedBoundsInRoot()
        val wide102 = composeRule.onNodeWithTag("widget_grid_square_102").getUnclippedBoundsInRoot()
        val wide103 = composeRule.onNodeWithTag("widget_grid_square_103").getUnclippedBoundsInRoot()
        assertEquals(wide101.top.value, wide102.top.value, 1f)
        assertEquals(wide102.top.value, wide103.top.value, 1f)
        assertTrue("Expected three columns on the wide layout", wide101.right.value - wide101.left.value > 380f)

        composeRule.runOnIdle { pageWidth = 800.dp }
        composeRule.waitForIdle()

        val narrow101 = composeRule.onNodeWithTag("widget_grid_square_101").getUnclippedBoundsInRoot()
        val narrow102 = composeRule.onNodeWithTag("widget_grid_square_102").getUnclippedBoundsInRoot()
        val narrow103 = composeRule.onNodeWithTag("widget_grid_square_103").getUnclippedBoundsInRoot()
        assertEquals(narrow101.top.value, narrow102.top.value, 1f)
        assertEquals(376f, narrow101.right.value - narrow101.left.value, 1f)
        assertEquals(376f, narrow102.right.value - narrow102.left.value, 1f)
        assertEquals(16f, narrow102.left.value - narrow101.right.value, 1f)
        assertEquals(narrow101.bottom.value + 16f, narrow103.top.value, 1f)
    }

    @Test
    @Config(qualifiers = "sw600dp-w1280dp-h800dp-xhdpi")
    fun `large device masonry grid uses responsive columns with variable heights and centered fixed widgets`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 180.dp,
                minHeightDp = 180.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            102 to WidgetCapabilities(
                minWidthDp = 220.dp,
                minHeightDp = 140.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_NONE
            ),
            103 to WidgetCapabilities(
                minWidthDp = 120.dp,
                minHeightDp = 120.dp,
                maxResizeWidthDp = 260.dp,
                maxResizeHeightDp = 240.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )

        composeRule.setContent {
            MaterialTheme {
                WidgetsPage(
                    widgets = sampleWidgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        val tile101 = composeRule.onNodeWithTag("widget_grid_square_101").getUnclippedBoundsInRoot()
        val tile102 = composeRule.onNodeWithTag("widget_grid_square_102").getUnclippedBoundsInRoot()
        val tile103 = composeRule.onNodeWithTag("widget_grid_square_103").getUnclippedBoundsInRoot()

        assertEquals(tile101.top.value, tile102.top.value, 1f)
        assertEquals(tile102.top.value, tile103.top.value, 1f)

        val tile1H = tile101.bottom.value - tile101.top.value
        val tile2H = tile102.bottom.value - tile102.top.value
        val tile3H = tile103.bottom.value - tile103.top.value
        val tile1W = tile101.right.value - tile101.left.value
        val tile2W = tile102.right.value - tile102.left.value
        val tile3W = tile103.right.value - tile103.left.value
        assertTrue("Expected the first widget to fill one masonry column", tile1W > 380f)
        assertEquals(220f, tile2W, 1f)
        assertEquals(260f, tile3W, 1f)
        assertEquals(16f, tile102.left.value - tile101.right.value, 1f)
        assertEquals(16f, tile103.left.value - tile102.right.value, 1f)
        assertEquals(180f, tile1H, 1f)
        assertEquals(140f, tile2H, 1f)
        assertEquals(120f, tile3H, 1f)
        assertTrue(tile1H > tile2H && tile2H > tile3H)

        val content101 = composeRule.onNodeWithTag("widget_content_101", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(tile101.left.value, content101.left.value, 1f)
        assertEquals(tile101.top.value, content101.top.value, 1f)
        assertEquals(tile101.right.value, content101.right.value, 1f)
        assertEquals(tile101.bottom.value, content101.bottom.value, 1f)

        val content102 = composeRule.onNodeWithTag("widget_content_102", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val tileCenterX102 = (tile102.left.value + tile102.right.value) / 2f
        val tileCenterY102 = (tile102.top.value + tile102.bottom.value) / 2f
        val contentCenterX102 = (content102.left.value + content102.right.value) / 2f
        val contentCenterY102 = (content102.top.value + content102.bottom.value) / 2f
        assertEquals(tileCenterX102, contentCenterX102, 1f)
        assertEquals(tileCenterY102, contentCenterY102, 1f)
        assertEquals(220f, content102.right.value - content102.left.value, 1f)
        assertEquals(140f, content102.bottom.value - content102.top.value, 1f)
    }

    @Test
    fun `responsive masonry column calculation uses Pixel 8 base width`() {
        assertEquals(1, resolveResponsiveWidgetGridColumns(380.dp))
        assertEquals(2, resolveResponsiveWidgetGridColumns(800.dp))
        assertEquals(3, resolveResponsiveWidgetGridColumns(1248.dp))

        val column2 = resolveMasonryColumnWidth(800.dp, 2)
        assertEquals((800f - 16f) / 2f, column2.value, 0.5f)

        val fixedSpec = resolveMasonryWidgetSize(
            WidgetCapabilities(
                minWidthDp = 200.dp,
                minHeightDp = 150.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_NONE
            ),
            column2
        )
        assertFalse(fixedSpec.coversFullContainer)
        assertEquals(200f, fixedSpec.targetWidthDp.value, 0.5f)
        assertEquals(150f, fixedSpec.targetHeightDp.value, 0.5f)

        val resizableSpec = resolveMasonryWidgetSize(
            WidgetCapabilities(
                minWidthDp = 180.dp,
                minHeightDp = 180.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            column2,
            customHeightDp = 320
        )
        assertTrue(resizableSpec.coversFullContainer)
        assertEquals(column2.value, resizableSpec.targetWidthDp.value, 0.5f)
        assertEquals(320f, resizableSpec.targetHeightDp.value, 0.5f)
    }

    @Test
    fun `widget rows pack side by side and wrap when horizontal space runs out`() {
        assertEquals(
            listOf(listOf(0, 1), listOf(2), listOf(3)),
            packWidgetsIntoRows(listOf(180.dp, 180.dp, 379.dp, 120.dp), 379.dp)
        )
        assertEquals(
            listOf(listOf(0, 1), listOf(2)),
            packWidgetsIntoRows(listOf(181.5.dp, 181.5.dp, 100.dp), 379.dp)
        )
        assertEquals(emptyList<List<Int>>(), packWidgetsIntoRows(emptyList(), 379.dp))
    }

    @Test
    fun `capsule switcher shows icon-only tabs in order and glides smoothly with pager progress`() {
        var pagerProgress by mutableFloatStateOf(1f)
        var selectedTab by mutableStateOf(MainLibraryTab.APPS)

        composeRule.setContent {
            MaterialTheme {
                TopNavBar(
                    currentTab = selectedTab,
                    pagerProgress = { pagerProgress },
                    onTabSelected = { selectedTab = it },
                    onOpenAddModal = {},
                    onOpenSettings = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Apps").assertDoesNotExist()
        composeRule.onNodeWithText("Games").assertDoesNotExist()
        composeRule.onNodeWithText("Widgets").assertDoesNotExist()

        val capsuleBounds = composeRule.onNodeWithTag("nav_capsule_switcher").getUnclippedBoundsInRoot()
        val capsuleHeight = capsuleBounds.bottom.value - capsuleBounds.top.value
        assertEquals(36f, capsuleHeight, 0.5f)

        val widgetsBounds = composeRule.onNodeWithTag("tab_widgets").getUnclippedBoundsInRoot()
        val appsBounds = composeRule.onNodeWithTag("tab_apps").getUnclippedBoundsInRoot()
        val gamesBounds = composeRule.onNodeWithTag("tab_games").getUnclippedBoundsInRoot()
        assertTrue(widgetsBounds.left < appsBounds.left)
        assertTrue(appsBounds.left < gamesBounds.left)
        assertTrue(widgetsBounds.bottom.value - widgetsBounds.top.value >= 48f - 0.5f)
        assertTrue(appsBounds.bottom.value - appsBounds.top.value >= 48f - 0.5f)
        assertTrue(gamesBounds.bottom.value - gamesBounds.top.value >= 48f - 0.5f)

        val pillAtApps = composeRule.onNodeWithTag("nav_capsule_indicator").getUnclippedBoundsInRoot()
        assertEquals(
            (appsBounds.left.value + appsBounds.right.value) / 2f,
            (pillAtApps.left.value + pillAtApps.right.value) / 2f,
            1.5f
        )
        assertEquals(
            (capsuleBounds.top.value + capsuleBounds.bottom.value) / 2f,
            (pillAtApps.top.value + pillAtApps.bottom.value) / 2f,
            1f
        )
        assertEquals(30f, pillAtApps.bottom.value - pillAtApps.top.value, 0.5f)

        composeRule.runOnIdle { pagerProgress = 0.5f }
        composeRule.waitForIdle()
        val pillMid = composeRule.onNodeWithTag("nav_capsule_indicator").getUnclippedBoundsInRoot()
        val expectedMidCenterX = ((widgetsBounds.left.value + widgetsBounds.right.value) / 2f +
            (appsBounds.left.value + appsBounds.right.value) / 2f) / 2f
        val actualMidCenterX = (pillMid.left.value + pillMid.right.value) / 2f
        assertEquals(expectedMidCenterX, actualMidCenterX, 1.5f)
        assertTrue(
            "Expected expressive capsule to stretch wider during transition",
            (pillMid.right.value - pillMid.left.value) > (pillAtApps.right.value - pillAtApps.left.value)
        )

        composeRule.runOnIdle { pagerProgress = 0f }
        composeRule.waitForIdle()
        val pillAtWidgets = composeRule.onNodeWithTag("nav_capsule_indicator").getUnclippedBoundsInRoot()
        assertEquals(
            (widgetsBounds.left.value + widgetsBounds.right.value) / 2f,
            (pillAtWidgets.left.value + pillAtWidgets.right.value) / 2f,
            1.5f
        )

        composeRule.onNodeWithTag("tab_games").performClick()
        assertEquals(MainLibraryTab.GAMES, selectedTab)
    }

    @Test
    fun `host view enforces zero padding and corner radius matches Material widget background radius`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val hostView = NexusAppWidgetHostView(context)
        hostView.setPadding(24, 24, 24, 24)
        assertEquals(0, hostView.paddingLeft)
        assertEquals(0, hostView.paddingTop)
        assertEquals(0, hostView.paddingRight)
        assertEquals(0, hostView.paddingBottom)

        hostView.setPaddingRelative(16, 16, 16, 16)
        assertEquals(0, hostView.paddingStart)
        assertEquals(0, hostView.paddingEnd)

        val info = AppWidgetProviderInfo().apply {
            provider = android.content.ComponentName("com.example", "com.example.Widget")
        }
        hostView.setAppWidget(42, info)
        assertEquals(0, hostView.paddingLeft)
        assertEquals(0, hostView.paddingTop)
        assertEquals(0, hostView.paddingRight)
        assertEquals(0, hostView.paddingBottom)

        val radius = resolveWidgetCornerRadius(context, context.resources.displayMetrics.density)
        assertTrue("Expected Material widget corner radius >= 16dp, got $radius", radius.value >= 16f)
    }

    @Test
    fun `widget store persists resize dimensions and resize snaps to 4dp grid in 1cm steps`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("widget_store_resize_test", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val store = WidgetStore(prefs)

        val saved = listOf(
            PlacedWidget(
                11,
                "com.a",
                "ClsA",
                "Calendar",
                customWidthDp = 312,
                customHeightDp = 280,
                widgetScale = 1.25f,
                extendBackground = true
            ),
            PlacedWidget(12, "com.b", "ClsB", "Clock", customWidthDp = null, customHeightDp = null)
        )
        store.saveWidgets(saved)
        val loaded = store.loadWidgets()
        assertEquals(2, loaded.size)
        assertEquals(312, loaded[0].customWidthDp)
        assertEquals(280, loaded[0].customHeightDp)
        assertEquals(1.25f, loaded[0].widgetScale, 0.001f)
        assertEquals(true, loaded[0].extendBackground)
        assertEquals(null, loaded[1].customWidthDp)
        assertEquals(null, loaded[1].customHeightDp)
        assertEquals(1f, loaded[1].widgetScale, 0.001f)
        assertEquals(false, loaded[1].extendBackground)

        assertEquals(4, WIDGET_RESIZE_GRID_DP)
        assertEquals(64, WIDGET_RESIZE_SNAP_DP)
        val range = 80.dp..400.dp
        assertEquals(160, snapWidgetSizeToStepDp(163.5f, range, anchorDp = 160f))
        assertEquals(160, snapWidgetSizeToStepDp(191f, range, anchorDp = 160f))
        assertEquals(224, snapWidgetSizeToStepDp(193f, range, anchorDp = 160f))
        assertEquals(224, snapWidgetSizeToStepDp(230f, range, anchorDp = 160f))
        assertEquals(80, snapWidgetSizeToStepDp(40f, range, anchorDp = 160f))
        assertEquals(400, snapWidgetSizeToStepDp(520f, range, anchorDp = 160f))
        for (raw in 80..400 step 7) {
            val snapped = snapWidgetSizeToStepDp(raw.toFloat(), 72.dp..640.dp, anchorDp = 160f)
            assertEquals(0, snapped % WIDGET_RESIZE_GRID_DP)
        }

        val vertCaps = WidgetCapabilities(
            minWidthDp = 200.dp,
            minHeightDp = 120.dp,
            minResizeHeightDp = 100.dp,
            maxResizeHeightDp = 320.dp,
            resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
        )
        assertTrue(canResizeWidgetVertically(vertCaps))
        assertTrue(canResizeWidgetHorizontally(vertCaps))
        assertEquals(320f, resolvePhoneWidgetSize(vertCaps, 380.dp, customHeightDp = 500).targetHeightDp.value, 0.5f)
        assertEquals(100f, resolvePhoneWidgetSize(vertCaps, 380.dp, customHeightDp = 40).targetHeightDp.value, 0.5f)
        assertEquals(220f, resolvePhoneWidgetSize(vertCaps, 380.dp, customHeightDp = 220).targetHeightDp.value, 0.5f)
        val resizedWidth = resolvePhoneWidgetSize(vertCaps, 380.dp, customWidthDp = 256)
        assertEquals(256f, resizedWidth.targetWidthDp.value, 0.5f)
        assertFalse(resizedWidth.coversFullContainer)
        assertEquals(200f, resolveWidgetHorizontalResizeRange(vertCaps, 380.dp).start.value, 0.5f)
        assertEquals(380f, resolveWidgetHorizontalResizeRange(vertCaps, 380.dp).endInclusive.value, 0.5f)

        val horizOnlyCaps = WidgetCapabilities(
            minWidthDp = 200.dp,
            minHeightDp = 140.dp,
            resizeMode = AppWidgetProviderInfo.RESIZE_HORIZONTAL
        )
        assertFalse(canResizeWidgetVertically(horizOnlyCaps))
        assertTrue(canResizeWidgetHorizontally(horizOnlyCaps))
        assertEquals(140f, resolvePhoneWidgetSize(horizOnlyCaps, 380.dp, customHeightDp = 300).targetHeightDp.value, 0.5f)
    }

    @Test
    fun `horizontal resize range respects provider bounds and container width`() {
        val caps = WidgetCapabilities(
            minWidthDp = 180.dp,
            minHeightDp = 120.dp,
            minResizeWidthDp = 220.dp,
            maxResizeWidthDp = 300.dp,
            resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
        )
        val range = resolveWidgetHorizontalResizeRange(caps, 380.dp)
        assertEquals(220f, range.start.value, 0.5f)
        assertEquals(300f, range.endInclusive.value, 0.5f)

        val narrowContainer = resolveWidgetHorizontalResizeRange(caps, 200.dp)
        assertEquals(200f, narrowContainer.start.value, 0.5f)
        assertEquals(200f, narrowContainer.endInclusive.value, 0.5f)
    }

    @Test
    fun `horizontal widths use 1 twelfth column spans of the container width`() {
        assertEquals(12, WIDGET_HORIZONTAL_SNAP_DIVISIONS)
        val container = 379.dp
        assertEquals(181.5f, resolveWidgetHorizontalSpanWidthDp(6, container).value, 0.01f)
        assertEquals(379f, resolveWidgetHorizontalSpanWidthDp(12, container).value, 0.01f)
        val halfWidth = resolveWidgetHorizontalSpanWidthDp(6, container).value.toInt()
        val thirdWidth = resolveWidgetHorizontalSpanWidthDp(4, container).value.toInt()
        assertTrue(2 * halfWidth + 16 <= 379)
        assertTrue(3 * thirdWidth + 32 <= 379)

        val range = 80.dp..container
        assertEquals(181, snapWidgetWidthToFractionDp(189f, range, container))
        assertEquals(181, snapWidgetWidthToFractionDp(170f, range, container))
        assertEquals(214, snapWidgetWidthToFractionDp(200f, range, container))
        assertEquals(379, snapWidgetWidthToFractionDp(370f, range, container))
        assertEquals(181, snapWidgetWidthToFractionDp(220f, 80.dp..200.dp, container))

        assertEquals(181, resolveWidgetFractionWidthAtMost(203f, 72f, container))
        assertEquals(181, resolveWidgetFractionWidthAtMost(203f, 180f, container))
        assertEquals(148, resolveWidgetFractionWidthAtMost(170f, 72f, container))
        assertEquals(null, resolveWidgetFractionWidthAtMost(-16f, 180f, container))
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `horizontal resize snaps to 1 twelfth spans at the center and the full edge`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 180.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )
        var widgets by mutableStateOf(
            listOf(PlacedWidget(101, "com.example.w1", "WidgetOne", "Tasks"))
        )

        composeRule.setContent {
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onResizeWidget = { id, widthDp, heightDp ->
                        widgets = widgets.map {
                            if (it.appWidgetId == id) {
                                it.copy(customWidthDp = widthDp, customHeightDp = heightDp)
                            } else {
                                it
                            }
                        }
                    },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_resize_move_101").performClick()
        composeRule.waitForIdle()

        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        composeRule.onNodeWithTag("widget_resize_handle_end_101").performTouchInput {
            down(center)
            moveBy(Offset(-210f * density, 0f))
            advanceEventTime(32L)
            up()
        }
        composeRule.waitForIdle()
        // 411dp phone width minus 32dp padding leaves 379dp: 6 of 12 columns is 181dp.
        assertEquals(181, widgets.first().customWidthDp)
        val halfBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        assertEquals(181f, halfBounds.right.value - halfBounds.left.value, 2f)

        // Dragging past the last snapshot returns the widget to the full width edge.
        composeRule.onNodeWithTag("widget_resize_handle_end_101").performTouchInput {
            down(center)
            moveBy(Offset(300f * density, 0f))
            advanceEventTime(32L)
            up()
        }
        composeRule.waitForIdle()
        assertEquals(379, widgets.first().customWidthDp)
        val fullBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        assertEquals(379f, fullBounds.right.value - fullBounds.left.value, 2f)
    }

    @Test
    fun `widget background detector reads color and gradient drawables`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val colorView = View(context).apply {
            background = ColorDrawable(Color.rgb(0x33, 0x66, 0x99))
        }
        assertEquals(Color.rgb(0x33, 0x66, 0x99), detectWidgetBackgroundColor(colorView))

        val gradientView = View(context).apply {
            background = GradientDrawable().apply { setColor(Color.rgb(0x12, 0x34, 0x56)) }
        }
        assertEquals(Color.rgb(0x12, 0x34, 0x56), detectWidgetBackgroundColor(gradientView))

        val transparentView = View(context)
        assertEquals(null, detectWidgetBackgroundColor(transparentView))
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `style dialog changes widget scale and extend background`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(minWidthDp = 250.dp, minHeightDp = 120.dp)
        )
        var widgets by mutableStateOf(
            listOf(PlacedWidget(101, "com.example.w1", "WidgetOne", "Tasks"))
        )

        composeRule.setContent {
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onUpdateWidgetStyle = { id, scale, extendBackground ->
                        widgets = widgets.map {
                            if (it.appWidgetId == id) {
                                it.copy(widgetScale = scale, extendBackground = extendBackground)
                            } else {
                                it
                            }
                        }
                    },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_style_101").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_style_dialog_101").assertIsDisplayed()

        composeRule.onNodeWithTag("widget_style_scale_slider_101")
            .performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
                setProgress(1.25f)
            }
        composeRule.waitForIdle()
        assertEquals(1.25f, widgets.first().widgetScale, 0.001f)

        composeRule.onNodeWithTag("widget_style_extend_background_101").performClick()
        composeRule.waitForIdle()
        assertEquals(true, widgets.first().extendBackground)

        composeRule.onNodeWithTag("widget_style_reset_101").performClick()
        composeRule.waitForIdle()
        assertEquals(1f, widgets.first().widgetScale, 0.001f)
        assertEquals(false, widgets.first().extendBackground)

        composeRule.onNodeWithTag("widget_style_done_101").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_style_dialog_101").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `short hold opens context menu and resize shows white outline with edge handles that snap height`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 250.dp,
                minHeightDp = 160.dp,
                minResizeHeightDp = 80.dp,
                maxResizeHeightDp = 400.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )
        var widgets by mutableStateOf(
            listOf(PlacedWidget(101, "com.example.w1", "WidgetOne", "Tasks", customHeightDp = 160))
        )
        var gestureActive by mutableStateOf(false)

        composeRule.setContent {
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onResizeWidget = { id, widthDp, heightDp ->
                        widgets = widgets.map {
                            if (it.appWidgetId == id) {
                                it.copy(customWidthDp = widthDp, customHeightDp = heightDp)
                            } else {
                                it
                            }
                        }
                    },
                    onWidgetGestureActiveChange = { gestureActive = it },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        // A short hold opens the widget menu without waiting for the old 2 second delay.
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput {
            down(center)
        }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_resize_move_101").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_action_remove_101").assertIsDisplayed()

        composeRule.onNodeWithTag("widget_action_resize_move_101").performClick()
        composeRule.waitForIdle()
        assertTrue(gestureActive)
        composeRule.onNodeWithTag("widget_resize_overlay_101").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_outline_101").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_handle_top_101").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_handle_bottom_101").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_handle_start_101").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_handle_end_101").assertIsDisplayed()

        // Dragging the bottom handle by ~80dp crosses one 64dp snap step: 160 -> 224dp.
        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        composeRule.onNodeWithTag("widget_resize_handle_bottom_101").performTouchInput {
            down(center)
            moveBy(Offset(0f, 80f * density))
            advanceEventTime(32L)
            up()
        }
        composeRule.waitForIdle()
        assertEquals(224, widgets.first().customHeightDp)
        assertEquals(null, widgets.first().customWidthDp)
        composeRule.onNodeWithTag("widget_resize_overlay_101").assertIsDisplayed()
        val resizedBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        assertEquals(224f, resizedBounds.bottom.value - resizedBounds.top.value, 2f)

        // Tapping inside the widget keeps edit mode active.
        composeRule.onNodeWithTag("widget_resize_overlay_101").performClick()
        composeRule.waitForIdle()
        assertTrue(gestureActive)
        composeRule.onNodeWithTag("widget_resize_overlay_101").assertIsDisplayed()

        // Tapping outside the widget finishes edit mode.
        composeRule.onNodeWithTag("widgets_page").performTouchInput {
            click(Offset(center.x, height - 100f))
        }
        composeRule.waitForIdle()
        assertFalse(gestureActive)
        composeRule.onNodeWithTag("widget_resize_overlay_101").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `remove from widget context menu deletes immediately without confirmation`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(minWidthDp = 250.dp, minHeightDp = 120.dp)
        )
        var removed: PlacedWidget? = null

        composeRule.setContent {
            MaterialTheme {
                WidgetsPage(
                    widgets = listOf(PlacedWidget(101, "com.example.w1", "WidgetOne", "Tasks")),
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onRemoveWidget = { removed = it },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput {
            down(center)
        }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_remove_101").performClick()
        composeRule.waitForIdle()

        assertEquals(101, removed?.appWidgetId)
        composeRule.onNodeWithTag("widget_context_menu_101").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `move action enables drag reorder while quick swipe does not open the menu`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(minWidthDp = 250.dp, minHeightDp = 120.dp),
            102 to WidgetCapabilities(minWidthDp = 250.dp, minHeightDp = 120.dp)
        )
        var widgets by mutableStateOf(
            listOf(
                PlacedWidget(101, "com.example.w1", "WidgetOne", "First"),
                PlacedWidget(102, "com.example.w2", "WidgetTwo", "Second")
            )
        )
        var reorderedResult by mutableStateOf<List<PlacedWidget>?>(null)
        var rootView: View? = null

        composeRule.setContent {
            rootView = LocalView.current
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onReorderWidgets = { updated ->
                        reorderedResult = updated
                        widgets = updated
                    },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        // Quick swipe must not open the widget menu or start moving.
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput {
            down(center)
            advanceEventTime(40L)
            moveBy(Offset(120f, 0f))
            advanceEventTime(40L)
            up()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_move_hint").assertDoesNotExist()
        composeRule.onNodeWithTag("widget_action_resize_move_101").assertDoesNotExist()
        assertEquals(listOf(101, 102), widgets.map { it.appWidgetId })

        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput {
            down(center)
        }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_resize_move_101").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_move_hint").assertIsDisplayed()

        val item1Bounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val item2Bounds = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        val startX = (item1Bounds.left.value + item1Bounds.right.value) / 2f * density
        val startY = (item1Bounds.top.value + item1Bounds.bottom.value) / 2f * density
        val dropX = (item2Bounds.left.value + item2Bounds.right.value) / 2f * density
        val dropY = (item2Bounds.top.value + (item2Bounds.bottom.value - item2Bounds.top.value) * 0.75f) * density

        dispatchNativeWidgetDrag(
            rootView = rootView!!,
            payload = WidgetDragPayload(101),
            startX = startX,
            startY = startY,
            dropX = dropX,
            dropY = dropY
        )
        composeRule.waitForIdle()

        assertEquals(listOf(102, 101), reorderedResult?.map { it.appWidgetId })
        composeRule.onNodeWithTag("widget_move_hint").assertIsDisplayed()

        // Tapping outside finishes edit mode so the menu opens again.
        composeRule.onNodeWithTag("widgets_page").performTouchInput {
            click(Offset(center.x, height - 100f))
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_move_hint").assertDoesNotExist()
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput {
            down(center)
        }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_resize_move_101").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `dragging a widget above another puts it in a row above even when it can shrink`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 120.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            102 to WidgetCapabilities(
                minWidthDp = 120.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )
        var widgets by mutableStateOf(
            listOf(
                PlacedWidget(101, "com.example.w1", "WidgetOne", "First"),
                PlacedWidget(102, "com.example.w2", "WidgetTwo", "Second")
            )
        )
        var rootView: View? = null

        composeRule.setContent {
            rootView = LocalView.current
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onReorderWidgets = { updated -> widgets = updated },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        val firstBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val secondBounds = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        dispatchNativeWidgetDrag(
            rootView = rootView!!,
            payload = WidgetDragPayload(102),
            startX = (secondBounds.left.value + secondBounds.right.value) / 2f * density,
            startY = (secondBounds.top.value + secondBounds.bottom.value) / 2f * density,
            dropX = (firstBounds.left.value + firstBounds.right.value) / 2f * density,
            dropY = (firstBounds.top.value + (firstBounds.bottom.value - firstBounds.top.value) * 0.15f) * density
        )
        composeRule.waitForIdle()

        assertEquals(listOf(102, 101), widgets.map { it.appWidgetId })
        val topAfter = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        val bottomAfter = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        assertTrue(topAfter.bottom.value < bottomAfter.top.value)
        assertTrue(topAfter.right.value - topAfter.left.value > 350f)
        assertTrue(bottomAfter.right.value - bottomAfter.left.value > 350f)
        assertEquals(null, widgets.first { it.appWidgetId == 101 }.customWidthDp)
        assertEquals(null, widgets.first { it.appWidgetId == 102 }.customWidthDp)
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `dropping a widget in the gap between rows moves its row there`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(minWidthDp = 120.dp, minHeightDp = 120.dp),
            102 to WidgetCapabilities(minWidthDp = 120.dp, minHeightDp = 120.dp),
            103 to WidgetCapabilities(minWidthDp = 120.dp, minHeightDp = 120.dp)
        )
        var widgets by mutableStateOf(
            listOf(
                PlacedWidget(101, "com.example.w1", "WidgetOne", "First"),
                PlacedWidget(102, "com.example.w2", "WidgetTwo", "Second"),
                PlacedWidget(103, "com.example.w3", "WidgetThree", "Third")
            )
        )
        var rootView: View? = null

        composeRule.setContent {
            rootView = LocalView.current
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onReorderWidgets = { updated -> widgets = updated },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        val firstBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val secondBounds = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        val thirdBounds = composeRule.onNodeWithTag("widget_phone_item_103").getUnclippedBoundsInRoot()
        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        val gapY = (firstBounds.bottom.value + secondBounds.top.value) / 2f
        dispatchNativeWidgetDrag(
            rootView = rootView!!,
            payload = WidgetDragPayload(103),
            startX = (thirdBounds.left.value + thirdBounds.right.value) / 2f * density,
            startY = (thirdBounds.top.value + thirdBounds.bottom.value) / 2f * density,
            dropX = (firstBounds.left.value + firstBounds.right.value) / 2f * density,
            dropY = gapY * density
        )
        composeRule.waitForIdle()

        assertEquals(listOf(101, 103, 102), widgets.map { it.appWidgetId })
        val firstAfter = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val movedAfter = composeRule.onNodeWithTag("widget_phone_item_103").getUnclippedBoundsInRoot()
        val lastAfter = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        assertTrue(firstAfter.bottom.value < movedAfter.top.value)
        assertTrue(movedAfter.bottom.value < lastAfter.top.value)
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `dropping near a row boundary without touching the gap reorders the row`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(minWidthDp = 120.dp, minHeightDp = 120.dp),
            102 to WidgetCapabilities(minWidthDp = 120.dp, minHeightDp = 120.dp),
            103 to WidgetCapabilities(minWidthDp = 120.dp, minHeightDp = 120.dp)
        )
        var widgets by mutableStateOf(
            listOf(
                PlacedWidget(101, "com.example.w1", "WidgetOne", "First"),
                PlacedWidget(102, "com.example.w2", "WidgetTwo", "Second"),
                PlacedWidget(103, "com.example.w3", "WidgetThree", "Third")
            )
        )
        var rootView: View? = null

        composeRule.setContent {
            rootView = LocalView.current
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onReorderWidgets = { updated -> widgets = updated },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        val firstBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val secondBounds = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        val thirdBounds = composeRule.onNodeWithTag("widget_phone_item_103").getUnclippedBoundsInRoot()
        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        dispatchNativeWidgetDrag(
            rootView = rootView!!,
            payload = WidgetDragPayload(103),
            startX = (thirdBounds.left.value + thirdBounds.right.value) / 2f * density,
            startY = (thirdBounds.top.value + thirdBounds.bottom.value) / 2f * density,
            dropX = (firstBounds.left.value + firstBounds.right.value) / 2f * density,
            // Drop 20dp inside the row below the gap, well away from the exact gap.
            dropY = (secondBounds.top.value + 20f) * density
        )
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("widget_drop_indicator").assertDoesNotExist()
        assertEquals(listOf(101, 103, 102), widgets.map { it.appWidgetId })
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `dropping a widget beside another narrow widget fits it into free horizontal space`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 120.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            102 to WidgetCapabilities(
                minWidthDp = 120.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )
        var widgets by mutableStateOf(
            listOf(
                PlacedWidget(101, "com.example.w1", "WidgetOne", "Narrow", customWidthDp = 160, customHeightDp = 120),
                PlacedWidget(102, "com.example.w2", "WidgetTwo", "Wide")
            )
        )
        var rootView: View? = null

        composeRule.setContent {
            rootView = LocalView.current
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onReorderWidgets = { updated -> widgets = updated },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        val narrowBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val wideBounds = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        assertEquals(160f, narrowBounds.right.value - narrowBounds.left.value, 1f)
        assertTrue("Expected the wide widget to fill the row", wideBounds.right.value - wideBounds.left.value > 350f)
        assertTrue(wideBounds.top.value > narrowBounds.bottom.value)

        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        val dropX = (narrowBounds.left.value + (narrowBounds.right.value - narrowBounds.left.value) * 0.8f) * density
        val dropY = ((narrowBounds.top.value + narrowBounds.bottom.value) / 2f) * density
        dispatchNativeWidgetDrag(
            rootView = rootView!!,
            payload = WidgetDragPayload(102),
            startX = (wideBounds.left.value + wideBounds.right.value) / 2f * density,
            startY = (wideBounds.top.value + wideBounds.bottom.value) / 2f * density,
            dropX = dropX,
            dropY = dropY
        )
        composeRule.waitForIdle()

        assertEquals(listOf(101, 102), widgets.map { it.appWidgetId })
        assertEquals(181, widgets.first { it.appWidgetId == 102 }.customWidthDp)
        val firstBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val secondBounds = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        assertEquals(firstBounds.top.value, secondBounds.top.value, 1f)
        assertEquals(160f, firstBounds.right.value - firstBounds.left.value, 1f)
        assertEquals(181f, secondBounds.right.value - secondBounds.left.value, 1f)
        assertEquals(16f, secondBounds.left.value - firstBounds.right.value, 1f)
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `dropping a full width widget beside another shrinks both to fit side by side`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 180.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            102 to WidgetCapabilities(
                minWidthDp = 180.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )
        var widgets by mutableStateOf(
            listOf(
                PlacedWidget(101, "com.example.w1", "WidgetOne", "First"),
                PlacedWidget(102, "com.example.w2", "WidgetTwo", "Second")
            )
        )
        var rootView: View? = null

        composeRule.setContent {
            rootView = LocalView.current
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onReorderWidgets = { updated -> widgets = updated },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        val firstBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val secondBounds = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        dispatchNativeWidgetDrag(
            rootView = rootView!!,
            payload = WidgetDragPayload(102),
            startX = (secondBounds.left.value + secondBounds.right.value) / 2f * density,
            startY = (secondBounds.top.value + secondBounds.bottom.value) / 2f * density,
            dropX = (firstBounds.left.value + (firstBounds.right.value - firstBounds.left.value) * 0.75f) * density,
            dropY = ((firstBounds.top.value + firstBounds.bottom.value) / 2f) * density
        )
        composeRule.waitForIdle()

        assertEquals(listOf(101, 102), widgets.map { it.appWidgetId })
        val firstAfter = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val secondAfter = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        assertEquals(firstAfter.top.value, secondAfter.top.value, 1f)
        assertEquals(16f, secondAfter.left.value - firstAfter.right.value, 1f)
        assertEquals(181f, firstAfter.right.value - firstAfter.left.value, 1f)
        assertEquals(181f, secondAfter.right.value - secondAfter.left.value, 1f)
        assertEquals(378f, firstAfter.right.value - firstAfter.left.value + 16f +
            (secondAfter.right.value - secondAfter.left.value), 1.5f)
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `dropping into empty space in a row places the widget beside the row`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 100.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            102 to WidgetCapabilities(
                minWidthDp = 100.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            103 to WidgetCapabilities(
                minWidthDp = 100.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )
        var widgets by mutableStateOf(
            listOf(
                PlacedWidget(101, "com.example.w1", "WidgetOne", "Narrow", customWidthDp = 160, customHeightDp = 120),
                PlacedWidget(102, "com.example.w2", "WidgetTwo", "Wide"),
                PlacedWidget(103, "com.example.w3", "WidgetThree", "Other", customWidthDp = 160, customHeightDp = 120)
            )
        )
        var rootView: View? = null

        composeRule.setContent {
            rootView = LocalView.current
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onReorderWidgets = { updated -> widgets = updated },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        val rowBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val draggedBounds = composeRule.onNodeWithTag("widget_phone_item_103").getUnclippedBoundsInRoot()
        assertTrue(draggedBounds.top.value > rowBounds.bottom.value)
        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        // Drop in the empty area to the right of widget 101, away from any widget.
        val dropX = 370f * density
        val dropY = ((rowBounds.top.value + rowBounds.bottom.value) / 2f) * density
        dispatchNativeWidgetDrag(
            rootView = rootView!!,
            payload = WidgetDragPayload(103),
            startX = (draggedBounds.left.value + draggedBounds.right.value) / 2f * density,
            startY = (draggedBounds.top.value + draggedBounds.bottom.value) / 2f * density,
            dropX = dropX,
            dropY = dropY
        )
        composeRule.waitForIdle()

        val order = widgets.map { it.appWidgetId }
        assertEquals(101, order.first())
        assertEquals(103, order[1])
        assertEquals(102, order.last())
        val firstAfter = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val secondAfter = composeRule.onNodeWithTag("widget_phone_item_103").getUnclippedBoundsInRoot()
        assertEquals(firstAfter.top.value, secondAfter.top.value, 1f)
        assertEquals(16f, secondAfter.left.value - firstAfter.right.value, 1f)
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `configure action shows only when widget provider has a configure activity`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(minWidthDp = 250.dp, minHeightDp = 120.dp),
            102 to WidgetCapabilities(minWidthDp = 250.dp, minHeightDp = 120.dp)
        )
        var configured: PlacedWidget? = null

        composeRule.setContent {
            MaterialTheme {
                WidgetsPage(
                    widgets = listOf(
                        PlacedWidget(101, "com.example.w1", "WidgetOne", "Configurable"),
                        PlacedWidget(102, "com.example.w2", "WidgetTwo", "Plain")
                    ),
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onConfigureWidget = { configured = it },
                    canConfigureProvider = { it.appWidgetId == 101 },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_configure_101").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(101, configured?.appWidgetId)
        composeRule.onNodeWithTag("widget_context_menu_101").assertDoesNotExist()

        composeRule.onNodeWithTag("widget_phone_item_102").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_phone_item_102").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_configure_102").assertDoesNotExist()
        composeRule.onNodeWithTag("widget_action_resize_move_102").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `drag and resize work together on the same widget and across widgets`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 250.dp,
                minHeightDp = 120.dp,
                minResizeHeightDp = 80.dp,
                maxResizeHeightDp = 400.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            102 to WidgetCapabilities(
                minWidthDp = 250.dp,
                minHeightDp = 120.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )
        var widgets by mutableStateOf(
            listOf(
                PlacedWidget(101, "com.example.w1", "WidgetOne", "First", customHeightDp = 160),
                PlacedWidget(102, "com.example.w2", "WidgetTwo", "Second")
            )
        )
        var rootView: View? = null

        composeRule.setContent {
            rootView = LocalView.current
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onResizeWidget = { id, widthDp, heightDp ->
                        widgets = widgets.map {
                            if (it.appWidgetId == id) {
                                it.copy(customWidthDp = widthDp, customHeightDp = heightDp)
                            } else {
                                it
                            }
                        }
                    },
                    onReorderWidgets = { updated -> widgets = updated },
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { widget, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(widget.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_phone_item_101").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_resize_move_101").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_resize_overlay_101").assertIsDisplayed()

        val item1Bounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val item2Bounds = composeRule.onNodeWithTag("widget_phone_item_102").getUnclippedBoundsInRoot()
        val density = ApplicationProvider.getApplicationContext<Context>().resources.displayMetrics.density
        dispatchNativeWidgetDrag(
            rootView = rootView!!,
            payload = WidgetDragPayload(101),
            startX = (item1Bounds.left.value + item1Bounds.right.value) / 2f * density,
            startY = (item1Bounds.top.value + item1Bounds.bottom.value) / 2f * density,
            dropX = (item2Bounds.left.value + item2Bounds.right.value) / 2f * density,
            dropY = (item2Bounds.top.value + (item2Bounds.bottom.value - item2Bounds.top.value) * 0.75f) * density
        )
        composeRule.waitForIdle()

        assertEquals(listOf(102, 101), widgets.map { it.appWidgetId })
        composeRule.onNodeWithTag("widget_resize_overlay_101").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_handle_bottom_101").assertIsDisplayed()

        // Resize handles still work after dragging the widget while in resize mode.
        composeRule.onNodeWithTag("widget_resize_handle_bottom_101").performTouchInput {
            down(center)
            moveBy(Offset(0f, 80f * density))
            advanceEventTime(32L)
            up()
        }
        composeRule.waitForIdle()
        assertEquals(224, widgets.first { it.appWidgetId == 101 }.customHeightDp)
        composeRule.onNodeWithTag("widget_resize_overlay_101").assertIsDisplayed()

        // Tapping outside widget 101 finishes its edit mode.
        composeRule.onNodeWithTag("widget_phone_item_102").performTouchInput { click(center) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_resize_overlay_101").assertDoesNotExist()
        composeRule.onNodeWithTag("widget_move_hint").assertDoesNotExist()

        // The combined action on another widget shows its resize handles too.
        composeRule.onNodeWithTag("widget_phone_item_102").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(700L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_phone_item_102").performTouchInput { up() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_resize_move_102").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_move_hint").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_overlay_102").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_overlay_101").assertDoesNotExist()
    }

    private fun dispatchNativeWidgetDrag(
        rootView: View,
        payload: WidgetDragPayload,
        startX: Float,
        startY: Float,
        dropX: Float,
        dropY: Float
    ) {
        val clip = ClipData.newPlainText("widget", payload.widgetId.toString())
        fun dragEvent(action: Int, x: Float, y: Float): DragEvent =
            DragEventBuilder.newBuilder()
                .setAction(action)
                .setX(x)
                .setY(y)
                .setLocalState(payload)
                .setClipData(clip)
                .setClipDescription(clip.description)
                .build()
        rootView.dispatchDragEvent(dragEvent(DragEvent.ACTION_DRAG_STARTED, startX, startY))
        rootView.dispatchDragEvent(dragEvent(DragEvent.ACTION_DRAG_ENTERED, startX, startY))
        rootView.dispatchDragEvent(dragEvent(DragEvent.ACTION_DRAG_LOCATION, dropX, dropY))
        rootView.dispatchDragEvent(dragEvent(DragEvent.ACTION_DROP, dropX, dropY))
        rootView.dispatchDragEvent(dragEvent(DragEvent.ACTION_DRAG_ENDED, dropX, dropY))
    }

    @Test
    fun `host view disallows parent intercept on scrollable widget vertical scroll and releases on horizontal swipe or edge`() {
        val activity = Robolectric.buildActivity(android.app.Activity::class.java).setup().visible().get()
        var lastDisallowIntercept: Boolean? = null
        val trackingParent = object : FrameLayout(activity) {
            override fun requestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
                lastDisallowIntercept = disallowIntercept
                super.requestDisallowInterceptTouchEvent(disallowIntercept)
            }
        }
        val hostView = NexusAppWidgetHostView(activity)
        val scrollView = ScrollView(activity)
        val tallChild = TextView(activity).apply { text = "Calendar events" }
        scrollView.addView(tallChild, FrameLayout.LayoutParams(400, 1200))
        hostView.addView(scrollView, FrameLayout.LayoutParams(400, 400))
        trackingParent.addView(hostView, FrameLayout.LayoutParams(400, 400))
        activity.setContentView(trackingParent)

        trackingParent.measure(
            View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY)
        )
        trackingParent.layout(0, 0, 400, 400)
        scrollView.layout(0, 0, 400, 400)
        tallChild.layout(0, 0, 400, 1200)
        shadowOf(Looper.getMainLooper()).idle()

        val touchSlop = ViewConfiguration.get(activity).scaledTouchSlop.toFloat()

        // 1. Vertical scroll up inside scrollable child keeps parent intercept disallowed
        val t0 = SystemClock.uptimeMillis()
        hostView.dispatchTouchEvent(MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, 200f, 200f, 0).also { })
        assertEquals(true, lastDisallowIntercept)

        hostView.dispatchTouchEvent(MotionEvent.obtain(t0, t0 + 20, MotionEvent.ACTION_MOVE, 200f, 200f - touchSlop * 2f, 0))
        assertEquals(true, lastDisallowIntercept)

        hostView.dispatchTouchEvent(MotionEvent.obtain(t0, t0 + 40, MotionEvent.ACTION_UP, 200f, 200f - touchSlop * 2f, 0))
        assertEquals(false, lastDisallowIntercept)

        // 2. Dragging past top edge (scrollY = 0, finger drags down) releases parent intercept for outer list scroll
        scrollView.scrollTo(0, 0)
        val t1 = SystemClock.uptimeMillis()
        hostView.dispatchTouchEvent(MotionEvent.obtain(t1, t1, MotionEvent.ACTION_DOWN, 200f, 200f, 0))
        assertEquals(true, lastDisallowIntercept)
        hostView.dispatchTouchEvent(MotionEvent.obtain(t1, t1 + 20, MotionEvent.ACTION_MOVE, 200f, 200f + touchSlop * 2f, 0))
        assertEquals(false, lastDisallowIntercept)
        hostView.dispatchTouchEvent(MotionEvent.obtain(t1, t1 + 40, MotionEvent.ACTION_UP, 200f, 200f + touchSlop * 2f, 0))

        // 3. Horizontal swipe releases parent intercept so HorizontalPager can swipe back to Home
        val t2 = SystemClock.uptimeMillis()
        hostView.dispatchTouchEvent(MotionEvent.obtain(t2, t2, MotionEvent.ACTION_DOWN, 200f, 200f, 0))
        assertEquals(true, lastDisallowIntercept)
        hostView.dispatchTouchEvent(MotionEvent.obtain(t2, t2 + 20, MotionEvent.ACTION_MOVE, 200f - touchSlop * 2f, 200f, 0))
        assertEquals(false, lastDisallowIntercept)
        hostView.dispatchTouchEvent(MotionEvent.obtain(t2, t2 + 40, MotionEvent.ACTION_UP, 200f - touchSlop * 2f, 200f, 0))
    }

    @Test
    fun `capsule icon tints are brightened above muted surface variants in dark theme`() {
        val scheme = androidx.compose.material3.darkColorScheme()
        val inactiveTint = resolveCapsuleIconTint(scheme, closeness = 0f, focused = false)
        val activeTint = resolveCapsuleIconTint(scheme, closeness = 1f, focused = false)
        val focusedTint = resolveCapsuleIconTint(scheme, closeness = 0f, focused = true)

        assertTrue(inactiveTint.luminance() > scheme.onSurfaceVariant.luminance())
        assertTrue(activeTint.luminance() > scheme.onSecondaryContainer.luminance())
        assertTrue(activeTint.luminance() >= inactiveTint.luminance())
        assertEquals(scheme.primary, focusedTint)
    }
}
