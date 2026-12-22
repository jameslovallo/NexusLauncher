package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.service.RecentMediaItem
import com.example.data.service.RecentMediaSource

private val RecentCardShape = RoundedCornerShape(16.dp)

/**
 * TV tab: 16:9 cards with a short title below, built from the recently viewed sources the
 * user enabled in Settings.
 */
@Composable
fun TvRecentPage(
    items: List<RecentMediaItem>,
    enabledSources: Set<RecentMediaSource>,
    showFocusEffects: Boolean,
    focusEnabled: Boolean,
    firstItemFocusRequester: FocusRequester? = null,
    gridState: LazyGridState = rememberLazyGridState(),
    topContentInset: Dp = 0.dp,
    onOpenItem: (RecentMediaItem) -> Unit,
    onOpenSettings: () -> Unit = {},
    onNavigateUpToNav: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("tv_recent_page")
    ) {
        if (items.isEmpty()) {
            val interactionSource = remember { MutableInteractionSource() }
            val focused by interactionSource.collectIsFocusedAsState()
            val showFocus = focused && showFocusEffects
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topContentInset)
                    .padding(horizontal = 24.dp)
                    .focusProperties { canFocus = focusEnabled }
                    .then(
                        firstItemFocusRequester?.let { Modifier.focusRequester(it) } ?: Modifier
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onOpenSettings
                    )
                    .padding(24.dp)
                    .testTag("tv_recent_empty"),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    tint = if (showFocus) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No recently viewed content",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (showFocus) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (enabledSources.isEmpty()) {
                        "Enable recently viewed sources in Settings."
                    } else {
                        "Enable more sources in Settings, or open something to watch."
                    },
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 220.dp),
                state = gridState,
                contentPadding = PaddingValues(
                    start = 24.dp,
                    end = 24.dp,
                    top = topContentInset + 12.dp,
                    bottom = 24.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tv_recent_grid")
            ) {
                itemsIndexed(
                    items = items,
                    key = { _, item -> item.id }
                ) { index, item ->
                    RecentMediaCard(
                        item = item,
                        index = index,
                        showFocusEffects = showFocusEffects,
                        focusEnabled = focusEnabled,
                        firstItemFocusRequester = firstItemFocusRequester,
                        onOpenItem = onOpenItem,
                        onNavigateUpToNav = onNavigateUpToNav
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentMediaCard(
    item: RecentMediaItem,
    index: Int,
    showFocusEffects: Boolean,
    focusEnabled: Boolean,
    firstItemFocusRequester: FocusRequester?,
    onOpenItem: (RecentMediaItem) -> Unit,
    onNavigateUpToNav: (() -> Unit)?
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val showFocus = focused && showFocusEffects
    val scale by animateFloatAsState(
        targetValue = if (showFocus) 1.04f else 1f,
        animationSpec = tween(150),
        label = "tv_recent_card_scale"
    )
    val cardBorderColor = if (showFocus) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .focusProperties { canFocus = focusEnabled }
            .then(
                if (index == 0 && firstItemFocusRequester != null) {
                    Modifier.focusRequester(firstItemFocusRequester)
                } else {
                    Modifier
                }
            )
            .onPreviewKeyEvent { event ->
                if (
                    index == 0 &&
                    onNavigateUpToNav != null &&
                    event.type == KeyEventType.KeyDown &&
                    event.key == Key.DirectionUp
                ) {
                    onNavigateUpToNav()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onOpenItem(item) }
            .testTag("tv_recent_card_$index")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .graphicsLayer {
                    if (scale != 1f) {
                        scaleX = scale
                        scaleY = scale
                    }
                }
                .then(
                    if (showFocus) {
                        Modifier.shadow(elevation = 8.dp, shape = RecentCardShape, clip = false)
                    } else {
                        Modifier
                    }
                )
                .clip(RecentCardShape)
                .border(
                    width = if (showFocus) 2.5.dp else 1.dp,
                    color = cardBorderColor,
                    shape = RecentCardShape
                )
        ) {
            var artworkFailed by remember(item.artworkUri) { mutableStateOf(false) }
            val artwork = item.artworkUri
            if (!artwork.isNullOrBlank() && !artworkFailed) {
                AsyncImage(
                    model = artwork,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    onError = { artworkFailed = true },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = sourceIcon(item.source),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = item.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (showFocus) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
        )
    }
}

private fun sourceIcon(source: RecentMediaSource) = when (source) {
    RecentMediaSource.WATCH_NEXT -> Icons.Default.Movie
    RecentMediaSource.NOW_PLAYING -> Icons.Default.PlayArrow
    RecentMediaSource.RECENT_APPS -> Icons.Default.Apps
    RecentMediaSource.LOCAL_MEDIA -> Icons.Default.Videocam
}
