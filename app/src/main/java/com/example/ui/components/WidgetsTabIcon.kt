package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private fun buildMdiIcon(
    name: String,
    pathData: String,
    fillType: PathFillType = PathFillType.EvenOdd
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    addPath(
        pathData = PathParser().parsePathString(pathData).toNodes(),
        pathFillType = fillType,
        fill = SolidColor(Color.Black)
    )
}.build()

/**
 * Rounded-corner adaptation of Pictogrammers MDI `view-grid-plus` (filled) for the selected
 * Widgets tab, Discover modal, and widget placeholder states.
 */
val ViewGridPlusRoundedIcon: ImageVector by lazy {
    buildMdiIcon(
        name = "ViewGridPlusRounded",
        pathData =
            // Top-left tile (3..11 x 3..11, r=1.6)
            "M4.6 3H9.4A1.6 1.6 0 0 1 11 4.6V9.4A1.6 1.6 0 0 1 9.4 11" +
                "H4.6A1.6 1.6 0 0 1 3 9.4V4.6A1.6 1.6 0 0 1 4.6 3Z" +
                // Top-right tile (13..21 x 3..11, r=1.6)
                "M14.6 3H19.4A1.6 1.6 0 0 1 21 4.6V9.4A1.6 1.6 0 0 1 19.4 11" +
                "H14.6A1.6 1.6 0 0 1 13 9.4V4.6A1.6 1.6 0 0 1 14.6 3Z" +
                // Bottom-left tile (3..11 x 13..21, r=1.6)
                "M4.6 13H9.4A1.6 1.6 0 0 1 11 14.6V19.4A1.6 1.6 0 0 1 9.4 21" +
                "H4.6A1.6 1.6 0 0 1 3 19.4V14.6A1.6 1.6 0 0 1 4.6 13Z" +
                // Bottom-right plus (13..21 x 13..21, rounded stroke tips r=0.8)
                "M16.8 13H17.2A0.8 0.8 0 0 1 18 13.8V16H20.2A0.8 0.8 0 0 1 21 16.8" +
                "V17.2A0.8 0.8 0 0 1 20.2 18H18V20.2A0.8 0.8 0 0 1 17.2 21H16.8" +
                "A0.8 0.8 0 0 1 16 20.2V18H13.8A0.8 0.8 0 0 1 13 17.2V16.8" +
                "A0.8 0.8 0 0 1 13.8 16H16V13.8A0.8 0.8 0 0 1 16.8 13Z",
        fillType = PathFillType.NonZero
    )
}

/**
 * Rounded-corner adaptation of Pictogrammers MDI `view-grid-plus-outline` for the unselected
 * Widgets tab.
 */
val ViewGridPlusOutlineRoundedIcon: ImageVector by lazy {
    buildMdiIcon(
        name = "ViewGridPlusOutlineRounded",
        pathData =
            // Top-left outer & inner hole
            "M4.6 3H9.4A1.6 1.6 0 0 1 11 4.6V9.4A1.6 1.6 0 0 1 9.4 11" +
                "H4.6A1.6 1.6 0 0 1 3 9.4V4.6A1.6 1.6 0 0 1 4.6 3Z" +
                "M5.4 5H8.6A0.4 0.4 0 0 1 9 5.4V8.6A0.4 0.4 0 0 1 8.6 9" +
                "H5.4A0.4 0.4 0 0 1 5 8.6V5.4A0.4 0.4 0 0 1 5.4 5Z" +
                // Top-right outer & inner hole
                "M14.6 3H19.4A1.6 1.6 0 0 1 21 4.6V9.4A1.6 1.6 0 0 1 19.4 11" +
                "H14.6A1.6 1.6 0 0 1 13 9.4V4.6A1.6 1.6 0 0 1 14.6 3Z" +
                "M15.4 5H18.6A0.4 0.4 0 0 1 19 5.4V8.6A0.4 0.4 0 0 1 18.6 9" +
                "H15.4A0.4 0.4 0 0 1 15 8.6V5.4A0.4 0.4 0 0 1 15.4 5Z" +
                // Bottom-left outer & inner hole
                "M4.6 13H9.4A1.6 1.6 0 0 1 11 14.6V19.4A1.6 1.6 0 0 1 9.4 21" +
                "H4.6A1.6 1.6 0 0 1 3 19.4V14.6A1.6 1.6 0 0 1 4.6 13Z" +
                "M5.4 15H8.6A0.4 0.4 0 0 1 9 15.4V18.6A0.4 0.4 0 0 1 8.6 19" +
                "H5.4A0.4 0.4 0 0 1 5 18.6V15.4A0.4 0.4 0 0 1 5.4 15Z" +
                // Bottom-right plus
                "M16.8 13H17.2A0.8 0.8 0 0 1 18 13.8V16H20.2A0.8 0.8 0 0 1 21 16.8" +
                "V17.2A0.8 0.8 0 0 1 20.2 18H18V20.2A0.8 0.8 0 0 1 17.2 21H16.8" +
                "A0.8 0.8 0 0 1 16 20.2V18H13.8A0.8 0.8 0 0 1 13 17.2V16.8" +
                "A0.8 0.8 0 0 1 13.8 16H16V13.8A0.8 0.8 0 0 1 16.8 13Z",
        fillType = PathFillType.EvenOdd
    )
}

