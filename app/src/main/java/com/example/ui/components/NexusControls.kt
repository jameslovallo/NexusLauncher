package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.NexusShape
import com.example.ui.theme.NexusSize
import com.example.ui.theme.NexusSpacing
import com.example.ui.theme.NexusText

/**
 * Shared Material 3 Expressive building blocks for every secondary screen and overlay.
 *
 * All of these intentionally resolve colour from the Material 3 roles only — `primary`,
 * the `surfaceContainer*` tonal range and the pale pink `error` family — so no screen
 * introduces its own accent or one-off corner radius.
 */

/** Compact screen header used by Discover, Settings and the widget picker. */
@Composable
fun NexusScreenHeader(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    backContentDescription: String = "Back",
    backModifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = NexusSpacing.sm, bottom = NexusSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            val backInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onBack,
                interactionSource = backInteraction,
                modifier = Modifier
                    .size(NexusSize.controlHeight)
                    .tvFocusBorder(backInteraction, shape = NexusShape.pill)
                    .then(backModifier)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = backContentDescription,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(NexusSpacing.sm))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = NexusText.screenTitle,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = NexusText.caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(NexusSpacing.sm))
            trailing()
        }
    }
}

/** Compact header for bottom sheets and dialogs. */
@Composable
fun NexusSheetHeader(
    title: String,
    subtitle: String? = null,
    onClose: (() -> Unit)? = null,
    closeContentDescription: String = "Close",
    closeTestTag: String? = null,
    closeModifier: Modifier = Modifier,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = NexusSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(NexusSpacing.md)
    ) {
        if (leading != null) {
            leading()
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = NexusText.sheetTitle,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = NexusText.caption,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
        if (onClose != null) {
            val closeInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onClose,
                interactionSource = closeInteraction,
                modifier = Modifier
                    .tvFocusBorder(closeInteraction, shape = NexusShape.pill)
                    .then(closeModifier)
                    .then(if (closeTestTag != null) Modifier.testTag(closeTestTag) else Modifier)
            ) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = closeContentDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** Settings card: one surface, one radius, one accent. */
@Composable
fun NexusSection(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(NexusShape.card)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                shape = NexusShape.card
            )
            .padding(horizontal = NexusSpacing.lg, vertical = NexusSpacing.md)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(NexusSpacing.sm))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = NexusText.sectionTitle,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        fontSize = NexusText.caption,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(NexusSpacing.md))
                trailing()
            }
        }
        content()
    }
}

/**
 * Compact list/option row. Used for Discover options, shortcut results, folder choices and
 * icon packs so selection and focus look identical everywhere.
 */
@Composable
fun NexusSelectableRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconUrl: String? = null,
    trailingIcon: ImageVector? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    selected: Boolean = false,
    isDestructive: Boolean = false,
    testTag: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    minHeight: androidx.compose.ui.unit.Dp = NexusSize.rowHeight
) {
    val isFocused by interactionSource.collectIsFocusedAsState()
    val accent = if (isDestructive) MaterialTheme.colorScheme.error
    else MaterialTheme.colorScheme.primary
    val container = when {
        isFocused -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        else -> Color.Transparent
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .clip(NexusShape.control)
            .background(container)
            .then(
                if (isFocused || selected) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, NexusShape.control)
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = NexusSpacing.md, vertical = NexusSpacing.sm)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null || iconUrl != null || isDestructive) {
            NexusIconBadge(
                icon = icon,
                iconUrl = iconUrl,
                tint = accent,
                container = if (isDestructive) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                contentTint = if (isDestructive) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                }
            )
            Spacer(modifier = Modifier.width(NexusSpacing.md))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = NexusText.rowTitle,
                fontWeight = FontWeight.SemiBold,
                color = if (isDestructive) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = NexusText.caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailingContent != null) {
            trailingContent()
        } else if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(NexusSpacing.sm))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** Square icon badge with one radius and one accent. */
