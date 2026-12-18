package com.example.ui.components

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed as staggeredItemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import com.example.data.service.PlacedWidget
import com.example.data.service.WIDGET_GRID_SPACING
import com.example.data.service.WidgetCapabilities
import com.example.data.service.WidgetSizingSpec
import com.example.data.service.canResizeWidget
import com.example.data.service.canResizeWidgetHorizontally
import com.example.data.service.canResizeWidgetVertically
import com.example.data.service.isLargeWidgetGridDevice
import com.example.data.service.packWidgetsIntoRows
import com.example.data.service.resolveMasonryColumnWidth
import com.example.data.service.resolveMasonryWidgetSize
import com.example.data.service.resolvePhoneWidgetSize
import com.example.data.service.resolveResponsiveWidgetGridColumns
import com.example.data.service.resolveWidgetFractionWidthAtMost
import com.example.data.service.resolveWidgetHorizontalResizeRange
import com.example.data.service.resolveWidgetVerticalResizeRange
import com.example.data.service.snapWidgetSizeToStepDp
import com.example.data.service.snapWidgetWidthToFractionDp
import com.example.ui.theme.NexusShape
import kotlin.math.roundToInt

private val DEFAULT_WIDGET_CARD_CORNER_RADIUS = 28.dp
private val WIDGET_RESIZE_OUTLINE_WIDTH = 4.dp
private val WIDGET_RESIZE_DOT_SIZE = 14.dp
private val WIDGET_RESIZE_HANDLE_TOUCH_SIZE = 36.dp
private val WIDGET_RESIZE_HANDLE_OFFSET = 18.dp
private val WIDGET_DROP_ROW_SNAP_DP = 32.dp

internal data class WidgetDragPayload(val widgetId: Int)

private enum class WidgetResizeEdge(val tag: String) {
    Top("top"),
    Bottom("bottom"),
    Start("start"),
    End("end")
}

/**
 * Matches the platform's Material You widget background radius (`system_app_widget_background_radius`,
 * 28dp on Pixel devices) so widget containers align seamlessly with Material widgets.
 */
fun resolveWidgetCornerRadius(context: android.content.Context, density: Float): Dp {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val px = runCatching {
            context.resources.getDimension(android.R.dimen.system_app_widget_background_radius)
        }.getOrDefault(0f)
        if (px > 0f) {
            val dpVal = px / density.coerceAtLeast(1f)
            if (dpVal >= 16f) return dpVal.dp
        }
    }
    return DEFAULT_WIDGET_CARD_CORNER_RADIUS
}

/**
 * UI state for one drag or resize gesture. Kept in one holder so the list, masonry grid
 * and gesture modifiers all read and update the same values.
 */
@Stable
private class WidgetsInteractionState(initialWidgets: List<PlacedWidget>) {
    var widgets by mutableStateOf(initialWidgets)
    var moveModeWidgetId by mutableStateOf<Int?>(null)
    var activeDragWidgetId by mutableStateOf<Int?>(null)
    var dragPointerInContainer: Offset? = null
    var dropIndicatorLineY by mutableStateOf<Float?>(null)
    var contextMenuWidgetId by mutableStateOf<Int?>(null)
    var contextMenuOffset by mutableStateOf(Offset.Zero)
    var styleDialogWidgetId by mutableStateOf<Int?>(null)
    var activeResizeWidgetId by mutableStateOf<Int?>(null)
    var resizeStartWidthDp by mutableFloatStateOf(0f)
    var resizeStartHeightDp by mutableFloatStateOf(0f)
    var resizeRawWidthDp by mutableFloatStateOf(0f)
    var resizeRawHeightDp by mutableFloatStateOf(0f)
    var resizeSnappedWidthDp by mutableStateOf<Int?>(null)
    var resizeSnappedHeightDp by mutableStateOf<Int?>(null)
    var resizeWidthTouched by mutableStateOf(false)
    var resizeHeightTouched by mutableStateOf(false)

    val isGestureActive: Boolean
        get() = moveModeWidgetId != null ||
            activeDragWidgetId != null ||
            activeResizeWidgetId != null

    fun clearDragState() {
        moveModeWidgetId = null
        activeDragWidgetId = null
        dragPointerInContainer = null
        dropIndicatorLineY = null
    }

    fun clearActiveDrag() {
        activeDragWidgetId = null
        dragPointerInContainer = null
        dropIndicatorLineY = null
    }

    fun clearEditState() {
        clearDragState()
        clearResizeState()
    }

    fun clearResizeState() {
        activeResizeWidgetId = null
        resizeStartWidthDp = 0f
        resizeStartHeightDp = 0f
        resizeRawWidthDp = 0f
        resizeRawHeightDp = 0f
        resizeSnappedWidthDp = null
        resizeSnappedHeightDp = null
        resizeWidthTouched = false
        resizeHeightTouched = false
    }

    fun closeContextMenu() {
        contextMenuWidgetId = null
    }

    fun startResize(
        widgetId: Int,
        initialWidthDp: Dp,
        initialHeightDp: Dp,
        widthRange: ClosedRange<Dp>,
        heightRange: ClosedRange<Dp>,
        containerWidthDp: Dp
    ) {
        activeResizeWidgetId = widgetId
        resizeStartWidthDp = initialWidthDp.value
        resizeStartHeightDp = initialHeightDp.value
        resizeRawWidthDp = initialWidthDp.value
        resizeRawHeightDp = initialHeightDp.value
        resizeSnappedWidthDp = snapWidgetWidthToFractionDp(
            rawWidthDp = initialWidthDp.value,
            range = widthRange,
            containerWidthDp = containerWidthDp
        )
        resizeSnappedHeightDp = snapWidgetSizeToStepDp(
            rawSizeDp = initialHeightDp.value,
            range = heightRange,
            anchorDp = initialHeightDp.value
        )
        resizeWidthTouched = false
        resizeHeightTouched = false
    }

    fun applyResizeWidthDelta(
        deltaDp: Float,
        range: ClosedRange<Dp>,
        containerWidthDp: Dp
    ) {
        resizeWidthTouched = true
        resizeRawWidthDp = (resizeRawWidthDp + deltaDp)
            .coerceIn(range.start.value, range.endInclusive.value)
        resizeSnappedWidthDp = snapWidgetWidthToFractionDp(
            rawWidthDp = resizeRawWidthDp,
            range = range,
            containerWidthDp = containerWidthDp
        )
    }

    fun applyResizeHeightDelta(deltaDp: Float, range: ClosedRange<Dp>) {
        resizeHeightTouched = true
        resizeRawHeightDp = (resizeRawHeightDp + deltaDp)
            .coerceIn(range.start.value, range.endInclusive.value)
        resizeSnappedHeightDp = snapWidgetSizeToStepDp(
            rawSizeDp = resizeRawHeightDp,
            range = range,
            anchorDp = resizeStartHeightDp
        )
    }

    /**
     * Saves the current snapped size and keeps resize mode active, using the new size as
     * the anchor for the next handle drag.
     */
    fun commitResize(
        widthRange: ClosedRange<Dp>,
        heightRange: ClosedRange<Dp>,
        containerWidthDp: Dp
    ): Pair<Int?, Int?> {
        val finalWidth = resizeSnappedWidthDp ?: snapWidgetWidthToFractionDp(
            rawWidthDp = resizeStartWidthDp,
            range = widthRange,
            containerWidthDp = containerWidthDp
        )
        val finalHeight = resizeSnappedHeightDp ?: snapWidgetSizeToStepDp(
            rawSizeDp = resizeStartHeightDp,
            range = heightRange,
            anchorDp = resizeStartHeightDp
        )
        val changedWidth = finalWidth.takeIf { resizeWidthTouched }
        val changedHeight = finalHeight.takeIf { resizeHeightTouched }
        resizeStartWidthDp = finalWidth.toFloat()
        resizeStartHeightDp = finalHeight.toFloat()
        resizeRawWidthDp = finalWidth.toFloat()
        resizeRawHeightDp = finalHeight.toFloat()
        resizeSnappedWidthDp = finalWidth
        resizeSnappedHeightDp = finalHeight
        resizeWidthTouched = false
        resizeHeightTouched = false
        return changedWidth to changedHeight
    }
}

private data class WidgetLayoutEntry(
    val widget: PlacedWidget,
    val index: Int,
    val sizing: WidgetSizingSpec,
    val containerWidthDp: Dp,
    val widthRange: ClosedRange<Dp>,
    val heightRange: ClosedRange<Dp>,
    val canResize: Boolean,
    val canResizeWidth: Boolean,
    val canResizeHeight: Boolean,
    val canConfigure: Boolean,
    val isResizing: Boolean,
    val displayWidthDp: Dp,
    val displayHeightDp: Dp
)

private data class WidgetLayoutRow(
    val entries: List<WidgetLayoutEntry>
) {
    val key: String = entries.joinToString("-") { it.widget.appWidgetId.toString() }
}

private data class RowBounds(
    val index: Int,
    val offsetX: Float = 0f,
    val offsetY: Float,
    val height: Float
)

