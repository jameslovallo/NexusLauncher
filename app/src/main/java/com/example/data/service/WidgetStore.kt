package com.example.data.service

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

@Immutable
data class PlacedWidget(
    val appWidgetId: Int,
    val providerPackage: String,
    val providerClass: String,
    val label: String,
    val customWidthDp: Int? = null,
    val customHeightDp: Int? = null,
    val widgetScale: Float = 1f,
    val extendBackground: Boolean = false
)

/**
 * Pure sizing metadata extracted from [AppWidgetProviderInfo] so phone stacking and
 * responsive larger-device grid sizing can be computed and unit-tested deterministically.
 */
@Immutable
data class WidgetCapabilities(
    val minWidthDp: Dp,
    val minHeightDp: Dp,
    val minResizeWidthDp: Dp = 0.dp,
    val minResizeHeightDp: Dp = 0.dp,
    val maxResizeWidthDp: Dp = 0.dp,
    val maxResizeHeightDp: Dp = 0.dp,
    val targetCellWidth: Int = 0,
    val targetCellHeight: Int = 0,
    val resizeMode: Int = AppWidgetProviderInfo.RESIZE_BOTH
) {
    companion object {
        fun fromProviderInfo(info: AppWidgetProviderInfo, density: Float): WidgetCapabilities {
            val safeDensity = density.coerceAtLeast(1f)
            fun pxToDp(px: Int): Dp = if (px > 0) (px / safeDensity).dp else 0.dp
            val targetW = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) info.targetCellWidth else 0
            val targetH = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) info.targetCellHeight else 0
            val maxW = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) pxToDp(info.maxResizeWidth) else 0.dp
            val maxH = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) pxToDp(info.maxResizeHeight) else 0.dp
            return WidgetCapabilities(
                minWidthDp = pxToDp(info.minWidth),
                minHeightDp = pxToDp(info.minHeight),
                minResizeWidthDp = pxToDp(info.minResizeWidth),
                minResizeHeightDp = pxToDp(info.minResizeHeight),
                maxResizeWidthDp = maxW,
                maxResizeHeightDp = maxH,
                targetCellWidth = targetW,
                targetCellHeight = targetH,
                resizeMode = info.resizeMode
            )
        }
    }
}

@Immutable
data class WidgetSizingSpec(
    val targetWidthDp: Dp,
    val targetHeightDp: Dp,
    val coversFullContainer: Boolean
)

/**
 * Pixel 8 width in portrait (~411dp; ~379dp usable with standard horizontal margins) acts
 * as the base square width for responsive widget grids on larger devices.
 */
val PIXEL_8_WIDGET_BASE_WIDTH = 390.dp
val WIDGET_GRID_SPACING = 16.dp

/** Resized widget sizes stay on a 4dp grid. */
const val WIDGET_RESIZE_GRID_DP = 4

/**
 * One touch-friendly resize step. 64dp is ~1.02 cm on screen (1 inch = 160dp,
 * so 1 cm = 63dp) and stays aligned to the 4dp grid.
 */
const val WIDGET_RESIZE_SNAP_DP = 64

/** Horizontal widths snap to spans of a 12-column grid across the container width. */
const val WIDGET_HORIZONTAL_SNAP_DIVISIONS = 12

/**
 * Width for [columns] of [WIDGET_HORIZONTAL_SNAP_DIVISIONS] columns across
 * [containerWidthDp]. Gaps inside the span are included, so spans that add up to all
 * columns fill the row with even spacing.
 */
fun resolveWidgetHorizontalSpanWidthDp(
    columns: Int,
    containerWidthDp: Dp,
    spacing: Dp = WIDGET_GRID_SPACING
): Dp {
    val safeColumns = columns.coerceIn(1, WIDGET_HORIZONTAL_SNAP_DIVISIONS)
    val available = containerWidthDp.value.coerceAtLeast(0f)
    if (available <= 0f) return 0.dp
    if (safeColumns == WIDGET_HORIZONTAL_SNAP_DIVISIONS) return available.dp
    val gap = spacing.value.coerceAtLeast(0f)
        .coerceAtMost(available / WIDGET_HORIZONTAL_SNAP_DIVISIONS)
    val cell = (available - gap * (WIDGET_HORIZONTAL_SNAP_DIVISIONS - 1)) /
        WIDGET_HORIZONTAL_SNAP_DIVISIONS
    return (cell * safeColumns + gap * (safeColumns - 1))
        .coerceIn(0f, available)
        .dp
}

