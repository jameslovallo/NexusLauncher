package com.example.ui.components

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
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
import com.example.data.service.resolveMasonryColumnWidth
import com.example.data.service.resolveMasonryWidgetSize
import com.example.data.service.resolvePhoneWidgetSize
import com.example.data.service.resolveResponsiveWidgetGridColumns
import com.example.data.service.resolveWidgetHorizontalResizeRange
import com.example.data.service.resolveWidgetVerticalResizeRange
import com.example.data.service.snapWidgetSizeToStepDp
import com.example.ui.theme.NexusShape
import kotlin.math.roundToInt

private val DEFAULT_WIDGET_CARD_CORNER_RADIUS = 28.dp
private val WIDGET_RESIZE_OUTLINE_WIDTH = 4.dp
private val WIDGET_RESIZE_DOT_SIZE = 14.dp
private val WIDGET_RESIZE_HANDLE_TOUCH_SIZE = 36.dp
private val WIDGET_RESIZE_HANDLE_OFFSET = 18.dp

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
 * UI state for one drag or resize gesture. Kept in one holder so the list, masonry grid,
 * remove target and gesture modifier all read and update the same values.
 */
@Stable
private class WidgetsInteractionState(initialWidgets: List<PlacedWidget>) {
    var widgets by mutableStateOf(initialWidgets)
    var draggingWidgetId by mutableStateOf<Int?>(null)
    var dragOffsetX by mutableFloatStateOf(0f)
    var dragOffsetY by mutableFloatStateOf(0f)
    var dragPointerInContainer by mutableStateOf<Offset?>(null)
    var contextMenuWidgetId by mutableStateOf<Int?>(null)
    var contextMenuOffset by mutableStateOf(Offset.Zero)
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
        get() = draggingWidgetId != null || activeResizeWidgetId != null

    fun clearDragState() {
        draggingWidgetId = null
        dragOffsetX = 0f
        dragOffsetY = 0f
        dragPointerInContainer = null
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
        heightRange: ClosedRange<Dp>
    ) {
        activeResizeWidgetId = widgetId
        resizeStartWidthDp = initialWidthDp.value
        resizeStartHeightDp = initialHeightDp.value
        resizeRawWidthDp = initialWidthDp.value
        resizeRawHeightDp = initialHeightDp.value
        resizeSnappedWidthDp = snapWidgetSizeToStepDp(
            rawSizeDp = initialWidthDp.value,
            range = widthRange,
            anchorDp = initialWidthDp.value
        )
        resizeSnappedHeightDp = snapWidgetSizeToStepDp(
            rawSizeDp = initialHeightDp.value,
            range = heightRange,
            anchorDp = initialHeightDp.value
        )
        resizeWidthTouched = false
        resizeHeightTouched = false
    }