@Composable
fun NexusIconBadge(
    icon: ImageVector?,
    modifier: Modifier = Modifier,
    iconUrl: String? = null,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    contentTint: Color = tint,
    size: androidx.compose.ui.unit.Dp = NexusSize.rowIcon,
    shape: Shape = NexusShape.control,
    testTag: String? = null,
    contentDescription: String? = null
) {
    var imageFailed by remember(iconUrl) { mutableStateOf(false) }
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(container)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (!iconUrl.isNullOrBlank() && !imageFailed) {
            AsyncImage(
                model = iconUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                onError = { imageFailed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentTint,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

/** Discover option card: one line, compact, installed app icon or symbolic badge. */
@Composable
fun NexusOptionCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconUrl: String? = null,
    testTag: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    ) {
    val isFocused by interactionSource.collectIsFocusedAsState()
    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        colors = CardDefaults.cardColors(
            containerColor = if (isFocused) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            }
        ),
        shape = NexusShape.card,
        modifier = modifier.then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = NexusSpacing.md, vertical = NexusSpacing.sm + 2.dp)
                .heightIn(min = NexusSize.optionIcon),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val badgeTag = testTag?.let {
                if (!iconUrl.isNullOrBlank()) "${it}_app_icon" else "${it}_symbolic_icon"
            }
            NexusIconBadge(
                icon = icon,
                iconUrl = iconUrl,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                container = MaterialTheme.colorScheme.primaryContainer,
                contentTint = MaterialTheme.colorScheme.onPrimaryContainer,
                size = NexusSize.optionIcon,
                shape = CircleShape,
                testTag = badgeTag
            )
            Spacer(modifier = Modifier.width(NexusSpacing.md))
            Text(
                text = title,
                fontSize = NexusText.rowTitle,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Consistent settings text field: same shape, border colours and text style as the search
 * field, with an optional label, leading icon and trailing slot.
 */
@Composable
fun NexusTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    testTag: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = if (label != null) {
            { Text(text = label, fontSize = NexusText.caption) }
        } else {
            null
        },
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            null
        },
        trailingIcon = trailing,
        readOnly = readOnly,
        singleLine = true,
        shape = NexusShape.control,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = NexusText.rowTitle),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    )
}

/** Consistent search field: same shape, border colours and clear affordance on every screen. */
@Composable
fun NexusSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                fontSize = NexusText.body,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = trailing,
        singleLine = true,
        shape = NexusShape.control,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = NexusText.rowTitle),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    )
}

/** Pill clear button matching the search fields. */
@Composable
fun NexusClearSearchButton(
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    onMoveDown: (() -> Unit)? = null,
    contentDescription: String = "Clear"
) {
    val interaction = remember { MutableInteractionSource() }
    IconButton(
        onClick = onClear,
        interactionSource = interaction,
        modifier = Modifier
            .tvFocusBorder(interaction, shape = NexusShape.pill)
            .then(
                if (onMoveDown != null) {
                    Modifier.focusedDownKey(onMoveDown)
                } else {
                    Modifier
                }
            )
            .then(modifier)
    ) {
        Icon(
            imageVector = Icons.Default.Clear,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp)
        )
    }
}

/** Filled pill action. */
@Composable
fun NexusPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = NexusShape.control,
        contentPadding = PaddingValues(horizontal = NexusSpacing.screen, vertical = NexusSpacing.sm),
        modifier = modifier
            .heightIn(min = NexusSize.controlHeight)
            .tvFocusBorder(interaction, shape = NexusShape.control)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(NexusSpacing.sm))
        }
        Text(text = text, fontSize = NexusText.body, fontWeight = FontWeight.SemiBold)
    }
}

/** Outlined pill action for secondary choices. */
@Composable
fun NexusSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconPainter: Painter? = null,
    enabled: Boolean = true,
    testTag: String? = null,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = NexusSpacing.screen,
        vertical = NexusSpacing.sm
    ),
    maxLines: Int = Int.MAX_VALUE
) {
    val interaction = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = NexusShape.control,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = NexusSize.controlHeight)
            .tvFocusBorder(interaction, shape = NexusShape.control)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(NexusSpacing.sm))
        } else if (iconPainter != null) {
            Image(
                painter = iconPainter,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(NexusSpacing.sm))
        }
        Text(
            text = text,
            fontSize = NexusText.body,
            fontWeight = FontWeight.SemiBold,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Destructive pill action. Filled with the pale pink `errorContainer` and dark
 * `onErrorContainer` text — never the dark Material red.
 */
@Composable
fun NexusDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = NexusShape.control,
        colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        contentPadding = PaddingValues(horizontal = NexusSpacing.screen, vertical = NexusSpacing.sm),
        modifier = modifier
            .heightIn(min = NexusSize.controlHeight)
            .tvFocusBorder(interaction, shape = NexusShape.control)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(NexusSpacing.sm))
        }
        Text(text = text, fontSize = NexusText.body, fontWeight = FontWeight.SemiBold)
    }
}

/** Expressive single-choice pill group (replaces ad-hoc FilterChip rows). */
@Composable
fun <T> NexusSegmentedControl(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    testTagFor: (T) -> String? = { null }
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(NexusShape.pill)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val interaction = remember(option) { MutableInteractionSource() }
            val isFocused by interaction.collectIsFocusedAsState()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 38.dp)
                    .clip(NexusShape.pill)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                    )
                    .then(
                        if (isFocused) {
                            Modifier.border(2.dp, MaterialTheme.colorScheme.primary, NexusShape.pill)
                        } else {
                            Modifier
                        }
                    )
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.RadioButton
                    ) { onSelect(option) }
                    .semantics { role = Role.RadioButton }
                    .then(
                        testTagFor(option)?.let { Modifier.testTag(it) } ?: Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(option),
                    fontSize = NexusText.caption,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = NexusSpacing.sm)
                )
            }
        }
    }
}