/**
 * Snaps a horizontal resize width to the nearest 1/12 span of [containerWidthDp]. Spans are
 * rounded down so two spans still fit side by side. Spans outside [range] are skipped.
 */
fun snapWidgetWidthToFractionDp(
    rawWidthDp: Float,
    range: ClosedRange<Dp>,
    containerWidthDp: Dp
): Int {
    val minDp = ceil(range.start.value).toInt()
    val maxDp = floor(range.endInclusive.value).toInt().coerceAtLeast(minDp)
    if (containerWidthDp.value <= 0f) {
        return rawWidthDp.roundToInt().coerceIn(minDp, maxDp)
    }
    val candidates = (1..WIDGET_HORIZONTAL_SNAP_DIVISIONS).map { columns ->
        floor(resolveWidgetHorizontalSpanWidthDp(columns, containerWidthDp).value).toInt()
    }
    val allowed = candidates.filter { it in minDp..maxDp }
    val pool = allowed.ifEmpty { candidates }
    val nearest = pool.minByOrNull { kotlin.math.abs(it - rawWidthDp) } ?: rawWidthDp.roundToInt()
    return nearest.coerceIn(minDp, maxDp)
}

/**
 * Largest 1/12 span width that is not wider than [maxWidthDp] and not narrower than
 * [minWidthDp], or null when no span fits.
 */
fun resolveWidgetFractionWidthAtMost(
    maxWidthDp: Float,
    minWidthDp: Float,
    containerWidthDp: Dp
): Int? {
    for (columns in WIDGET_HORIZONTAL_SNAP_DIVISIONS downTo 1) {
        val width = floor(resolveWidgetHorizontalSpanWidthDp(columns, containerWidthDp).value)
            .toInt()
        if (width <= maxWidthDp + 0.5f && width >= minWidthDp - 0.5f) {
            return width
        }
    }
    return null
}

/**
 * Snaps a resized dimension to [WIDGET_RESIZE_SNAP_DP] increments relative to the
 * dimension at the start of the drag, so the widget does not jump when resizing starts.
 * Every step is a multiple of [WIDGET_RESIZE_GRID_DP].
 */
fun snapWidgetSizeToStepDp(
    rawSizeDp: Float,
    range: ClosedRange<Dp>,
    anchorDp: Float,
    stepDp: Int = WIDGET_RESIZE_SNAP_DP,
    gridDp: Int = WIDGET_RESIZE_GRID_DP
): Int {
    val safeGrid = gridDp.coerceAtLeast(1)
    val safeStep = (stepDp / safeGrid).coerceAtLeast(1) * safeGrid
    val anchor = (anchorDp / safeGrid).roundToInt() * safeGrid
    val steps = ((rawSizeDp - anchor) / safeStep).roundToInt()
    val snapped = anchor + steps * safeStep
    val minDp = range.start.value.roundToInt()
    val maxDp = range.endInclusive.value.roundToInt().coerceAtLeast(minDp)
    return snapped.coerceIn(minDp, maxDp)
}

/**
 * Phones stack widgets vertically at full width; tablets, foldables (unfolded), and TVs
 * arrange widgets in a responsive square grid.
 */
fun isLargeWidgetGridDevice(smallestScreenWidthDp: Int, isTelevision: Boolean): Boolean =
    isTelevision || smallestScreenWidthDp >= 600

fun resolveResponsiveWidgetGridColumns(
    availableWidth: Dp,
    spacing: Dp = WIDGET_GRID_SPACING,
    baseWidth: Dp = PIXEL_8_WIDGET_BASE_WIDTH
): Int {
    if (availableWidth <= 0.dp) return 1
    return ((availableWidth + spacing) / (baseWidth + spacing))
        .roundToInt()
        .coerceAtLeast(1)
}

fun resolveWidgetSquareCellSize(
    availableWidth: Dp,
    columns: Int,
    spacing: Dp = WIDGET_GRID_SPACING,
    maxSingleColumnWidth: Dp = 412.dp
): Dp {
    val safeCols = columns.coerceAtLeast(1)
    if (safeCols == 1) {
        return minOf(availableWidth, maxSingleColumnWidth).coerceAtLeast(120.dp)
    }
    return ((availableWidth - spacing * (safeCols - 1)) / safeCols).coerceAtLeast(120.dp)
}

