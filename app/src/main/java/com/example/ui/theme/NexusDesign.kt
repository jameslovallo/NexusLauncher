package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * One shared design language for the launcher's secondary screens (Discover, Settings and
 * every modal sheet/dialog).
 *
 * The launcher runs on phones and TVs, so the system is deliberately compact: every screen
 * uses the same spacing scale, the same two corner radii, and the same single accent
 * (`primary` / `primaryContainer`). Anything destructive uses the pale pink `error` family
 * instead of introducing a second accent colour.
 */
object NexusSpacing {
    /** 4.dp — icon/label gap inside a row. */
    val xs = 4.dp

    /** 8.dp — gap between tightly related controls. */
    val sm = 8.dp

    /** 12.dp — gap between rows and sections inside a card. */
    val md = 12.dp

    /** 16.dp — section padding. */
    val lg = 16.dp

    /** 20.dp — screen horizontal padding. */
    val screen = 20.dp
}

/** The only corner radii used by secondary screens and overlays. */
object NexusShape {
    /** Cards, option tiles, sheet dialogs and search surfaces. */
    val card = RoundedCornerShape(20.dp)

    /** Compact rows, icon badges, fields and tab segments. */
    val control = RoundedCornerShape(14.dp)

    /** Small poster thumbnails in sheet headers, kept tight so the 2:3 art keeps straight edges. */
    val posterPreview = RoundedCornerShape(8.dp)

    /** Material 3 Expressive pill: buttons, chips, segmented controls, badges. */
    val pill = RoundedCornerShape(percent = 50)

    /** Top-rounded shape shared by every ModalBottomSheet. */
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}

/** Compact type scale shared by secondary screens. */
object NexusText {
    val screenTitle = 28.sp
    val sheetTitle = 20.sp
    val sectionTitle = 16.sp
    val rowTitle = 15.sp
    val body = 13.sp
    val caption = 12.sp
}

/** Single source of truth for Material component shapes. */
val NexusMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = NexusShape.card,
    extraLarge = RoundedCornerShape(28.dp)
)

/** Fixed metrics so every option/row/button lines up across screens. */
object NexusSize {
    /** Heights keep a 48.dp controller-friendly touch target while still feeling compact. */
    val controlHeight = 48.dp
    val rowHeight = 52.dp
    val optionIcon = 40.dp
    val rowIcon = 32.dp
    val emptyIcon = 44.dp
}