/** One-off choice chip for inline toggles such as "Auto" columns. */
@Composable
fun NexusChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val isFocused by interaction.collectIsFocusedAsState()
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(NexusShape.pill)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh
            )
            .then(
                if (isFocused) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, NexusShape.pill)
                else Modifier
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = NexusSpacing.lg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = NexusText.caption,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

/** Compact −/value/+ stepper used for numeric settings such as app row columns. */
@Composable
fun NexusStepper(
    valueText: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
    canDecrease: Boolean = true,
    canIncrease: Boolean = true,
    valueTestTag: String? = null,
    decreaseTestTag: String? = null,
    increaseTestTag: String? = null,
    decreaseContentDescription: String = "Decrease",
    increaseContentDescription: String = "Increase"
) {
    Row(
        modifier = modifier
            .clip(NexusShape.pill)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = NexusSpacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NexusStepperButton(
            icon = Icons.Default.Remove,
            contentDescription = decreaseContentDescription,
            enabled = canDecrease,
            onClick = onDecrease,
            testTag = decreaseTestTag
        )
        Text(
            text = valueText,
            fontSize = NexusText.body,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .then(if (valueTestTag != null) Modifier.testTag(valueTestTag) else Modifier)
        )
        NexusStepperButton(
            icon = Icons.Default.Add,
            contentDescription = increaseContentDescription,
            enabled = canIncrease,
            onClick = onIncrease,
            testTag = increaseTestTag
        )
    }
}

@Composable
private fun NexusStepperButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String?
) {
    val interaction = remember { MutableInteractionSource() }
    IconButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = Modifier
            .size(NexusSize.controlHeight - 8.dp)
            .tvFocusBorder(interaction, shape = NexusShape.control)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp)
        )
    }
}

/** Label + switch row with the shared typography and spacing. */
@Composable
fun NexusSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    testTag: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = NexusText.body,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    fontSize = NexusText.caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(NexusSpacing.md))
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}

/** Shared empty/no-results state. */
@Composable
fun NexusEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionTestTag: String? = null,
    actionModifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = NexusSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        NexusIconBadge(
            icon = icon,
            size = NexusSize.emptyIcon,
            container = MaterialTheme.colorScheme.primaryContainer,
            contentTint = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(modifier = Modifier.height(NexusSpacing.md))
        Text(
            text = title,
            fontSize = NexusText.rowTitle,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(NexusSpacing.xs))
            Text(
                text = subtitle,
                fontSize = NexusText.caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(NexusSpacing.md))
            NexusSecondaryButton(
                text = actionLabel,
                onClick = onAction,
                testTag = actionTestTag,
                modifier = actionModifier
            )
        }
    }
}

/** Shared poster tile for Discover search results (GeForce NOW, Luna, artwork grids). */
@Composable
fun NexusPosterTile(
    title: String,
    artUrl: String?,
    placeholderIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    onImageError: (() -> Unit)? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val isFocused by interaction.collectIsFocusedAsState()
    Column(
        modifier = modifier
            .clip(NexusShape.control)
            .then(
                if (isFocused) {
                    Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        .border(2.dp, MaterialTheme.colorScheme.primary, NexusShape.control)
                } else {
                    Modifier
                }
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(NexusSpacing.xs)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(NexusShape.control)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center
        ) {
            if (!artUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    onError = { onImageError?.invoke() },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = placeholderIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(NexusSpacing.xs))
        Text(
            text = title,
            fontSize = NexusText.caption,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/** Shared dialog surface: same radius, border and container colour as the sheet headers. */
@Composable
fun NexusDialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp),
        shape = NexusShape.card,
        tonalElevation = 0.dp,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(NexusSpacing.screen),
            content = content
        )
    }
}

/** Informational banner that stays on the primary/surface palette. */
@Composable
fun NexusInfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    actionTestTag: String? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = NexusShape.control,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = NexusSpacing.md, vertical = NexusSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                fontSize = NexusText.caption,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.width(NexusSpacing.sm))
                androidx.compose.material3.TextButton(
                    onClick = onAction,
                    modifier = if (actionTestTag != null) Modifier.testTag(actionTestTag) else Modifier
                ) {
                    Text(
                        text = actionLabel,
                        fontSize = NexusText.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

/** Destructive banner (error messages) using the pale pink container. */
@Composable
fun NexusErrorBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = NexusShape.control,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            fontSize = NexusText.caption,
            modifier = Modifier.padding(horizontal = NexusSpacing.md, vertical = NexusSpacing.sm)
        )
    }
}

/** Helper used by clear buttons that should hand focus back to the results on Down. */
internal fun Modifier.focusedDownKey(onDown: () -> Unit): Modifier =
    this.onPreviewKeyEvent { event ->
        if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionDown) {
            onDown()
            true
        } else {
            false
        }
    }