/** Width of one masonry column after spacing between columns is removed. */
fun resolveMasonryColumnWidth(
    availableWidth: Dp,
    columns: Int,
    spacing: Dp = WIDGET_GRID_SPACING
): Dp {
    val safeCols = columns.coerceAtLeast(1)
    return ((availableWidth - spacing * (safeCols - 1)) / safeCols).coerceAtLeast(120.dp)
}

/**
 * Packs widgets into horizontal rows in list order. A widget joins the current row when
 * it fits inside [availableWidthDp] with [spacing] between neighbors; otherwise it starts
 * a new row. Widths are in dp.
 */
fun packWidgetsIntoRows(
    widthsDp: List<Dp>,
    availableWidthDp: Dp,
    spacing: Dp = WIDGET_GRID_SPACING
): List<List<Int>> {
    if (widthsDp.isEmpty()) return emptyList()
    val maxWidth = availableWidthDp.value.coerceAtLeast(0f)
    val gap = spacing.value.coerceAtLeast(0f)
    val rows = mutableListOf<MutableList<Int>>()
    var current = mutableListOf<Int>()
    var usedWidth = 0f
    widthsDp.forEachIndexed { index, widthDp ->
        val width = widthDp.value.coerceAtLeast(0f)
        val neededWidth = if (current.isEmpty()) width else usedWidth + gap + width
        if (current.isNotEmpty() && neededWidth > maxWidth + 0.5f) {
            rows.add(current)
            current = mutableListOf(index)
            usedWidth = width
        } else {
            current.add(index)
            usedWidth = neededWidth
        }
    }
    if (current.isNotEmpty()) rows.add(current)
    return rows
}

/**
 * Resolves a widget's natural size inside one masonry column. The tile width fills the
 * column when the provider permits it; height stays natural unless the user resized it.
 */
fun resolveMasonryWidgetSize(
    capabilities: WidgetCapabilities?,
    columnWidthDp: Dp,
    customHeightDp: Int? = null,
    customWidthDp: Int? = null
): WidgetSizingSpec {
    if (capabilities == null) {
        val width = if (customWidthDp != null && customWidthDp > 0) {
            customWidthDp.dp.coerceIn(minOf(72.dp, columnWidthDp), columnWidthDp)
        } else {
            columnWidthDp
        }
        val height = if (customHeightDp != null && customHeightDp > 0) {
            customHeightDp.dp.coerceIn(minOf(72.dp, columnWidthDp), 640.dp)
        } else {
            160.dp
        }
        return WidgetSizingSpec(
            targetWidthDp = width,
            targetHeightDp = height,
            coversFullContainer = width >= columnWidthDp - 0.5.dp
        )
    }

    val naturalW = naturalWidgetWidthDp(capabilities)
    val naturalH = naturalWidgetHeightDp(capabilities)
    val maxW = capabilities.maxResizeWidthDp
    val allowsHorizontalResize =
        (capabilities.resizeMode and AppWidgetProviderInfo.RESIZE_HORIZONTAL) != 0
    val canFillWidth =
        allowsHorizontalResize ||
            capabilities.minWidthDp >= columnWidthDp ||
            naturalW >= columnWidthDp

    val defaultWidth = when {
        maxW > 0.dp && maxW < columnWidthDp -> maxW.coerceAtMost(columnWidthDp)
        canFillWidth -> columnWidthDp
        else -> minOf(naturalW, columnWidthDp)
    }.coerceIn(minOf(72.dp, columnWidthDp), columnWidthDp)
    val targetW = if (
        customWidthDp != null &&
        customWidthDp > 0 &&
        canResizeWidgetHorizontally(capabilities)
    ) {
        val range = resolveWidgetHorizontalResizeRange(capabilities, columnWidthDp)
        customWidthDp.dp.coerceIn(range.start, range.endInclusive)
    } else {
        defaultWidth
    }

    val defaultHeight = if (
        capabilities.maxResizeHeightDp > 0.dp &&
        capabilities.maxResizeHeightDp >= capabilities.minHeightDp
    ) {
        minOf(naturalH, capabilities.maxResizeHeightDp).coerceAtLeast(72.dp)
    } else {
        naturalH
    }

    val resolvedHeight = if (
        customHeightDp != null &&
        customHeightDp > 0 &&
        canResizeWidgetVertically(capabilities)
    ) {
        val range = resolveWidgetVerticalResizeRange(capabilities)
        customHeightDp.dp.coerceIn(range.start, range.endInclusive)
    } else {
        defaultHeight
    }

    return WidgetSizingSpec(
        targetWidthDp = targetW,
        targetHeightDp = resolvedHeight,
        coversFullContainer = targetW >= columnWidthDp - 0.5.dp
    )
}

