package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.data.model.GameItem
import com.example.data.service.AmazonLunaService
import com.example.data.service.AppIconStore
import com.example.data.service.GeForceNowService
import com.example.data.service.InstalledAppsManager
import com.example.data.service.MOONLIGHT_PACKAGES
import com.example.data.service.SystemShortcutEntry
import com.example.ui.viewmodel.AddModalSubView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import com.example.ui.theme.NexusShape

@Composable
fun AddContentModal(
    subView: AddModalSubView,
    onNavigateSubView: (AddModalSubView) -> Unit,
    onOpenPlayStore: () -> Unit,
    onOpenMoonlight: (String) -> Unit,
    onAddShortcut: (title: String, url: String, posterUrl: String?) -> Unit,
    onAddGfnGame: (GameItem) -> Unit,
    onAddLunaGame: (GameItem) -> Unit = {},
    onAddSystemLauncherShortcut: (SystemShortcutEntry) -> Unit = {},
    onCreateSystemShortcutResult: (SystemShortcutEntry, Intent, () -> Unit) -> Unit = { _, _, _ -> },
    onOpenHomeSettings: () -> Unit = {},
    onOpenWidgetPicker: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var selectedShortcutAppPackage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(subView) {
        if (subView != AddModalSubView.ADD_SYSTEM_SHORTCUT) {
            selectedShortcutAppPackage = null
        }
    }

    val handleBack: () -> Unit = {
        when {
            subView == AddModalSubView.ADD_SYSTEM_SHORTCUT && selectedShortcutAppPackage != null -> {
                selectedShortcutAppPackage = null
            }
            subView != AddModalSubView.OPTIONS -> {
                onNavigateSubView(AddModalSubView.OPTIONS)
            }
            else -> onDismiss()
        }
    }

    BackHandler(onBack = handleBack)

    val bottomContentPadding =
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp

    Surface(
        modifier = Modifier.fillMaxSize(),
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
                val primaryFocusRequesters = remember {
                    AddModalSubView.entries.associateWith { FocusRequester() }
                }
                val activePrimaryFocusRequester = primaryFocusRequesters.getValue(subView)

                // Header aligned at top, matching Settings
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val backInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = handleBack,
                        interactionSource = backInteraction,
                        modifier = Modifier
                            .tvFocusBorder(backInteraction, shape = CircleShape)
                            .focusProperties {
                                down = activePrimaryFocusRequester
                            }
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
                                    runCatching { activePrimaryFocusRequester.requestFocus() }
                                    true
                                } else {
                                    false
                                }
                            }
                            .testTag("add_modal_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (subView != AddModalSubView.OPTIONS) {
                                "Back to options"
                            } else {
                                "Back"
                            },
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = when (subView) {
                            AddModalSubView.OPTIONS -> "Discover"
                            AddModalSubView.ADD_GFN -> "GeForce"
                            AddModalSubView.ADD_LUNA -> "Luna"
                            AddModalSubView.ADD_WEB_URL -> "Add Web URL"
                            AddModalSubView.ADD_SYSTEM_SHORTCUT -> "Add System Shortcut"
                        },
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Content area filling remaining height
                AnimatedContent(
                    targetState = subView,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "modal_view_anim",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("add_modal_content_container")
                ) { targetView ->
                    val targetPrimaryFocusRequester = primaryFocusRequesters.getValue(targetView)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .focusProperties { canFocus = (subView == targetView) }
                            .focusGroup()
                    ) {
                        when (targetView) {
                            AddModalSubView.OPTIONS -> {
                                OptionsSelectView(
                                    onSelectPlayStore = onOpenPlayStore,
                                    onSelectGfn = { onNavigateSubView(AddModalSubView.ADD_GFN) },
                                    onSelectLuna = { onNavigateSubView(AddModalSubView.ADD_LUNA) },
                                    onSelectMoonlight = onOpenMoonlight,
                                    onSelectWebUrl = { onNavigateSubView(AddModalSubView.ADD_WEB_URL) },
                                    onSelectSystemShortcut = {
                                        selectedShortcutAppPackage = null
                                        onNavigateSubView(AddModalSubView.ADD_SYSTEM_SHORTCUT)
                                    },
                                    onSelectWidget = onOpenWidgetPicker,
                                    bottomContentPadding = bottomContentPadding,
                                    firstOptionFocusRequester = targetPrimaryFocusRequester
                                )
                            }
                            AddModalSubView.ADD_WEB_URL -> {
                                AddShortcutFormView(
                                    onAddShortcut = onAddShortcut,
                                    bottomContentPadding = bottomContentPadding,
                                    titleFocusRequester = targetPrimaryFocusRequester
                                )
                            }
                            AddModalSubView.ADD_GFN -> {
                                AddGfnSearchView(
                                    onGameSelected = onAddGfnGame,
                                    bottomContentPadding = bottomContentPadding,
                                    searchFocusRequester = targetPrimaryFocusRequester
                                )
                            }
                            AddModalSubView.ADD_LUNA -> {
                                AddLunaSearchView(
                                    onGameSelected = onAddLunaGame,
                                    bottomContentPadding = bottomContentPadding,
                                    searchFocusRequester = targetPrimaryFocusRequester
                                )
                            }
                            AddModalSubView.ADD_SYSTEM_SHORTCUT -> {
                                AddSystemShortcutView(
                                    selectedAppPackage = selectedShortcutAppPackage,
                                    onSelectAppPackage = { selectedShortcutAppPackage = it },
                                    onAddLauncherShortcut = onAddSystemLauncherShortcut,
                                    onCreateShortcutResult = onCreateSystemShortcutResult,
                                    onOpenHomeSettings = onOpenHomeSettings,
                                    bottomContentPadding = bottomContentPadding,
                                    searchFocusRequester = targetPrimaryFocusRequester
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val GEFORCE_NOW_PACKAGE_NAME = "com.nvidia.geforcenow"
private const val PLAY_STORE_PACKAGE_NAME = "com.android.vending"

private data class DiscoverOption(
    val icon: ImageVector,
    val title: String,
    val testTag: String,
    val onClick: () -> Unit,
    val appIconUrl: String? = null
)

/** One installed Moonlight fork shown as its own Discover option. */
data class DiscoverMoonlightFork(
    val packageName: String,
    val label: String,
    val iconUrl: String?
)

private val MOONLIGHT_FORK_FALLBACK_LABELS = mapOf(
    "com.butterpollo.client" to "Nightjar",
    "com.butterpollo.client.root" to "Nightjar (root)",
    "com.butterpollo.client.debug" to "Nightjar (debug)",
    "com.limelight" to "Moonlight",
    "com.limelight.noir" to "Artemis",
    "com.limelight.noirdebug" to "Artemis (debug)",
    "com.mohitarora.superartemis" to "Super Artemis",
    "com.leonidas10009.artemis2026" to "Artemis 2026",
    "com.leonidas10009.artemis2026.debug" to "Artemis 2026 (debug)",
    "com.limelight.handheld" to "Artemis Handheld",
    "com.limelight.tcl" to "Moonlight TCL",
    "com.limelight.unofficial" to "Moonlight (unofficial)",
    "com.limelight.root" to "Moonlight (root)"
)

internal const val STOCK_MOONLIGHT_PACKAGE = "com.limelight"

internal fun moonlightForkTestTag(packageName: String): String =
    if (packageName == STOCK_MOONLIGHT_PACKAGE) {
        "option_add_moonlight"
    } else {
        "option_add_${packageName.replace('.', '_')}"
    }

/** Lists the Moonlight forks that are installed on this device, in display order. */
internal suspend fun resolveInstalledMoonlightForks(
    context: Context,
    themedIcons: Map<String, String>
): List<DiscoverMoonlightFork> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    MOONLIGHT_PACKAGES.mapNotNull { pkg ->
        val packageInfo = findInstalledPackageInfo(pm, pkg) ?: return@mapNotNull null
        val applicationInfo = packageInfo.applicationInfo
        val installedLabel = if (applicationInfo != null) {
            runCatching { pm.getApplicationLabel(applicationInfo).toString() }.getOrNull()
        } else {
            null
        }
        val label = installedLabel?.takeIf { it.isNotBlank() && it != pkg }
            ?: MOONLIGHT_FORK_FALLBACK_LABELS[pkg]
            ?: pkg
        DiscoverMoonlightFork(
            packageName = pkg,
            label = label,
            iconUrl = resolveInstalledPackageIconUrl(
                context,
                pkg,
                packageInfo.lastUpdateTime,
                themedIcons
            )
        )
    }
}

internal suspend fun resolveDiscoverOptionIcons(
    context: Context,
    themedIcons: Map<String, String>
): Map<String, String> = withContext(Dispatchers.IO) {
    val installedAppsManager = InstalledAppsManager(context)
    val lunaPackages = buildList {
        add(AmazonLunaService.LUNA_PACKAGE_NAME)
        installedAppsManager.findInstalledLunaPwaPackage()?.let(::add)
    }
    val mappings = listOf(
        "option_add_luna" to lunaPackages,
        "option_add_gfn" to listOf(GEFORCE_NOW_PACKAGE_NAME),
        "option_add_moonlight" to MOONLIGHT_PACKAGES,
        "option_play_store" to listOf(PLAY_STORE_PACKAGE_NAME)
    )
    buildMap {
        for ((tag, candidates) in mappings) {
            val url = resolveFirstInstalledPackageIconUrl(context, candidates, themedIcons)
            if (!url.isNullOrBlank()) {
                put(tag, url)
            }
        }
    }
}

private fun findInstalledPackageInfo(
    pm: PackageManager,
    packageName: String
): android.content.pm.PackageInfo? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
    } else {
        @Suppress("DEPRECATION")
        pm.getPackageInfo(packageName, 0)
    }
} catch (_: PackageManager.NameNotFoundException) {
    null
} catch (_: Exception) {
    null
}

private suspend fun resolveInstalledPackageIconUrl(
    context: Context,
    packageName: String,
    lastUpdateTime: Long,
    themedIcons: Map<String, String>
): String? {
    val themedUrl = themedIcons["app_$packageName"] ?: themedIcons[packageName]
    if (!themedUrl.isNullOrBlank()) return themedUrl

    val iconUrl = AppIconStore.iconUrl(context, packageName, lastUpdateTime)
    return iconUrl?.takeIf { it.isNotBlank() }
}

private suspend fun resolveFirstInstalledPackageIconUrl(
    context: Context,
    packages: List<String>,
    themedIcons: Map<String, String>
): String? {
    val pm = context.packageManager
    for (pkg in packages) {
        val packageInfo = findInstalledPackageInfo(pm, pkg) ?: continue
        val iconUrl = resolveInstalledPackageIconUrl(
            context,
            pkg,
            packageInfo.lastUpdateTime,
            themedIcons
        )
        if (!iconUrl.isNullOrBlank()) return iconUrl
    }
    return null
}

@Composable
internal fun OptionsSelectView(
    onSelectPlayStore: () -> Unit,
    onSelectGfn: () -> Unit,
    onSelectLuna: () -> Unit,
    onSelectMoonlight: (String) -> Unit,
    onSelectWebUrl: () -> Unit,
    onSelectSystemShortcut: () -> Unit = {},
    onSelectWidget: () -> Unit = {},
    bottomContentPadding: Dp = 24.dp,
    firstOptionFocusRequester: FocusRequester = remember { FocusRequester() },
    iconResolver: suspend (Context, Map<String, String>) -> Map<String, String> = { ctx, themed ->
        resolveDiscoverOptionIcons(ctx, themed)
    },
    moonlightForkResolver: suspend (Context, Map<String, String>) -> List<DiscoverMoonlightFork> =
        { ctx, themed -> resolveInstalledMoonlightForks(ctx, themed) }
) {
    val context = LocalContext.current
    val themedIcons = LocalThemedAppIcons.current
    var resolvedIcons by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var installedForks by remember { mutableStateOf<List<DiscoverMoonlightFork>>(emptyList()) }

    LaunchedEffect(context, themedIcons) {
        resolvedIcons = runCatching { iconResolver(context, themedIcons) }
            .getOrDefault(emptyMap())
        installedForks = runCatching { moonlightForkResolver(context, themedIcons) }
            .getOrDefault(emptyList())
    }

    val options = buildList {
        add(
            DiscoverOption(
                icon = Icons.Default.VideogameAsset,
                title = "Amazon Luna",
                testTag = "option_add_luna",
                onClick = onSelectLuna
            )
        )
        add(
            DiscoverOption(
                icon = Icons.Default.Cloud,
                title = "GeForce Now",
                testTag = "option_add_gfn",
                onClick = onSelectGfn
            )
        )
        installedForks.forEach { fork ->
            add(
                DiscoverOption(
                    icon = Icons.Default.Nightlight,
                    title = fork.label,
                    testTag = moonlightForkTestTag(fork.packageName),
                    appIconUrl = fork.iconUrl,
                    onClick = { onSelectMoonlight(fork.packageName) }
                )
            )
        }
        add(
            DiscoverOption(
                icon = Icons.Default.Storefront,
                title = "Play Store",
                testTag = "option_play_store",
                onClick = onSelectPlayStore
            )
        )
        add(
            DiscoverOption(
                icon = Icons.Default.Link,
                title = "Web URL",
                testTag = "option_add_web_url",
                onClick = onSelectWebUrl
            )
        )
        add(
            DiscoverOption(
                icon = Icons.Default.Android,
                title = "System Shortcut",
                testTag = "option_add_system_shortcut",
                onClick = onSelectSystemShortcut
            )
        )
        add(
            DiscoverOption(
                icon = WidgetsTabIcon,
                title = "Widget",
                testTag = "option_add_widget",
                onClick = onSelectWidget
            )
        )
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { firstOptionFocusRequester.requestFocus() }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTwoColumns = maxWidth > maxHeight || maxWidth >= 520.dp
        val viewportHeight = maxHeight

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = viewportHeight)
                    .padding(top = 12.dp, bottom = bottomContentPadding),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isTwoColumns) {
                    options.chunked(2).forEachIndexed { rowIndex, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            rowItems.forEachIndexed { colIndex, option ->
                                OptionCard(
                                    icon = option.icon,
                                    appIconUrl = option.appIconUrl ?: resolvedIcons[option.testTag],
                                    title = option.title,
                                    onClick = option.onClick,
                                    testTag = option.testTag,
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (rowIndex == 0 && colIndex == 0) {
                                                Modifier.focusRequester(firstOptionFocusRequester)
                                            } else {
                                                Modifier
                                            }
                                        )
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    options.forEachIndexed { index, option ->
                        OptionCard(
                            icon = option.icon,
                            appIconUrl = option.appIconUrl ?: resolvedIcons[option.testTag],
                            title = option.title,
                            onClick = option.onClick,
                            testTag = option.testTag,
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (index == 0) Modifier.focusRequester(firstOptionFocusRequester) else Modifier)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionCard(
    icon: ImageVector,
    appIconUrl: String?,
    title: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    NexusOptionCard(
        title = title,
        icon = icon,
        iconUrl = appIconUrl,
        onClick = onClick,
        testTag = testTag,
        modifier = modifier
    )
}

@Composable
private fun AddShortcutFormView(
    onAddShortcut: (title: String, url: String, posterUrl: String?) -> Unit,
    bottomContentPadding: Dp = 24.dp,
    titleFocusRequester: FocusRequester = remember { FocusRequester() }
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var posterUrl by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { titleFocusRequester.requestFocus() }
    }

    val fieldDpadNavigation = Modifier.onPreviewKeyEvent { event ->
        if (event.type == KeyEventType.KeyDown) {
            when (event.key) {
                Key.DirectionDown -> {
                    keyboardController?.hide()
                    focusManager.moveFocus(FocusDirection.Down)
                    true
                }
                Key.DirectionUp -> {
                    keyboardController?.hide()
                    focusManager.moveFocus(FocusDirection.Up)
                    true
                }
                else -> false
            }
        } else {
            false
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val viewportHeight = maxHeight
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = viewportHeight)
                    .padding(bottom = bottomContentPadding),
                verticalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Shortcut Name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(titleFocusRequester)
                        .then(fieldDpadNavigation)
                        .testTag("add_shortcut_title")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Web URL or Deep Link") },
                    placeholder = { Text("https://... or rubylight://...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(fieldDpadNavigation)
                        .testTag("add_shortcut_url")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = posterUrl,
                    onValueChange = { posterUrl = it },
                    label = { Text("Poster Box Art URL (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(fieldDpadNavigation)
                        .testTag("add_shortcut_poster")
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (title.isNotBlank() && url.isNotBlank()) {
                            onAddShortcut(title.trim(), url.trim(), posterUrl.trim().ifBlank { null })
                        }
                    },
                    enabled = title.isNotBlank() && url.isNotBlank(),
                    shape = NexusShape.control,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("add_shortcut_submit")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Shortcut to Games", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun AddGfnSearchView(
    onGameSelected: (GameItem) -> Unit,
    bottomContentPadding: Dp = 24.dp,
    searchFocusRequester: FocusRequester = remember { FocusRequester() },
    catalogLoader: suspend (String) -> GeForceNowService.GfnBrowseResult = { query ->
        GeForceNowService.browseOrSearchCatalog(query)
    }
) {
    var searchQuery by remember { mutableStateOf("") }
    var gfnTitles by remember { mutableStateOf<List<GameItem>>(emptyList()) }
    var defaultClassification by remember {
        mutableStateOf(GeForceNowService.GfnDefaultClassification.RECENTLY_ADDED)
    }
    var isLoading by remember { mutableStateOf(true) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val firstPosterFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { searchFocusRequester.requestFocus() }
    }

    LaunchedEffect(searchQuery) {
        // Debounce so typing doesn't trigger a burst of catalog/artwork requests.
        isLoading = true
        if (searchQuery.isNotBlank()) delay(300)
        val result = runCatching { catalogLoader(searchQuery) }.getOrNull()
        gfnTitles = result?.games.orEmpty()
        if (result != null) {
            defaultClassification = result.classification
        }
        isLoading = false
    }

    val moveFromSearchDown = {
        keyboardController?.hide()
        if (!isLoading && gfnTitles.isNotEmpty()) {
            val moved = runCatching { firstPosterFocusRequester.requestFocus() }.isSuccess
            if (!moved) focusManager.moveFocus(FocusDirection.Down)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NexusSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Search GeForce NOW titles...",
            testTag = "add_gfn_search",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { moveFromSearchDown() }),
            trailing = if (searchQuery.isNotEmpty()) {
                {
                    NexusClearSearchButton(
                        onClear = { searchQuery = "" },
                        onMoveDown = moveFromSearchDown
                    )
                }
            } else {
                null
            },
            modifier = Modifier
                .focusRequester(searchFocusRequester)
                .focusProperties {
                    down = if (!isLoading && gfnTitles.isNotEmpty()) {
                        firstPosterFocusRequester
                    } else {
                        FocusRequester.Default
                    }
                }
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            Key.DirectionDown -> {
                                moveFromSearchDown()
                                true
                            }
                            Key.DirectionUp -> {
                                keyboardController?.hide()
                                focusManager.moveFocus(FocusDirection.Up)
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (searchQuery.isBlank() && !isLoading && gfnTitles.isNotEmpty()) {
            Text(
                text = when (defaultClassification) {
                    GeForceNowService.GfnDefaultClassification.RECENTLY_ADDED ->
                        "Recently added to GeForce NOW (${gfnTitles.size})"
                    GeForceNowService.GfnDefaultClassification.CATALOG_FALLBACK ->
                        "GeForce NOW Catalog (${gfnTitles.size})"
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .testTag("gfn_default_header")
            )
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (searchQuery.isBlank()) {
                            "Loading recently added GeForce NOW games..."
                        } else {
                            "Searching GeForce NOW titles & box art..."
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (searchQuery.isNotBlank() && gfnTitles.isEmpty()) {
            // Honest empty state: the title was not found in the GeForce NOW catalog.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Cloud,
                    contentDescription = "No results",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No GeForce NOW title matching \"$searchQuery\"",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Try a different game title, or add a custom shortcut instead.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val spacing = 12.dp
                val columns = maxOf(2, ((maxWidth + spacing) / (120.dp + spacing)).toInt())
                val gridState = rememberLazyGridState()
                val posterScope = rememberCoroutineScope()
                val posterRequesters = remember(gfnTitles.size) {
                    List(gfnTitles.size) { idx ->
                        if (idx == 0) firstPosterFocusRequester else FocusRequester()
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    state = gridState,
                    contentPadding = PaddingValues(top = 4.dp, bottom = bottomContentPadding),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    modifier = Modifier.fillMaxSize().testTag("gfn_poster_grid")
                ) {
                    itemsIndexed(gfnTitles, key = { _, it -> it.id }) { index, gfnGame ->
                        val itemInteraction = remember { MutableInteractionSource() }
                        val itemFocused by itemInteraction.collectIsFocusedAsState()
                        Column(
                            modifier = Modifier
                                .focusRequester(posterRequesters[index])
                                .flatGridDownNextRowFallback(
                                    index = index,
                                    columns = columns,
                                    itemCount = gfnTitles.size,
                                    gridState = gridState,
                                    requesters = posterRequesters,
                                    scope = posterScope
                                )
                                .clip(NexusShape.control)
                                .then(
                                    if (itemFocused) {
                                        Modifier
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                            .border(2.5.dp, MaterialTheme.colorScheme.primary, NexusShape.control)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable(interactionSource = itemInteraction, indication = null) {
                                    onGameSelected(gfnGame)
                                }
                                .padding(4.dp)
                                .testTag("gfn_game_${gfnGame.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(2f / 3f),
                                shape = NexusShape.control,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    val artUrl = gfnGame.posterUrl ?: gfnGame.heroBannerUrl
                                    var imageFailed by remember(artUrl) { mutableStateOf(false) }
                                    if (!artUrl.isNullOrBlank() && !imageFailed) {
                                        AsyncImage(
                                            model = artUrl,
                                            contentDescription = gfnGame.title,
                                            contentScale = ContentScale.Crop,
                                            onError = { imageFailed = true },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Cloud,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = gfnGame.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AddLunaSearchView(
    onGameSelected: (GameItem) -> Unit,
    bottomContentPadding: Dp = 24.dp,
    searchFocusRequester: FocusRequester = remember { FocusRequester() },
    catalogLoader: suspend (String) -> Result<List<GameItem>> = { query ->
        AmazonLunaService.searchCatalog(query)
    },
    posterResolver: suspend (GameItem) -> String? = { game ->
        AmazonLunaService.resolvePosterForTitle(game.title, allowFallbackSearch = false)
    }
) {
    var searchQuery by remember { mutableStateOf("") }
    var lunaTitles by remember { mutableStateOf<List<GameItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var reloadTrigger by remember { mutableIntStateOf(0) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val firstPosterFocusRequester = remember { FocusRequester() }
    val retryFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { searchFocusRequester.requestFocus() }
    }

    LaunchedEffect(searchQuery, reloadTrigger) {
        isLoading = true
        errorMessage = null
        if (searchQuery.isNotBlank()) delay(300)
        val result = catalogLoader(searchQuery)
        result
            .onSuccess { items ->
                lunaTitles = items
                errorMessage = null
            }
            .onFailure { err ->
                lunaTitles = emptyList()
                errorMessage = err.message ?: "Unable to load Amazon Luna catalog."
            }
        isLoading = false
    }

    val moveFromSearchDown = {
        keyboardController?.hide()
        when {
            !isLoading && errorMessage != null -> {
                val moved = runCatching { retryFocusRequester.requestFocus() }.isSuccess
                if (!moved) focusManager.moveFocus(FocusDirection.Down)
            }
            !isLoading && lunaTitles.isNotEmpty() -> {
                val moved = runCatching { firstPosterFocusRequester.requestFocus() }.isSuccess
                if (!moved) focusManager.moveFocus(FocusDirection.Down)
            }
            else -> Unit
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NexusSearchField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = "Search Amazon Luna titles...",
            testTag = "add_luna_search",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { moveFromSearchDown() }),
            trailing = if (searchQuery.isNotEmpty()) {
                {
                    NexusClearSearchButton(
                        onClear = { searchQuery = "" },
                        onMoveDown = moveFromSearchDown
                    )
                }
            } else {
                null
            },
            modifier = Modifier
                .focusRequester(searchFocusRequester)
                .focusProperties {
                    down = when {
                        !isLoading && errorMessage != null -> retryFocusRequester
                        !isLoading && lunaTitles.isNotEmpty() -> firstPosterFocusRequester
                        else -> FocusRequester.Default
                    }
                }
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            Key.DirectionDown -> {
                                moveFromSearchDown()
                                true
                            }
                            Key.DirectionUp -> {
                                keyboardController?.hide()
                                focusManager.moveFocus(FocusDirection.Up)
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (searchQuery.isBlank() && !isLoading && errorMessage == null && lunaTitles.isNotEmpty()) {
            Text(
                text = "Free with Amazon Prime (${lunaTitles.size})",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .testTag("luna_prime_header")
            )
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (searchQuery.isBlank()) {
                            "Loading free Prime games on Amazon Luna..."
                        } else {
                            "Searching Amazon Luna catalog..."
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (errorMessage != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Cloud,
                    contentDescription = "Catalog unavailable",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage ?: "Unable to load Amazon Luna catalog.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                val retryInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = { reloadTrigger += 1 },
                    interactionSource = retryInteraction,
                    modifier = Modifier
                        .focusRequester(retryFocusRequester)
                        .tvFocusBorder(retryInteraction, shape = CircleShape)
                        .testTag("luna_retry_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retry")
                }
            }
        } else if (lunaTitles.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VideogameAsset,
                    contentDescription = "No results",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (searchQuery.isNotBlank()) {
                        "No Amazon Luna title matching \"$searchQuery\""
                    } else {
                        "No Prime-included Amazon Luna games found"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Try a different game title, or add a custom shortcut instead.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val spacing = 12.dp
                val columns = maxOf(2, ((maxWidth + spacing) / (120.dp + spacing)).toInt())
                val gridState = rememberLazyGridState()
                val posterScope = rememberCoroutineScope()
                val posterRequesters = remember(lunaTitles.size) {
                    List(lunaTitles.size) { idx ->
                        if (idx == 0) firstPosterFocusRequester else FocusRequester()
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    state = gridState,
                    contentPadding = PaddingValues(top = 4.dp, bottom = bottomContentPadding),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("luna_poster_grid")
                ) {
                    itemsIndexed(lunaTitles, key = { _, it -> it.id }) { index, lunaGame ->
                        LunaPosterOptionItem(
                            game = lunaGame,
                            posterResolver = posterResolver,
                            onSelect = onGameSelected,
                            modifier = Modifier
                                .focusRequester(posterRequesters[index])
                                .flatGridDownNextRowFallback(
                                    index = index,
                                    columns = columns,
                                    itemCount = lunaTitles.size,
                                    gridState = gridState,
                                    requesters = posterRequesters,
                                    scope = posterScope
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LunaPosterOptionItem(
    game: GameItem,
    posterResolver: suspend (GameItem) -> String?,
    onSelect: (GameItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var resolvedPoster by remember(game.id, game.posterUrl) { mutableStateOf(game.posterUrl) }
    var imageFailed by remember(resolvedPoster) { mutableStateOf(false) }

    LaunchedEffect(game.id) {
        if (resolvedPoster.isNullOrBlank()) {
            val fetched = runCatching { posterResolver(game) }.getOrNull()
            if (!fetched.isNullOrBlank()) {
                resolvedPoster = fetched
            }
        }
    }

    val itemInteraction = remember { MutableInteractionSource() }
    val itemFocused by itemInteraction.collectIsFocusedAsState()

    Column(
        modifier = modifier
            .clip(NexusShape.control)
            .then(
                if (itemFocused) {
                    Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        .border(2.5.dp, MaterialTheme.colorScheme.primary, NexusShape.control)
                } else {
                    Modifier
                }
            )
            .clickable(interactionSource = itemInteraction, indication = null) {
                val chosen = if (!resolvedPoster.isNullOrBlank()) {
                    game.copy(posterUrl = resolvedPoster)
                } else {
                    game
                }
                onSelect(chosen)
            }
            .padding(4.dp)
            .testTag("luna_game_${game.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f),
            shape = NexusShape.control,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val artUrl = resolvedPoster ?: game.heroBannerUrl
                if (!artUrl.isNullOrBlank() && !imageFailed) {
                    AsyncImage(
                        model = artUrl,
                        contentDescription = game.title,
                        contentScale = ContentScale.Crop,
                        onError = { imageFailed = true },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.VideogameAsset,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = game.title,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