private fun buildWidgetLayoutRows(
    widgets: List<PlacedWidget>,
    interactionState: WidgetsInteractionState,
    capabilitiesProvider: (PlacedWidget) -> WidgetCapabilities?,
    canConfigureProvider: (PlacedWidget) -> Boolean,
    isLargeDevice: Boolean,
    availableWidth: Dp,
    columnWidth: Dp
): List<WidgetLayoutRow> {
    val containerWidth = if (isLargeDevice) columnWidth else availableWidth
    val entries = widgets.mapIndexed { index, widget ->
        val caps = capabilitiesProvider(widget)
        val sizing = if (isLargeDevice) {
            resolveMasonryWidgetSize(
                capabilities = caps,
                columnWidthDp = columnWidth,
                customHeightDp = widget.customHeightDp,
                customWidthDp = widget.customWidthDp
            )
        } else {
            resolvePhoneWidgetSize(
                capabilities = caps,
                availableWidthDp = availableWidth,
                customHeightDp = widget.customHeightDp,
                customWidthDp = widget.customWidthDp
            )
        }
        val baseWidthRange = resolveWidgetHorizontalResizeRange(caps, containerWidth)
        val heightRange = resolveWidgetVerticalResizeRange(caps)
        val canResizeWidth = canResizeWidgetHorizontally(caps)
        val canResizeHeight = canResizeWidgetVertically(caps)
        val canResize = canResizeWidget(caps)
        val canConfigure = canConfigureProvider(widget)
        val isResizing = interactionState.activeResizeWidgetId == widget.appWidgetId && canResize
        val displayWidthDp = if (isResizing) {
            interactionState.resizeSnappedWidthDp
                ?.dp
                ?.coerceIn(baseWidthRange.start, baseWidthRange.endInclusive)
                ?: sizing.targetWidthDp
        } else {
            sizing.targetWidthDp
        }
        val displayHeightDp = if (isResizing) {
            interactionState.resizeSnappedHeightDp
                ?.dp
                ?.coerceIn(heightRange.start, heightRange.endInclusive)
                ?: sizing.targetHeightDp
        } else {
            sizing.targetHeightDp
        }
        WidgetLayoutEntry(
            widget = widget,
            index = index,
            sizing = sizing,
            containerWidthDp = containerWidth,
            widthRange = baseWidthRange,
            heightRange = heightRange,
            canResize = canResize,
            canResizeWidth = canResizeWidth,
            canResizeHeight = canResizeHeight,
            canConfigure = canConfigure,
            isResizing = isResizing,
            displayWidthDp = displayWidthDp,
            displayHeightDp = displayHeightDp
        )
    }
    val packed = packWidgetsIntoRows(
        widthsDp = entries.map { it.sizing.targetWidthDp },
        availableWidthDp = availableWidth,
        spacing = WIDGET_GRID_SPACING
    )
    val gap = WIDGET_GRID_SPACING.value
    return packed.map { rowIndices ->
        val rowEntries = rowIndices.map { i ->
            val entry = entries[i]
            val siblingWidth = rowIndices
                .filter { it != i }
                .sumOf { entries[it].sizing.targetWidthDp.value.toDouble() }
                .toFloat()
            val gaps = gap * (rowIndices.size - 1).coerceAtLeast(0)
            val maxFit = (availableWidth.value - siblingWidth - gaps)
                .coerceAtLeast(entry.widthRange.start.value)
            val rowMax = minOf(entry.widthRange.endInclusive.value, maxFit)
                .coerceAtLeast(entry.widthRange.start.value)
            val widthRange = entry.widthRange.start..rowMax.dp
            val displayWidthDp = if (entry.isResizing) {
                interactionState.resizeSnappedWidthDp
                    ?.dp
                    ?.coerceIn(widthRange.start, widthRange.endInclusive)
                    ?: entry.sizing.targetWidthDp
            } else {
                entry.displayWidthDp
            }
            entry.copy(widthRange = widthRange, displayWidthDp = displayWidthDp)
        }
        WidgetLayoutRow(rowEntries)
    }
}

private data class WidgetDropPlan(
    val reorderedWidgets: List<PlacedWidget>,
    val rowLineY: Float? = null
)

private fun buildReorderedWidgets(
    widgets: List<PlacedWidget>,
    draggedWidgetId: Int,
    anchorWidgetId: Int,
    insertAfter: Boolean,
    fittedWidths: Map<Int, Int>
): List<PlacedWidget>? {
    val mutable = widgets.toMutableList()
    val from = mutable.indexOfFirst { it.appWidgetId == draggedWidgetId }
    if (from < 0) return null
    val moved = mutable.removeAt(from)
    val anchorIndex = mutable.indexOfFirst { it.appWidgetId == anchorWidgetId }
    if (anchorIndex < 0) return null
    val insertIndex = (if (insertAfter) anchorIndex + 1 else anchorIndex)
        .coerceIn(0, mutable.size)
    mutable.add(insertIndex, moved)
    if (fittedWidths.isNotEmpty()) {
        for (i in mutable.indices) {
            val newWidth = fittedWidths[mutable[i].appWidgetId]
            if (newWidth != null && mutable[i].customWidthDp != newWidth) {
                mutable[i] = mutable[i].copy(customWidthDp = newWidth)
            }
        }
    }
    return if (mutable == widgets) {
        null
    } else {
        mutable
    }
}

private fun computeWidgetDropPlan(
    widgets: List<PlacedWidget>,
    rows: List<WidgetLayoutRow>,
    visibleRows: List<RowBounds>,
    draggedWidgetId: Int,
    pointerX: Float,
    pointerY: Float,
    spacingPx: Float,
    density: Float,
    availableWidthDp: Float,
    fractionContainerWidthDp: Float
): WidgetDropPlan? {
    val draggedRowIndex = rows.indexOfFirst { row ->
        row.entries.any { it.widget.appWidgetId == draggedWidgetId }
    }
    if (draggedRowIndex !in rows.indices) return null
    val draggedRow = rows[draggedRowIndex]
    val draggedEntryIndex = draggedRow.entries.indexOfFirst {
        it.widget.appWidgetId == draggedWidgetId
    }
    if (draggedEntryIndex !in draggedRow.entries.indices) return null
    val draggedRowBounds = visibleRows.firstOrNull { it.index == draggedRowIndex } ?: return null

    val pointerInsideDraggedRow = pointerY >= draggedRowBounds.offsetY &&
        pointerY <= draggedRowBounds.offsetY + draggedRowBounds.height
    val rowSnapPx = density * WIDGET_DROP_ROW_SNAP_DP.value
    if (!pointerInsideDraggedRow) {
        val boundsByIndex = visibleRows
            .filter { it.index in rows.indices }
            .associateBy { it.index }
        data class RowBoundary(
            val lineY: Float,
            val anchorWidgetId: Int,
            val insertAfter: Boolean
        )
        val boundaries = mutableListOf<RowBoundary>()
        boundsByIndex[0]?.let { firstBounds ->
            boundaries += RowBoundary(
                lineY = firstBounds.offsetY - spacingPx / 2f,
                anchorWidgetId = rows.first().entries.first().widget.appWidgetId,
                insertAfter = false
            )
        }
        for (rowIndex in 1 until rows.size) {
            val bounds = boundsByIndex[rowIndex] ?: continue
            boundaries += RowBoundary(
                lineY = bounds.offsetY - spacingPx / 2f,
                anchorWidgetId = rows[rowIndex].entries.first().widget.appWidgetId,
                insertAfter = false
            )
        }
        boundsByIndex[rows.lastIndex]?.let { lastBounds ->
            boundaries += RowBoundary(
                lineY = lastBounds.offsetY + lastBounds.height + spacingPx / 2f,
                anchorWidgetId = rows.last().entries.last().widget.appWidgetId,
                insertAfter = true
            )
        }
        val nearestBoundary = boundaries.minByOrNull { boundary ->
            kotlin.math.abs(pointerY - boundary.lineY)
        }
        if (nearestBoundary != null &&
            kotlin.math.abs(pointerY - nearestBoundary.lineY) <= rowSnapPx
        ) {
            val boundaryReorder = buildReorderedWidgets(
                widgets = widgets,
                draggedWidgetId = draggedWidgetId,
                anchorWidgetId = nearestBoundary.anchorWidgetId,
                insertAfter = nearestBoundary.insertAfter,
                fittedWidths = emptyMap()
            )
            if (boundaryReorder != null) {
                return WidgetDropPlan(
                    reorderedWidgets = boundaryReorder,
                    rowLineY = nearestBoundary.lineY
                )
            }
        }
    }

    val targetRowBounds = visibleRows.firstOrNull { bounds ->
        bounds.index != draggedRowIndex &&
            bounds.index in rows.indices &&
            pointerY >= bounds.offsetY &&
            pointerY <= bounds.offsetY + bounds.height
    }
    val anchorWidgetId: Int
    val insertAfter: Boolean
    var rowLineY: Float? = null
    val fittedWidths = mutableMapOf<Int, Int>()
    if (targetRowBounds != null) {
        val targetRow = rows[targetRowBounds.index]
        val targetEntries = targetRow.entries
        val draggedEntry = draggedRow.entries[draggedEntryIndex]
        val spacingDp = if (density > 0f) spacingPx / density else 0f
        val targetWidthsDp = targetEntries.map { it.displayWidthDp.value }
        val existingWidthDp = targetWidthsDp.sum()
        val gapsDp = spacingDp * targetEntries.size
        val remainingForDraggedDp = availableWidthDp - existingWidthDp - gapsDp
        val draggedWidthDp = draggedEntry.sizing.targetWidthDp.value
        var finalTargetWidthsDp = targetWidthsDp
        var finalDraggedWidthDp = draggedWidthDp
        if (draggedWidthDp > remainingForDraggedDp + 0.5f && draggedEntry.canResizeWidth) {
            val fitted = resolveWidgetFractionWidthAtMost(
                maxWidthDp = remainingForDraggedDp,
                minWidthDp = draggedEntry.widthRange.start.value,
                containerWidthDp = fractionContainerWidthDp.dp
            )
            if (fitted != null) {
                fittedWidths[draggedWidgetId] = fitted
                finalDraggedWidthDp = fitted.toFloat()
            }
        }
        val fitsAfterDraggedShrink = existingWidthDp + gapsDp + finalDraggedWidthDp <=
            availableWidthDp + 0.5f
        if (!fitsAfterDraggedShrink) {
            // Also shrink the target row if every widget that needs to shrink supports it.
            val allEntries = targetEntries + draggedEntry
            val currentWidths = targetWidthsDp + draggedWidthDp
            val entryMins = targetEntries.map { it.widthRange.start.value } +
                draggedEntry.widthRange.start.value
            val entryResizable = targetEntries.map { it.canResizeWidth } +
                draggedEntry.canResizeWidth
            val minimumFinalWidths = allEntries.indices.map { i ->
                if (entryResizable[i]) entryMins[i] else currentWidths[i]
            }
            val availableForWidths = availableWidthDp - gapsDp
            if (minimumFinalWidths.sum() <= availableForWidths + 0.5f) {
                val resultWidths = DoubleArray(allEntries.size) { i ->
                    minimumFinalWidths[i].toDouble()
                }
                var leftover = availableForWidths - resultWidths.sum()
                if (leftover > 0.01) {
                    val flexible = allEntries.indices.filter { i ->
                        entryResizable[i] && currentWidths[i] > minimumFinalWidths[i] + 0.5f
                    }
                    while (leftover > 0.01) {
                        val withRoom = flexible.filter { i ->
                            resultWidths[i] < currentWidths[i] - 0.01
                        }
                        if (withRoom.isEmpty()) break
                        val share = leftover / withRoom.size
                        for (i in withRoom) {
                            val room = currentWidths[i] - resultWidths[i]
                            val add = minOf(room, share)
                            if (add > 0.01) {
                                resultWidths[i] += add
                                leftover -= add
                            }
                        }
                    }
                }
                val intWidths = IntArray(allEntries.size)
                var fitsOnFraction = true
                for (i in allEntries.indices) {
                    if (!entryResizable[i]) {
                        intWidths[i] = currentWidths[i].roundToInt()
                        continue
                    }
                    val snappedWidth = resolveWidgetFractionWidthAtMost(
                        maxWidthDp = resultWidths[i].toFloat(),
                        minWidthDp = minimumFinalWidths[i],
                        containerWidthDp = fractionContainerWidthDp.dp
                    )
                    if (snappedWidth == null) {
                        fitsOnFraction = false
                        break
                    }
                    intWidths[i] = snappedWidth
                }
                if (fitsOnFraction && intWidths.sum().toFloat() <= availableForWidths + 0.5f) {
                    finalTargetWidthsDp = intWidths.dropLast(1).map { it.toFloat() }
                    finalDraggedWidthDp = intWidths.last().toFloat()
                    for (i in targetEntries.indices) {
                        val newWidth = intWidths[i]
                        if (newWidth != currentWidths[i].roundToInt()) {
                            fittedWidths[targetEntries[i].widget.appWidgetId] = newWidth
                        }
                    }
                    val newDraggedWidth = intWidths.last()
                    if (newDraggedWidth != draggedWidthDp.roundToInt()) {
                        fittedWidths[draggedWidgetId] = newDraggedWidth
                    }
                }
            }
        }
        val rowFitsTogether = finalTargetWidthsDp.sum() + gapsDp + finalDraggedWidthDp <=
            availableWidthDp + 0.5f
        if (rowFitsTogether) {
            // Drop beside the specific widget under the finger, or into empty row space.
            val localX = pointerX - targetRowBounds.offsetX
            val targetWidthsPx = targetWidthsDp.map { it * density }
            var left = 0f
            var chosenIndex = 0
            var chosenCenter = 0f
            var nearestDistance = Float.MAX_VALUE
            for (i in targetEntries.indices) {
                val width = targetWidthsPx[i]
                val center = left + width / 2f
                val inside = localX >= left && localX <= left + width
                val distance = kotlin.math.abs(localX - center)
                if (inside) {
                    chosenIndex = i
                    chosenCenter = center
                    break
                }
                if (distance < nearestDistance) {
                    nearestDistance = distance
                    chosenIndex = i
                    chosenCenter = center
                }
                left += width + spacingPx
            }
            anchorWidgetId = targetEntries[chosenIndex].widget.appWidgetId
            insertAfter = localX >= chosenCenter
        } else {
            insertAfter = pointerY >= targetRowBounds.offsetY + targetRowBounds.height / 2f
            anchorWidgetId = if (insertAfter) {
                targetEntries.last().widget.appWidgetId
            } else {
                targetEntries.first().widget.appWidgetId
            }
            rowLineY = if (insertAfter) {
                targetRowBounds.offsetY + targetRowBounds.height + spacingPx / 2f
            } else {
                targetRowBounds.offsetY - spacingPx / 2f
            }
        }
    } else if (draggedRow.entries.size > 1 &&
        pointerY >= draggedRowBounds.offsetY &&
        pointerY <= draggedRowBounds.offsetY + draggedRowBounds.height
    ) {
        val widthsPx = draggedRow.entries.map { it.displayWidthDp.value * density }
        val localX = pointerX - draggedRowBounds.offsetX
        var left = 0f
        var targetEntry: WidgetLayoutEntry? = null
        var targetCenterX = 0f
        var nearestDistance = Float.MAX_VALUE
        for (i in draggedRow.entries.indices) {
            val entry = draggedRow.entries[i]
            val width = widthsPx[i]
            val centerX = left + width / 2f
            if (i != draggedEntryIndex) {
                val inside = localX >= left && localX <= left + width
                val distance = kotlin.math.abs(localX - centerX)
                if (inside || (targetEntry == null && distance < nearestDistance)) {
                    if (inside) {
                        targetEntry = entry
                        targetCenterX = centerX
                        break
                    }
                    if (distance < nearestDistance) {
                        nearestDistance = distance
                        targetEntry = entry
                        targetCenterX = centerX
                    }
                }
            }
            left += width + spacingPx
        }
        val target = targetEntry ?: return null
        anchorWidgetId = target.widget.appWidgetId
        insertAfter = localX >= targetCenterX
    } else {
        val otherRowBounds = visibleRows
            .filter { it.index != draggedRowIndex && it.index in rows.indices }
            .sortedBy { it.index }
        if (otherRowBounds.isEmpty()) return null
        val nextRow = otherRowBounds.firstOrNull { bounds ->
            pointerY < bounds.offsetY + bounds.height / 2f
        }
        if (nextRow != null) {
            anchorWidgetId = rows[nextRow.index].entries.first().widget.appWidgetId
            insertAfter = false
            rowLineY = nextRow.offsetY - spacingPx / 2f
        } else {
            val previousRow = otherRowBounds.last()
            anchorWidgetId = rows[previousRow.index].entries.last().widget.appWidgetId
            insertAfter = true
            rowLineY = previousRow.offsetY + previousRow.height + spacingPx / 2f
        }
    }

    val reordered = buildReorderedWidgets(
        widgets = widgets,
        draggedWidgetId = draggedWidgetId,
        anchorWidgetId = anchorWidgetId,
        insertAfter = insertAfter,
        fittedWidths = fittedWidths
    ) ?: return null
    return WidgetDropPlan(reorderedWidgets = reordered, rowLineY = rowLineY)
}