private fun naturalWidgetHeightDp(capabilities: WidgetCapabilities): Dp {
    val fromCells = if (capabilities.targetCellHeight > 0) {
        (capabilities.targetCellHeight * 110 - 16).dp
    } else {
        0.dp
    }
    return maxOf(capabilities.minHeightDp, fromCells, 72.dp)
}

private fun naturalWidgetWidthDp(capabilities: WidgetCapabilities): Dp {
    val fromCells = if (capabilities.targetCellWidth > 0) {
        (capabilities.targetCellWidth * 73 - 16).dp
    } else {
        0.dp
    }
    return maxOf(capabilities.minWidthDp, fromCells, 72.dp)
}

/**
 * Returns true if the widget supports vertical resizing according to its provider flags.
 */
fun canResizeWidgetVertically(capabilities: WidgetCapabilities?): Boolean {
    if (capabilities == null) return true
    return (capabilities.resizeMode and AppWidgetProviderInfo.RESIZE_VERTICAL) != 0
}

/**
 * Returns true if the widget supports horizontal resizing according to its provider flags.
 */
fun canResizeWidgetHorizontally(capabilities: WidgetCapabilities?): Boolean {
    if (capabilities == null) return true
    return (capabilities.resizeMode and AppWidgetProviderInfo.RESIZE_HORIZONTAL) != 0
}

fun canResizeWidget(capabilities: WidgetCapabilities?): Boolean =
    canResizeWidgetHorizontally(capabilities) || canResizeWidgetVertically(capabilities)

/**
 * Resolves the allowed horizontal resize range in dp for a widget inside [containerWidthDp].
 */
fun resolveWidgetHorizontalResizeRange(
    capabilities: WidgetCapabilities?,
    containerWidthDp: Dp
): ClosedRange<Dp> {
    val safeContainer = containerWidthDp.coerceAtLeast(72.dp)
    val minW = when {
        capabilities != null && capabilities.minResizeWidthDp > 0.dp ->
            maxOf(capabilities.minResizeWidthDp, 72.dp)
        capabilities != null && capabilities.minWidthDp > 0.dp ->
            maxOf(capabilities.minWidthDp, 72.dp)
        else -> 72.dp
    }.coerceAtMost(safeContainer)
    val maxW = if (
        capabilities != null &&
        capabilities.maxResizeWidthDp > 0.dp &&
        capabilities.maxResizeWidthDp >= minW
    ) {
        minOf(capabilities.maxResizeWidthDp, safeContainer)
    } else {
        safeContainer
    }
    return minW..maxOf(minW, maxW)
}

/**
 * Resolves the allowed vertical resize range in dp for a widget.
 */
fun resolveWidgetVerticalResizeRange(
    capabilities: WidgetCapabilities?,
    maxCapDp: Dp = 640.dp
): ClosedRange<Dp> {
    val minH = when {
        capabilities != null && capabilities.minResizeHeightDp > 0.dp ->
            maxOf(capabilities.minResizeHeightDp, 72.dp)
        capabilities != null && capabilities.minHeightDp > 0.dp ->
            minOf(maxOf(capabilities.minHeightDp, 72.dp), 160.dp)
        else -> 72.dp
    }
    val maxH = if (
        capabilities != null &&
        capabilities.maxResizeHeightDp > 0.dp &&
        capabilities.maxResizeHeightDp >= minH
    ) {
        minOf(capabilities.maxResizeHeightDp, maxCapDp)
    } else {
        maxOf(minH, maxCapDp)
    }
    return minH..maxH
}

/**
 * Resolves full-width phone stacked sizing based on each widget's actual height metadata
 * and any user-chosen [customHeightDp] override.
 */
