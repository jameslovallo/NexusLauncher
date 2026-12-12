package com.example.ui.components

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.service.TemperatureUnit
import com.example.data.service.WeatherInfo
import com.example.data.service.temperatureDisplay
import com.example.ui.viewmodel.MainLibraryTab
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

@Composable
fun TopNavBar(
    currentTab: MainLibraryTab,
    pagerProgress: (() -> Float)? = null,
    capsuleOpaqueFraction: (() -> Float)? = null,
    alignEnd: Boolean = false,
    showDateWeather: Boolean = false,
    weatherEnabled: Boolean = false,
    weather: WeatherInfo? = null,
    temperatureUnit: TemperatureUnit = TemperatureUnit.defaultForLocale(),
    showFocusEffects: Boolean = false,
    onOpenCalendar: () -> Unit = {},
    onOpenWeather: () -> Unit = {},
    onTabSelected: (MainLibraryTab) -> Unit,
    onOpenAddModal: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateDown: (() -> Unit)? = null,
    firstItemFocusRequester: FocusRequester? = null,
    onNavFocusChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            // True while any control in the bar holds focus. The dashboard uses this to
            // stop the library views from drawing their "last focused" highlight once
            // focus moves up to the navigation.
            .onFocusChanged { onNavFocusChanged(it.hasFocus) }
            .focusGroup()
            .onPreviewKeyEvent { keyEvent ->
                if (onNavigateDown != null &&
                    keyEvent.type == KeyEventType.KeyDown &&
                    keyEvent.key == Key.DirectionDown
                ) {
                    onNavigateDown()
                    true
                } else {
                    false
                }
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showDateWeather) {
            // Compact landscape hides the favorites clock, so the date and weather move
            // up here: left-aligned while the navigation controls sit on the right.
            DateWeatherHeader(
                weatherEnabled = weatherEnabled,
                weather = weather,
                temperatureUnit = temperatureUnit,
                showFocusEffects = showFocusEffects,
                onOpenCalendar = onOpenCalendar,
                onOpenWeather = onOpenWeather,
                modifier = Modifier.weight(1f)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AddButton(
                    onClick = onOpenAddModal,
                    showFocusEffects = showFocusEffects,
                    focusRequester = firstItemFocusRequester
                )
                ExpressiveCapsuleTabs(
                    currentTab = currentTab,
                    pagerProgress = pagerProgress,
                    capsuleOpaqueFraction = capsuleOpaqueFraction,
                    showFocusEffects = showFocusEffects,
                    onTabSelected = onTabSelected
                )
                SettingsButton(onOpenSettings, showFocusEffects)
            }
        } else if (alignEnd) {
            // Compact landscape without the date/weather header: keep all controls
            // grouped on the trailing edge.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AddButton(
                    onClick = onOpenAddModal,
                    showFocusEffects = showFocusEffects,
                    focusRequester = firstItemFocusRequester
                )
                ExpressiveCapsuleTabs(
                    currentTab = currentTab,
                    pagerProgress = pagerProgress,
                    capsuleOpaqueFraction = capsuleOpaqueFraction,
                    showFocusEffects = showFocusEffects,
                    onTabSelected = onTabSelected
                )
                SettingsButton(onOpenSettings, showFocusEffects)
            }
        } else {
            AddButton(
                onClick = onOpenAddModal,
                showFocusEffects = showFocusEffects,
                focusRequester = firstItemFocusRequester
            )
            ExpressiveCapsuleTabs(
                currentTab = currentTab,
                pagerProgress = pagerProgress,
                capsuleOpaqueFraction = capsuleOpaqueFraction,
                showFocusEffects = showFocusEffects,
                onTabSelected = onTabSelected
            )
            SettingsButton(onOpenSettings, showFocusEffects)
        }
    }
}