private fun widgetDropPointerInContainer(
    event: DragAndDropEvent,
    containerCoordinates: () -> LayoutCoordinates?
): Offset {
    val androidEvent = event.toAndroidDragEvent()
    val rootPosition = Offset(androidEvent.x, androidEvent.y)
    val container = containerCoordinates()
    val origin = if (container != null && container.isAttached) {
        container.localToRoot(Offset.Zero)
    } else {
        Offset.Zero
    }
    return Offset(rootPosition.x - origin.x, rootPosition.y - origin.y)
}

@Composable
private fun rememberWidgetDropTarget(
    interactionState: WidgetsInteractionState,
    rows: List<WidgetLayoutRow>,
    rowBoundsProvider: () -> List<RowBounds>,
    spacingPx: Float,
    density: Float,
    availableWidthDp: Float,
    fractionContainerWidthDp: Float,
    containerCoordinates: () -> LayoutCoordinates?,
    hostController: AppWidgetHostController,
    onReorderWidgets: (List<PlacedWidget>) -> Unit
): DragAndDropTarget {
    val rowsState = rememberUpdatedState(rows)
    val rowBoundsState = rememberUpdatedState(rowBoundsProvider)
    val spacingState = rememberUpdatedState(spacingPx)
    val densityState = rememberUpdatedState(density)
    val availableWidthState = rememberUpdatedState(availableWidthDp)
    val fractionContainerWidthState = rememberUpdatedState(fractionContainerWidthDp)
    val containerCoordinatesState = rememberUpdatedState(containerCoordinates)
    val onReorderState = rememberUpdatedState(onReorderWidgets)
    return remember(interactionState, hostController) {
        object : DragAndDropTarget {
            private fun resolvePlan(
                payload: WidgetDragPayload,
                pointer: Offset
            ): WidgetDropPlan? = computeWidgetDropPlan(
                widgets = interactionState.widgets,
                rows = rowsState.value,
                visibleRows = rowBoundsState.value(),
                draggedWidgetId = payload.widgetId,
                pointerX = pointer.x,
                pointerY = pointer.y,
                spacingPx = spacingState.value,
                density = densityState.value,
                availableWidthDp = availableWidthState.value,
                fractionContainerWidthDp = fractionContainerWidthState.value
            )

            private fun updateDropIndicator(event: DragAndDropEvent, payload: WidgetDragPayload) {
                val pointer = widgetDropPointerInContainer(
                    event,
                    containerCoordinatesState.value
                )
                interactionState.dragPointerInContainer = pointer
                interactionState.dropIndicatorLineY = resolvePlan(payload, pointer)?.rowLineY
            }

            override fun onStarted(event: DragAndDropEvent) {
                val payload = event.toAndroidDragEvent().localState as? WidgetDragPayload ?: return
                interactionState.activeDragWidgetId = payload.widgetId
                updateDropIndicator(event, payload)
            }

            override fun onEntered(event: DragAndDropEvent) {
                onMoved(event)
            }

            override fun onMoved(event: DragAndDropEvent) {
                val payload = event.toAndroidDragEvent().localState as? WidgetDragPayload ?: return
                if (interactionState.activeDragWidgetId == null) {
                    interactionState.activeDragWidgetId = payload.widgetId
                }
                updateDropIndicator(event, payload)
            }

            override fun onExited(event: DragAndDropEvent) {
                interactionState.dragPointerInContainer = null
                interactionState.dropIndicatorLineY = null
            }

            override fun onDrop(event: DragAndDropEvent): Boolean {
                val payload = event.toAndroidDragEvent().localState as? WidgetDragPayload
                    ?: return false
                val pointer = widgetDropPointerInContainer(
                    event,
                    containerCoordinatesState.value
                )
                interactionState.dragPointerInContainer = pointer
                val plan = resolvePlan(payload, pointer)
                val updated = plan?.reorderedWidgets ?: interactionState.widgets.toList()
                interactionState.clearActiveDrag()
                interactionState.widgets = updated
                onReorderState.value(updated)
                hostController.resetHostGestureState(payload.widgetId)
                return true
            }

            override fun onEnded(event: DragAndDropEvent) {
                val payload = event.toAndroidDragEvent().localState as? WidgetDragPayload
                interactionState.clearActiveDrag()
                payload?.let { hostController.resetHostGestureState(it.widgetId) }
            }
        }
    }
}