fun resolvePhoneWidgetSize(
    capabilities: WidgetCapabilities?,
    availableWidthDp: Dp,
    customHeightDp: Int? = null,
    customWidthDp: Int? = null
): WidgetSizingSpec {
    if (capabilities == null) {
        val width = if (customWidthDp != null && customWidthDp > 0) {
            customWidthDp.dp.coerceIn(72.dp, availableWidthDp)
        } else {
            availableWidthDp
        }
        val height = if (customHeightDp != null && customHeightDp > 0) {
            customHeightDp.dp.coerceIn(72.dp, 640.dp)
        } else {
            160.dp
        }
        return WidgetSizingSpec(
            targetWidthDp = width,
            targetHeightDp = height,
            coversFullContainer = width >= availableWidthDp - 1.dp
        )
    }
    val naturalHeight = naturalWidgetHeightDp(capabilities)
    val defaultHeight = if (
        capabilities.maxResizeHeightDp > 0.dp &&
        capabilities.maxResizeHeightDp >= capabilities.minHeightDp
    ) {
        minOf(naturalHeight, capabilities.maxResizeHeightDp).coerceAtLeast(72.dp)
    } else {
        naturalHeight
    }
    val resolvedHeight = if (
        customHeightDp != null &&
        customHeightDp > 0 &&
        canResizeWidgetVertically(capabilities)
    ) {
        val range = resolveWidgetVerticalResizeRange(capabilities)
        customHeightDp.dp.coerceIn(range.start, range.endInclusive)
    } else {
        defaultHeight
    }
    val maxW = capabilities.maxResizeWidthDp
    val canSpanFullWidth =
        (capabilities.resizeMode and AppWidgetProviderInfo.RESIZE_HORIZONTAL) != 0 ||
            capabilities.minWidthDp >= availableWidthDp ||
            naturalWidgetWidthDp(capabilities) >= availableWidthDp
    val defaultWidth = when {
        maxW > 0.dp && maxW < availableWidthDp -> maxOf(maxW, minOf(naturalWidgetWidthDp(capabilities), availableWidthDp))
        canSpanFullWidth -> availableWidthDp
        else -> minOf(naturalWidgetWidthDp(capabilities), availableWidthDp)
    }.coerceIn(72.dp, availableWidthDp)
    val width = if (
        customWidthDp != null &&
        customWidthDp > 0 &&
        canResizeWidgetHorizontally(capabilities)
    ) {
        val range = resolveWidgetHorizontalResizeRange(capabilities, availableWidthDp)
        customWidthDp.dp.coerceIn(range.start, range.endInclusive)
    } else {
        defaultWidth
    }
    return WidgetSizingSpec(
        targetWidthDp = width,
        targetHeightDp = resolvedHeight,
        coversFullContainer = width >= availableWidthDp - 1.dp
    )
}

/**
 * Resolves whether a widget can stretch corner-to-corner inside a [cellSizeDp] grid square
 * on larger devices, or falls back to its supported dimensions so it sits centered inside
 * the square. Any [customHeightDp] override clamps cleanly within the square's vertical bounds.
 */