    fun applyResizeWidthDelta(deltaDp: Float, range: ClosedRange<Dp>) {
        resizeWidthTouched = true
        resizeRawWidthDp = (resizeRawWidthDp + deltaDp)
            .coerceIn(range.start.value, range.endInclusive.value)
        resizeSnappedWidthDp = snapWidgetSizeToStepDp(
            rawSizeDp = resizeRawWidthDp,
            range = range,
            anchorDp = resizeStartWidthDp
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
        heightRange: ClosedRange<Dp>
    ): Pair<Int?, Int?> {
        val finalWidth = resizeSnappedWidthDp ?: snapWidgetSizeToStepDp(
            rawSizeDp = resizeStartWidthDp,
            range = widthRange,
            anchorDp = resizeStartWidthDp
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

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun WidgetsPage(
    widgets: List<PlacedWidget>,
    showFocusEffects: Boolean,
    focusEnabled: Boolean = true,
    firstItemFocusRequester: FocusRequester? = null,
    onAddWidgetClick: () -> Unit,
    onResizeWidget: (appWidgetId: Int, widthDp: Int?, heightDp: Int?) -> Unit = { _, _, _ -> },
    onReorderWidgets: (List<PlacedWidget>) -> Unit = {},
    onRemoveWidget: (PlacedWidget) -> Unit = {},
    onWidgetGestureActiveChange: (Boolean) -> Unit = {},
    onNavigateUpToNav: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    staggeredGridState: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
    // Height of the floating top bar. Added to the scroll content padding so the resting
    // layout stays below the bar while rows can still scroll behind it.
    topContentInset: Dp = 0.dp,
    capabilitiesProvider: ((PlacedWidget) -> WidgetCapabilities?)? = null,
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

    val interactionState = remember { WidgetsInteractionState(widgets) }
    LaunchedEffect(widgets, interactionState.draggingWidgetId) {
        if (interactionState.draggingWidgetId == null) {
            interactionState.widgets = widgets
        }
    }

    val isGestureActive = interactionState.isGestureActive
    LaunchedEffect(isGestureActive) {
        onWidgetGestureActiveChange(isGestureActive)
    }

    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var containerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    BackHandler(enabled = isGestureActive) {
        interactionState.clearDragState()
        interactionState.clearResizeState()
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

        val autoScrollDeltaPerFrame = if (interactionState.draggingWidgetId != null) {
            val pointerY = interactionState.dragPointerInContainer?.y
            if (pointerY != null) {
                val topEdge = topContentInsetPx + autoScrollMarginPx
                val bottomEdge = containerHeightPx - autoScrollMarginPx
                when {
                    pointerY < topEdge -> -((topEdge - pointerY) / 10f).coerceIn(2f, 14f)
                    pointerY > bottomEdge -> ((pointerY - bottomEdge) / 10f).coerceIn(2f, 14f)
                    else -> 0f
                }
            } else {
                0f
            }
        } else {
            0f
        }

        LaunchedEffect(interactionState.draggingWidgetId, isLargeDevice, autoScrollDeltaPerFrame) {
            if (interactionState.draggingWidgetId == null || autoScrollDeltaPerFrame == 0f) {
                return@LaunchedEffect
            }
            while (interactionState.draggingWidgetId != null && autoScrollDeltaPerFrame != 0f) {
                withFrameMillis { }
                if (!isLargeDevice) {
                    listState.scrollBy(autoScrollDeltaPerFrame)
                } else {
                    staggeredGridState.scrollBy(autoScrollDeltaPerFrame)
                }
            }
        }

        if (!isLargeDevice) {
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
                    .testTag("widgets_phone_list")
            ) {
                itemsIndexed(
                    items = interactionState.widgets,
                    key = { _, widget -> widget.appWidgetId }
                ) { index, widget ->
                    val caps = resolvedCapabilitiesProvider(widget)
                    val sizing = resolvePhoneWidgetSize(
                        capabilities = caps,
                        availableWidthDp = availableWidth,
                        customHeightDp = widget.customHeightDp,
                        customWidthDp = widget.customWidthDp
                    )
                    val widthRange = remember(caps, availableWidth) {
                        resolveWidgetHorizontalResizeRange(caps, availableWidth)
                    }
                    val heightRange = remember(caps) { resolveWidgetVerticalResizeRange(caps) }
                    val canResizeWidth = canResizeWidgetHorizontally(caps)
                    val canResizeHeight = canResizeWidgetVertically(caps)
                    val canResize = canResizeWidget(caps)
                    val isResizing = interactionState.activeResizeWidgetId == widget.appWidgetId && canResize
                    val isDragging = interactionState.draggingWidgetId == widget.appWidgetId
                    val displayWidthDp = if (isResizing) {
                        interactionState.resizeSnappedWidthDp
                            ?.dp
                            ?.coerceIn(widthRange.start, widthRange.endInclusive)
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
                    val dismissOtherResize: (() -> Unit)? = if (
                        interactionState.activeResizeWidgetId != null && !isResizing
                    ) {
                        { interactionState.clearResizeState() }
                    } else {
                        null
                    }

                    WidgetTile(
                        widget = widget,
                        index = index,
                        sizing = sizing,
                        displayWidthDp = displayWidthDp,
                        displayHeightDp = displayHeightDp,
                        shape = widgetShape,
                        canResize = canResize,
                        canResizeWidth = canResizeWidth,
                        canResizeHeight = canResizeHeight,
                        canMove = interactionState.widgets.size > 1,
                        showFocusEffects = showFocusEffects,
                        focusEnabled = focusEnabled,
                        firstItemFocusRequester = firstItemFocusRequester,
                        canNavigateUp = index == 0,
                        isGestureActive = isGestureActive,
                        isDragging = isDragging,
                        isResizing = isResizing,
                        isMenuOpen = interactionState.contextMenuWidgetId == widget.appWidgetId,
                        menuOffset = interactionState.contextMenuOffset,
                        dragOffsetX = 0f,
                        dragOffsetY = interactionState.dragOffsetY,
                        containerCoordinates = { containerCoords },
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
                        onStartResize = {
                            interactionState.closeContextMenu()
                            interactionState.clearDragState()
                            interactionState.startResize(
                                widgetId = widget.appWidgetId,
                                initialWidthDp = sizing.targetWidthDp,
                                initialHeightDp = sizing.targetHeightDp,
                                widthRange = widthRange,
                                heightRange = heightRange
                            )
                        },
                        onResizeWidthDelta = { deltaDp ->
                            interactionState.applyResizeWidthDelta(deltaDp, widthRange)
                        },
                        onResizeHeightDelta = { deltaDp ->
                            interactionState.applyResizeHeightDelta(deltaDp, heightRange)
                        },
                        onResizeCommit = {
                            val (changedWidth, changedHeight) =
                                interactionState.commitResize(widthRange, heightRange)
                            onResizeWidget(
                                widget.appWidgetId,
                                changedWidth?.takeIf { canResizeWidth } ?: widget.customWidthDp,
                                changedHeight?.takeIf { canResizeHeight } ?: widget.customHeightDp
                            )
                        },
                        onFinishResize = {
                            interactionState.clearResizeState()
                        },
                        onDismissOtherResize = dismissOtherResize,
                        onStartMove = {
                            interactionState.closeContextMenu()
                            interactionState.clearResizeState()
                            interactionState.draggingWidgetId = widget.appWidgetId
                            interactionState.dragOffsetX = 0f
                            interactionState.dragOffsetY = 0f
                            interactionState.dragPointerInContainer = null
                        },
                        onMoveDrag = reorder@{ deltaInContainer, pointerInContainer ->
                            interactionState.dragOffsetY += deltaInContainer.y
                            interactionState.dragPointerInContainer = pointerInContainer

                            val visible = listState.layoutInfo.visibleItemsInfo
                            val currentInfo = visible
                                .firstOrNull { it.key == widget.appWidgetId }
                                ?: return@reorder
                            val draggedCenterY =
                                currentInfo.offset + currentInfo.size / 2f + interactionState.dragOffsetY
                            val targetInfo = visible.firstOrNull { info ->
                                info.index in interactionState.widgets.indices &&
                                    info.key != widget.appWidgetId &&
                                    draggedCenterY >= info.offset &&
                                    draggedCenterY <= info.offset + info.size
                            } ?: return@reorder

                            val from = interactionState.widgets.indexOfFirst {
                                it.appWidgetId == widget.appWidgetId
                            }
                            val to = targetInfo.index
                            if (from in interactionState.widgets.indices &&
                                to in interactionState.widgets.indices &&
                                from != to
                            ) {
                                val mutable = interactionState.widgets.toMutableList()
                                val moved = mutable.removeAt(from)
                                mutable.add(to, moved)
                                interactionState.widgets = mutable
                                val newOffset = if (from < to) {
                                    targetInfo.offset + targetInfo.size - currentInfo.size
                                } else {
                                    targetInfo.offset
                                }
                                interactionState.dragOffsetY += (currentInfo.offset - newOffset).toFloat()
                            }
                        },
                        onMoveEnd = {
                            val updatedList = interactionState.widgets.toList()
                            interactionState.clearDragState()
                            onReorderWidgets(updatedList)
                        },
                        onMoveCancel = {
                            interactionState.widgets = widgets
                            interactionState.clearDragState()
                        },
                        onRemove = {
                            interactionState.closeContextMenu()
                            interactionState.clearResizeState()
                            interactionState.clearDragState()
                            onRemoveWidget(widget)
                        },
                        itemTag = "widget_phone_item_${widget.appWidgetId}"
                    )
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
                    .testTag("widgets_large_grid")
            ) {
                staggeredItemsIndexed(
                    items = interactionState.widgets,
                    key = { _, widget -> widget.appWidgetId }
                ) { index, widget ->
                    val caps = resolvedCapabilitiesProvider(widget)
                    val sizing = resolveMasonryWidgetSize(
                        capabilities = caps,
                        columnWidthDp = columnWidth,
                        customHeightDp = widget.customHeightDp,
                        customWidthDp = widget.customWidthDp
                    )
                    val widthRange = remember(caps, columnWidth) {
                        resolveWidgetHorizontalResizeRange(caps, columnWidth)
                    }
                    val heightRange = remember(caps) { resolveWidgetVerticalResizeRange(caps) }
                    val canResizeWidth = canResizeWidgetHorizontally(caps)
                    val canResizeHeight = canResizeWidgetVertically(caps)
                    val canResize = canResizeWidget(caps)
                    val isResizing = interactionState.activeResizeWidgetId == widget.appWidgetId && canResize
                    val isDragging = interactionState.draggingWidgetId == widget.appWidgetId
                    val displayWidthDp = if (isResizing) {
                        interactionState.resizeSnappedWidthDp
                            ?.dp
                            ?.coerceIn(widthRange.start, widthRange.endInclusive)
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
                    val dismissOtherResize: (() -> Unit)? = if (
                        interactionState.activeResizeWidgetId != null && !isResizing
                    ) {
                        { interactionState.clearResizeState() }
                    } else {
                        null
                    }

                    WidgetTile(
                        widget = widget,
                        index = index,
                        sizing = sizing,
                        displayWidthDp = displayWidthDp,
                        displayHeightDp = displayHeightDp,
                        shape = widgetShape,
                        canResize = canResize,
                        canResizeWidth = canResizeWidth,
                        canResizeHeight = canResizeHeight,
                        canMove = interactionState.widgets.size > 1,
                        showFocusEffects = showFocusEffects,
                        focusEnabled = focusEnabled,
                        firstItemFocusRequester = firstItemFocusRequester,
                        canNavigateUp = index < columns,
                        isGestureActive = isGestureActive,
                        isDragging = isDragging,
                        isResizing = isResizing,
                        isMenuOpen = interactionState.contextMenuWidgetId == widget.appWidgetId,
                        menuOffset = interactionState.contextMenuOffset,
                        dragOffsetX = interactionState.dragOffsetX,
                        dragOffsetY = interactionState.dragOffsetY,
                        containerCoordinates = { containerCoords },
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
                        onStartResize = {
                            interactionState.closeContextMenu()
                            interactionState.clearDragState()
                            interactionState.startResize(
                                widgetId = widget.appWidgetId,
                                initialWidthDp = sizing.targetWidthDp,
                                initialHeightDp = sizing.targetHeightDp,
                                widthRange = widthRange,
                                heightRange = heightRange
                            )
                        },
                        onResizeWidthDelta = { deltaDp ->
                            interactionState.applyResizeWidthDelta(deltaDp, widthRange)
                        },
                        onResizeHeightDelta = { deltaDp ->
                            interactionState.applyResizeHeightDelta(deltaDp, heightRange)
                        },
                        onResizeCommit = {
                            val (changedWidth, changedHeight) =
                                interactionState.commitResize(widthRange, heightRange)
                            onResizeWidget(
                                widget.appWidgetId,
                                changedWidth?.takeIf { canResizeWidth } ?: widget.customWidthDp,
                                changedHeight?.takeIf { canResizeHeight } ?: widget.customHeightDp
                            )
                        },
                        onFinishResize = {
                            interactionState.clearResizeState()
                        },
                        onDismissOtherResize = dismissOtherResize,
                        onStartMove = {
                            interactionState.closeContextMenu()
                            interactionState.clearResizeState()
                            interactionState.draggingWidgetId = widget.appWidgetId
                            interactionState.dragOffsetX = 0f
                            interactionState.dragOffsetY = 0f
                            interactionState.dragPointerInContainer = null
                        },
                        onMoveDrag = reorder@{ deltaInContainer, pointerInContainer ->
                            interactionState.dragOffsetX += deltaInContainer.x
                            interactionState.dragOffsetY += deltaInContainer.y
                            interactionState.dragPointerInContainer = pointerInContainer

                            val visible = staggeredGridState.layoutInfo.visibleItemsInfo
                            val currentInfo = visible
                                .firstOrNull { it.key == widget.appWidgetId }
                                ?: return@reorder
                            val draggedCenterX =
                                currentInfo.offset.x + currentInfo.size.width / 2f + interactionState.dragOffsetX
                            val draggedCenterY =
                                currentInfo.offset.y + currentInfo.size.height / 2f + interactionState.dragOffsetY
                            val targetInfo = visible.firstOrNull { info ->
                                info.index in interactionState.widgets.indices &&
                                    info.key != widget.appWidgetId &&
                                    draggedCenterX >= info.offset.x &&
                                    draggedCenterX <= info.offset.x + info.size.width &&
                                    draggedCenterY >= info.offset.y &&
                                    draggedCenterY <= info.offset.y + info.size.height
                            } ?: return@reorder

                            val from = interactionState.widgets.indexOfFirst {
                                it.appWidgetId == widget.appWidgetId
                            }
                            val to = targetInfo.index
                            if (from in interactionState.widgets.indices &&
                                to in interactionState.widgets.indices &&
                                from != to
                            ) {
                                val mutable = interactionState.widgets.toMutableList()
                                val moved = mutable.removeAt(from)
                                mutable.add(to, moved)
                                interactionState.widgets = mutable
                                interactionState.dragOffsetX +=
                                    (currentInfo.offset.x - targetInfo.offset.x).toFloat()
                                interactionState.dragOffsetY +=
                                    (currentInfo.offset.y - targetInfo.offset.y).toFloat()
                            }
                        },
                        onMoveEnd = {
                            val updatedList = interactionState.widgets.toList()
                            interactionState.clearDragState()
                            onReorderWidgets(updatedList)
                        },
                        onMoveCancel = {
                            interactionState.widgets = widgets
                            interactionState.clearDragState()
                        },
                        onRemove = {
                            interactionState.closeContextMenu()
                            interactionState.clearResizeState()
                            interactionState.clearDragState()
                            onRemoveWidget(widget)
                        },
                        itemTag = "widget_grid_square_${widget.appWidgetId}"
                    )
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

        AnimatedVisibility(
            visible = interactionState.draggingWidgetId != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topContentInset + 8.dp)
                .zIndex(20f)
        ) {
            WidgetMoveHint()
        }
    }
}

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
    canMove: Boolean,
    showFocusEffects: Boolean,
    focusEnabled: Boolean,
    firstItemFocusRequester: FocusRequester?,
    canNavigateUp: Boolean,
    isGestureActive: Boolean,
    isDragging: Boolean,
    isResizing: Boolean,
    isMenuOpen: Boolean,
    menuOffset: Offset,
    dragOffsetX: Float,
    dragOffsetY: Float,
    containerCoordinates: () -> LayoutCoordinates?,
    hostController: AppWidgetHostController,
    widgetContentSlot: (@Composable (PlacedWidget, WidgetSizingSpec) -> Unit)?,
    onNavigateUpToNav: (() -> Unit)?,
    onOpenMenu: (Offset) -> Unit,
    onDismissMenu: () -> Unit,
    onStartResize: () -> Unit,
    onResizeWidthDelta: (Float) -> Unit,
    onResizeHeightDelta: (Float) -> Unit,
    onResizeCommit: () -> Unit,
    onFinishResize: () -> Unit,
    onDismissOtherResize: (() -> Unit)?,
    onStartMove: () -> Unit,
    onMoveDrag: (deltaInContainer: Offset, pointerInContainer: Offset) -> Unit,
    onMoveEnd: () -> Unit,
    onMoveCancel: () -> Unit,
    onRemove: () -> Unit,
    itemTag: String
) {
    val interaction = remember { MutableInteractionSource() }
    val rawFocused by interaction.collectIsFocusedAsState()
    val isFocused = showFocusEffects && rawFocused
    var itemCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var hostViewRef by remember { mutableStateOf<NexusAppWidgetHostView?>(null) }
    val displaySizing = remember(sizing, displayWidthDp, displayHeightDp) {
        sizing.copy(targetWidthDp = displayWidthDp, targetHeightDp = displayHeightDp)
    }
    val tileWidthModifier = if (canResizeWidth) {
        Modifier.width(displayWidthDp)
    } else {
        Modifier.fillMaxWidth()
    }
    val longPressEnabled = !isGestureActive && !isMenuOpen && !isDragging
    val dismissResize = onDismissOtherResize

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .then(tileWidthModifier)
                .height(displayHeightDp)
                .zIndex(if (isDragging || isResizing) 10f else 0f)
                .onGloballyPositioned { itemCoords = it }
                .graphicsLayer {
                    if (isDragging) {
                        translationX = dragOffsetX
                        translationY = dragOffsetY
                        scaleX = 1.02f
                        scaleY = 1.02f
                    }
                }
                .then(
                    if (longPressEnabled) {
                        Modifier.widgetMenuLongPressGesture(
                            widgetId = widget.appWidgetId,
                            onCancelHostTouch = { hostViewRef?.cancelTouchTrackingForHostGesture() },
                            onLongPress = onOpenMenu
                        )
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (isDragging) {
                        Modifier.widgetMoveDragGesture(
                            widgetId = widget.appWidgetId,
                            containerCoordinates = containerCoordinates,
                            itemCoordinates = { itemCoords },
                            onCancelHostTouch = { hostViewRef?.cancelTouchTrackingForHostGesture() },
                            onDrag = onMoveDrag,
                            onDragEnd = onMoveEnd,
                            onDragCancel = onMoveCancel
                        )
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (dismissResize != null) {
                        Modifier.widgetDismissResizeGesture(dismissResize)
                    } else {
                        Modifier
                    }
                )
                .testTag(itemTag)
        ) {
            Surface(
                shape = shape,
                tonalElevation = 0.dp,
                color = lerp(
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    MaterialTheme.colorScheme.surfaceContainerHighest,
                    0.6f
                ),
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
                            isDragging || isResizing ->
                                Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, shape)
                            isFocused ->
                                Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, shape)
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
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val contentMod = if (sizing.coversFullContainer) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier.size(width = displayWidthDp, height = displayHeightDp)
                    }
                    Box(
                        modifier = contentMod
                            .clip(shape)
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
                                onHostViewReady = { hostViewRef = it }
                            )
                        }
                    }
                }
            }

            if (isResizing && canResize) {
                WidgetResizeOverlay(
                    shape = shape,
                    appWidgetId = widget.appWidgetId,
                    canResizeWidth = canResizeWidth,
                    canResizeHeight = canResizeHeight,
                    onResizeWidthDelta = onResizeWidthDelta,
                    onResizeHeightDelta = onResizeHeightDelta,
                    onResizeCommit = onResizeCommit,
                    onTapToFinish = onFinishResize
                )
            }

            WidgetTileContextMenu(
                expanded = isMenuOpen,
                appWidgetId = widget.appWidgetId,
                menuOffset = menuOffset,
                canResize = canResize,
                canMove = canMove,
                onDismiss = onDismissMenu,
                onResize = onStartResize,
                onMove = onStartMove,
                onRemove = onRemove
            )
        }
    }
}

@Composable
private fun WidgetTileContextMenu(
    expanded: Boolean,
    appWidgetId: Int,
    menuOffset: Offset,
    canResize: Boolean,
    canMove: Boolean,
    onDismiss: () -> Unit,
    onResize: () -> Unit,
    onMove: () -> Unit,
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
        if (canResize) {
            DropdownMenuItem(
                text = { Text("Resize") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.OpenInFull, contentDescription = null)
                },
                onClick = onResize,
                modifier = Modifier.testTag("widget_action_resize_$appWidgetId")
            )
        }
        if (canMove) {
            DropdownMenuItem(
                text = { Text("Move") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.OpenWith, contentDescription = null)
                },
                onClick = onMove,
                modifier = Modifier.testTag("widget_action_move_$appWidgetId")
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

@Composable
private fun Modifier.widgetMoveDragGesture(
    widgetId: Int,
    containerCoordinates: () -> LayoutCoordinates?,
    itemCoordinates: () -> LayoutCoordinates?,
    onCancelHostTouch: () -> Unit,
    onDrag: (deltaInContainer: Offset, pointerInContainer: Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
): Modifier {
    val currentContainerCoords by rememberUpdatedState(containerCoordinates)
    val currentItemCoords by rememberUpdatedState(itemCoordinates)
    val currentOnCancelHostTouch by rememberUpdatedState(onCancelHostTouch)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)

    return this.pointerInput(widgetId) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            down.consume()
            val pointerId = down.id
            currentOnCancelHostTouch()

            fun toContainerPos(localPos: Offset): Offset? {
                val itemC = currentItemCoords()
                val rootC = currentContainerCoords()
                return if (itemC != null && rootC != null && itemC.isAttached && rootC.isAttached) {
                    rootC.localPositionOf(itemC, localPos)
                } else {
                    null
                }
            }

            var lastContainerPos = toContainerPos(down.position)
            var completedNormally = false
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.forEach { it.consume() }
                    val tracked = event.changes.firstOrNull { it.id == pointerId }
                    if (tracked == null || !tracked.pressed) {
                        completedNormally = true
                        currentOnDragEnd()
                        break
                    }
                    val currentContainerPos = toContainerPos(tracked.position)
                    val delta = if (currentContainerPos != null && lastContainerPos != null) {
                        currentContainerPos - lastContainerPos
                    } else {
                        tracked.positionChange()
                    }
                    if (currentContainerPos != null) {
                        lastContainerPos = currentContainerPos
                    }
                    currentOnDrag(delta, currentContainerPos ?: Offset.Zero)
                }
            } finally {
                if (!completedNormally) {
                    currentOnDragCancel()
                }
            }
        }
    }
}