@Composable
private fun AddButton(
    onClick: () -> Unit,
    showFocusEffects: Boolean,
    focusRequester: FocusRequester? = null
) {
    // Material3's IconButton does not reliably emit focus interactions for its supplied
    // interaction source, so the focus ring is driven by the focus state directly.
    var isFocused by remember { mutableStateOf(false) }
    val focused = isFocused && showFocusEffects
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .then(
                if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier
            )
            .onFocusChanged { isFocused = it.isFocused }
            .then(
                if (focused) {
                    Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                } else {
                    Modifier
                }
            )
            .testTag("topbar_add_button")
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add app, shortcut, widget, or GeForce NOW game",
            tint = if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp)
        )
    }
}

internal fun resolveCapsuleOpaqueFraction(
    horizontalPageProgress: Float,
    appsDrawerRevealProgress: Float = 0f
): Float {
    val awayFromApps = abs(horizontalPageProgress - MainLibraryTab.APPS.ordinal.toFloat()).coerceIn(0f, 1f)
    val drawerReveal = appsDrawerRevealProgress.coerceIn(0f, 1f)
    return maxOf(awayFromApps, drawerReveal)
}

internal fun resolveCapsuleBackgroundColor(
    favoritesTransparentColor: Color,
    opaqueScrollColor: Color,
    opaqueFraction: Float
): Color {
    val clamped = opaqueFraction.coerceIn(0f, 1f)
    return when {
        clamped <= 0f -> favoritesTransparentColor
        clamped >= 1f -> opaqueScrollColor
        else -> lerp(favoritesTransparentColor, opaqueScrollColor, clamped)
    }
}

/**
 * Icon-only Material 3 Expressive capsule switcher for Widgets (left), Apps (center),
 * and Games (right) whose active pill glides continuously with the HorizontalPager offset.
 */
