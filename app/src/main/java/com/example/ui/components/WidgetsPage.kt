package com.example.ui.components

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Build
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.service.resolveGridSquareWidgetSize
import com.example.data.service.resolvePhoneWidgetSize
import com.example.data.service.resolveResponsiveWidgetGridColumns
import com.example.data.service.resolveWidgetSquareCellSize
import com.example.data.service.resolveWidgetVerticalResizeRange
import com.example.data.service.snapWidgetHeightToStepDp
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
    gridState: LazyGridState = rememberLazyGridState(),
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
    val hostController = remember(context) { AppWidgetHostController.get(context) }
    val resolvedCapabilitiesProvider: (PlacedWidget) -> WidgetCapabilities? =
        capabilitiesProvider ?: remember(hostController, density.density) {
            { widget ->
                hostController.getAppWidgetInfoSafe(widget.appWidgetId)?.let { info ->
                    WidgetCapabilities.fromProviderInfo(info, density.density)
                }
            }
        }
    var localWidgets by remember { mutableStateOf(widgets) }
    var draggingWidgetId by remember { mutableStateOf<Int?>(null) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var dragPointerInContainer by remember { mutableStateOf<Offset?>(null) }
    var removeZoneRectInContainer by remember { mutableStateOf<Rect?>(null) }
    var isOverRemoveZone by remember { mutableStateOf(false) }

    var activeResizeWidgetId by remember { mutableStateOf<Int?>(null) }
    var resizeRawHeightDp by remember { mutableFloatStateOf(0f) }
    var resizeSnappedHeightDp by remember { mutableStateOf<Int?>(null) }

    var containerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    LaunchedEffect(widgets, draggingWidgetId) {
        if (draggingWidgetId == null) {
            localWidgets = widgets
        }
    }

    val isGestureActive = draggingWidgetId != null || activeResizeWidgetId != null
    LaunchedEffect(isGestureActive) {
        onWidgetGestureActiveChange(isGestureActive)
    }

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

    fun updateRemoveZoneHover(pointerInContainer: Offset?) {
        val zone = removeZoneRectInContainer
        val expandPx = with(density) { 12.dp.toPx() }
        isOverRemoveZone = if (zone != null && pointerInContainer != null) {
            pointerInContainer.x in (zone.left - expandPx)..(zone.right + expandPx) &&
                pointerInContainer.y in (zone.top - expandPx)..(zone.bottom + expandPx)
        } else {
            false
        }
    }

    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BackHandler(enabled = isGestureActive) {
        clearDragState()
        clearResizeState()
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
        if (localWidgets.isEmpty()) {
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

        val autoScrollDeltaPerFrame = if (draggingWidgetId != null && !isOverRemoveZone) {
            val pointerY = dragPointerInContainer?.y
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

        LaunchedEffect(draggingWidgetId, isLargeDevice, autoScrollDeltaPerFrame) {
            if (draggingWidgetId == null || autoScrollDeltaPerFrame == 0f) return@LaunchedEffect
            while (draggingWidgetId != null && autoScrollDeltaPerFrame != 0f) {
                withFrameMillis { }
                if (!isLargeDevice) {
                    listState.scrollBy(autoScrollDeltaPerFrame)
                } else {
                    gridState.scrollBy(autoScrollDeltaPerFrame)
                }
            }
        }

        if (!isLargeDevice) {
            val shape = RoundedCornerShape(widgetCornerRadius)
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
                    items = localWidgets,
                    key = { _, widget -> widget.appWidgetId }
                ) { index, widget ->
                    val caps = resolvedCapabilitiesProvider(widget)
                    val sizing = resolvePhoneWidgetSize(
                        capabilities = caps,
                        availableWidthDp = availableWidth,
                        customHeightDp = widget.customHeightDp
                    )
                    val interaction = remember { MutableInteractionSource() }
                    val rawFocused by interaction.collectIsFocusedAsState()
                    val isFocused = showFocusEffects && rawFocused
                    val canResize = canResizeWidgetVertically(caps)
                    val isResizing = activeResizeWidgetId == widget.appWidgetId && canResize
                    val isDragging = draggingWidgetId == widget.appWidgetId
                    val resizeRange = remember(caps) { resolveWidgetVerticalResizeRange(caps) }
                    val displayHeightDp = if (isResizing && resizeSnappedHeightDp != null) {
                        resizeSnappedHeightDp!!.dp.coerceIn(resizeRange.start, resizeRange.endInclusive)
                    } else {
                        sizing.targetHeightDp
                    }
                    val displaySizing = sizing.copy(targetHeightDp = displayHeightDp)

                    var itemCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                    var hostViewRef by remember { mutableStateOf<NexusAppWidgetHostView?>(null) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (!isDragging) Modifier.animateItem() else Modifier)
                            .zIndex(if (isDragging || isResizing) 10f else 0f)
                            .onGloballyPositioned { itemCoords = it }
                            .graphicsLayer {
                                if (isDragging) {
                                    translationY = dragOffsetY
                                    scaleX = 1.02f
                                    scaleY = 1.02f
                                    alpha = if (isOverRemoveZone) 0.55f else 1f
                                }
                            }
                            .widgetHoldGesture(
                                widgetId = widget.appWidgetId,
                                canResizeVertically = canResize,
                                containerCoordinates = { containerCoords },
                                itemCoordinates = { itemCoords },
                                onCancelHostTouch = { hostViewRef?.cancelTouchTrackingForHostGesture() },
                                onResizeStart = {
                                    activeResizeWidgetId = widget.appWidgetId
                                    resizeRawHeightDp = sizing.targetHeightDp.value
                                    resizeSnappedHeightDp = snapWidgetHeightToStepDp(
                                        rawHeightDp = sizing.targetHeightDp.value,
                                        range = resizeRange
                                    )
                                },
                                onResizeDeltaDp = { deltaDp ->
                                    resizeRawHeightDp = (resizeRawHeightDp + deltaDp)
                                        .coerceIn(resizeRange.start.value, resizeRange.endInclusive.value)
                                    resizeSnappedHeightDp = snapWidgetHeightToStepDp(
                                        rawHeightDp = resizeRawHeightDp,
                                        range = resizeRange
                                    )
                                },
                                onResizeEnd = {
                                    val finalDp = resizeSnappedHeightDp ?: snapWidgetHeightToStepDp(
                                        rawHeightDp = resizeRawHeightDp,
                                        range = resizeRange
                                    )
                                    clearResizeState()
                                    onResizeWidget(widget.appWidgetId, finalDp)
                                },
                                onReorderStart = {
                                    draggingWidgetId = widget.appWidgetId
                                    dragOffsetX = 0f
                                    dragOffsetY = 0f
                                    isOverRemoveZone = false
                                },
                                onReorderDrag = { deltaInContainer, pointerInContainer ->
                                    dragOffsetY += deltaInContainer.y
                                    dragPointerInContainer = pointerInContainer
                                    updateRemoveZoneHover(pointerInContainer)

                                    val currentInfo = listState.layoutInfo.visibleItemsInfo
                                        .firstOrNull { it.key == widget.appWidgetId }
                                        ?: return@widgetHoldGesture
                                    val draggedCenterY = currentInfo.offset + currentInfo.size / 2f + dragOffsetY
                                    val targetInfo = listState.layoutInfo.visibleItemsInfo
                                        .firstOrNull { info ->
                                            info.index in localWidgets.indices &&
                                                info.key != widget.appWidgetId &&
                                                draggedCenterY >= info.offset &&
                                                draggedCenterY <= info.offset + info.size
                                        }
                                        ?: return@widgetHoldGesture
                                    val from = localWidgets.indexOfFirst { it.appWidgetId == widget.appWidgetId }
                                    val to = targetInfo.index
                                    if (from in localWidgets.indices && to in localWidgets.indices && from != to) {
                                        val mutable = localWidgets.toMutableList()
                                        val moved = mutable.removeAt(from)
                                        mutable.add(to, moved)
                                        localWidgets = mutable
                                        val newOffset = if (from < to) {
                                            targetInfo.offset + targetInfo.size - currentInfo.size
                                        } else {
                                            targetInfo.offset
                                        }
                                        dragOffsetY += (currentInfo.offset - newOffset).toFloat()
                                    }
                                },
                                onReorderEnd = {
                                    val removeSelected = isOverRemoveZone
                                    val updatedList = localWidgets.toList()
                                    clearDragState()
                                    if (removeSelected) {
                                        onRemoveWidget(widget)
                                    } else {
                                        onReorderWidgets(updatedList)
                                    }
                                },
                                onGestureCancel = {
                                    clearResizeState()
                                    clearDragState()
                                }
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
                                    if (index == 0 &&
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
                                .testTag("widget_phone_item_${widget.appWidgetId}")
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
            val cellSize = resolveWidgetSquareCellSize(availableWidth, columns)
            val squareShape = RoundedCornerShape(widgetCornerRadius)

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                state = gridState,
                userScrollEnabled = !isGestureActive,
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 12.dp + topContentInset,
                    bottom = 36.dp + navigationBarInset
                ),
                verticalArrangement = Arrangement.spacedBy(WIDGET_GRID_SPACING),
                horizontalArrangement = Arrangement.spacedBy(WIDGET_GRID_SPACING),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("widgets_large_grid")
            ) {
                itemsIndexed(
                    items = localWidgets,
                    key = { _, widget -> widget.appWidgetId }
                ) { index, widget ->
                    val caps = resolvedCapabilitiesProvider(widget)
                    val sizing = resolveGridSquareWidgetSize(
                        capabilities = caps,
                        cellSizeDp = cellSize,
                        customHeightDp = widget.customHeightDp
                    )
                    val interaction = remember { MutableInteractionSource() }
                    val rawFocused by interaction.collectIsFocusedAsState()
                    val isFocused = showFocusEffects && rawFocused
                    val isTopRow = index < columns
                    val canResize = canResizeWidgetVertically(caps)
                    val isResizing = activeResizeWidgetId == widget.appWidgetId && canResize
                    val isDragging = draggingWidgetId == widget.appWidgetId
                    val resizeRange = remember(caps, cellSize) {
                        val rawRange = resolveWidgetVerticalResizeRange(caps, maxCapDp = cellSize)
                        minOf(rawRange.start, cellSize)..minOf(rawRange.endInclusive, cellSize)
                    }
                    val displayHeightDp = if (isResizing && resizeSnappedHeightDp != null) {
                        resizeSnappedHeightDp!!.dp.coerceIn(resizeRange.start, resizeRange.endInclusive)
                    } else {
                        sizing.targetHeightDp
                    }
                    val displayCoversFull = sizing.targetWidthDp >= cellSize - 0.5.dp &&
                        displayHeightDp >= cellSize - 0.5.dp
                    val displaySizing = sizing.copy(
                        targetHeightDp = displayHeightDp,
                        coversFullContainer = displayCoversFull
                    )

                    var itemCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                    var hostViewRef by remember { mutableStateOf<NexusAppWidgetHostView?>(null) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (!isDragging) Modifier.animateItem() else Modifier)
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
                                containerCoordinates = { containerCoords },
                                itemCoordinates = { itemCoords },
                                onCancelHostTouch = { hostViewRef?.cancelTouchTrackingForHostGesture() },
                                onResizeStart = {
                                    activeResizeWidgetId = widget.appWidgetId
                                    resizeRawHeightDp = sizing.targetHeightDp.value
                                    resizeSnappedHeightDp = snapWidgetHeightToStepDp(
                                        rawHeightDp = sizing.targetHeightDp.value,
                                        range = resizeRange
                                    )
                                },
                                onResizeDeltaDp = { deltaDp ->
                                    resizeRawHeightDp = (resizeRawHeightDp + deltaDp)
                                        .coerceIn(resizeRange.start.value, resizeRange.endInclusive.value)
                                    resizeSnappedHeightDp = snapWidgetHeightToStepDp(
                                        rawHeightDp = resizeRawHeightDp,
                                        range = resizeRange
                                    )
                                },
                                onResizeEnd = {
                                    val finalDp = resizeSnappedHeightDp ?: snapWidgetHeightToStepDp(
                                        rawHeightDp = resizeRawHeightDp,
                                        range = resizeRange
                                    )
                                    clearResizeState()
                                    onResizeWidget(widget.appWidgetId, finalDp)
                                },
                                onReorderStart = {
                                    draggingWidgetId = widget.appWidgetId
                                    dragOffsetX = 0f
                                    dragOffsetY = 0f
                                    isOverRemoveZone = false
                                },
                                onReorderDrag = { deltaInContainer, pointerInContainer ->
                                    dragOffsetX += deltaInContainer.x
                                    dragOffsetY += deltaInContainer.y
                                    dragPointerInContainer = pointerInContainer
                                    updateRemoveZoneHover(pointerInContainer)

                                    val currentInfo = gridState.layoutInfo.visibleItemsInfo
                                        .firstOrNull { it.key == widget.appWidgetId }
                                        ?: return@widgetHoldGesture
                                    val draggedCenterX = currentInfo.offset.x + currentInfo.size.width / 2f + dragOffsetX
                                    val draggedCenterY = currentInfo.offset.y + currentInfo.size.height / 2f + dragOffsetY
                                    val targetInfo = gridState.layoutInfo.visibleItemsInfo
                                        .firstOrNull { info ->
                                            info.index in localWidgets.indices &&
                                                info.key != widget.appWidgetId &&
                                                draggedCenterX >= info.offset.x &&
                                                draggedCenterX <= info.offset.x + info.size.width &&
                                                draggedCenterY >= info.offset.y &&
                                                draggedCenterY <= info.offset.y + info.size.height
                                        }
                                        ?: return@widgetHoldGesture
                                    val from = localWidgets.indexOfFirst { it.appWidgetId == widget.appWidgetId }
                                    val to = targetInfo.index
                                    if (from in localWidgets.indices && to in localWidgets.indices && from != to) {
                                        val mutable = localWidgets.toMutableList()
                                        val moved = mutable.removeAt(from)
                                        mutable.add(to, moved)
                                        localWidgets = mutable
                                        dragOffsetX += (currentInfo.offset.x - targetInfo.offset.x).toFloat()
                                        dragOffsetY += (currentInfo.offset.y - targetInfo.offset.y).toFloat()
                                    }
                                },
                                onReorderEnd = {
                                    val removeSelected = isOverRemoveZone
                                    val updatedList = localWidgets.toList()
                                    clearDragState()
                                    if (removeSelected) {
                                        onRemoveWidget(widget)
                                    } else {
                                        onReorderWidgets(updatedList)
                                    }
                                },
                                onGestureCancel = {
                                    clearResizeState()
                                    clearDragState()
                                }
                            )
                    ) {
                        Surface(
                            shape = squareShape,
                            tonalElevation = 0.dp,
                            color = lerp(
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                0.6f
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(cellSize)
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
                                            Modifier.border(2.5.dp, MaterialTheme.colorScheme.error, squareShape)
                                        isDragging || isResizing ->
                                            Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, squareShape)
                                        isFocused ->
                                            Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, squareShape)
                                        else -> Modifier
                                    }
                                )
                                .onPreviewKeyEvent { keyEvent ->
                                    if (isTopRow &&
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
                                .clip(squareShape)
                                .testTag("widget_grid_square_${widget.appWidgetId}")
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                val contentMod = if (displayCoversFull) {
                                    Modifier.fillMaxSize()
                                } else {
                                    Modifier.size(width = sizing.targetWidthDp, height = displayHeightDp)
                                }
                                Box(
                                    modifier = contentMod
                                        .clip(squareShape)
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

                item(
                    key = "widgets_add_footer",
                    span = { GridItemSpan(maxLineSpan) }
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
            visible = draggingWidgetId != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = topContentInset + 8.dp)
                .zIndex(20f)
        ) {
            WidgetRemoveDropTarget(
                isHighlighted = isOverRemoveZone,
                modifier = Modifier.onGloballyPositioned { coords ->
                    removeZoneRectInContainer = containerCoords?.let { root ->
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

            val isResize = currentCanResize && isWidgetBottomCornerTouch(downPos, itemSize, cornerSizePx)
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
                .clip(RoundedCornerShape(22.dp))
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

    var pendingBindWidgetId by remember { mutableStateOf<Int?>(null) }
    var pendingBindProvider by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }

    fun finishBinding(widgetId: Int, info: AppWidgetProviderInfo) {
        val label = runCatching { info.loadLabel(pm).toString() }.getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: info.provider.shortClassName.removePrefix(".")
        val placed = PlacedWidget(
            appWidgetId = widgetId,
            providerPackage = info.provider.packageName,
            providerClass = info.provider.className,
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

    val providers = remember(hostController, pm) {
        hostController.installedProvidersSafe().map { info ->
            val widgetLabel = runCatching { info.loadLabel(pm).toString() }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: info.provider.shortClassName.removePrefix(".")
            val appLabel = runCatching {
                val appInfo = pm.getApplicationInfo(info.provider.packageName, 0)
                pm.getApplicationLabel(appInfo).toString()
            }.getOrNull().orEmpty()
            WidgetProviderEntry(
                info = info,
                widgetLabel = widgetLabel,
                appLabel = appLabel.ifBlank { info.provider.packageName }
            )
        }.sortedWith(
            compareBy<WidgetProviderEntry> { it.appLabel.lowercase() }
                .thenBy { it.widgetLabel.lowercase() }
        )
    }

    val filteredProviders = remember(providers, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            providers
        } else {
            providers.filter { entry ->
                entry.widgetLabel.contains(q, ignoreCase = true) ||
                    entry.appLabel.contains(q, ignoreCase = true)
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
                        text = "Add Widget",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search widgets or apps...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("widget_picker_search")
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (filteredProviders.isEmpty()) {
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
                                text = if (providers.isEmpty()) "No app widgets available"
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
                            items = filteredProviders,
                            key = { _, entry ->
                                "${entry.info.provider.packageName}/${entry.info.provider.className}"
                            }
                        ) { _, entry ->
                            WidgetProviderCard(
                                entry = entry,
                                onClick = { selectProvider(entry.info) }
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
    val appLabel: String
)

@Composable
private fun WidgetProviderCard(
    entry: WidgetProviderEntry,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val previewBitmap = remember(entry.info.provider, context) {
        runCatching {
            val preview: Drawable? =
                entry.info.loadPreviewImage(context, 0) ?: entry.info.loadIcon(context, 0)
            preview?.toBitmap(
                width = (preview.intrinsicWidth.takeIf { it > 0 } ?: 192).coerceIn(48, 384),
                height = (preview.intrinsicHeight.takeIf { it > 0 } ?: 192).coerceIn(48, 384),
                config = Bitmap.Config.ARGB_8888
            )?.asImageBitmap()
        }.getOrNull()
    }
    val sizeLabel = remember(entry.info, density.density) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            entry.info.targetCellWidth > 0 &&
            entry.info.targetCellHeight > 0
        ) {
            "${entry.info.targetCellWidth} × ${entry.info.targetCellHeight}"
        } else {
            val safeDensity = density.density.coerceAtLeast(1f)
            val wDp = (entry.info.minWidth / safeDensity).roundToInt().coerceAtLeast(48)
            val hDp = (entry.info.minHeight / safeDensity).roundToInt().coerceAtLeast(48)
            "${wDp}dp × ${hDp}dp"
        }
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("widget_provider_${entry.info.provider.packageName}_${entry.info.provider.className}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap,
                        contentDescription = entry.widgetLabel,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                } else {
                    Icon(
                        imageVector = WidgetsTabIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.widgetLabel,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${entry.appLabel} • $sizeLabel",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