@Composable
private fun Modifier.widgetDismissResizeGesture(onDismiss: () -> Unit): Modifier {
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    return this.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            down.consume()
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                event.changes.forEach { it.consume() }
                val tracked = event.changes.firstOrNull { it.id == down.id }
                if (tracked == null || !tracked.pressed) break
            }
            currentOnDismiss()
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
    onTapToFinish: () -> Unit,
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
                .pointerInput(appWidgetId) {
                    detectTapGestures(onTap = { onTapToFinish() })
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(WIDGET_RESIZE_OUTLINE_WIDTH, Color.White, shape)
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
            color = Color.White,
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
                text = "Drag to move · Tap to cancel",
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
    onHostViewReady: (NexusAppWidgetHostView?) -> Unit
) {
    val providerInfo = remember(widget.appWidgetId, hostController) {
        hostController.getAppWidgetInfoSafe(widget.appWidgetId)
    }
    val widthDpInt = sizing.targetWidthDp.value.roundToInt().coerceAtLeast(48)
    val heightDpInt = sizing.targetHeightDp.value.roundToInt().coerceAtLeast(48)

    if (providerInfo != null) {
        AndroidView(
            factory = { viewContext ->
                (hostController.createAndSizeHostView(
                    context = viewContext,
                    appWidgetId = widget.appWidgetId,
                    info = providerInfo,
                    widthDp = widthDpInt,
                    heightDp = heightDpInt
                ) ?: NexusAppWidgetHostView(viewContext)).also { hostView ->
                    onHostViewReady(hostView as? NexusAppWidgetHostView)
                }
            },
            update = { view ->
                onHostViewReady(view as? NexusAppWidgetHostView)
                hostController.updateWidgetViewSize(view, widthDpInt, heightDpInt)
            },
            modifier = Modifier.fillMaxSize()
        )
    } else {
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
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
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
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Widgets",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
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
