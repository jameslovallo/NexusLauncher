package com.example.ui.components

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Padding
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.drawable.toBitmap
import com.example.data.service.PlacedWidget
import com.example.data.service.WIDGET_GRID_SPACING
import com.example.data.service.WIDGET_INTERNAL_PADDING_STEP_DP
import com.example.data.service.WIDGET_MAX_INTERNAL_PADDING_DP
import com.example.data.service.WIDGET_MIN_INTERNAL_PADDING_DP
import com.example.data.service.WIDGET_UNIFORM_PADDING_DP
import com.example.data.service.WidgetCapabilities
import com.example.data.service.WidgetSizingSpec
import com.example.data.service.canResizeWidgetVertically
import com.example.data.service.isLargeWidgetGridDevice
import com.example.data.service.resolveGridSquareWidgetSize
import com.example.data.service.resolvePhoneWidgetSize
import com.example.data.service.resolveResponsiveWidgetGridColumns
import com.example.data.service.resolveWidgetSquareCellSize
import com.example.data.service.resolveWidgetVerticalResizeRange
import kotlin.math.roundToInt

private val DEFAULT_WIDGET_CARD_CORNER_RADIUS = 28.dp
private const val WIDGET_RESIZE_STEP_DP = 36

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
    resizingWidgetId: Int? = null,
    onAddWidgetClick: () -> Unit,
    onWidgetLongClick: (PlacedWidget) -> Unit,
    onResizeWidget: (appWidgetId: Int, heightDp: Int?) -> Unit = { _, _ -> },
    onFinishResizing: () -> Unit = {},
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
    val navigationBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BackHandler(enabled = resizingWidgetId != null, onBack = onFinishResizing)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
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
        if (widgets.isEmpty()) {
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

        if (!isLargeDevice) {
            val shape = RoundedCornerShape(widgetCornerRadius)
            LazyColumn(
                state = listState,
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
                    items = widgets,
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
                    val isResizing = resizingWidgetId == widget.appWidgetId && canResizeWidgetVertically(caps)
                    val resizeRange = remember(caps) { resolveWidgetVerticalResizeRange(caps) }
                    var dragHeightDp by remember(widget.appWidgetId, sizing.targetHeightDp) {
                        mutableFloatStateOf(sizing.targetHeightDp.value)
                    }
                    LaunchedEffect(sizing.targetHeightDp, isResizing) {
                        dragHeightDp = sizing.targetHeightDp.value
                    }
                    val displayHeightDp = if (isResizing) {
                        dragHeightDp.dp.coerceIn(resizeRange.start, resizeRange.endInclusive)
                    } else {
                        sizing.targetHeightDp
                    }
                    val displaySizing = sizing.copy(targetHeightDp = displayHeightDp)

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth()) {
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
                                    .focusProperties { canFocus = focusEnabled }
                                    .then(
                                        when {
                                            isResizing -> Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape)
                                            isFocused -> Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, shape)
                                            else -> Modifier
                                        }
                                    )
                                    .onPreviewKeyEvent { keyEvent ->
                                        if (index == 0 &&
                                            !isResizing &&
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
                                    .semantics {
                                        onLongClick(label = "Widget options") {
                                            onWidgetLongClick(widget)
                                            true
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
                                                sizing = sizing,
                                                hostController = hostController,
                                                interactionSource = interaction,
                                                onLongClick = { onWidgetLongClick(widget) }
                                            )
                                        }
                                    }
                                }
                            }

                            if (isResizing) {
                                WidgetResizeDragHandle(
                                    appWidgetId = widget.appWidgetId,
                                    onDragDeltaPx = { deltaPx ->
                                        val deltaDp = deltaPx / density.density.coerceAtLeast(1f)
                                        dragHeightDp = (dragHeightDp + deltaDp)
                                            .coerceIn(resizeRange.start.value, resizeRange.endInclusive.value)
                                    },
                                    onDragFinished = {
                                        val finalDp = dragHeightDp.roundToInt()
                                            .coerceIn(resizeRange.start.value.roundToInt(), resizeRange.endInclusive.value.roundToInt())
                                        onResizeWidget(widget.appWidgetId, finalDp)
                                    },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }

                        if (isResizing) {
                            WidgetResizeControlsBar(
                                heightDp = displayHeightDp.value.roundToInt(),
                                minHeightDp = resizeRange.start.value.roundToInt(),
                                maxHeightDp = resizeRange.endInclusive.value.roundToInt(),
                                hasCustomHeight = widget.customHeightDp != null,
                                onStepDelta = { delta ->
                                    val nextDp = (displayHeightDp.value.roundToInt() + delta)
                                        .coerceIn(resizeRange.start.value.roundToInt(), resizeRange.endInclusive.value.roundToInt())
                                    dragHeightDp = nextDp.toFloat()
                                    onResizeWidget(widget.appWidgetId, nextDp)
                                },
                                onReset = { onResizeWidget(widget.appWidgetId, null) },
                                onDone = onFinishResizing,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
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
                    items = widgets,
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
                    val isResizing = resizingWidgetId == widget.appWidgetId && canResizeWidgetVertically(caps)
                    val resizeRange = remember(caps, cellSize) {
                        val rawRange = resolveWidgetVerticalResizeRange(caps, maxCapDp = cellSize)
                        minOf(rawRange.start, cellSize)..minOf(rawRange.endInclusive, cellSize)
                    }
                    var dragHeightDp by remember(widget.appWidgetId, sizing.targetHeightDp) {
                        mutableFloatStateOf(sizing.targetHeightDp.value)
                    }
                    LaunchedEffect(sizing.targetHeightDp, isResizing) {
                        dragHeightDp = sizing.targetHeightDp.value
                    }
                    val displayHeightDp = if (isResizing) {
                        dragHeightDp.dp.coerceIn(resizeRange.start, resizeRange.endInclusive)
                    } else {
                        sizing.targetHeightDp
                    }
                    val displayCoversFull = sizing.targetWidthDp >= cellSize - 0.5.dp &&
                        displayHeightDp >= cellSize - 0.5.dp
                    val displaySizing = sizing.copy(
                        targetHeightDp = displayHeightDp,
                        coversFullContainer = displayCoversFull
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth()) {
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
                                    .focusProperties { canFocus = focusEnabled }
                                    .then(
                                        when {
                                            isResizing -> Modifier.border(2.dp, MaterialTheme.colorScheme.primary, squareShape)
                                            isFocused -> Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, squareShape)
                                            else -> Modifier
                                        }
                                    )
                                    .onPreviewKeyEvent { keyEvent ->
                                        if (isTopRow &&
                                            !isResizing &&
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
                                    .semantics {
                                        onLongClick(label = "Widget options") {
                                            onWidgetLongClick(widget)
                                            true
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
                                                sizing = sizing,
                                                hostController = hostController,
                                                interactionSource = interaction,
                                                onLongClick = { onWidgetLongClick(widget) }
                                            )
                                        }
                                    }
                                }
                            }

                            if (isResizing) {
                                WidgetResizeDragHandle(
                                    appWidgetId = widget.appWidgetId,
                                    onDragDeltaPx = { deltaPx ->
                                        val deltaDp = deltaPx / density.density.coerceAtLeast(1f)
                                        dragHeightDp = (dragHeightDp + deltaDp)
                                            .coerceIn(resizeRange.start.value, resizeRange.endInclusive.value)
                                    },
                                    onDragFinished = {
                                        val finalDp = dragHeightDp.roundToInt()
                                            .coerceIn(resizeRange.start.value.roundToInt(), resizeRange.endInclusive.value.roundToInt())
                                        onResizeWidget(widget.appWidgetId, finalDp)
                                    },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }

                        if (isResizing) {
                            WidgetResizeControlsBar(
                                heightDp = displayHeightDp.value.roundToInt(),
                                minHeightDp = resizeRange.start.value.roundToInt(),
                                maxHeightDp = resizeRange.endInclusive.value.roundToInt(),
                                hasCustomHeight = widget.customHeightDp != null,
                                onStepDelta = { delta ->
                                    val nextDp = (displayHeightDp.value.roundToInt() + delta)
                                        .coerceIn(resizeRange.start.value.roundToInt(), resizeRange.endInclusive.value.roundToInt())
                                    dragHeightDp = nextDp.toFloat()
                                    onResizeWidget(widget.appWidgetId, nextDp)
                                },
                                onReset = { onResizeWidget(widget.appWidgetId, null) },
                                onDone = onFinishResizing,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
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
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DefaultHostedWidgetContent(
    widget: PlacedWidget,
    sizing: WidgetSizingSpec,
    hostController: AppWidgetHostController,
    interactionSource: MutableInteractionSource,
    onLongClick: () -> Unit
) {
    val context = LocalContext.current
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
                    (hostView as? NexusAppWidgetHostView)?.apply {
                        onWidgetLongPress = onLongClick
                        setWidgetInternalPaddingDp(widget.effectiveInternalPaddingDp)
                    }
                }
            },
            update = { view ->
                (view as? NexusAppWidgetHostView)?.apply {
                    onWidgetLongPress = onLongClick
                    setWidgetInternalPaddingDp(widget.effectiveInternalPaddingDp)
                }
                hostController.updateWidgetViewSize(view, widthDpInt, heightDpInt)
            },
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {}
                )
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onLongClick,
                    onLongClick = onLongClick
                )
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
                    text = "Tap or long-press to manage",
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
private fun WidgetResizeDragHandle(
    appWidgetId: Int,
    onDragDeltaPx: (Float) -> Unit,
    onDragFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .pointerInput(appWidgetId) {
                detectVerticalDragGestures(
                    onDragEnd = onDragFinished,
                    onDragCancel = onDragFinished,
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        onDragDeltaPx(dragAmount)
                    }
                )
            }
            .testTag("widget_resize_handle_$appWidgetId"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .padding(bottom = 6.dp)
                .size(width = 48.dp, height = 5.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
private fun WidgetResizeControlsBar(
    heightDp: Int,
    minHeightDp: Int,
    maxHeightDp: Int,
    hasCustomHeight: Boolean,
    onStepDelta: (Int) -> Unit,
    onReset: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 4.dp,
        modifier = modifier.testTag("widget_resize_controls_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onStepDelta(-WIDGET_RESIZE_STEP_DP) },
                    enabled = heightDp > minHeightDp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("widget_resize_shorter")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease widget height"
                    )
                }
                Text(
                    text = "${heightDp}dp",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = { onStepDelta(WIDGET_RESIZE_STEP_DP) },
                    enabled = heightDp < maxHeightDp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("widget_resize_taller")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase widget height"
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hasCustomHeight) {
                    IconButton(
                        onClick = onReset,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("widget_resize_reset")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset widget height"
                        )
                    }
                }
                FilledTonalButton(
                    onClick = onDone,
                    shape = CircleShape,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("widget_resize_done")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Done", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun WidgetActionsDialog(
    widget: PlacedWidget,
    canMoveEarlier: Boolean,
    canMoveLater: Boolean,
    canResizeVertically: Boolean = false,
    isReconfigurable: Boolean,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
    onResizeVertically: () -> Unit = {},
    onToggleUniformPadding: (Boolean) -> Unit = {},
    onChangeInternalPadding: (Int) -> Unit = {},
    onReconfigure: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = widget.label.ifBlank { "Widget" },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (canMoveEarlier) {
                    WidgetActionRow(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        label = "Move Earlier",
                        onClick = onMoveEarlier,
                        testTag = "widget_action_move_earlier"
                    )
                }
                if (canMoveLater) {
                    WidgetActionRow(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        label = "Move Later",
                        onClick = onMoveLater,
                        testTag = "widget_action_move_later"
                    )
                }
                if (canResizeVertically) {
                    WidgetActionRow(
                        icon = Icons.Default.Height,
                        label = "Resize Vertically",
                        onClick = onResizeVertically,
                        testTag = "widget_action_resize"
                    )
                }
                val activePaddingDp = widget.effectiveInternalPaddingDp
                WidgetToggleActionRow(
                    icon = Icons.Default.Padding,
                    label = "Uniform Padding",
                    subtitle = if (activePaddingDp != null) {
                        "${activePaddingDp}dp inner padding, widget background stripped"
                    } else {
                        "Use widget's default padding & background"
                    },
                    checked = activePaddingDp != null,
                    onCheckedChange = onToggleUniformPadding,
                    testTag = "widget_action_uniform_padding"
                )
                AnimatedVisibility(visible = activePaddingDp != null) {
                    val currentPad = activePaddingDp ?: WIDGET_UNIFORM_PADDING_DP.value.roundToInt()
                    val sliderSteps = ((WIDGET_MAX_INTERNAL_PADDING_DP - WIDGET_MIN_INTERNAL_PADDING_DP) /
                        WIDGET_INTERNAL_PADDING_STEP_DP) - 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 4.dp, bottom = 4.dp)
                            .testTag("widget_padding_controls"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                onChangeInternalPadding(
                                    (currentPad - WIDGET_INTERNAL_PADDING_STEP_DP)
                                        .coerceAtLeast(WIDGET_MIN_INTERNAL_PADDING_DP)
                                )
                            },
                            enabled = currentPad > WIDGET_MIN_INTERNAL_PADDING_DP,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("widget_padding_decrease")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Decrease inner widget padding"
                            )
                        }
                        Slider(
                            value = currentPad.toFloat(),
                            onValueChange = { raw ->
                                val stepped = ((raw / WIDGET_INTERNAL_PADDING_STEP_DP).roundToInt() *
                                    WIDGET_INTERNAL_PADDING_STEP_DP)
                                    .coerceIn(WIDGET_MIN_INTERNAL_PADDING_DP, WIDGET_MAX_INTERNAL_PADDING_DP)
                                onChangeInternalPadding(stepped)
                            },
                            valueRange = WIDGET_MIN_INTERNAL_PADDING_DP.toFloat()..WIDGET_MAX_INTERNAL_PADDING_DP.toFloat(),
                            steps = sliderSteps,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("widget_padding_slider")
                        )
                        IconButton(
                            onClick = {
                                onChangeInternalPadding(
                                    (currentPad + WIDGET_INTERNAL_PADDING_STEP_DP)
                                        .coerceAtMost(WIDGET_MAX_INTERNAL_PADDING_DP)
                                )
                            },
                            enabled = currentPad < WIDGET_MAX_INTERNAL_PADDING_DP,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("widget_padding_increase")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increase inner widget padding"
                            )
                        }
                    }
                }
                if (isReconfigurable) {
                    WidgetActionRow(
                        icon = Icons.Default.Tune,
                        label = "Configure Widget",
                        onClick = onReconfigure,
                        testTag = "widget_action_configure"
                    )
                }
                WidgetActionRow(
                    icon = Icons.Default.Delete,
                    label = "Remove Widget",
                    isDestructive = true,
                    onClick = onRemove,
                    testTag = "widget_action_remove"
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun WidgetToggleActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = null
        )
    }
}

@Composable
private fun WidgetActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    val contentColor = if (isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor
        )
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