@Composable
private fun ExpressiveCapsuleTabs(
    currentTab: MainLibraryTab,
    pagerProgress: (() -> Float)?,
    capsuleOpaqueFraction: (() -> Float)?,
    showFocusEffects: Boolean,
    onTabSelected: (MainLibraryTab) -> Unit
) {
    val maxIndex = (MainLibraryTab.entries.size - 1).toFloat()
    val fallbackProgress by animateFloatAsState(
        targetValue = currentTab.ordinal.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "capsule_fallback_progress"
    )
    val resolvedProgress: () -> Float = remember(pagerProgress) {
        { (pagerProgress?.invoke() ?: fallbackProgress).coerceIn(0f, maxIndex) }
    }

    val slotWidth = 50.dp
    val capsulePadding = 3.dp
    val capsuleHeight = 36.dp
    val indicatorHeight = capsuleHeight - capsulePadding * 2
    val touchTargetHeight = 48.dp
    val capsuleWidth = slotWidth * MainLibraryTab.entries.size + capsulePadding * 2
    val density = LocalDensity.current
    val slotWidthPx = with(density) { slotWidth.toPx() }

    val context = LocalContext.current
    val wallpaperColors = rememberWallpaperColors(context)
    val colorScheme = MaterialTheme.colorScheme
    val isLightSurface = colorScheme.surface.luminance() > 0.5f
    // Raised one tonal step above surfaceBright so the opaque capsule lifts cleanly off all scrolled pages.
    val opaqueScrollColor = if (isLightSurface) {
        colorScheme.surfaceBright
    } else {
        lerp(colorScheme.surfaceBright, colorScheme.surfaceTint, 0.12f)
    }
    val indicatorFillColor = if (isLightSurface) {
        colorScheme.secondaryContainer
    } else {
        lerp(colorScheme.secondaryContainer, colorScheme.onSecondaryContainer, 0.16f)
    }
    val wallpaperPrimary = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        wallpaperColors?.primaryColor?.toArgb()?.let(::Color)
    } else {
        null
    }
    val supportsDarkText = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        ((wallpaperColors?.colorHints ?: 0) and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
    } else {
        false
    }
    val favoritesTransparentColor = (if (wallpaperPrimary != null) {
        lerp(opaqueScrollColor, wallpaperPrimary, 0.14f)
    } else {
        opaqueScrollColor
    }).copy(alpha = if (supportsDarkText) 0.82f else 0.70f)

    Box(
        modifier = Modifier
            .width(capsuleWidth)
            .height(touchTargetHeight),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            tonalElevation = 0.dp,
            modifier = Modifier
                .width(capsuleWidth)
                .height(capsuleHeight)
                .clip(CircleShape)
                .drawBehind {
                    val opaqueFraction = (capsuleOpaqueFraction?.invoke()
                        ?: resolveCapsuleOpaqueFraction(resolvedProgress())).coerceIn(0f, 1f)
                    drawRect(
                        resolveCapsuleBackgroundColor(
                            favoritesTransparentColor = favoritesTransparentColor,
                            opaqueScrollColor = opaqueScrollColor,
                            opaqueFraction = opaqueFraction
                        )
                    )
                }
                .testTag("nav_capsule_switcher")
        ) {
            Box(
                modifier = Modifier
                    .padding(capsulePadding)
                    .width(slotWidth * MainLibraryTab.entries.size)
                    .fillMaxHeight()
            ) {
                // Sliding M3 Expressive capsule indicator inside recessed tonal track
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .layout { measurable, constraints ->
                            val p = resolvedProgress()
                            val frac = p - floor(p)
                            val midTransition = 1f - abs(frac - 0.5f) * 2f
                            val extraWidthPx = (8.dp * midTransition).roundToPx()
                            val verticalTrimPx = (2.dp * midTransition).roundToPx()
                            val pillW = (slotWidthPx.roundToInt() + extraWidthPx).coerceAtLeast(1)
                            val pillH = (constraints.maxHeight - verticalTrimPx).coerceAtLeast(1)
                            val placeable = measurable.measure(Constraints.fixed(pillW, pillH))
                            val x = (p * slotWidthPx - extraWidthPx / 2f).roundToInt()
                            val y = (constraints.maxHeight - pillH) / 2
                            layout(constraints.maxWidth, constraints.maxHeight) {
                                placeable.placeRelative(x, y)
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(indicatorFillColor, CircleShape)
                            .testTag("nav_capsule_indicator")
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .width(capsuleWidth)
                .height(touchTargetHeight)
                .padding(horizontal = capsulePadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CapsuleTabButton(
                index = MainLibraryTab.WIDGETS.ordinal,
                resolvedProgress = resolvedProgress,
                activeIcon = ViewGridPlusRoundedIcon,
                inactiveIcon = ViewGridPlusOutlineRoundedIcon,
                contentDescription = "Widgets",
                isSelected = currentTab == MainLibraryTab.WIDGETS,
                showFocusEffects = showFocusEffects,
                focusRingHeight = indicatorHeight,
                onClick = { onTabSelected(MainLibraryTab.WIDGETS) },
                testTag = "tab_widgets",
                modifier = Modifier.width(slotWidth).fillMaxHeight()
            )
            CapsuleTabButton(
                index = MainLibraryTab.APPS.ordinal,
                resolvedProgress = resolvedProgress,
                activeIcon = ListBoxIcon,
                inactiveIcon = ListBoxOutlineIcon,
                contentDescription = "Apps",
                isSelected = currentTab == MainLibraryTab.APPS,
                showFocusEffects = showFocusEffects,
                focusRingHeight = indicatorHeight,
                onClick = { onTabSelected(MainLibraryTab.APPS) },
                testTag = "tab_apps",
                modifier = Modifier.width(slotWidth).fillMaxHeight()
            )
            CapsuleTabButton(
                index = MainLibraryTab.GAMES.ordinal,
                resolvedProgress = resolvedProgress,
                activeIcon = GamepadCircleIcon,
                inactiveIcon = GamepadCircleOutlineIcon,
                contentDescription = "Games",
                isSelected = currentTab == MainLibraryTab.GAMES,
                showFocusEffects = showFocusEffects,
                focusRingHeight = indicatorHeight,
                onClick = { onTabSelected(MainLibraryTab.GAMES) },
                testTag = "tab_games",
                modifier = Modifier.width(slotWidth).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun rememberWallpaperColors(context: Context): WallpaperColors? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return null
    val manager = remember(context) {
        runCatching { WallpaperManager.getInstance(context) }.getOrNull()
    } ?: return null

    var colors by remember(manager) {
        mutableStateOf(
            runCatching { manager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) }.getOrNull()
        )
    }

    DisposableEffect(manager) {
        val listener = WallpaperManager.OnColorsChangedListener { updated, which ->
            if ((which and WallpaperManager.FLAG_SYSTEM) != 0) {
                colors = updated
            }
        }
        val registered = runCatching {
            manager.addOnColorsChangedListener(listener, Handler(Looper.getMainLooper()))
            true
        }.getOrDefault(false)
        onDispose {
            if (registered) {
                runCatching { manager.removeOnColorsChangedListener(listener) }
            }
        }
    }
    return colors
}

@Composable
private fun CapsuleTabButton(
    index: Int,
    resolvedProgress: () -> Float,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    contentDescription: String,
    isSelected: Boolean,
    showFocusEffects: Boolean,
    focusRingHeight: Dp,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    var isFocused by remember { mutableStateOf(false) }
    val focused = isFocused && showFocusEffects

    val closeness by remember(index, resolvedProgress) {
        derivedStateOf { (1f - abs(resolvedProgress() - index)).coerceIn(0f, 1f) }
    }
    val iconTint = if (focused) {
        MaterialTheme.colorScheme.primary
    } else {
        lerp(
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.onSecondaryContainer,
            closeness
        )
    }

    Box(
        modifier = modifier
            .onFocusChanged { isFocused = it.isFocused }
            .semantics {
                selected = isSelected
                role = Role.Tab
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(focusRingHeight)
                .clip(CircleShape)
                .then(
                    if (focused) {
                        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (closeness >= 0.5f) activeIcon else inactiveIcon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer {
                        val scale = 0.94f + 0.10f * closeness
                        scaleX = scale
                        scaleY = scale
                    }
            )
        }
    }
}

@Composable
private fun SettingsButton(
    onClick: () -> Unit,
    showFocusEffects: Boolean
) {
    var isFocused by remember { mutableStateOf(false) }
    val focused = isFocused && showFocusEffects
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .onFocusChanged { isFocused = it.isFocused }
            .then(
                if (focused) {
                    Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                } else {
                    Modifier
                }
            )
            .testTag("topbar_settings_button")
    ) {
        Icon(
            imageVector = PageInfoIcon,
            contentDescription = "Open Settings",
            tint = if (focused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * Date and current conditions shown in the top bar on compact landscape favorites, where
 * the large clock/date block is hidden. Tapping the date opens Calendar and tapping the
 * conditions opens the chosen weather app, matching the favorites home behaviour.
 */
@Composable
private fun DateWeatherHeader(
    weatherEnabled: Boolean,
    weather: WeatherInfo?,
    temperatureUnit: TemperatureUnit,
    showFocusEffects: Boolean,
    onOpenCalendar: () -> Unit,
    onOpenWeather: () -> Unit,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(60_000L)
        }
    }

    val dateFormatter = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()) }
    val dateInteraction = remember { MutableInteractionSource() }
    val dateFocused by dateInteraction.collectIsFocusedAsState()
    val weatherInteraction = remember { MutableInteractionSource() }
    val weatherFocused by weatherInteraction.collectIsFocusedAsState()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val highlightDate = dateFocused && showFocusEffects
        Text(
            text = dateFormatter.format(Date(now)),
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = if (highlightDate) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .then(
                    if (highlightDate) {
                        Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = dateInteraction,
                    indication = null,
                    onClick = onOpenCalendar
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .testTag("topbar_date")
        )

        if (weatherEnabled && weather != null) {
            Spacer(modifier = Modifier.width(8.dp))
            val highlightWeather = weatherFocused && showFocusEffects
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .then(
                        if (highlightWeather) {
                            Modifier
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickable(
                        interactionSource = weatherInteraction,
                        indication = null,
                        onClick = onOpenWeather
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("topbar_weather"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(weatherIconRes(weather.weatherCode, weather.isDay)),
                    contentDescription = weatherDescription(weather.weatherCode),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = weather.temperatureDisplay(temperatureUnit, showUnit = false),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (highlightWeather) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

