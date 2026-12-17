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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.layout.boundsInParent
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
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import com.example.data.service.PlacedWidget
import com.example.data.service.WIDGET_GRID_SPACING
import com.example.data.service.WidgetCapabilities
import com.example.data.service.WidgetSizingSpec
import com.example.data.service.canResizeWidgetVertically
import com.example.data.service.isLargeWidgetGridDevice
import com.example.data.service.resolveMasonryColumnWidth
import com.example.data.service.resolveMasonryWidgetSize
import com.example.data.service.resolvePhoneWidgetSize
import com.example.data.service.resolveResponsiveWidgetGridColumns
import com.example.data.service.resolveWidgetVerticalResizeRange
import com.example.data.service.snapWidgetHeightToStepDp
import com.example.ui.theme.NexusShape
import kotlin.math.roundToInt

private val DEFAULT_WIDGET_CARD_CORNER_RADIUS = 28.dp
internal const val WIDGET_HOLD_DELAY_MS = 2000L

internal fun isWidgetBottomCornerTouch(
    position: Offset,
    containerSize: IntSize,
    cornerSizePx: Float
): Boolean {
    if (containerSize.width <= 0 || containerSize.height <= 0) return false
    val effectiveW = minOf(cornerSizePx, containerSize.width * 0.35f)
    val effectiveH = minOf(cornerSizePx, containerSize.height * 0.45f)
    val inBottomBand = position.y >= containerSize.height - effectiveH
    val inLeftOrRightCorner = position.x <= effectiveW || position.x >= containerSize.width - effectiveW
    return inBottomBand && inLeftOrRightCorner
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
    var removeZoneRectInContainer by mutableStateOf<Rect?>(null)
    var isOverRemoveZone by mutableStateOf(false)
    var activeResizeWidgetId by mutableStateOf<Int?>(null)
    var resizeRawHeightDp by mutableFloatStateOf(0f)
    var resizeSnappedHeightDp by mutableStateOf<Int?>(null)

    val isGestureActive: Boolean
        get() = draggingWidgetId != null || activeResizeWidgetId != null

    fun clearDragState() {
        draggingWidgetId = null
        dragOffsetX = 0f
        dragOffsetY = 0f
        dragPointerInContainer = null
        isOverRemoveZone = false
    }

    fun clearResizeState() {
        activeResizeWidgetId = null
        resizeSnappedHeightDp = null
    }

    fun updateRemoveZoneHover(pointerInContainer: Offset?, expandPx: Float) {
        val zone = removeZoneRectInContainer
        isOverRemoveZone = if (zone != null && pointerInContainer != null) {
            pointerInContainer.x in (zone.left - expandPx)..(zone.right + expandPx) &&
                pointerInContainer.y in (zone.top - expandPx)..(zone.bottom + expandPx)
        } else {
            false
        }
    }

    fun startResize(widgetId: Int, initialHeightDp: Dp, range: ClosedRange<Dp>) {
        activeResizeWidgetId = widgetId
        resizeRawHeightDp = initialHeightDp.value
        resizeSnappedHeightDp = snapWidgetHeightToStepDp(initialHeightDp.value, range)
    }

    fun applyResizeDelta(deltaDp: Float, range: ClosedRange<Dp>) {
        resizeRawHeightDp = (resizeRawHeightDp + deltaDp)
            .coerceIn(range.start.value, range.endInclusive.value)
        resizeSnappedHeightDp = snapWidgetHeightToStepDp(resizeRawHeightDp, range)
    }

    fun finishResize(range: ClosedRange<Dp>): Int {
        val finalDp = resizeSnappedHeightDp ?: snapWidgetHeightToStepDp(resizeRawHeightDp, range)
        clearResizeState()
        return finalDp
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
    onResizeWidget: (appWidgetId: Int, heightDp: Int?) -> Unit = { _, _ -> },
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
    val removeZoneExpandPx = with(density) { 12.dp.toPx() }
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

        val autoScrollDeltaPerFrame = if (
            interactionState.draggingWidgetId != null &&
            !interactionState.isOverRemoveZone
        ) {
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
                        customHeightDp = widget.customHeightDp
                    )
                    val resizeRange = remember(caps) { resolveWidgetVerticalResizeRange(caps) }
                    val canResize = canResizeWidgetVertically(caps)
                    val isResizing = interactionState.activeResizeWidgetId == widget.appWidgetId && canResize
                    val isDragging = interactionState.draggingWidgetId == widget.appWidgetId
                    val displayHeightDp = if (isResizing) {
                        interactionState.resizeSnappedHeightDp
                            ?.dp
                            ?.coerceIn(resizeRange.start, resizeRange.endInclusive)
                            ?: sizing.targetHeightDp
                    } else {
                        sizing.targetHeightDp
                    }

                    WidgetTile(
                        widget = widget,
                        index = index,
                        sizing = sizing,
                        displayHeightDp = displayHeightDp,
                        shape = widgetShape,
                        canResize = canResize,
                        showFocusEffects = showFocusEffects,
                        focusEnabled = focusEnabled,
                        firstItemFocusRequester = firstItemFocusRequester,
                        canNavigateUp = index == 0,
                        isGestureActive = isGestureActive,
                        isDragging = isDragging,
                        isResizing = isResizing,
                        isOverRemoveZone = interactionState.isOverRemoveZone && isDragging,
                        dragOffsetX = 0f,
                        dragOffsetY = interactionState.dragOffsetY,
                        containerCoordinates = { containerCoords },
                        hostController = hostController,
                        widgetContentSlot = widgetContentSlot,
                        onNavigateUpToNav = onNavigateUpToNav,
                        onResizeStart = {
                            interactionState.startResize(
                                widgetId = widget.appWidgetId,
                                initialHeightDp = sizing.targetHeightDp,
                                range = resizeRange
                            )
                        },
                        onResizeDeltaDp = { deltaDp ->
                            interactionState.applyResizeDelta(deltaDp, resizeRange)
                        },
                        onResizeEnd = {
                            val finalDp = interactionState.finishResize(resizeRange)
                            onResizeWidget(widget.appWidgetId, finalDp)
                        },
                        onReorderStart = {
                            interactionState.draggingWidgetId = widget.appWidgetId
                            interactionState.dragOffsetX = 0f
                            interactionState.dragOffsetY = 0f
                            interactionState.isOverRemoveZone = false
                        },
                        onReorderDrag = reorder@{ deltaInContainer, pointerInContainer ->
                            interactionState.dragOffsetY += deltaInContainer.y
                            interactionState.dragPointerInContainer = pointerInContainer
                            interactionState.updateRemoveZoneHover(pointerInContainer, removeZoneExpandPx)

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
                        onReorderEnd = {
                            val removeSelected = interactionState.isOverRemoveZone
                            val updatedList = interactionState.widgets.toList()
                            interactionState.clearDragState()
                            if (removeSelected) {
                                onRemoveWidget(widget)
                            } else {
                                onReorderWidgets(updatedList)
                            }
                        },
                        onGestureCancel = {
                            interactionState.clearResizeState()
                            interactionState.clearDragState()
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
                        customHeightDp = widget.customHeightDp
                    )
                    val resizeRange = remember(caps) { resolveWidgetVerticalResizeRange(caps) }
                    val canResize = canResizeWidgetVertically(caps)
                    val isResizing = interactionState.activeResizeWidgetId == widget.appWidgetId && canResize
                    val isDragging = interactionState.draggingWidgetId == widget.appWidgetId
                    val displayHeightDp = if (isResizing) {
                        interactionState.resizeSnappedHeightDp
                            ?.dp
                            ?.coerceIn(resizeRange.start, resizeRange.endInclusive)
                            ?: sizing.targetHeightDp
                    } else {
                        sizing.targetHeightDp
                    }

                    WidgetTile(
                        widget = widget,
                        index = index,
                        sizing = sizing,
                        displayHeightDp = displayHeightDp,
                        shape = widgetShape,
                        canResize = canResize,
                        showFocusEffects = showFocusEffects,
                        focusEnabled = focusEnabled,
                        firstItemFocusRequester = firstItemFocusRequester,
                        canNavigateUp = index < columns,
                        isGestureActive = isGestureActive,
                        isDragging = isDragging,
                        isResizing = isResizing,
                        isOverRemoveZone = interactionState.isOverRemoveZone && isDragging,
                        dragOffsetX = interactionState.dragOffsetX,
                        dragOffsetY = interactionState.dragOffsetY,
                        containerCoordinates = { containerCoords },
                        hostController = hostController,
                        widgetContentSlot = widgetContentSlot,
                        onNavigateUpToNav = onNavigateUpToNav,
                        onResizeStart = {
                            interactionState.startResize(
                                widgetId = widget.appWidgetId,
                                initialHeightDp = sizing.targetHeightDp,
                                range = resizeRange
                            )
                        },
                        onResizeDeltaDp = { deltaDp ->
                            interactionState.applyResizeDelta(deltaDp, resizeRange)
                        },
                        onResizeEnd = {
                            val finalDp = interactionState.finishResize(resizeRange)
                            onResizeWidget(widget.appWidgetId, finalDp)
                        },
                        onReorderStart = {
                            interactionState.draggingWidgetId = widget.appWidgetId
                            interactionState.dragOffsetX = 0f
                            interactionState.dragOffsetY = 0f
                            interactionState.isOverRemoveZone = false
                        },
                        onReorderDrag = reorder@{ deltaInContainer, pointerInContainer ->
                            interactionState.dragOffsetX += deltaInContainer.x
                            interactionState.dragOffsetY += deltaInContainer.y
                            interactionState.dragPointerInContainer = pointerInContainer
                            interactionState.updateRemoveZoneHover(pointerInContainer, removeZoneExpandPx)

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
                        onReorderEnd = {
                            val removeSelected = interactionState.isOverRemoveZone
                            val updatedList = interactionState.widgets.toList()
                            interactionState.clearDragState()
                            if (removeSelected) {
                                onRemoveWidget(widget)
                            } else {
                                onReorderWidgets(updatedList)
                            }
                        },
                        onGestureCancel = {
                            interactionState.clearResizeState()
                            interactionState.clearDragState()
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
            WidgetRemoveDropTarget(
                isHighlighted = interactionState.isOverRemoveZone,
                modifier = Modifier.onGloballyPositioned { coords ->
                    interactionState.removeZoneRectInContainer = containerCoords?.let { root ->
                        val topLeft = root.localPositionOf(coords, Offset.Zero)
                        Rect(
                            left = topLeft.x,
                            top = topLeft.y,
                            right = topLeft.x + coords.size.width,
                            bottom = topLeft.y + coords.size.height
                        )
                    } ?: coords.boundsInParent()
                }
            )
        }
    }
}

@Composable
private fun WidgetTile(
    widget: PlacedWidget,
    index: Int,
    sizing: WidgetSizingSpec,
    displayHeightDp: Dp,
    shape: Shape,
    canResize: Boolean,
    showFocusEffects: Boolean,
    focusEnabled: Boolean,
    firstItemFocusRequester: FocusRequester?,
    canNavigateUp: Boolean,
    isGestureActive: Boolean,
    isDragging: Boolean,
    isResizing: Boolean,
    isOverRemoveZone: Boolean,
    dragOffsetX: Float,
    dragOffsetY: Float,
    containerCoordinates: () -> LayoutCoordinates?,
    hostController: AppWidgetHostController,
    widgetContentSlot: (@Composable (PlacedWidget, WidgetSizingSpec) -> Unit)?,
    onNavigateUpToNav: (() -> Unit)?,
    onResizeStart: () -> Unit,
    onResizeDeltaDp: (Float) -> Unit,
    onResizeEnd: () -> Unit,
    onReorderStart: () -> Unit,
    onReorderDrag: (deltaInContainer: Offset, pointerInContainer: Offset) -> Unit,
    onReorderEnd: () -> Unit,
    onGestureCancel: () -> Unit,
    itemTag: String
) {
    val interaction = remember { MutableInteractionSource() }
    val rawFocused by interaction.collectIsFocusedAsState()
    val isFocused = showFocusEffects && rawFocused
    var itemCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var hostViewRef by remember { mutableStateOf<NexusAppWidgetHostView?>(null) }
    val displaySizing = remember(sizing, displayHeightDp) {
        sizing.copy(targetHeightDp = displayHeightDp)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragging || isResizing) 10f else 0f)
            .onGloballyPositioned { itemCoords = it }
            .graphicsLayer {
                if (isDragging) {
                    translationX = dragOffsetX
                    translationY = dragOffsetY
                    scaleX = 1.02f
                    scaleY = 1.02f
                    alpha = if (isOverRemoveZone) 0.55f else 1f
                }
            }
            .widgetHoldGesture(
                widgetId = widget.appWidgetId,
                canResizeVertically = canResize,
                containerCoordinates = containerCoordinates,
                itemCoordinates = { itemCoords },
                onCancelHostTouch = { hostViewRef?.cancelTouchTrackingForHostGesture() },
                onResizeStart = onResizeStart,
                onResizeDeltaDp = onResizeDeltaDp,
                onResizeEnd = onResizeEnd,
                onReorderStart = onReorderStart,
                onReorderDrag = onReorderDrag,
                onReorderEnd = onReorderEnd,
                onGestureCancel = onGestureCancel
            )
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
                .fillMaxWidth()
                .height(displayHeightDp)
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
                        isDragging && isOverRemoveZone ->
                            Modifier.border(2.5.dp, MaterialTheme.colorScheme.error, shape)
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
                .testTag(itemTag)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val contentMod = if (sizing.coversFullContainer) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier.size(width = sizing.targetWidthDp, height = displayHeightDp)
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

        if (isResizing) {
            WidgetResizeSnapBadge(
                heightDp = displayHeightDp.value.roundToInt(),
                appWidgetId = widget.appWidgetId,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun Modifier.widgetHoldGesture(
    widgetId: Int,
    canResizeVertically: Boolean,
    containerCoordinates: () -> LayoutCoordinates?,
    itemCoordinates: () -> LayoutCoordinates?,
    onCancelHostTouch: () -> Unit,
    onResizeStart: () -> Unit,
    onResizeDeltaDp: (Float) -> Unit,
    onResizeEnd: () -> Unit,
    onReorderStart: () -> Unit,
    onReorderDrag: (deltaInContainer: Offset, pointerInContainer: Offset) -> Unit,
    onReorderEnd: () -> Unit,
    onGestureCancel: () -> Unit
): Modifier {
    val density = LocalDensity.current.density
    val haptic = LocalHapticFeedback.current
    val currentCanResize by rememberUpdatedState(canResizeVertically)
    val currentContainerCoords by rememberUpdatedState(containerCoordinates)
    val currentItemCoords by rememberUpdatedState(itemCoordinates)
    val currentOnCancelHostTouch by rememberUpdatedState(onCancelHostTouch)
    val currentOnResizeStart by rememberUpdatedState(onResizeStart)
    val currentOnResizeDeltaDp by rememberUpdatedState(onResizeDeltaDp)
    val currentOnResizeEnd by rememberUpdatedState(onResizeEnd)
    val currentOnReorderStart by rememberUpdatedState(onReorderStart)
    val currentOnReorderDrag by rememberUpdatedState(onReorderDrag)
    val currentOnReorderEnd by rememberUpdatedState(onReorderEnd)
    val currentOnGestureCancel by rememberUpdatedState(onGestureCancel)

    return this.pointerInput(widgetId) {
        val cornerSizePx = with(density) { 56.dp.toPx() }
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val pointerId = down.id
            val downPos = down.position
            val itemSize = size
            val startUptime = down.uptimeMillis
            val slop = (viewConfiguration.touchSlop * 0.6f).coerceAtLeast(1f)
            val slopSq = slop * slop

            var holdActivated = false
            var aborted = false
            var remainingMs = WIDGET_HOLD_DELAY_MS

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
                                remainingMs = (WIDGET_HOLD_DELAY_MS - elapsed).coerceAtLeast(0L)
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

            fun toContainerPos(localPos: Offset): Offset? {
                val itemC = currentItemCoords()
                val rootC = currentContainerCoords()
                return if (itemC != null && rootC != null && itemC.isAttached && rootC.isAttached) {
                    rootC.localPositionOf(itemC, localPos)
                } else {
                    null
                }
            }

            val isResize = currentCanResize &&
                isWidgetBottomCornerTouch(downPos, itemSize, cornerSizePx)
            var lastContainerPos = toContainerPos(downPos)
            var completedNormally = false

            if (isResize) {
                currentOnResizeStart()
            } else {
                currentOnReorderStart()
            }

            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.forEach { it.consume() }
                    val tracked = event.changes.firstOrNull { it.id == pointerId }
                    if (tracked == null || !tracked.pressed) {
                        completedNormally = true
                        if (isResize) {
                            currentOnResizeEnd()
                        } else {
                            currentOnReorderEnd()
                        }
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
                    if (isResize) {
                        currentOnResizeDeltaDp(delta.y / density.coerceAtLeast(1f))
                    } else {
                        currentOnReorderDrag(delta, currentContainerPos ?: Offset.Zero)
                    }
                }
            } finally {
                if (!completedNormally) {
                    currentOnGestureCancel()
                }
            }
        }
    }
}

@Composable
private fun WidgetResizeSnapBadge(
    heightDp: Int,
    appWidgetId: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        tonalElevation = 4.dp,
        modifier = modifier.testTag("widget_resize_badge_$appWidgetId")
    ) {
        Text(
            text = "${heightDp}dp",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun WidgetRemoveDropTarget(
    isHighlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = if (isHighlighted) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        contentColor = if (isHighlighted) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        tonalElevation = 6.dp,
        modifier = modifier
            .graphicsLayer {
                val scale = if (isHighlighted) 1.06f else 1f
                scaleX = scale
                scaleY = scale
            }
            .testTag("widget_drag_remove_zone")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (isHighlighted) "Release to remove" else "Drop here to remove",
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
                    text = "Widget unavailable — hold and drag to remove",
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
