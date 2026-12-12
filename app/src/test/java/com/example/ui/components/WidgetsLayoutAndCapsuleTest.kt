package com.example.ui.components

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.SystemClock
import android.util.TypedValue
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.service.PlacedWidget
import com.example.data.service.WIDGET_UNIFORM_PADDING_DP
import com.example.data.service.WidgetCapabilities
import com.example.data.service.WidgetStore
import com.example.data.service.canResizeWidgetVertically
import com.example.data.service.resolveGridSquareWidgetSize
import com.example.data.service.resolvePhoneWidgetSize
import com.example.data.service.resolveResponsiveWidgetGridColumns
import com.example.data.service.resolveWidgetSquareCellSize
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
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToInt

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
                    onWidgetLongClick = {},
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
    @Config(qualifiers = "sw600dp-w1280dp-h800dp-xhdpi")
    fun `large device grid uses responsive pixel-8 columns with uniform squares and centered fixed widgets`() {
        val capabilities = mapOf(
            // Fully resizable: fills corner-to-corner
            101 to WidgetCapabilities(
                minWidthDp = 180.dp,
                minHeightDp = 180.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            ),
            // Fixed non-resizable smaller widget: must center horizontally & vertically inside square
            102 to WidgetCapabilities(
                minWidthDp = 220.dp,
                minHeightDp = 140.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_NONE
            ),
            // Max resize smaller than cell: cannot cover full square -> centered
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
                    onWidgetLongClick = {},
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

        val sq101 = composeRule.onNodeWithTag("widget_grid_square_101").getUnclippedBoundsInRoot()
        val sq102 = composeRule.onNodeWithTag("widget_grid_square_102").getUnclippedBoundsInRoot()
        val sq103 = composeRule.onNodeWithTag("widget_grid_square_103").getUnclippedBoundsInRoot()

        // All 3 fit on row 0 on a 1280dp tablet (base ~390dp -> 3 columns)
        assertEquals(sq101.top.value, sq102.top.value, 1f)
        assertEquals(sq102.top.value, sq103.top.value, 1f)

        // All grid squares have identical height and width (square)
        val sq1H = sq101.bottom.value - sq101.top.value
        val sq2H = sq102.bottom.value - sq102.top.value
        val sq3H = sq103.bottom.value - sq103.top.value
        val sq1W = sq101.right.value - sq101.left.value
        assertEquals(sq1W, sq1H, 1f)
        assertEquals(sq1H, sq2H, 1f)
        assertEquals(sq2H, sq3H, 1f)

        // Resizable widget 101 fills the grid square corner-to-corner
        val content101 = composeRule.onNodeWithTag("widget_content_101", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(sq101.left.value, content101.left.value, 1f)
        assertEquals(sq101.top.value, content101.top.value, 1f)
        assertEquals(sq101.right.value, content101.right.value, 1f)
        assertEquals(sq101.bottom.value, content101.bottom.value, 1f)

        // Fixed widget 102 is horizontally and vertically centered inside its square
        val content102 = composeRule.onNodeWithTag("widget_content_102", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val squareCenterX102 = (sq102.left.value + sq102.right.value) / 2f
        val squareCenterY102 = (sq102.top.value + sq102.bottom.value) / 2f
        val contentCenterX102 = (content102.left.value + content102.right.value) / 2f
        val contentCenterY102 = (content102.top.value + content102.bottom.value) / 2f
        assertEquals(squareCenterX102, contentCenterX102, 1f)
        assertEquals(squareCenterY102, contentCenterY102, 1f)
        assertTrue(content102.right.value - content102.left.value < sq102.right.value - sq102.left.value - 10f)
        assertTrue(content102.bottom.value - content102.top.value < sq2H - 10f)
    }

    @Test
    fun `responsive grid column calculation uses Pixel 8 base width`() {
        assertEquals(1, resolveResponsiveWidgetGridColumns(380.dp))
        assertEquals(2, resolveResponsiveWidgetGridColumns(800.dp))
        assertEquals(3, resolveResponsiveWidgetGridColumns(1248.dp))

        val cell2Col = resolveWidgetSquareCellSize(800.dp, 2)
        val fixedSpec = resolveGridSquareWidgetSize(
            WidgetCapabilities(minWidthDp = 200.dp, minHeightDp = 150.dp, resizeMode = AppWidgetProviderInfo.RESIZE_NONE),
            cell2Col
        )
        assertFalse(fixedSpec.coversFullContainer)
        assertEquals(200f, fixedSpec.targetWidthDp.value, 0.5f)
        assertEquals(150f, fixedSpec.targetHeightDp.value, 0.5f)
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

        // No text labels inside switcher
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

        // Mid-swipe halfway between Widgets (0) and Apps (1)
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

        // Fully on Widgets (0)
        composeRule.runOnIdle { pagerProgress = 0f }
        composeRule.waitForIdle()
        val pillAtWidgets = composeRule.onNodeWithTag("nav_capsule_indicator").getUnclippedBoundsInRoot()
        assertEquals(
            (widgetsBounds.left.value + widgetsBounds.right.value) / 2f,
            (pillAtWidgets.left.value + pillAtWidgets.right.value) / 2f,
            1.5f
        )

        // Clicking games icon selects GAMES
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
    fun `widget store persists customHeightDp and vertical resize clamps to capabilities`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("widget_store_resize_test", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val store = WidgetStore(prefs)

        val saved = listOf(
            PlacedWidget(11, "com.a", "ClsA", "Calendar", customHeightDp = 280),
            PlacedWidget(12, "com.b", "ClsB", "Clock", customHeightDp = null)
        )
        store.saveWidgets(saved)
        val loaded = store.loadWidgets()
        assertEquals(2, loaded.size)
        assertEquals(280, loaded[0].customHeightDp)
        assertEquals(null, loaded[1].customHeightDp)

        val vertCaps = WidgetCapabilities(
            minWidthDp = 200.dp,
            minHeightDp = 120.dp,
            minResizeHeightDp = 100.dp,
            maxResizeHeightDp = 320.dp,
            resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
        )
        assertTrue(canResizeWidgetVertically(vertCaps))
        assertEquals(320f, resolvePhoneWidgetSize(vertCaps, 380.dp, customHeightDp = 500).targetHeightDp.value, 0.5f)
        assertEquals(100f, resolvePhoneWidgetSize(vertCaps, 380.dp, customHeightDp = 40).targetHeightDp.value, 0.5f)
        assertEquals(220f, resolvePhoneWidgetSize(vertCaps, 380.dp, customHeightDp = 220).targetHeightDp.value, 0.5f)

        val horizOnlyCaps = WidgetCapabilities(
            minWidthDp = 200.dp,
            minHeightDp = 140.dp,
            resizeMode = AppWidgetProviderInfo.RESIZE_HORIZONTAL
        )
        assertFalse(canResizeWidgetVertically(horizOnlyCaps))
        assertEquals(140f, resolvePhoneWidgetSize(horizOnlyCaps, 380.dp, customHeightDp = 300).targetHeightDp.value, 0.5f)
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `vertical resize mode adjusts widget height via step controls reset and done`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 250.dp,
                minHeightDp = 140.dp,
                minResizeHeightDp = 80.dp,
                maxResizeHeightDp = 400.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )
        var widgets by mutableStateOf(
            listOf(PlacedWidget(101, "com.example.w1", "WidgetOne", "Tasks", customHeightDp = 180))
        )
        var resizingId by mutableStateOf<Int?>(101)

        composeRule.setContent {
            MaterialTheme {
                WidgetsPage(
                    widgets = widgets,
                    showFocusEffects = false,
                    resizingWidgetId = resizingId,
                    onAddWidgetClick = {},
                    onWidgetLongClick = {},
                    onResizeWidget = { id, heightDp ->
                        widgets = widgets.map {
                            if (it.appWidgetId == id) it.copy(customHeightDp = heightDp) else it
                        }
                    },
                    onFinishResizing = { resizingId = null },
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

        composeRule.onNodeWithTag("widget_resize_handle_101").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_controls_bar").assertIsDisplayed()

        val initialBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        assertEquals(180f, initialBounds.bottom.value - initialBounds.top.value, 1.5f)

        composeRule.onNodeWithTag("widget_resize_taller").performClick()
        composeRule.waitForIdle()
        assertEquals(216, widgets.first().customHeightDp)
        val tallerBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        assertEquals(216f, tallerBounds.bottom.value - tallerBounds.top.value, 1.5f)

        composeRule.onNodeWithTag("widget_resize_shorter").performClick()
        composeRule.waitForIdle()
        assertEquals(180, widgets.first().customHeightDp)

        composeRule.onNodeWithTag("widget_resize_reset").performClick()
        composeRule.waitForIdle()
        assertEquals(null, widgets.first().customHeightDp)

        composeRule.onNodeWithTag("widget_resize_done").performClick()
        composeRule.waitForIdle()
        assertEquals(null, resizingId)
        composeRule.onNodeWithTag("widget_resize_controls_bar").assertDoesNotExist()
    }

    @Test
    fun `widget actions dialog shows resize vertically only when supported`() {
        var clickedResize = false
        var showResizable by mutableStateOf(true)

        composeRule.setContent {
            MaterialTheme {
                WidgetActionsDialog(
                    widget = sampleWidgets.first(),
                    canMoveEarlier = false,
                    canMoveLater = true,
                    canResizeVertically = showResizable,
                    isReconfigurable = false,
                    onMoveEarlier = {},
                    onMoveLater = {},
                    onResizeVertically = { clickedResize = true },
                    onReconfigure = {},
                    onRemove = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("widget_action_resize").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_action_resize").performClick()
        assertTrue(clickedResize)

        composeRule.runOnIdle { showResizable = false }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_action_resize").assertDoesNotExist()
    }

    @Test
    fun `widget store persists customInternalPaddingDp and dialog toggles and adjusts it`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("widget_store_padding_test", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val store = WidgetStore(prefs)

        store.saveWidgets(
            listOf(
                PlacedWidget(21, "com.a", "ClsA", "Tasks", forceUniformPadding = true, customInternalPaddingDp = 16),
                PlacedWidget(22, "com.b", "ClsB", "Calendar", forceUniformPadding = false),
                PlacedWidget(23, "com.c", "ClsC", "Weather", forceUniformPadding = true, customInternalPaddingDp = 0)
            )
        )
        val loaded = store.loadWidgets()
        assertEquals(3, loaded.size)
        assertTrue(loaded[0].forceUniformPadding)
        assertEquals(16, loaded[0].effectiveInternalPaddingDp)
        assertFalse(loaded[1].forceUniformPadding)
        assertEquals(null, loaded[1].effectiveInternalPaddingDp)
        assertTrue(loaded[2].forceUniformPadding)
        assertEquals(0, loaded[2].effectiveInternalPaddingDp)

        var currentWidget by mutableStateOf(loaded[1])
        composeRule.setContent {
            MaterialTheme {
                WidgetActionsDialog(
                    widget = currentWidget,
                    canMoveEarlier = false,
                    canMoveLater = false,
                    isReconfigurable = false,
                    onMoveEarlier = {},
                    onMoveLater = {},
                    onToggleUniformPadding = { enabled ->
                        currentWidget = currentWidget.copy(
                            forceUniformPadding = enabled,
                            customInternalPaddingDp = if (enabled) 12 else null
                        )
                    },
                    onChangeInternalPadding = { padDp ->
                        currentWidget = currentWidget.copy(
                            forceUniformPadding = true,
                            customInternalPaddingDp = padDp
                        )
                    },
                    onReconfigure = {},
                    onRemove = {},
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("widget_action_uniform_padding").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_padding_controls").assertDoesNotExist()

        composeRule.onNodeWithTag("widget_action_uniform_padding").performClick()
        composeRule.waitForIdle()
        assertEquals(12, currentWidget.effectiveInternalPaddingDp)
        composeRule.onNodeWithTag("widget_padding_controls").assertIsDisplayed()

        composeRule.onNodeWithTag("widget_padding_increase").performClick()
        assertEquals(14, currentWidget.effectiveInternalPaddingDp)

        composeRule.onNodeWithTag("widget_padding_decrease").performClick()
        assertEquals(12, currentWidget.effectiveInternalPaddingDp)
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-xxhdpi")
    fun `uniform padding keeps outer widget container corner-to-corner without outer inset`() {
        val capabilities = mapOf(
            101 to WidgetCapabilities(
                minWidthDp = 250.dp,
                minHeightDp = 160.dp,
                resizeMode = AppWidgetProviderInfo.RESIZE_BOTH
            )
        )
        val widget = PlacedWidget(
            appWidgetId = 101,
            providerPackage = "com.example.w1",
            providerClass = "WidgetOne",
            label = "UniformPadded",
            forceUniformPadding = true,
            customInternalPaddingDp = 16
        )

        composeRule.setContent {
            MaterialTheme {
                WidgetsPage(
                    widgets = listOf(widget),
                    showFocusEffects = false,
                    onAddWidgetClick = {},
                    onWidgetLongClick = {},
                    capabilitiesProvider = { capabilities[it.appWidgetId] },
                    widgetContentSlot = { w, _ ->
                        Box(Modifier.fillMaxSize()) {
                            Text(w.label)
                        }
                    }
                )
            }
        }
        composeRule.waitForIdle()

        val cardBounds = composeRule.onNodeWithTag("widget_phone_item_101").getUnclippedBoundsInRoot()
        val contentBounds = composeRule.onNodeWithTag("widget_content_101", useUnmergedTree = true).getUnclippedBoundsInRoot()

        assertEquals(cardBounds.left.value, contentBounds.left.value, 1f)
        assertEquals(cardBounds.top.value, contentBounds.top.value, 1f)
        assertEquals(cardBounds.right.value, contentBounds.right.value, 1f)
        assertEquals(cardBounds.bottom.value, contentBounds.bottom.value, 1f)
    }

    @Test
    fun `host view overrides padding inside widget container and restores original insets when disabled`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val hostView = NexusAppWidgetHostView(context)
        fun dpPx(dp: Int): Int = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            context.resources.displayMetrics
        ).roundToInt()

        // Pattern A: Outer transparent wrapper + @android:id/background card + single uneven inner wrapper
        val outerWrapper = FrameLayout(context).apply {
            setPadding(12, 10, 12, 14)
        }
        val originalCardBg = ColorDrawable(AndroidColor.DKGRAY)
        val bgCard = LinearLayout(context).apply {
            id = android.R.id.background
            background = originalCardBg
            clipToOutline = true
            setPadding(24, 8, 30, 4)
        }
        val bgLp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ).apply {
            setMargins(8, 6, 8, 10)
        }
        val innerWrapper = LinearLayout(context).apply {
            setPadding(16, 4, 20, 12)
        }
        innerWrapper.addView(TextView(context).apply { text = "Tasks" })
        bgCard.addView(innerWrapper)
        outerWrapper.addView(bgCard, bgLp)
        hostView.addView(outerWrapper)

        // Apply 12dp inside widget container and strip background + corner outline
        hostView.setWidgetInternalPaddingDp(12)
        val pad12 = dpPx(12)
        assertEquals(0, hostView.paddingLeft)
        assertEquals(0, hostView.paddingTop)
        assertEquals(0, outerWrapper.paddingLeft)
        assertEquals(0, outerWrapper.paddingBottom)
        assertEquals(0, (bgCard.layoutParams as ViewGroup.MarginLayoutParams).leftMargin)
        assertEquals(0, (bgCard.layoutParams as ViewGroup.MarginLayoutParams).bottomMargin)
        assertEquals(null, bgCard.background)
        assertFalse(bgCard.clipToOutline)
        assertEquals(pad12, bgCard.paddingLeft)
        assertEquals(pad12, bgCard.paddingTop)
        assertEquals(pad12, bgCard.paddingRight)
        assertEquals(pad12, bgCard.paddingBottom)
        assertEquals(0, innerWrapper.paddingLeft)
        assertEquals(0, innerWrapper.paddingBottom)

        // Adjust to 0dp edge-to-edge inside card
        hostView.setWidgetInternalPaddingDp(0)
        assertEquals(0, bgCard.paddingLeft)
        assertEquals(0, bgCard.paddingTop)
        assertEquals(0, bgCard.paddingRight)
        assertEquals(0, bgCard.paddingBottom)
        assertEquals(null, bgCard.background)

        // Restore original uneven padding, margins, background, and outline clipping when turned off
        hostView.setWidgetInternalPaddingDp(null)
        assertEquals(12, outerWrapper.paddingLeft)
        assertEquals(14, outerWrapper.paddingBottom)
        assertEquals(8, (bgCard.layoutParams as ViewGroup.MarginLayoutParams).leftMargin)
        assertEquals(10, (bgCard.layoutParams as ViewGroup.MarginLayoutParams).bottomMargin)
        assertEquals(originalCardBg, bgCard.background)
        assertTrue(bgCard.clipToOutline)
        assertEquals(24, bgCard.paddingLeft)
        assertEquals(8, bgCard.paddingTop)
        assertEquals(30, bgCard.paddingRight)
        assertEquals(4, bgCard.paddingBottom)
        assertEquals(16, innerWrapper.paddingLeft)
        assertEquals(12, innerWrapper.paddingBottom)

        // Pattern B: Sibling ImageView(@android:id/background) + content LinearLayout inside FrameLayout
        val glanceHost = NexusAppWidgetHostView(context)
        val glanceRoot = FrameLayout(context).apply { setPadding(6, 6, 6, 6) }
        val originalGlanceBg = ColorDrawable(AndroidColor.DKGRAY)
        val glanceBg = ImageView(context).apply {
            id = android.R.id.background
            clipToOutline = true
            setImageDrawable(originalGlanceBg)
        }
        val glanceContent = LinearLayout(context).apply { setPadding(22, 8, 10, 26) }
        glanceContent.addView(TextView(context).apply { text = "Weather" })
        glanceRoot.addView(glanceBg)
        glanceRoot.addView(glanceContent)
        glanceHost.addView(glanceRoot)

        glanceHost.setWidgetInternalPaddingDp(16)
        val pad16 = dpPx(16)
        assertEquals(0, glanceRoot.paddingLeft)
        assertEquals(0, glanceBg.paddingLeft)
        assertEquals(null, glanceBg.drawable)
        assertFalse(glanceBg.clipToOutline)
        assertEquals(pad16, glanceContent.paddingLeft)
        assertEquals(pad16, glanceContent.paddingTop)
        assertEquals(pad16, glanceContent.paddingRight)
        assertEquals(pad16, glanceContent.paddingBottom)

        glanceHost.setWidgetInternalPaddingDp(null)
        assertEquals(originalGlanceBg, glanceBg.drawable)
        assertTrue(glanceBg.clipToOutline)
    }

    @Test
    fun `host view ignores directional swipes and uses raised hold threshold before opening context menu`() {
        val activity = Robolectric.buildActivity(android.app.Activity::class.java).setup().visible().get()
        val hostView = NexusAppWidgetHostView(activity)
        activity.setContentView(hostView)
        var longPressCount = 0
        hostView.onWidgetLongPress = { longPressCount++ }
        val looper = shadowOf(android.os.Looper.getMainLooper())
        looper.idle()
        assertTrue(hostView.isAttachedToWindow)

        // 1. Touch down then move horizontally > 0.6 * touchSlop: must NOT open context menu even after 1s
        val touchSlop = ViewConfiguration.get(activity).scaledTouchSlop.toFloat()
        val t0 = SystemClock.uptimeMillis()
        val downSwipe = MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, 100f, 100f, 0)
        hostView.dispatchTouchEvent(downSwipe)
        downSwipe.recycle()

        val moveSwipe = MotionEvent.obtain(t0, t0 + 40, MotionEvent.ACTION_MOVE, 100f + touchSlop, 100f, 0)
        hostView.dispatchTouchEvent(moveSwipe)
        moveSwipe.recycle()

        looper.idleFor(1000, TimeUnit.MILLISECONDS)
        assertEquals(0, longPressCount)

        val upSwipe = MotionEvent.obtain(t0, t0 + 80, MotionEvent.ACTION_UP, 100f + touchSlop * 2f, 100f, 0)
        hostView.dispatchTouchEvent(upSwipe)
        upSwipe.recycle()

        // 2. Stationary hold for standard system timeout must NOT fire yet, then fires at raised threshold
        val defaultTimeout = ViewConfiguration.getLongPressTimeout().toLong()
        assertTrue(hostView.longPressTimeoutMs > defaultTimeout)
        val t1 = SystemClock.uptimeMillis()
        val downHold = MotionEvent.obtain(t1, t1, MotionEvent.ACTION_DOWN, 100f, 100f, 0)
        hostView.dispatchTouchEvent(downHold)
        downHold.recycle()

        looper.idleFor(defaultTimeout + 20L, TimeUnit.MILLISECONDS)
        assertEquals(0, longPressCount)

        looper.idleFor(hostView.longPressTimeoutMs - defaultTimeout + 50L, TimeUnit.MILLISECONDS)
        assertEquals(1, longPressCount)
    }

    @Test
    fun `capsule is transparent only on favorites and fully opaque whenever scrollable content lies beneath`() {
        val transparentBase = androidx.compose.ui.graphics.Color(0xFF3A3530).copy(alpha = 0.70f)
        val opaqueBase = androidx.compose.ui.graphics.Color(0xFF3A3530)

        // Favorites (Apps page, drawer closed): transparent (0f)
        val favoritesFraction = resolveCapsuleOpaqueFraction(horizontalPageProgress = 1f, appsDrawerRevealProgress = 0f)
        assertEquals(0f, favoritesFraction, 0.001f)
        assertEquals(0.70f, transparentBase.alpha, 0.01f)
        assertEquals(
            transparentBase.alpha,
            resolveCapsuleBackgroundColor(transparentBase, opaqueBase, favoritesFraction).alpha,
            0.001f
        )

        // App Drawer (Apps page, drawer open): fully opaque (1f)
        val drawerFraction = resolveCapsuleOpaqueFraction(horizontalPageProgress = 1f, appsDrawerRevealProgress = 1f)
        assertEquals(1f, drawerFraction, 0.001f)
        assertEquals(
            1f,
            resolveCapsuleBackgroundColor(transparentBase, opaqueBase, drawerFraction).alpha,
            0.001f
        )

        // Widgets page (0f): fully opaque (1f)
        val widgetsFraction = resolveCapsuleOpaqueFraction(horizontalPageProgress = 0f, appsDrawerRevealProgress = 0f)
        assertEquals(1f, widgetsFraction, 0.001f)
        assertEquals(
            1f,
            resolveCapsuleBackgroundColor(transparentBase, opaqueBase, widgetsFraction).alpha,
            0.001f
        )

        // Games page (2f): fully opaque (1f)
        val gamesFraction = resolveCapsuleOpaqueFraction(horizontalPageProgress = 2f, appsDrawerRevealProgress = 0f)
        assertEquals(1f, gamesFraction, 0.001f)
        assertEquals(
            1f,
            resolveCapsuleBackgroundColor(transparentBase, opaqueBase, gamesFraction).alpha,
            0.001f
        )

        // Swiping from open App Drawer toward Widgets or Games stays fully opaque (1f)
        assertEquals(1f, resolveCapsuleOpaqueFraction(horizontalPageProgress = 0.5f, appsDrawerRevealProgress = 1f), 0.001f)
        assertEquals(1f, resolveCapsuleOpaqueFraction(horizontalPageProgress = 1.5f, appsDrawerRevealProgress = 1f), 0.001f)
    }
}
