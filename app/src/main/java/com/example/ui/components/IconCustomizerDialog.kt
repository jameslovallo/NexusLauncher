package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameItem
import com.example.data.service.IconPackIcon
import com.example.data.service.IconPackInfo
import com.example.data.service.IconPackOverridesStore
import com.example.ui.theme.NexusShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class IconCustomizerTab(val label: String) {
    THEME_PACK("Theme Pack"),
    CUSTOM_IMAGE("Custom Image")
}

/**
 * App/shortcut icon customizer. The user picks either an icon from the active theme pack
 * or a custom image (local file, gallery photo, or image URL). Name editing happens in
 * place in the context menu, so this sheet only handles the icon.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconCustomizerDialog(
    item: GameItem,
    iconPack: IconPackInfo? = null,
    activeThemeKey: String = IconPackOverridesStore.themeKey(iconPack?.packageName),
    iconPackIcons: List<IconPackIcon> = emptyList(),
    isLoadingIconPackIcons: Boolean = false,
    selectedPackDrawable: String? = null,
    canResetIcon: Boolean = false,
    onApplyIcon: (id: String, iconUrl: String?) -> Unit,
    onSelectIconPackIcon: (id: String, drawableName: String) -> Unit,
    onResetIcon: (id: String) -> Unit = {},
    onDismiss: () -> Unit
) {
    var selectedTab by remember(item.id, iconPack) {
        mutableStateOf(
            if (iconPack != null) IconCustomizerTab.THEME_PACK else IconCustomizerTab.CUSTOM_IMAGE
        )
    }
    var iconQuery by remember(item.id) { mutableStateOf("") }
    var customUrlInput by remember { mutableStateOf("") }
    val filteredIconPackIcons = remember(iconPackIcons, iconQuery) {
        filterIconPackIcons(iconPackIcons, iconQuery)
    }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    BackHandler(onBack = onDismiss)

    val applyPickedUri: (Uri?) -> Unit = { uri ->
        if (uri != null) {
            val safeThemeKey = activeThemeKey.replace(Regex("[^A-Za-z0-9._-]"), "_")
            scope.launch {
                val stored = withContext(Dispatchers.IO) {
                    copyPickedImage(context, item.id, "icon_$safeThemeKey", uri)
                }
                val resolvedUrl = stored ?: uri.toString()
                onApplyIcon(item.id, resolvedUrl)
            }
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = applyPickedUri
    )
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = applyPickedUri
    )

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val closeFocusRequester = remember { FocusRequester() }
    LaunchedEffect(item.id) {
        runCatching { closeFocusRequester.requestFocus() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = NexusShape.sheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .consumeOrphanedSelectKeyEvents()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .testTag("icon_customizer_sheet")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("icon_customizer_preview"),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(app = item, size = 44.dp)
                    }
                    Column {
                        Text(
                            text = "Customize Icon",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.title,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .focusRequester(closeFocusRequester)
                        .testTag("icon_customizer_close_button")
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = { onResetIcon(item.id) },
                enabled = canResetIcon,
                shape = NexusShape.control,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("icon_customizer_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Reset icon to default",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val tabs = remember { IconCustomizerTab.entries.toList() }
            TabRow(
                selectedTabIndex = tabs.indexOf(selectedTab).coerceAtLeast(0),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.primary,
                divider = {},
                modifier = Modifier.clip(NexusShape.control)
            ) {
                tabs.forEach { tab ->
                    val isSelected = selectedTab == tab
                    Tab(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        modifier = Modifier.testTag(
                            if (tab == IconCustomizerTab.THEME_PACK) "icon_customizer_tab_theme_pack"
                            else "icon_customizer_tab_custom_image"
                        ),
                        text = {
                            Text(
                                text = tab.label,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(NexusShape.card)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .padding(12.dp)
            ) {
                when (selectedTab) {
                    IconCustomizerTab.THEME_PACK -> {
                        val pack = iconPack
                        if (pack != null && isLoadingIconPackIcons && iconPackIcons.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        } else if (pack == null || iconPackIcons.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (pack == null) {
                                        "Select an icon theme in Settings to choose from it."
                                    } else {
                                        "No icons found in ${pack.label}."
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxSize()) {
                                OutlinedTextField(
                                    value = iconQuery,
                                    onValueChange = { iconQuery = it },
                                    placeholder = {
                                        Text("Search icons...", fontSize = 13.sp)
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = null
                                        )
                                    },
                                    trailingIcon = {
                                        if (iconQuery.isNotEmpty()) {
                                            IconButton(onClick = { iconQuery = "" }) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Clear icon search"
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("icon_customizer_search")
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                if (filteredIconPackIcons.isEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "No icons match \"${iconQuery.trim()}\".",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    BoxWithConstraints(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                    ) {
                                        val spacing = 8.dp
                                        val columns = maxOf(3, ((maxWidth + spacing) / (72.dp + spacing)).toInt())
                                        val gridState = rememberLazyGridState()
                                        val gridScope = rememberCoroutineScope()
                                        val iconRequesters = remember(filteredIconPackIcons.size) {
                                            List(filteredIconPackIcons.size) { FocusRequester() }
                                        }
                                        LazyVerticalGrid(
                                            columns = GridCells.Fixed(columns),
                                            state = gridState,
                                            verticalArrangement = Arrangement.spacedBy(spacing),
                                            horizontalArrangement = Arrangement.spacedBy(spacing),
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .testTag("icon_customizer_pack_grid")
                                        ) {
                                            itemsIndexed(
                                                filteredIconPackIcons,
                                                key = { _, icon -> icon.drawableName }
                                            ) { index, icon ->
                                                IconPackOptionCard(
                                                    packPackage = pack.packageName,
                                                    icon = icon,
                                                    isSelected = icon.drawableName == selectedPackDrawable,
                                                    onClick = {
                                                        onSelectIconPackIcon(item.id, icon.drawableName)
                                                    },
                                                    modifier = Modifier
                                                        .focusRequester(iconRequesters[index])
                                                        .flatGridDownNextRowFallback(
                                                            index = index,
                                                            columns = columns,
                                                            itemCount = filteredIconPackIcons.size,
                                                            gridState = gridState,
                                                            requesters = iconRequesters,
                                                            scope = gridScope
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    IconCustomizerTab.CUSTOM_IMAGE -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    filePickerLauncher.launch(arrayOf("image/*"))
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("icon_customizer_pick_file")
                            ) {
                                Icon(Icons.Default.Folder, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Choose Image File")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("icon_customizer_pick_gallery")
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Browse Photos")
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = customUrlInput,
                                onValueChange = { customUrlInput = it },
                                label = { Text("https://example.com/icon.png") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (customUrlInput.isNotBlank()) {
                                            onApplyIcon(item.id, customUrlInput.trim())
                                            keyboardController?.hide()
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("icon_customizer_url_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (customUrlInput.isNotBlank()) {
                                        onApplyIcon(item.id, customUrlInput.trim())
                                    }
                                },
                                enabled = customUrlInput.isNotBlank(),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("icon_customizer_apply_url")
                            ) {
                                Icon(Icons.Default.Link, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Apply Image URL")
                            }
                        }
                    }
                }
            }
        }
    }
}
