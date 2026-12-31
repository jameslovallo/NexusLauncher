package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.GameItem
import com.example.data.model.GameType
import com.example.data.repository.GameRepository
import com.example.ui.theme.NexusShape

// Header icon widths and the row padding that centers each 40dp action icon under them.
private val ContextMenuHeaderIconSize = 54.dp
private val ContextMenuGameHeaderHeight = 72.dp
private val ContextMenuHeaderPosterWidth = 48.dp
private val ContextMenuItemIconSize = 40.dp
private val ContextMenuItemEndPadding = 12.dp

/** Start padding that centers a row's 40dp icon under the 54dp app icon or 48dp game poster. */
internal fun contextMenuItemStartPadding(isGame: Boolean): Dp {
    val headerWidth = if (isGame) ContextMenuHeaderPosterWidth else ContextMenuHeaderIconSize
    return (headerWidth - ContextMenuItemIconSize) / 2
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemContextMenuSheet(
    item: GameItem,
    canDelete: Boolean = true,
    isFavoritesFull: Boolean = false,
    onCustomize: () -> Unit,
    onRenameTitle: ((String) -> Unit)? = null,
    canResetNameAndIcon: Boolean = false,
    onResetNameAndIcon: () -> Unit = {},
    onMove: () -> Unit,
    onMoveToFolder: () -> Unit = {},
    onRemoveFromFolder: () -> Unit = {},
    onManageFolderApps: () -> Unit = {},
    onToggleFavorite: () -> Unit,
    onRemoveFromRecents: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onHide: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isTv = isTelevisionMode()
    val isFolder = item.type == GameType.FOLDER
    val rowStartPadding = contextMenuItemStartPadding(item.isGame)
    val firstActionFocusRequester = remember { FocusRequester() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = if (isTv) 680.dp else BottomSheetDefaults.SheetMaxWidth,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = NexusShape.sheet
    ) {
        LaunchedEffect(item.id) {
            withFrameNanos { }
            runCatching { firstActionFocusRequester.requestFocus() }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .consumeOrphanedSelectKeyEvents()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            ContextMenuHeaderBar(
                item = item,
                subtitle = item.displayCategory,
                onCustomize = onCustomize,
                onOpenAppInfo = onOpenAppInfo,
                onRenameTitle = onRenameTitle
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(8.dp))

            // Folder-specific action or Move to Apps/Games for normal items
            if (isFolder) {
                ContextMenuItemRow(
                    icon = Icons.Default.Apps,
                    title = "Manage folder apps",
                    onClick = onManageFolderApps,
                    testTag = "context_menu_manage_folder",
                    startPadding = rowStartPadding,
                    modifier = Modifier.focusRequester(firstActionFocusRequester)
                )
            } else if (item.isGame) {
                ContextMenuItemRow(
                    icon = Icons.Default.Apps,
                    title = "Move to Apps",
                    onClick = onMove,
                    testTag = "context_menu_move_to_apps",
                    startPadding = rowStartPadding,
                    modifier = Modifier.focusRequester(firstActionFocusRequester)
                )
            } else {
                ContextMenuItemRow(
                    icon = Icons.Default.SportsEsports,
                    title = "Move to Games",
                    onClick = onMove,
                    testTag = "context_menu_move_to_games",
                    startPadding = rowStartPadding,
                    modifier = Modifier.focusRequester(firstActionFocusRequester)
                )
                ContextMenuItemRow(
                    icon = Icons.Default.CreateNewFolder,
                    title = if (item.folderId != null) "Move to another folder" else "Move to folder",
                    onClick = onMoveToFolder,
                    testTag = "context_menu_move_to_folder",
                    startPadding = rowStartPadding
                )
                if (item.folderId != null) {
                    ContextMenuItemRow(
                        icon = Icons.Default.DriveFileMove,
                        title = "Remove from folder",
                        onClick = onRemoveFromFolder,
                        testTag = "context_menu_remove_from_folder",
                        startPadding = rowStartPadding
                    )
                }
            }

            // Action 3: Favorite toggle (apps & folders; games are ordered by recency)
            if (!item.isGame) {
                ContextMenuItemRow(
                    icon = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    title = if (item.isFavorite) "Remove from favorites" else "Add to favorites",
                    subtitle = if (!item.isFavorite && isFavoritesFull) {
                        "Limit of ${GameRepository.MAX_FAVORITES} favorites reached"
                    } else {
                        null
                    },
                    onClick = onToggleFavorite,
                    testTag = "context_menu_favorite",
                    startPadding = rowStartPadding
                )
            }

            // Games at the top of the grid are the recently played ones; let the user
            // drop one back into the alphabetical tail without deleting it.
            if (item.isGame && item.lastPlayedTimestamp > 0L) {
                ContextMenuItemRow(
                    icon = Icons.Default.History,
                    title = "Remove from recents",
                    onClick = onRemoveFromRecents,
                    testTag = "context_menu_remove_recent",
                    startPadding = rowStartPadding
                )
            }

            // Restores the original name and default icon; shown only when one was changed.
            if (canResetNameAndIcon) {
                ContextMenuItemRow(
                    icon = Icons.Default.RestartAlt,
                    title = "Reset name and icon",
                    onClick = onResetNameAndIcon,
                    testTag = "context_menu_reset_name_icon",
                    startPadding = rowStartPadding
                )
            }

            // Action 5: Hide from the library (restorable from Settings)
            ContextMenuItemRow(
                icon = Icons.Default.VisibilityOff,
                title = "Hide from library",
                onClick = onHide,
                testTag = "context_menu_hide",
                startPadding = rowStartPadding
            )

            if (canDelete) {
                // Explicit destructive action: uninstall a native app, delete a folder/shortcut,
                // or remove a game tile from the library. Hidden for protected/system apps.
                val isNativeApp = item.type == GameType.INSTALLED_APP &&
                    !item.packageName.isNullOrBlank()
                val deleteLabel = when {
                    isFolder -> "Delete folder"
                    isNativeApp -> "Uninstall app"
                    item.isGame -> "Remove from library"
                    else -> "Delete shortcut"
                }

                ContextMenuItemRow(
                    icon = Icons.Default.Delete,
                    title = deleteLabel,
                    onClick = onDelete,
                    isDestructive = true,
                    testTag = "context_menu_delete",
                    startPadding = rowStartPadding
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Shared top customization bar for context menus: apps, shortcuts and games edit the title
 * in place and open the customizer from the icon or poster.
 */
@Composable
internal fun ContextMenuHeaderBar(
    item: GameItem,
    subtitle: String,
    onCustomize: () -> Unit,
    onOpenAppInfo: () -> Unit,
    headerTestTag: String = "context_menu_header",
    appInfoTestTag: String = "context_menu_app_info",
    onRenameTitle: ((String) -> Unit)? = null
) {
    // Every item renames in place and opens its customizer from the icon or poster.
    val canEditTitle = onRenameTitle != null
    // The header pill stays transparent until it is pressed or focused with a controller.
    val headerInteractionSource = remember { MutableInteractionSource() }
    val headerPressed by headerInteractionSource.collectIsPressedAsState()
    val headerFocused by headerInteractionSource.collectIsFocusedAsState()
    val headerBackground by animateColorAsState(
        targetValue = when {
            headerPressed -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
            headerFocused -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f)
            else -> Color.Transparent
        },
        label = "context_menu_header_background"
    )

    var isEditingTitle by remember(item.id) { mutableStateOf(false) }
    var titleValue by remember(item.id) { mutableStateOf(TextFieldValue(item.title)) }
    var titleHadFocus by remember(item.id) { mutableStateOf(false) }
    val titleFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(item.id, item.title) {
        if (!isEditingTitle) {
            titleValue = TextFieldValue(item.title)
        }
    }

    LaunchedEffect(isEditingTitle) {
        if (isEditingTitle) {
            titleValue = TextFieldValue(
                text = item.title,
                selection = TextRange(0, item.title.length)
            )
            withFrameNanos { }
            runCatching { titleFocusRequester.requestFocus() }
        } else {
            titleHadFocus = false
        }
    }

    val commitTitle = {
        if (isEditingTitle) {
            val trimmed = titleValue.text.trim()
            if (trimmed.isNotBlank() && trimmed != item.title) {
                onRenameTitle?.invoke(trimmed)
            }
            isEditingTitle = false
            keyboardController?.hide()
        }
    }

    // Game headers draw a 2:3 poster at the full header height (72dp tall, 48dp wide) and
    // line the text up with its bottom edge. App headers keep the 54dp icon row.
    val headerHeight = if (item.isGame) ContextMenuGameHeaderHeight else ContextMenuHeaderIconSize
    val headerShape = if (item.isGame) NexusShape.card else CircleShape
    val headerVerticalAlignment = if (item.isGame) Alignment.Bottom else Alignment.CenterVertically

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = headerHeight)
                .background(headerBackground, headerShape)
                .then(
                    if (headerFocused) {
                        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, headerShape)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (!canEditTitle) {
                        Modifier.clickable(
                            interactionSource = headerInteractionSource,
                            indication = null,
                            onClick = onCustomize
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(end = 16.dp)
                .testTag(headerTestTag),
            verticalAlignment = headerVerticalAlignment,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!item.isGame) {
                val iconInteraction = remember { MutableInteractionSource() }
                val iconFocused by iconInteraction.collectIsFocusedAsState()
                Box(
                    modifier = Modifier
                        .size(ContextMenuHeaderIconSize)
                        .clip(CircleShape)
                        .then(
                            if (iconFocused) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            } else {
                                Modifier
                            }
                        )
                        .clickable(
                            interactionSource = iconInteraction,
                            indication = null,
                            onClick = onCustomize
                        )
                        .testTag("${headerTestTag}_icon"),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(app = item, size = ContextMenuHeaderIconSize)
                }
            } else {
                val previewImage = item.posterUrl ?: item.heroBannerUrl ?: item.iconUrl
                val posterInteraction = remember { MutableInteractionSource() }
                val posterFocused by posterInteraction.collectIsFocusedAsState()
                Box(
                    modifier = Modifier
                        .height(headerHeight)
                        .width(ContextMenuHeaderPosterWidth)
                        .clip(NexusShape.posterPreview)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .then(
                            if (posterFocused) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.primary, NexusShape.posterPreview)
                            } else {
                                Modifier
                            }
                        )
                        .clickable(
                            interactionSource = posterInteraction,
                            indication = null,
                            onClick = onCustomize
                        )
                        .testTag("${headerTestTag}_poster"),
                    contentAlignment = Alignment.Center
                ) {
                    if (!previewImage.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(previewImage)
                                .crossfade(false)
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                if (canEditTitle) {
                    if (isEditingTitle) {
                        BasicTextField(
                            value = titleValue,
                            onValueChange = { titleValue = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { commitTitle() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(titleFocusRequester)
                                .onFocusChanged { state ->
                                    if (state.isFocused) {
                                        titleHadFocus = true
                                    } else if (titleHadFocus && isEditingTitle) {
                                        commitTitle()
                                    }
                                }
                                .testTag("context_menu_title_input")
                        )
                    } else {
                        Text(
                            text = item.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(NexusShape.control)
                                .clickable { isEditingTitle = true }
                                .testTag("context_menu_title")
                        )
                    }
                } else {
                    Text(
                        text = item.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            if (item.type == GameType.INSTALLED_APP && item.packageName != null) {
                IconButton(
                    onClick = onOpenAppInfo,
                    modifier = Modifier.testTag(appInfoTestTag)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Open app info in system settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextMenuItemRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isDestructive: Boolean = false,
    startPadding: Dp = contextMenuItemStartPadding(isGame = false)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val shape = NexusShape.control
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (isFocused) {
                    Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        .border(2.dp, MaterialTheme.colorScheme.primary, shape)
                } else {
                    Modifier
                }
            )
            .clickable(interactionSource = interactionSource, indication = null) { onClick() }
            .padding(start = startPadding, top = 12.dp, end = ContextMenuItemEndPadding, bottom = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(ContextMenuItemIconSize)
                .testTag("${testTag}_icon")
                .clip(NexusShape.control)
                .background(
                    if (isDestructive) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.surfaceContainerHighest
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDestructive) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