fun resolveGridSquareWidgetSize(
    capabilities: WidgetCapabilities?,
    cellSizeDp: Dp,
    customHeightDp: Int? = null,
    customWidthDp: Int? = null
): WidgetSizingSpec {
    if (capabilities == null) {
        val targetW = if (customWidthDp != null && customWidthDp > 0) {
            customWidthDp.dp.coerceIn(minOf(72.dp, cellSizeDp), cellSizeDp)
        } else {
            cellSizeDp
        }
        val targetH = if (customHeightDp != null && customHeightDp > 0) {
            customHeightDp.dp.coerceIn(minOf(72.dp, cellSizeDp), cellSizeDp)
        } else {
            cellSizeDp
        }
        return WidgetSizingSpec(
            targetWidthDp = targetW,
            targetHeightDp = targetH,
            coversFullContainer = targetW >= cellSizeDp - 0.5.dp && targetH >= cellSizeDp - 0.5.dp
        )
    }

    val naturalW = naturalWidgetWidthDp(capabilities)
    val naturalH = naturalWidgetHeightDp(capabilities)

    val allowsHorizontalResize = (capabilities.resizeMode and AppWidgetProviderInfo.RESIZE_HORIZONTAL) != 0
    val allowsVerticalResize = (capabilities.resizeMode and AppWidgetProviderInfo.RESIZE_VERTICAL) != 0

    val fitsMinResizeW = capabilities.minResizeWidthDp <= 0.dp || capabilities.minResizeWidthDp <= cellSizeDp
    val fitsMinResizeH = capabilities.minResizeHeightDp <= 0.dp || capabilities.minResizeHeightDp <= cellSizeDp

    val fitsMaxResizeW = capabilities.maxResizeWidthDp <= 0.dp || capabilities.maxResizeWidthDp >= cellSizeDp
    val fitsMaxResizeH = capabilities.maxResizeHeightDp <= 0.dp || capabilities.maxResizeHeightDp >= cellSizeDp

    val canFillWidth = (allowsHorizontalResize || naturalW >= cellSizeDp) && fitsMinResizeW && fitsMaxResizeW
    val canFillHeight = (allowsVerticalResize || naturalH >= cellSizeDp) && fitsMinResizeH && fitsMaxResizeH

    val defaultW = if (canFillWidth) {
        cellSizeDp
    } else {
        val candidate = if (allowsHorizontalResize && capabilities.maxResizeWidthDp > 0.dp) {
            minOf(capabilities.maxResizeWidthDp, cellSizeDp)
        } else {
            naturalW
        }
        candidate.coerceIn(minOf(72.dp, cellSizeDp), cellSizeDp)
    }
    val targetW = if (customWidthDp != null && customWidthDp > 0 && allowsHorizontalResize) {
        val range = resolveWidgetHorizontalResizeRange(capabilities, cellSizeDp)
        customWidthDp.dp.coerceIn(range.start, range.endInclusive)
    } else {
        defaultW
    }

    val defaultH = if (canFillHeight) {
        cellSizeDp
    } else {
        val candidate = if (allowsVerticalResize && capabilities.maxResizeHeightDp > 0.dp) {
            minOf(capabilities.maxResizeHeightDp, cellSizeDp)
        } else {
            naturalH
        }
        candidate.coerceIn(minOf(72.dp, cellSizeDp), cellSizeDp)
    }

    val targetH = if (customHeightDp != null && customHeightDp > 0 && allowsVerticalResize) {
        val range = resolveWidgetVerticalResizeRange(capabilities, maxCapDp = cellSizeDp)
        customHeightDp.dp.coerceIn(minOf(range.start, cellSizeDp), minOf(range.endInclusive, cellSizeDp))
    } else {
        defaultH
    }

    val coversFull = targetW >= cellSizeDp - 0.5.dp && targetH >= cellSizeDp - 0.5.dp
    return WidgetSizingSpec(
        targetWidthDp = targetW,
        targetHeightDp = targetH,
        coversFullContainer = coversFull
    )
}

class WidgetStore(
    private val prefs: SharedPreferences
) {
    fun loadWidgets(): List<PlacedWidget> {
        val raw = prefs.getString(KEY_PLACED_WIDGETS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optInt("id", -1)
                    if (id < 0) continue
                    val customWidth = obj.optInt("widthDp", -1).takeIf { it > 0 }
                    val customHeight = obj.optInt("heightDp", -1).takeIf { it > 0 }
                    val scale = obj.optDouble("scale", 1.0).toFloat()
                        .takeIf { it.isFinite() }
                        ?.coerceIn(0.5f, 1.5f)
                        ?: 1f
                    add(
                        PlacedWidget(
                            appWidgetId = id,
                            providerPackage = obj.optString("pkg"),
                            providerClass = obj.optString("cls"),
                            label = obj.optString("label"),
                            customWidthDp = customWidth,
                            customHeightDp = customHeight,
                            widgetScale = scale,
                            extendBackground = obj.optBoolean("extendBackground", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveWidgets(widgets: List<PlacedWidget>) {
        val array = JSONArray()
        widgets.forEach { w ->
            array.put(
                JSONObject().apply {
                    put("id", w.appWidgetId)
                    put("pkg", w.providerPackage)
                    put("cls", w.providerClass)
                    put("label", w.label)
                    w.customWidthDp?.let { put("widthDp", it) }
                    w.customHeightDp?.let { put("heightDp", it) }
                    if (w.widgetScale != 1f) {
                        put("scale", w.widgetScale.toDouble())
                    }
                    if (w.extendBackground) {
                        put("extendBackground", true)
                    }
                }
            )
        }
        prefs.edit().putString(KEY_PLACED_WIDGETS, array.toString()).apply()
    }

    companion object {
        private const val KEY_PLACED_WIDGETS = "placed_widgets_v1"

        fun create(context: Context): WidgetStore = WidgetStore(
            context.applicationContext.getSharedPreferences("nexus_launcher_prefs", Context.MODE_PRIVATE)
        )
    }
}