@Composable
private fun WidgetRowContent(
    row: WidgetLayoutRow,
    rowIndex: Int,
    interactionState: WidgetsInteractionState,
    shape: Shape,
    showFocusEffects: Boolean,
    focusEnabled: Boolean,
    firstItemFocusRequester: FocusRequester?,
    isGestureActive: Boolean,
    hostController: AppWidgetHostController,
    widgetContentSlot: (@Composable (PlacedWidget, WidgetSizingSpec) -> Unit)?,
    onNavigateUpToNav: (() -> Unit)?,
    onResizeWidget: (appWidgetId: Int, widthDp: Int?, heightDp: Int?) -> Unit,
    onConfigureWidget: (PlacedWidget) -> Unit,
    onRemoveWidget: (PlacedWidget) -> Unit,
    onWidgetPositioned: (Int, LayoutCoordinates) -> Unit,
    itemTagPrefix: String
) {
    row.entries.forEach { entry ->
        val widget = entry.widget
        val isMoveMode = interactionState.moveModeWidgetId == widget.appWidgetId
        val isDraggingActive = interactionState.activeDragWidgetId == widget.appWidgetId
        val canMove = interactionState.widgets.size > 1
        val menuEnabled = interactionState.activeDragWidgetId == null &&
            interactionState.moveModeWidgetId == null &&
            !entry.isResizing &&
            !isMoveMode &&
            !isDraggingActive &&
            interactionState.contextMenuWidgetId != widget.appWidgetId
        val dragSourceEnabled = isMoveMode || entry.isResizing
        WidgetTile(
            widget = widget,
            index = entry.index,
            sizing = entry.sizing,
            displayWidthDp = entry.displayWidthDp,
            displayHeightDp = entry.displayHeightDp,
            shape = shape,
            canResize = entry.canResize,
            canResizeWidth = entry.canResizeWidth,
            canResizeHeight = entry.canResizeHeight,
            canConfigure = entry.canConfigure,
            canMove = canMove,
            showFocusEffects = showFocusEffects,
            focusEnabled = focusEnabled,
            firstItemFocusRequester = firstItemFocusRequester,
            canNavigateUp = rowIndex == 0,
            isGestureActive = isGestureActive,
            isMoveMode = isMoveMode,
            isDraggingActive = isDraggingActive,
            isResizing = entry.isResizing,
            isMenuOpen = interactionState.contextMenuWidgetId == widget.appWidgetId,
            menuEnabled = menuEnabled,
            dragSourceEnabled = dragSourceEnabled,
            menuOffset = interactionState.contextMenuOffset,
            hostController = hostController,
            widgetContentSlot = widgetContentSlot,
            onNavigateUpToNav = onNavigateUpToNav,
            onOpenMenu = { pressOffset ->
                interactionState.contextMenuWidgetId = widget.appWidgetId
                interactionState.contextMenuOffset = pressOffset
            },
            onDismissMenu = {
                if (interactionState.contextMenuWidgetId == widget.appWidgetId) {
                    interactionState.closeContextMenu()
                }
            },
            onStartEdit = {
                interactionState.closeContextMenu()
                interactionState.clearEditState()
                if (entry.canResize) {
                    interactionState.startResize(
                        widgetId = widget.appWidgetId,
                        initialWidthDp = entry.sizing.targetWidthDp,
                        initialHeightDp = entry.sizing.targetHeightDp,
                        widthRange = entry.widthRange,
                        heightRange = entry.heightRange,
                        containerWidthDp = entry.containerWidthDp
                    )
                }
                if (canMove) {
                    interactionState.moveModeWidgetId = widget.appWidgetId
                }
            },
            onResizeWidthDelta = { deltaDp ->
                interactionState.applyResizeWidthDelta(
                    deltaDp,
                    entry.widthRange,
                    entry.containerWidthDp
                )
            },
            onResizeHeightDelta = { deltaDp ->
                interactionState.applyResizeHeightDelta(deltaDp, entry.heightRange)
            },
            onResizeCommit = {
                val (changedWidth, changedHeight) =
                    interactionState.commitResize(
                        entry.widthRange,
                        entry.heightRange,
                        entry.containerWidthDp
                    )
                onResizeWidget(
                    widget.appWidgetId,
                    changedWidth?.takeIf { entry.canResizeWidth } ?: widget.customWidthDp,
                    changedHeight?.takeIf { entry.canResizeHeight } ?: widget.customHeightDp
                )
            },
            onStyle = {
                interactionState.closeContextMenu()
                interactionState.styleDialogWidgetId = widget.appWidgetId
            },
            onConfigure = {
                interactionState.closeContextMenu()
                onConfigureWidget(widget)
            },
            onRemove = {
                interactionState.closeContextMenu()
                interactionState.clearEditState()
                if (interactionState.styleDialogWidgetId == widget.appWidgetId) {
                    interactionState.styleDialogWidgetId = null
                }
                onRemoveWidget(widget)
            },
            onWidgetPositioned = onWidgetPositioned,
            itemTag = "${itemTagPrefix}_${widget.appWidgetId}"
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun WidgetsPage(
    widgets: List<PlacedWidget>,
    showFocusEffects: Boolean,
    focusEnabled: Boolean = true,
    firstItemFocusRequester: FocusRequester? = null,
    onAddWidgetClick: () -> Unit,
    onResizeWidget: (appWidgetId: Int, widthDp: Int?, heightDp: Int?) -> Unit = { _, _, _ -> },
    onUpdateWidgetStyle: (appWidgetId: Int, widgetScale: Float, extendBackground: Boolean) -> Unit = { _, _, _ -> },
    onReorderWidgets: (List<PlacedWidget>) -> Unit = {},
    onConfigureWidget: ((PlacedWidget) -> Unit)? = null,
    onRemoveWidget: (PlacedWidget) -> Unit = {},
    onWidgetGestureActiveChange: (Boolean) -> Unit = {},
    onNavigateUpToNav: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    staggeredGridState: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
    // Height of the floating top bar. Added to the scroll content padding so the resting
    // layout stays below the bar while rows can still scroll behind it.
    topContentInset: Dp = 0.dp,
    capabilitiesProvider: ((PlacedWidget) -> WidgetCapabilities?)? = null,
    canConfigureProvider: ((PlacedWidget) -> Boolean)? = null,
    widgetContentSlot: (@Composable (PlacedWidget, WidgetSizingSpec) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val isTelevision = isTelevisionMode()
    val isLargeDevice = isLargeWidgetGridDevice(
        smallestScreenWidthDp = configuration.smallestScreenWidthDp,
        isTelevision = isTelevision
    )
    val widgetCornerRadius = remember(context, density.density) {
        resolveWidgetCornerRadius(context, density.density)
    }
    val widgetShape: Shape = remember(widgetCornerRadius) {
        RoundedCornerShape(widgetCornerRadius)
    }
    val hostController = remember(context) { AppWidgetHostController.get(context) }
    val resolvedCapabilitiesProvider: (PlacedWidget) -> WidgetCapabilities? =
        capabilitiesProvider ?: remember(hostController, density.density) {
            { widget ->
                hostController.getAppWidgetInfoSafe(widget.appWidgetId)?.let { info ->
                    WidgetCapabilities.fromProviderInfo(info, density.density)
                }
            }
        }

    val activity = remember(context) { context.findActivity() }
    val resolvedCanConfigureProvider: (PlacedWidget) -> Boolean =
        canConfigureProvider ?: remember(hostController) {
            { widget -> hostController.hasConfigureActivitySafe(widget.appWidgetId) }
        }
    val configureWidgetAction: (PlacedWidget) -> Unit = onConfigureWidget ?: {
        widget ->
        if (activity != null && hostController.hasConfigureActivitySafe(widget.appWidgetId)) {
            hostController.launchConfigureActivity(activity, widget.appWidgetId) { }
        }
    }

    val interactionState = remember { WidgetsInteractionState(widgets) }
    LaunchedEffect(widgets, interactionState.activeDragWidgetId) {
        if (interactionState.activeDragWidgetId == null) {
            interactionState.widgets = widgets
        }
    }

    val activeEditWidgetId =
        interactionState.activeResizeWidgetId ?: interactionState.moveModeWidgetId
    val dismissActiveEdit: () -> Unit = {
        val widgetId = interactionState.activeResizeWidgetId ?: interactionState.moveModeWidgetId
        interactionState.clearEditState()
        if (widgetId != null) {
            hostController.resetHostGestureState(widgetId)
        }
    }

    val isGestureActive = interactionState.isGestureActive
    LaunchedEffect(isGestureActive) {
        onWidgetGestureActiveChange(isGestureActive)
    }

    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var containerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val rowBoundsByKey = remember { mutableMapOf<String, RowBounds>() }
    val widgetBoundsById = remember { mutableStateMapOf<Int, Rect>() }
    val onWidgetPositioned: (Int, LayoutCoordinates) -> Unit = { widgetId, coordinates ->
        val container = containerCoords
        if (coordinates.isAttached && container != null && container.isAttached) {
            val topLeft = container.localPositionOf(coordinates, Offset.Zero)
            val rect = Rect(
                topLeft.x,
                topLeft.y,
                topLeft.x + coordinates.size.width.toFloat(),
                topLeft.y + coordinates.size.height.toFloat()
            )
            if (widgetBoundsById[widgetId] != rect) {
                widgetBoundsById[widgetId] = rect
            }
        }
    }

    BackHandler(enabled = isGestureActive) {
        dismissActiveEdit()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { containerCoords = it }
            .focusGroup()
            .focusProperties {
                exit = { direction ->
                    if (direction == FocusDirection.Left || direction == FocusDirection.Previous) {
                        FocusRequester.Cancel
                    } else {
                        FocusRequester.Default
                    }
                }
            }
            .testTag("widgets_page")
    ) {
        if (interactionState.widgets.isEmpty()) {
            EmptyWidgetsState(
                focusEnabled = focusEnabled,
                firstItemFocusRequester = firstItemFocusRequester,
                onAddWidgetClick = onAddWidgetClick,
                onNavigateUpToNav = onNavigateUpToNav,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topContentInset, bottom = navigationBarInset)
            )
            return@BoxWithConstraints
        }

        val horizontalPadding = 16.dp
        val availableWidth = (maxWidth - horizontalPadding * 2).coerceAtLeast(120.dp)
        val containerHeightPx = with(density) { maxHeight.toPx() }
        val topContentInsetPx = with(density) { topContentInset.toPx() }
        val autoScrollMarginPx = with(density) { 72.dp.toPx() }

        LaunchedEffect(interactionState.activeDragWidgetId, isLargeDevice) {
            if (interactionState.activeDragWidgetId == null) return@LaunchedEffect
            while (interactionState.activeDragWidgetId != null) {
                withFrameMillis { }
                if (interactionState.activeDragWidgetId == null) break
                val pointerY = interactionState.dragPointerInContainer?.y ?: continue
                val topEdge = topContentInsetPx + autoScrollMarginPx
                val bottomEdge = containerHeightPx - autoScrollMarginPx
                val delta = when {
                    pointerY < topEdge -> -((topEdge - pointerY) / 10f).coerceIn(2f, 14f)
                    pointerY > bottomEdge -> ((pointerY - bottomEdge) / 10f).coerceIn(2f, 14f)
                    else -> 0f
                }
                if (delta != 0f) {
                    if (!isLargeDevice) {
                        listState.scrollBy(delta)
                    } else {
                        staggeredGridState.scrollBy(delta)
                    }
                }
            }
        }

        if (!isLargeDevice) {
            val rows = buildWidgetLayoutRows(
                widgets = interactionState.widgets,
                interactionState = interactionState,
                capabilitiesProvider = resolvedCapabilitiesProvider,
                canConfigureProvider = resolvedCanConfigureProvider,
                isLargeDevice = false,
                availableWidth = availableWidth,
                columnWidth = availableWidth
            )
            val spacingPx = with(density) { WIDGET_GRID_SPACING.toPx() }
            val dropTarget = rememberWidgetDropTarget(
                interactionState = interactionState,
                rows = rows,
                rowBoundsProvider = { rowBoundsByKey.values.toList() },
                spacingPx = spacingPx,
                density = density.density,
                availableWidthDp = availableWidth.value,
                fractionContainerWidthDp = availableWidth.value,
                containerCoordinates = { containerCoords },
                hostController = hostController,
                onReorderWidgets = onReorderWidgets
            )

            LazyColumn(
                state = listState,
                userScrollEnabled = !isGestureActive,
                verticalArrangement = Arrangement.spacedBy(WIDGET_GRID_SPACING),
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 12.dp + topContentInset,
                    bottom = 36.dp + navigationBarInset
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .dragAndDropTarget(
                        shouldStartDragAndDrop = { event ->
                            event.toAndroidDragEvent().localState is WidgetDragPayload
                        },
                        target = dropTarget
                    )
                    .testTag("widgets_phone_list")
            ) {
                itemsIndexed(
                    items = rows,
                    key = { _, row -> row.key }
                ) { rowIndex, row ->
                    DisposableEffect(row.key) {
                        onDispose { rowBoundsByKey.remove(row.key) }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coordinates ->
                                val container = containerCoords
                                if (coordinates.isAttached && container != null && container.isAttached) {
                                    val topLeft = container.localPositionOf(coordinates, Offset.Zero)
                                    rowBoundsByKey[row.key] = RowBounds(
                                        index = rowIndex,
                                        offsetX = topLeft.x,
                                        offsetY = topLeft.y,
                                        height = coordinates.size.height.toFloat()
                                    )
                                }
                            },
                        horizontalArrangement = Arrangement.spacedBy(WIDGET_GRID_SPACING),
                        verticalAlignment = Alignment.Top
                    ) {
                        WidgetRowContent(
                            row = row,
                            rowIndex = rowIndex,
                            interactionState = interactionState,
                            shape = widgetShape,
                            showFocusEffects = showFocusEffects,
                            focusEnabled = focusEnabled,
                            firstItemFocusRequester = firstItemFocusRequester,
                            isGestureActive = isGestureActive,
                            hostController = hostController,
                            widgetContentSlot = widgetContentSlot,
                            onNavigateUpToNav = onNavigateUpToNav,
                            onResizeWidget = onResizeWidget,
                            onConfigureWidget = configureWidgetAction,
                            onRemoveWidget = onRemoveWidget,
                            onWidgetPositioned = onWidgetPositioned,
                            itemTagPrefix = "widget_phone_item"
                        )
                    }
                }

                item(key = "widgets_add_footer") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AddWidgetActionButton(
                            focusEnabled = focusEnabled,
                            onClick = onAddWidgetClick
                        )
                    }
                }
            }
        } else {
            val columns = resolveResponsiveWidgetGridColumns(availableWidth)
            val columnWidth = resolveMasonryColumnWidth(availableWidth, columns)
            val rows = buildWidgetLayoutRows(
                widgets = interactionState.widgets,
                interactionState = interactionState,
                capabilitiesProvider = resolvedCapabilitiesProvider,
                canConfigureProvider = resolvedCanConfigureProvider,
                isLargeDevice = true,
                availableWidth = availableWidth,
                columnWidth = columnWidth
            )
            val spacingPx = with(density) { WIDGET_GRID_SPACING.toPx() }
            val dropTarget = rememberWidgetDropTarget(
                interactionState = interactionState,
                rows = rows,
                rowBoundsProvider = { rowBoundsByKey.values.toList() },
                spacingPx = spacingPx,
                density = density.density,
                availableWidthDp = availableWidth.value,
                fractionContainerWidthDp = columnWidth.value,
                containerCoordinates = { containerCoords },
                hostController = hostController,
                onReorderWidgets = onReorderWidgets
            )

            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(columns),
                state = staggeredGridState,
                userScrollEnabled = !isGestureActive,
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 12.dp + topContentInset,
                    bottom = 36.dp + navigationBarInset
                ),
                verticalItemSpacing = WIDGET_GRID_SPACING,
                horizontalArrangement = Arrangement.spacedBy(WIDGET_GRID_SPACING),
                modifier = Modifier
                    .fillMaxSize()
                    .dragAndDropTarget(
                        shouldStartDragAndDrop = { event ->
                            event.toAndroidDragEvent().localState is WidgetDragPayload
                        },
                        target = dropTarget
                    )
                    .testTag("widgets_large_grid")
            ) {
                staggeredItemsIndexed(
                    items = rows,
                    key = { _, row -> row.key },
                    span = { _, _ -> StaggeredGridItemSpan.FullLine }
                ) { rowIndex, row ->
                    DisposableEffect(row.key) {
                        onDispose { rowBoundsByKey.remove(row.key) }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { coordinates ->
                                val container = containerCoords
                                if (coordinates.isAttached && container != null && container.isAttached) {
                                    val topLeft = container.localPositionOf(coordinates, Offset.Zero)
                                    rowBoundsByKey[row.key] = RowBounds(
                                        index = rowIndex,
                                        offsetX = topLeft.x,
                                        offsetY = topLeft.y,
                                        height = coordinates.size.height.toFloat()
                                    )
                                }
                            },
                        horizontalArrangement = Arrangement.spacedBy(WIDGET_GRID_SPACING),
                        verticalAlignment = Alignment.Top
                    ) {
                        WidgetRowContent(
                            row = row,
                            rowIndex = rowIndex,
                            interactionState = interactionState,
                            shape = widgetShape,
                            showFocusEffects = showFocusEffects,
                            focusEnabled = focusEnabled,
                            firstItemFocusRequester = firstItemFocusRequester,
                            isGestureActive = isGestureActive,
                            hostController = hostController,
                            widgetContentSlot = widgetContentSlot,
                            onNavigateUpToNav = onNavigateUpToNav,
                            onResizeWidget = onResizeWidget,
                            onConfigureWidget = configureWidgetAction,
                            onRemoveWidget = onRemoveWidget,
                            onWidgetPositioned = onWidgetPositioned,
                            itemTagPrefix = "widget_grid_square"
                        )
                    }
                }

                item(
                    key = "widgets_add_footer",
                    span = StaggeredGridItemSpan.FullLine
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AddWidgetActionButton(
                            focusEnabled = focusEnabled,
                            onClick = onAddWidgetClick
                        )
                    }
                }
            }
        }

        val dropLineY = interactionState.dropIndicatorLineY
        if (interactionState.activeDragWidgetId != null && dropLineY != null) {
            val lineOffsetY = with(density) {
                (dropLineY - WIDGET_RESIZE_OUTLINE_WIDTH.toPx() / 2f).toDp()
            }.coerceIn(0.dp, maxHeight - WIDGET_RESIZE_OUTLINE_WIDTH)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(y = lineOffsetY)
                    .padding(start = horizontalPadding, end = horizontalPadding)
                    .fillMaxWidth()
                    .height(WIDGET_RESIZE_OUTLINE_WIDTH)
                    .clip(RoundedCornerShape(WIDGET_RESIZE_OUTLINE_WIDTH / 2))
                    .background(MaterialTheme.colorScheme.primary)
                    .zIndex(18f)
                    .testTag("widget_drop_indicator")
            )
        }

        if (activeEditWidgetId != null && interactionState.activeDragWidgetId == null) {
            val bounds = widgetBoundsById[activeEditWidgetId]
            if (bounds != null) {
                val left = with(density) { bounds.left.toDp() }.coerceIn(0.dp, maxWidth)
                val top = with(density) { bounds.top.toDp() }.coerceIn(0.dp, maxHeight)
                val right = with(density) { bounds.right.toDp() }.coerceIn(left, maxWidth)
                val bottom = with(density) { bounds.bottom.toDp() }.coerceIn(top, maxHeight)
                val outsideModifier = Modifier
                    .zIndex(15f)
                    .pointerInput(activeEditWidgetId) {
                        detectTapGestures { dismissActiveEdit() }
                    }
                if (top > 0.dp) {
                    Box(
                        modifier = Modifier
                            .offset(0.dp, 0.dp)
                            .size(maxWidth, top)
                            .then(outsideModifier)
                    )
                }
                if (bottom < maxHeight) {
                    Box(
                        modifier = Modifier
                            .offset(0.dp, bottom)
                            .size(maxWidth, maxHeight - bottom)
                            .then(outsideModifier)
                    )
                }
                if (left > 0.dp) {
                    Box(
                        modifier = Modifier
                            .offset(0.dp, top)
                            .size(left, bottom - top)
                            .then(outsideModifier)
                    )
                }
                if (right < maxWidth) {
                    Box(
                        modifier = Modifier
                            .offset(right, top)
                            .size(maxWidth - right, bottom - top)
                            .then(outsideModifier)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = interactionState.activeDragWidgetId != null ||
                interactionState.activeResizeWidgetId != null ||
                interactionState.moveModeWidgetId != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topContentInset + 8.dp)
                .zIndex(20f)
        ) {
            WidgetMoveHint()
        }

        val styleWidget = interactionState.styleDialogWidgetId?.let { id ->
            interactionState.widgets.firstOrNull { it.appWidgetId == id }
        }
        if (styleWidget != null) {
            WidgetStyleDialog(
                widget = styleWidget,
                onDismiss = { interactionState.styleDialogWidgetId = null },
                onScaleChange = { scale ->
                    onUpdateWidgetStyle(styleWidget.appWidgetId, scale, styleWidget.extendBackground)
                },
                onExtendBackgroundChange = { enabled ->
                    onUpdateWidgetStyle(styleWidget.appWidgetId, styleWidget.widgetScale, enabled)
                },
                onReset = {
                    onUpdateWidgetStyle(styleWidget.appWidgetId, 1f, false)
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WidgetTile(
    widget: PlacedWidget,
    index: Int,
    sizing: WidgetSizingSpec,
    displayWidthDp: Dp,
    displayHeightDp: Dp,
    shape: Shape,
    canResize: Boolean,
    canResizeWidth: Boolean,
    canResizeHeight: Boolean,
    canConfigure: Boolean,
    canMove: Boolean,
    showFocusEffects: Boolean,
    focusEnabled: Boolean,
    firstItemFocusRequester: FocusRequester?,
    canNavigateUp: Boolean,
    isGestureActive: Boolean,
    isMoveMode: Boolean,
    isDraggingActive: Boolean,
    isResizing: Boolean,
    isMenuOpen: Boolean,
    menuEnabled: Boolean,
    dragSourceEnabled: Boolean,
    menuOffset: Offset,
    hostController: AppWidgetHostController,
    widgetContentSlot: (@Composable (PlacedWidget, WidgetSizingSpec) -> Unit)?,
    onNavigateUpToNav: (() -> Unit)?,
    onOpenMenu: (Offset) -> Unit,
    onDismissMenu: () -> Unit,
    onStartEdit: () -> Unit,
    onResizeWidthDelta: (Float) -> Unit,
    onResizeHeightDelta: (Float) -> Unit,
    onResizeCommit: () -> Unit,
    onStyle: () -> Unit,
    onConfigure: () -> Unit,
    onRemove: () -> Unit,
    onWidgetPositioned: (Int, LayoutCoordinates) -> Unit,
    itemTag: String
) {
    val interaction = remember { MutableInteractionSource() }
    val rawFocused by interaction.collectIsFocusedAsState()
    val isFocused = showFocusEffects && rawFocused
    var hostViewRef by remember { mutableStateOf<NexusAppWidgetHostView?>(null) }
    val displaySizing = remember(sizing, displayWidthDp, displayHeightDp) {
        sizing.copy(targetWidthDp = displayWidthDp, targetHeightDp = displayHeightDp)
    }
    val borderColor = MaterialTheme.colorScheme.primary
    val dragShadowColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val widgetScale = widget.widgetScale.coerceIn(0.5f, 1.5f)
    var detectedBackgroundColor by remember(widget.appWidgetId) { mutableStateOf<Int?>(null) }
    val containerColor = if (widget.extendBackground && detectedBackgroundColor != null) {
        Color(detectedBackgroundColor!!)
    } else {
        Color.Transparent
    }

    Box(
        modifier = Modifier
            .width(displayWidthDp)
            .height(displayHeightDp)
            .zIndex(if (isDraggingActive || isMoveMode || isResizing) 10f else 0f)
            .graphicsLayer {
                alpha = if (isDraggingActive) 0.55f else 1f
            }
            .then(
                if (menuEnabled) {
                    Modifier.widgetMenuLongPressGesture(
                        widgetId = widget.appWidgetId,
                        onCancelHostTouch = { hostViewRef?.cancelTouchTrackingForHostGesture() },
                        onLongPress = onOpenMenu
                    )
                } else {
                    Modifier
                }
            )
            .onGloballyPositioned { coordinates ->
                onWidgetPositioned(widget.appWidgetId, coordinates)
            }
            .testTag(itemTag)
    ) {
        Surface(
            shape = shape,
            tonalElevation = 0.dp,
            color = containerColor,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (index == 0 && firstItemFocusRequester != null) {
                        Modifier.focusRequester(firstItemFocusRequester)
                    } else {
                        Modifier
                    }
                )
                .focusable(enabled = focusEnabled, interactionSource = interaction)
                .then(
                    when {
                        isDraggingActive || isMoveMode || isResizing ->
                            Modifier.border(2.5.dp, borderColor, shape)
                        isFocused ->
                            Modifier.border(2.5.dp, borderColor, shape)
                        else -> Modifier
                    }
                )
                .onPreviewKeyEvent { keyEvent ->
                    if (canNavigateUp &&
                        !isGestureActive &&
                        onNavigateUpToNav != null &&
                        keyEvent.type == KeyEventType.KeyDown &&
                        keyEvent.key == Key.DirectionUp
                    ) {
                        onNavigateUpToNav()
                        true
                    } else {
                        false
                    }
                }
                .clip(shape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = widgetScale
                            scaleY = widgetScale
                        }
                        .testTag("widget_content_${widget.appWidgetId}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (widgetContentSlot != null) {
                        widgetContentSlot(widget, displaySizing)
                    } else {
                        DefaultHostedWidgetContent(
                            widget = widget,
                            sizing = displaySizing,
                            hostController = hostController,
                            extendBackground = widget.extendBackground,
                            onBackgroundColorDetected = { detectedBackgroundColor = it },
                            onHostViewReady = { hostViewRef = it }
                        )
                    }
                }
            }
        }

        if (dragSourceEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widgetDragSource(
                        widgetId = widget.appWidgetId,
                        canDrag = canMove,
                        borderColor = borderColor,
                        shadowFillColor = dragShadowColor,
                        onGestureDown = {
                            hostViewRef?.cancelTouchTrackingForHostGesture()
                        },
                        onTap = {
                            hostViewRef?.resetAfterHostGesture()
                        }
                    )
            )
        }

        if (isResizing && canResize) {
            WidgetResizeOverlay(
                shape = shape,
                appWidgetId = widget.appWidgetId,
                canResizeWidth = canResizeWidth,
                canResizeHeight = canResizeHeight,
                onResizeWidthDelta = onResizeWidthDelta,
                onResizeHeightDelta = onResizeHeightDelta,
                onResizeCommit = onResizeCommit
            )
        }

        WidgetTileContextMenu(
            expanded = isMenuOpen,
            appWidgetId = widget.appWidgetId,
            menuOffset = menuOffset,
            canConfigure = canConfigure,
            canResize = canResize,
            canMove = canMove,
            onDismiss = onDismissMenu,
            onStyle = onStyle,
            onConfigure = onConfigure,
            onEdit = onStartEdit,
            onRemove = onRemove
        )
    }
}

@Composable
private fun WidgetStyleDialog(
    widget: PlacedWidget,
    onDismiss: () -> Unit,
    onScaleChange: (Float) -> Unit,
    onExtendBackgroundChange: (Boolean) -> Unit,
    onReset: () -> Unit
) {
    val scale = widget.widgetScale.coerceIn(0.5f, 1.5f)
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("widget_style_dialog_${widget.appWidgetId}"),
        title = { Text("Style") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Scale", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${(scale * 100f).roundToInt()}%",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Slider(
                        value = scale,
                        onValueChange = { rawValue ->
                            val snapped = ((rawValue * 20f).roundToInt() / 20f)
                                .coerceIn(0.5f, 1.5f)
                            onScaleChange(snapped)
                        },
                        valueRange = 0.5f..1.5f,
                        steps = 19,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("widget_style_scale_slider_${widget.appWidgetId}")
                    )
                    Text(
                        text = "Shrink or enlarge the widget inside its space. Values above 100% crop edges.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("Extend background", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Fill the container with the widget's detected background color.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = widget.extendBackground,
                        onCheckedChange = onExtendBackgroundChange,
                        modifier = Modifier.testTag("widget_style_extend_background_${widget.appWidgetId}")
                    )
                }
                TextButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("widget_style_reset_${widget.appWidgetId}")
                ) {
                    Text("Reset")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("widget_style_done_${widget.appWidgetId}")
            ) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun WidgetTileContextMenu(
    expanded: Boolean,
    appWidgetId: Int,
    menuOffset: Offset,
    canConfigure: Boolean,
    canResize: Boolean,
    canMove: Boolean,
    onDismiss: () -> Unit,
    onStyle: () -> Unit,
    onConfigure: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onRemove: () -> Unit
) {
    val density = LocalDensity.current
    val offset = with(density) {
        DpOffset(menuOffset.x.toDp(), menuOffset.y.toDp())
    }
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        offset = offset,
        modifier = Modifier.testTag("widget_context_menu_$appWidgetId")
    ) {
        if (canConfigure) {
            DropdownMenuItem(
                text = { Text("Configure") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = null)
                },
                onClick = onConfigure,
                modifier = Modifier.testTag("widget_action_configure_$appWidgetId")
            )
        }
        DropdownMenuItem(
            text = { Text("Style") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Palette, contentDescription = null)
            },
            onClick = onStyle,
            modifier = Modifier.testTag("widget_action_style_$appWidgetId")
        )
        if ((canResize || canMove) && onEdit != null) {
            val editLabel = when {
                canResize && canMove -> "Resize or move"
                canResize -> "Resize"
                else -> "Move"
            }
            DropdownMenuItem(
                text = { Text(editLabel) },
                leadingIcon = {
                    Icon(
                        imageVector = if (canResize) Icons.Default.OpenInFull else Icons.Default.OpenWith,
                        contentDescription = null
                    )
                },
                onClick = onEdit,
                modifier = Modifier.testTag("widget_action_resize_move_$appWidgetId")
            )
        }
        DropdownMenuItem(
            text = { Text("Remove", color = MaterialTheme.colorScheme.error) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            onClick = onRemove,
            modifier = Modifier.testTag("widget_action_remove_$appWidgetId")
        )
    }
}