/**
 * Alias preserved for Discover modal and widget placeholders.
 */
val WidgetsTabIcon: ImageVector
    get() = ViewGridPlusRoundedIcon

/**
 * Pictogrammers MDI `list-box` (filled) for the selected Apps tab.
 */
val ListBoxIcon: ImageVector by lazy {
    buildMdiIcon(
        name = "ListBox",
        pathData = "M19 3H5C3.89 3 3 3.89 3 5V19C3 20.1 3.89 21 5 21H19C20.1 21 21 20.1 21 19" +
            "V5C21 3.89 20.1 3 19 3M11 7H17V9H11V7M11 11H17V13H11V11M11 15H17V17H11V15" +
            "M7 7H9V9H7V7M7 11H9V13H7V11M7 15H9V17H7V15Z",
        fillType = PathFillType.EvenOdd
    )
}

/**
 * Pictogrammers MDI `list-box-outline` for the unselected Apps tab.
 */
val ListBoxOutlineIcon: ImageVector by lazy {
    buildMdiIcon(
        name = "ListBoxOutline",
        pathData = "M19 3H5C3.89 3 3 3.89 3 5V19C3 20.1 3.89 21 5 21H19C20.1 21 21 20.1 21 19" +
            "V5C21 3.89 20.1 3 19 3M19 19H5V5H19V19M11 7H17V9H11V7M11 11H17V13H11V11" +
            "M11 15H17V17H11V15M7 7H9V9H7V7M7 11H9V13H7V11M7 15H9V17H7V15Z",
        fillType = PathFillType.EvenOdd
    )
}

/**
 * Pictogrammers MDI `gamepad-circle` (filled) for the selected Games tab.
 */
val GamepadCircleIcon: ImageVector by lazy {
    buildMdiIcon(
        name = "GamepadCircle",
        pathData = "M5 8A4 4 0 0 1 9 12A4 4 0 0 1 5 16A4 4 0 0 1 1 12A4 4 0 0 1 5 8" +
            "M12 1A4 4 0 0 1 16 5A4 4 0 0 1 12 9A4 4 0 0 1 8 5A4 4 0 0 1 12 1" +
            "M12 15A4 4 0 0 1 16 19A4 4 0 0 1 12 23A4 4 0 0 1 8 19A4 4 0 0 1 12 15" +
            "M19 8A4 4 0 0 1 23 12A4 4 0 0 1 19 16A4 4 0 0 1 15 12A4 4 0 0 1 19 8Z",
        fillType = PathFillType.NonZero
    )
}

/**
 * Pictogrammers MDI `gamepad-circle-outline` for the unselected Games tab.
 */
val GamepadCircleOutlineIcon: ImageVector by lazy {
    buildMdiIcon(
        name = "GamepadCircleOutline",
        pathData = "M5 8A4 4 0 0 1 9 12A4 4 0 0 1 5 16A4 4 0 0 1 1 12A4 4 0 0 1 5 8" +
            "M12 1A4 4 0 0 1 16 5A4 4 0 0 1 12 9A4 4 0 0 1 8 5A4 4 0 0 1 12 1" +
            "M12 15A4 4 0 0 1 16 19A4 4 0 0 1 12 23A4 4 0 0 1 8 19A4 4 0 0 1 12 15" +
            "M19 8A4 4 0 0 1 23 12A4 4 0 0 1 19 16A4 4 0 0 1 15 12A4 4 0 0 1 19 8" +
            "M5 10A2 2 0 0 0 3 12A2 2 0 0 0 5 14A2 2 0 0 0 7 12A2 2 0 0 0 5 10" +
            "M12 3A2 2 0 0 0 10 5A2 2 0 0 0 12 7A2 2 0 0 0 14 5A2 2 0 0 0 12 3" +
            "M12 17A2 2 0 0 0 10 19A2 2 0 0 0 12 21A2 2 0 0 0 14 19A2 2 0 0 0 12 17" +
            "M19 10A2 2 0 0 0 17 12A2 2 0 0 0 19 14A2 2 0 0 0 21 12A2 2 0 0 0 19 10Z",
        fillType = PathFillType.EvenOdd
    )
}
