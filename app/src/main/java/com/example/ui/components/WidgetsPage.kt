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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusGroup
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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.drawable.toBitmap
import com.example.data.service.PlacedWidget
import com.example.data.service.WIDGET_GRID_SPACING
import com.example.data.service.WidgetCapabilities
import com.example.data.service.WidgetSizingSpec
import com.example.data.service.isLargeWidgetGridDevice
import com.example.data.service.resolveGridSquareWidgetSize
import com.example.data.service.resolvePhoneWidgetSize
import com.example.data.service.resolveResponsiveWidgetGridColumns
import com.example.data.service.resolveWidgetSquareCellSize
import kotlin.math.roundToInt

private val WIDGET_CARD_CORNER_RADIUS = 24.dp
private val WIDGET_GRID_TONAL_ELEVATION = 3.dp

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun WidgetsPage(
    widgets: List<PlacedWidget>,
    showFocusEffects: Boolean,
    focusEnabled: Boolean = true,
    firstItemFocusRequester: FocusRequester? = null,
    onAddWidgetClick: () -> Unit,
    onWidgetLongClick: (PlacedWidget) -> Unit,
    onNavigateUpToNav: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    gridState: LazyGridState = rememberLazyGridState(),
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

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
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
                    .padding(bottom = navigationBarInset)
            )
            return@BoxWithConstraints
        }

        val horizontalPadding = 16.dp
        val availableWidth = (maxWidth - horizontalPadding * 2).coerceAtLeast(120.dp)

        if (!isLargeDevice) {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(WIDGET_GRID_SPACING),
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 12.dp,
                    bottom = 24.dp + navigationBarInset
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
                    val sizing = resolvePhoneWidgetSize(caps, availableWidth)
                    val interaction = remember { MutableInteractionSource() }
                    val rawFocused by interaction.collectIsFocusedAsState()
                    val isFocused = showFocusEffects && rawFocused
                    val shape = RoundedCornerShape(WIDGET_CARD_CORNER_RADIUS)

                    Surface(
                        shape = shape,
                        tonalElevation = WIDGET_GRID_TONAL_ELEVATION,
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(sizing.targetHeightDp)
                            .then(
                                if (index == 0 && firstItemFocusRequester != null) {
                                    Modifier.focusRequester(firstItemFocusRequester)
                                } else {
                                    Modifier
                                }
                            )
                            .focusProperties { canFocus = focusEnabled }
                            .then(
                                if (isFocused) {
                                    Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, shape)
                                } else {
                                    Modifier
                                }
                            )
                            .onPreviewKeyEvent { keyEvent ->
                                if (index == 0 &&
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
                                Modifier.size(width = sizing.targetWidthDp, height = sizing.targetHeightDp)
                            }
                            Box(
                                modifier = contentMod
                                    .clip(shape)
                                    .testTag("widget_content_${widget.appWidgetId}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (widgetContentSlot != null) {
                                    widgetContentSlot(widget, sizing)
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
            val squareShape = RoundedCornerShape(WIDGET_CARD_CORNER_RADIUS)

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                state = gridState,
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 12.dp,
                    bottom = 24.dp + navigationBarInset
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
                    val sizing = resolveGridSquareWidgetSize(caps, cellSize)
                    val interaction = remember { MutableInteractionSource() }
                    val rawFocused by interaction.collectIsFocusedAsState()
                    val isFocused = showFocusEffects && rawFocused
                    val isTopRow = index < columns

                    Surface(
                        shape = squareShape,
                        tonalElevation = WIDGET_GRID_TONAL_ELEVATION,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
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
                                if (isFocused) {
                                    Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, squareShape)
                                } else {
                                    Modifier
                                }
                            )
                            .onPreviewKeyEvent { keyEvent ->
                                if (isTopRow &&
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
                            val contentMod = if (sizing.coversFullContainer) {
                                Modifier.fillMaxSize()
                            } else {
                                Modifier.size(width = sizing.targetWidthDp, height = sizing.targetHeightDp)
                            }
                            Box(
                                modifier = contentMod
                                    .clip(
                                        if (sizing.coversFullContainer) squareShape
                                        else RoundedCornerShape(16.dp)
                                    )
                                    .testTag("widget_content_${widget.appWidgetId}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (widgetContentSlot != null) {
                                    widgetContentSlot(widget, sizing)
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
                    (hostView as? NexusAppWidgetHostView)?.onWidgetLongPress = onLongClick
                }
            },
            update = { view ->
                (view as? NexusAppWidgetHostView)?.onWidgetLongPress = onLongClick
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
fun WidgetActionsDialog(
    widget: PlacedWidget,
    canMoveEarlier: Boolean,
    canMoveLater: Boolean,
    isReconfigurable: Boolean,
    onMoveEarlier: () -> Unit,
    onMoveLater: () -> Unit,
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
                .displayCutoutPadding()
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal)),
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