@Composable
private fun Modifier.widgetMenuLongPressGesture(
    widgetId: Int,
    onCancelHostTouch: () -> Unit,
    onLongPress: (Offset) -> Unit
): Modifier {
    val haptic = LocalHapticFeedback.current
    val currentOnCancelHostTouch by rememberUpdatedState(onCancelHostTouch)
    val currentOnLongPress by rememberUpdatedState(onLongPress)

    return this.pointerInput(widgetId) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val pointerId = down.id
            val downPos = down.position
            val startUptime = down.uptimeMillis
            val timeoutMs = viewConfiguration.longPressTimeoutMillis.coerceAtLeast(1L)
            val slop = (viewConfiguration.touchSlop * 0.6f).coerceAtLeast(1f)
            val slopSq = slop * slop

            var holdActivated = false
            var aborted = false
            var remainingMs = timeoutMs

            while (remainingMs > 0L && !aborted) {
                val eventResult = withTimeoutOrNull(remainingMs) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val pressedCount = event.changes.count { it.pressed }
                    if (pressedCount > 1) {
                        aborted = true
                    } else {
                        val tracked = event.changes.firstOrNull { it.id == pointerId }
                        if (tracked == null || !tracked.pressed) {
                            aborted = true
                        } else {
                            val delta = tracked.position - downPos
                            if (delta.x * delta.x + delta.y * delta.y > slopSq) {
                                aborted = true
                            } else {
                                val elapsed = (tracked.uptimeMillis - startUptime).coerceAtLeast(0L)
                                remainingMs = (timeoutMs - elapsed).coerceAtLeast(0L)
                                if (remainingMs == 0L) {
                                    holdActivated = true
                                }
                            }
                        }
                    }
                    Unit
                }
                if (eventResult == null) {
                    holdActivated = true
                    break
                }
            }

            if (!holdActivated) return@awaitEachGesture

            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            currentOnCancelHostTouch()
            currentOnLongPress(downPos)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Modifier.widgetDragSource(
    widgetId: Int,
    canDrag: Boolean,
    borderColor: Color,
    shadowFillColor: Color,
    onGestureDown: () -> Unit,
    onTap: () -> Unit
): Modifier {
    val currentOnGestureDown by rememberUpdatedState(onGestureDown)
    val currentOnTap by rememberUpdatedState(onTap)
    val currentCanDrag by rememberUpdatedState(canDrag)
    val shadowColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.22f)
    val shadowStroke = borderColor.copy(alpha = 0.95f)
    return this.dragAndDropSource(
        drawDragDecoration = {
            val radius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
            drawRoundRect(
                color = shadowFillColor,
                cornerRadius = radius,
                alpha = 0.92f
            )
            drawRoundRect(
                color = shadowColor,
                cornerRadius = radius,
                alpha = 0.35f,
                style = Stroke(width = 8.dp.toPx())
            )
            drawRoundRect(
                color = shadowStroke,
                cornerRadius = radius,
                style = Stroke(width = 3.dp.toPx())
            )
        }
    ) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            down.consume()
            currentOnGestureDown()
            val pointerId = down.id
            val slop = viewConfiguration.touchSlop.coerceAtLeast(1f)
            var dragStarted = false
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                if (!change.pressed) break
                val delta = change.position - down.position
                if (currentCanDrag && delta.getDistance() > slop) {
                    change.consume()
                    dragStarted = true
                    startTransfer(
                        DragAndDropTransferData(
                            clipData = ClipData.newPlainText("widget", widgetId.toString()),
                            localState = WidgetDragPayload(widgetId)
                        )
                    )
                    break
                }
            }
            if (!dragStarted) {
                currentOnTap()
            }
        }
    }
}

@Composable
private fun WidgetResizeOverlay(
    shape: Shape,
    appWidgetId: Int,
    canResizeWidth: Boolean,
    canResizeHeight: Boolean,
    onResizeWidthDelta: (Float) -> Unit,
    onResizeHeightDelta: (Float) -> Unit,
    onResizeCommit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("widget_resize_overlay_$appWidgetId")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(WIDGET_RESIZE_OUTLINE_WIDTH, MaterialTheme.colorScheme.primary, shape)
                .testTag("widget_resize_outline_$appWidgetId")
        )
        if (canResizeHeight) {
            WidgetResizeHandle(
                edge = WidgetResizeEdge.Top,
                appWidgetId = appWidgetId,
                onDragDelta = onResizeHeightDelta,
                onDragEnd = onResizeCommit,
                onDragCancel = onResizeCommit,
                modifier = Modifier.align(Alignment.TopCenter)
            )
            WidgetResizeHandle(
                edge = WidgetResizeEdge.Bottom,
                appWidgetId = appWidgetId,
                onDragDelta = onResizeHeightDelta,
                onDragEnd = onResizeCommit,
                onDragCancel = onResizeCommit,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
        if (canResizeWidth) {
            WidgetResizeHandle(
                edge = WidgetResizeEdge.Start,
                appWidgetId = appWidgetId,
                onDragDelta = onResizeWidthDelta,
                onDragEnd = onResizeCommit,
                onDragCancel = onResizeCommit,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            WidgetResizeHandle(
                edge = WidgetResizeEdge.End,
                appWidgetId = appWidgetId,
                onDragDelta = onResizeWidthDelta,
                onDragEnd = onResizeCommit,
                onDragCancel = onResizeCommit,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
private fun WidgetResizeHandle(
    edge: WidgetResizeEdge,
    appWidgetId: Int,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val haptic = LocalHapticFeedback.current
    val currentOnDragDelta by rememberUpdatedState(onDragDelta)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)
    val dotOffset = when (edge) {
        WidgetResizeEdge.Top -> DpOffset(0.dp, -WIDGET_RESIZE_HANDLE_OFFSET)
        WidgetResizeEdge.Bottom -> DpOffset(0.dp, WIDGET_RESIZE_HANDLE_OFFSET)
        WidgetResizeEdge.Start -> DpOffset(-WIDGET_RESIZE_HANDLE_OFFSET, 0.dp)
        WidgetResizeEdge.End -> DpOffset(WIDGET_RESIZE_HANDLE_OFFSET, 0.dp)
    }

    Box(
        modifier = modifier
            .size(WIDGET_RESIZE_HANDLE_TOUCH_SIZE)
            .pointerInput(edge, appWidgetId) {
                detectDragGestures(
                    onDragStart = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onDragEnd = { currentOnDragEnd() },
                    onDragCancel = { currentOnDragCancel() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val deltaDp = when (edge) {
                            WidgetResizeEdge.Top -> -dragAmount.y
                            WidgetResizeEdge.Bottom -> dragAmount.y
                            WidgetResizeEdge.Start -> -dragAmount.x
                            WidgetResizeEdge.End -> dragAmount.x
                        } / density.coerceAtLeast(1f)
                        currentOnDragDelta(deltaDp)
                    }
                )
            }
            .testTag("widget_resize_handle_${edge.tag}_$appWidgetId"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shadowElevation = 6.dp,
            modifier = Modifier
                .offset(x = dotOffset.x, y = dotOffset.y)
                .size(WIDGET_RESIZE_DOT_SIZE)
        ) {}
    }
}

@Composable
private fun WidgetMoveHint(
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        tonalElevation = 6.dp,
        modifier = modifier.testTag("widget_move_hint")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.OpenWith,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Drag to move or resize · Tap outside to finish",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DefaultHostedWidgetContent(
    widget: PlacedWidget,
    sizing: WidgetSizingSpec,
    hostController: AppWidgetHostController,
    extendBackground: Boolean = false,
    onBackgroundColorDetected: (Int?) -> Unit = {},
    onHostViewReady: (NexusAppWidgetHostView?) -> Unit
) {
    val providerInfo = remember(widget.appWidgetId, hostController) {
        hostController.getAppWidgetInfoSafe(widget.appWidgetId)
    }
    val widthDpInt = sizing.targetWidthDp.value.roundToInt().coerceAtLeast(48)
    val heightDpInt = sizing.targetHeightDp.value.roundToInt().coerceAtLeast(48)
    var hostView by remember { mutableStateOf<NexusAppWidgetHostView?>(null) }
    val latestBackgroundCallback by rememberUpdatedState(onBackgroundColorDetected)

    DisposableEffect(hostView, extendBackground) {
        val view = hostView
        if (view != null && extendBackground) {
            var disposed = false
            fun detectColor() {
                if (disposed) return
                val color = detectWidgetBackgroundColor(view)
                latestBackgroundCallback(color)
            }
            view.onWidgetContentChanged = {
                view.post { detectColor() }
            }
            view.post { detectColor() }
            onDispose {
                disposed = true
                if (view.onWidgetContentChanged != null) {
                    view.onWidgetContentChanged = null
                }
            }
        } else {
            onDispose { }
        }
    }

    if (providerInfo != null) {
        AndroidView(
            factory = { viewContext ->
                (hostController.createAndSizeHostView(
                    context = viewContext,
                    appWidgetId = widget.appWidgetId,
                    info = providerInfo,
                    widthDp = widthDpInt,
                    heightDp = heightDpInt
                ) ?: NexusAppWidgetHostView(viewContext)).also { createdView ->
                    val createdHost = createdView as? NexusAppWidgetHostView
                    hostView = createdHost
                    onHostViewReady(createdHost)
                }
            },
            update = { view ->
                val updatedHost = view as? NexusAppWidgetHostView
                hostView = updatedHost
                onHostViewReady(updatedHost)
                hostController.updateWidgetViewSize(view, widthDpInt, heightDpInt)
            },
            modifier = Modifier.fillMaxSize()
        )
    } else {
        LaunchedEffect(extendBackground) {
            latestBackgroundCallback(null)
        }
        onHostViewReady(null)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = WidgetsTabIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = widget.label.ifBlank { "Widget" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Widget unavailable — hold and choose Remove",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AddWidgetActionButton(
    focusEnabled: Boolean,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        shape = CircleShape,
        modifier = Modifier
            .height(48.dp)
            .focusProperties { canFocus = focusEnabled }
            .testTag("widgets_add_button")
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Add Widget", fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EmptyWidgetsState(
    focusEnabled: Boolean,
    firstItemFocusRequester: FocusRequester?,
    onAddWidgetClick: () -> Unit,
    onNavigateUpToNav: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(NexusShape.card)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = WidgetsTabIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Widgets",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Pin app widgets here for quick at-a-glance info.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onAddWidgetClick,
            shape = CircleShape,
            modifier = Modifier
                .height(48.dp)
                .then(
                    if (firstItemFocusRequester != null) {
                        Modifier.focusRequester(firstItemFocusRequester)
                    } else {
                        Modifier
                    }
                )
                .focusProperties { canFocus = focusEnabled }
                .onPreviewKeyEvent { keyEvent ->
                    if (onNavigateUpToNav != null &&
                        keyEvent.type == KeyEventType.KeyDown &&
                        keyEvent.key == Key.DirectionUp
                    ) {
                        onNavigateUpToNav()
                        true
                    } else {
                        false
                    }
                }
                .testTag("widgets_add_button")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Widget", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun WidgetPickerModal(
    onWidgetSelected: (PlacedWidget) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val hostController = remember(context) { AppWidgetHostController.get(context) }
    val pm = remember(context) { context.packageManager }
    var searchQuery by remember { mutableStateOf("") }
    var collapsedAppPackages by remember { mutableStateOf(setOf<String>()) }
    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotBlank()) {
            collapsedAppPackages = emptySet()
        }
    }

    var pendingBindWidgetId by remember { mutableStateOf<Int?>(null) }
    var pendingBindProvider by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }

    fun finishBinding(widgetId: Int, info: AppWidgetProviderInfo) {
        val label = runCatching { info.loadLabel(pm).toString() }.getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: info.provider.shortClassName.orEmpty().removePrefix(".")
        val placed = PlacedWidget(
            appWidgetId = widgetId,
            providerPackage = info.provider.packageName.orEmpty(),
            providerClass = info.provider.className.orEmpty(),
            label = label
        )
        if (hostController.requiresConfiguration(info) && activity != null) {
            val launched = hostController.launchConfigureActivity(activity, widgetId) { accepted ->
                if (accepted) {
                    onWidgetSelected(placed)
                    onDismiss()
                } else {
                    hostController.deleteAppWidgetIdSafe(widgetId)
                }
            }
            if (!launched) {
                hostController.deleteAppWidgetIdSafe(widgetId)
            }
        } else {
            onWidgetSelected(placed)
            onDismiss()
        }
    }

    val bindLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val widgetId = pendingBindWidgetId
        val provider = pendingBindProvider
        pendingBindWidgetId = null
        pendingBindProvider = null
        if (widgetId == null || provider == null) return@rememberLauncherForActivityResult
        if (result.resultCode == Activity.RESULT_OK) {
            finishBinding(widgetId, provider)
        } else {
            hostController.deleteAppWidgetIdSafe(widgetId)
        }
    }

    fun selectProvider(info: AppWidgetProviderInfo) {
        val widgetId = hostController.allocateAppWidgetIdSafe() ?: return
        if (hostController.bindAppWidgetIdIfAllowedSafe(widgetId, info)) {
            finishBinding(widgetId, info)
        } else {
            pendingBindWidgetId = widgetId
            pendingBindProvider = info
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, info.profile)
            }
            val started = runCatching {
                bindLauncher.launch(bindIntent)
                true
            }.getOrDefault(false)
            if (!started) {
                pendingBindWidgetId = null
                pendingBindProvider = null
                hostController.deleteAppWidgetIdSafe(widgetId)
            }
        }
    }

    val providers = remember(hostController, pm, context) {
        hostController.installedProvidersSafe().map { info ->
            val providerPackage = info.provider.packageName.orEmpty()
            val widgetLabel = runCatching { info.loadLabel(pm).toString() }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: info.provider.shortClassName.orEmpty().removePrefix(".")
            val appLabel = runCatching {
                val appInfo = pm.getApplicationInfo(providerPackage, 0)
                pm.getApplicationLabel(appInfo).toString()
            }.getOrNull().orEmpty()
            val description = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                runCatching { info.loadDescription(context)?.toString()?.trim() }
                    .getOrNull()
                    ?.takeIf { it.isNotEmpty() }
            } else {
                null
            }
            WidgetProviderEntry(
                info = info,
                widgetLabel = widgetLabel,
                appLabel = appLabel.ifBlank { providerPackage },
                appPackage = providerPackage,
                description = description
            )
        }
    }

    val groups = remember(providers) {
        providers
            .groupBy { it.appPackage }
            .map { (packageName, entries) ->
                WidgetAppGroup(
                    appPackage = packageName,
                    appLabel = entries.first().appLabel,
                    widgets = entries.sortedBy { it.widgetLabel.lowercase() }
                )
            }
            .sortedWith(
                compareBy<WidgetAppGroup> { it.appLabel.lowercase() }
                    .thenBy { it.appPackage }
            )
    }

    val filteredGroups = remember(groups, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            groups
        } else {
            groups.mapNotNull { group ->
                val appMatches = group.appLabel.contains(q, ignoreCase = true) ||
                    group.appPackage.contains(q, ignoreCase = true)
                val matchingWidgets = if (appMatches) {
                    group.widgets
                } else {
                    group.widgets.filter { it.widgetLabel.contains(q, ignoreCase = true) }
                }
                if (matchingWidgets.isEmpty()) null else group.copy(widgets = matchingWidgets)
            }
        }
    }

    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("widget_picker_modal"),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .symmetricSafeDrawingCutoutPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("widget_picker_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Widgets",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                NexusSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search widgets or apps...",
                    testTag = "widget_picker_search",
                    trailing = if (searchQuery.isNotEmpty()) {
                        {
                            NexusClearSearchButton(
                                onClear = { searchQuery = "" }
                            )
                        }
                    } else {
                        null
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (filteredGroups.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = WidgetsTabIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (groups.isEmpty()) "No app widgets available"
                                else "No widgets matching \"$searchQuery\"",
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(top = 4.dp, bottom = bottomPadding),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("widget_picker_list")
                    ) {
                        itemsIndexed(
                            items = filteredGroups,
                            key = { _, group -> group.appPackage }
                        ) { _, group ->
                            val isExpanded = group.appPackage !in collapsedAppPackages
                            WidgetAppGroupCard(
                                group = group,
                                expanded = isExpanded,
                                onToggleExpanded = {
                                    collapsedAppPackages = if (group.appPackage in collapsedAppPackages) {
                                        collapsedAppPackages - group.appPackage
                                    } else {
                                        collapsedAppPackages + group.appPackage
                                    }
                                },
                                onSelectWidget = { entry -> selectProvider(entry.info) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class WidgetProviderEntry(
    val info: AppWidgetProviderInfo,
    val widgetLabel: String,
    val appLabel: String,
    val appPackage: String,
    val description: String?
)

private data class WidgetAppGroup(
    val appPackage: String,
    val appLabel: String,
    val widgets: List<WidgetProviderEntry>
)

@Composable
private fun WidgetAppGroupCard(
    group: WidgetAppGroup,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSelectWidget: (WidgetProviderEntry) -> Unit
) {
    val appIcon = rememberAppIconBitmap(group.appPackage)
    Card(
        shape = NexusShape.card,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("widget_app_group_${group.appPackage}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onToggleExpanded)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("widget_app_group_header_${group.appPackage}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconBadge(
                    bitmap = appIcon,
                    fallbackLetter = group.appLabel.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    size = 44.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.appLabel,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${group.widgets.size} ${if (group.widgets.size == 1) "widget" else "widgets"}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) {
                                "Collapse ${group.appLabel} widgets"
                            } else {
                                "Expand ${group.appLabel} widgets"
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    group.widgets.forEach { entry ->
                        WidgetProviderPreviewCard(
                            entry = entry,
                            appIcon = appIcon,
                            onClick = { onSelectWidget(entry) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIconBadge(
    bitmap: ImageBitmap?,
    fallbackLetter: String,
    size: Dp
) {
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
        )
    } else {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(size)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = fallbackLetter,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WidgetProviderPreviewCard(
    entry: WidgetProviderEntry,
    appIcon: ImageBitmap?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val sizeLabel = remember(entry.info, density.density) {
        widgetSizeLabel(entry.info, density.density)
    }
    val aspectRatio = remember(entry.info, density.density) {
        widgetPreviewAspectRatio(entry.info, density.density)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(NexusShape.card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp)
            .testTag("widget_provider_${entry.info.provider.packageName}_${entry.info.provider.className}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            val previewHeight = (maxWidth / aspectRatio).coerceIn(96.dp, 216.dp)
            val previewWidth = (previewHeight * aspectRatio).coerceAtMost(maxWidth)
            val previewWidthPx = with(density) { previewWidth.roundToPx() }.coerceIn(64, 1024)
            val previewHeightPx = with(density) { previewHeight.roundToPx() }.coerceIn(64, 1024)
            val previewLayoutKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                entry.info.previewLayout
            } else {
                0
            }
            val previewBitmap = remember(
                entry.info.provider,
                previewLayoutKey,
                entry.info.previewImage,
                entry.info.initialLayout,
                previewWidthPx,
                previewHeightPx,
                context
            ) {
                runCatching {
                    renderWidgetPreviewBitmap(context, entry.info, previewWidthPx, previewHeightPx)
                }.getOrNull()
            }
            Box(
                modifier = Modifier
                    .width(previewWidth)
                    .height(previewHeight)
                    .clip(NexusShape.control)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .testTag("widget_preview_${entry.info.provider.packageName}_${entry.info.provider.className}"),
                contentAlignment = Alignment.Center
            ) {
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap,
                        contentDescription = "${entry.widgetLabel} preview",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    WidgetFallbackPreview(
                        entry = entry,
                        appIcon = appIcon
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = entry.widgetLabel,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = sizeLabel,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        entry.description?.takeIf { it.isNotBlank() }?.let { descriptionText ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = descriptionText,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

@Composable
private fun WidgetFallbackPreview(
    entry: WidgetProviderEntry,
    appIcon: ImageBitmap?
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(colorScheme.primaryContainer, colorScheme.tertiaryContainer)
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AppIconBadge(
                bitmap = appIcon,
                fallbackLetter = entry.appLabel.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                size = 40.dp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = entry.widgetLabel,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun rememberAppIconBitmap(packageName: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(packageName, context) {
        runCatching {
            context.packageManager.getApplicationIcon(packageName)
                .toBitmap(96, 96, Bitmap.Config.ARGB_8888)
                .asImageBitmap()
        }.getOrNull()
    }
}

private fun widgetSizeLabel(info: AppWidgetProviderInfo, density: Float): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        info.targetCellWidth > 0 &&
        info.targetCellHeight > 0
    ) {
        "${info.targetCellWidth} × ${info.targetCellHeight}"
    } else {
        val safeDensity = density.coerceAtLeast(1f)
        val wDp = (info.minWidth / safeDensity).roundToInt().coerceAtLeast(48)
        val hDp = (info.minHeight / safeDensity).roundToInt().coerceAtLeast(48)
        "${wDp}dp × ${hDp}dp"
    }

private fun widgetPreviewAspectRatio(info: AppWidgetProviderInfo, density: Float): Float =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        info.targetCellWidth > 0 &&
        info.targetCellHeight > 0
    ) {
        (info.targetCellWidth.toFloat() / info.targetCellHeight).coerceIn(0.75f, 2.2f)
    } else {
        val safeDensity = density.coerceAtLeast(1f)
        val w = (info.minWidth / safeDensity).coerceAtLeast(48f)
        val h = (info.minHeight / safeDensity).coerceAtLeast(48f)
        (w / h).coerceIn(0.75f, 2.2f)
    }

private fun renderWidgetPreviewBitmap(
    context: Context,
    info: AppWidgetProviderInfo,
    widthPx: Int,
    heightPx: Int
): ImageBitmap? {
    val width = widthPx.coerceIn(64, 1024)
    val height = heightPx.coerceIn(64, 1024)

    if (Build.VERSION.SDK_INT >= 35) {
        val generatedPreview = runCatching {
            AppWidgetManager.getInstance(context).getWidgetPreview(
                info.provider,
                null,
                AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN
            )
        }.getOrNull()
        if (generatedPreview != null) {
            renderRemoteViewsPreview(context, generatedPreview, width, height)?.let { return it }
        }
    }

    val previewLayout = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) info.previewLayout else 0
    if (previewLayout != 0) {
        renderRemoteViewsLayoutPreview(
            context = context,
            packageName = info.provider.packageName,
            layoutRes = previewLayout,
            width = width,
            height = height
        )?.let { return it }
        renderPackageLayoutPreview(
            context = context,
            packageName = info.provider.packageName,
            layoutRes = previewLayout,
            width = width,
            height = height
        )?.let { return it }
    }

    val previewImage = runCatching { info.loadPreviewImage(context, 0) }.getOrNull()
    if (previewImage != null) {
        renderDrawablePreview(previewImage, width, height)?.let { return it }
    }

    if (info.initialLayout != 0) {
        renderRemoteViewsLayoutPreview(
            context = context,
            packageName = info.provider.packageName,
            layoutRes = info.initialLayout,
            width = width,
            height = height
        )?.let { return it }
    }

    return null
}

private fun renderRemoteViewsLayoutPreview(
    context: Context,
    packageName: String,
    layoutRes: Int,
    width: Int,
    height: Int
): ImageBitmap? = runCatching {
    val remoteViews = RemoteViews(packageName, layoutRes)
    renderRemoteViewsPreview(context, remoteViews, width, height)
}.getOrNull()

private fun renderRemoteViewsPreview(
    context: Context,
    remoteViews: RemoteViews,
    width: Int,
    height: Int
): ImageBitmap? = runCatching {
    val parent = FrameLayout(context)
    val view = remoteViews.apply(context, parent)
    if (view.parent == null) {
        parent.addView(
            view,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }
    renderViewToBitmap(parent, width, height)
}.getOrNull()

private fun renderPackageLayoutPreview(
    context: Context,
    packageName: String,
    layoutRes: Int,
    width: Int,
    height: Int
): ImageBitmap? = runCatching {
    val packageContext = context.createPackageContext(
        packageName,
        Context.CONTEXT_IGNORE_SECURITY
    )
    val themedContext = ContextThemeWrapper(packageContext, android.R.style.Theme_DeviceDefault)
    val root = LayoutInflater.from(themedContext).inflate(layoutRes, null)
    val parent = FrameLayout(context).apply {
        addView(
            root,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }
    renderViewToBitmap(parent, width, height)
}.getOrNull()

private fun renderViewToBitmap(view: View, width: Int, height: Int): ImageBitmap? = runCatching {
    view.measure(
        View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
    )
    view.layout(0, 0, width, height)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    view.draw(canvas)
    bitmap.asImageBitmap()
}.getOrNull()

private fun renderDrawablePreview(drawable: Drawable, width: Int, height: Int): ImageBitmap? =
    runCatching {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val intrinsicWidth = drawable.intrinsicWidth.takeIf { it > 0 } ?: width
        val intrinsicHeight = drawable.intrinsicHeight.takeIf { it > 0 } ?: height
        val scale = minOf(width.toFloat() / intrinsicWidth, height.toFloat() / intrinsicHeight)
        val drawWidth = (intrinsicWidth * scale).roundToInt().coerceAtLeast(1)
        val drawHeight = (intrinsicHeight * scale).roundToInt().coerceAtLeast(1)
        val left = (width - drawWidth) / 2
        val top = (height - drawHeight) / 2
        drawable.setBounds(left, top, left + drawWidth, top + drawHeight)
        drawable.draw(canvas)
        bitmap.asImageBitmap()
    }.getOrNull()
