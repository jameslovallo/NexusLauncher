package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Rounded 3-tile bento/dashboard icon for the Widgets tab, optically matched to
 * [androidx.compose.material.icons.filled.Apps] (same 16dp visual footprint and filled weight)
 * and [StadiaControllerIcon] (soft rounded corner geometry).
 */
val WidgetsTabIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "WidgetsTab",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = PathParser().parsePathString(
                // Left tall widget card (4.2..10.8 x 4.2..19.8, r=1.6)
                "M5.8 4.2H9.2A1.6 1.6 0 0 1 10.8 5.8V18.2A1.6 1.6 0 0 1 9.2 19.8" +
                    "H5.8A1.6 1.6 0 0 1 4.2 18.2V5.8A1.6 1.6 0 0 1 5.8 4.2Z" +
                    // Top-right square widget card (13.2..19.8 x 4.2..10.8, r=1.6)
                    "M14.8 4.2H18.2A1.6 1.6 0 0 1 19.8 5.8V9.2A1.6 1.6 0 0 1 18.2 10.8" +
                    "H14.8A1.6 1.6 0 0 1 13.2 9.2V5.8A1.6 1.6 0 0 1 14.8 4.2Z" +
                    // Bottom-right square widget card (13.2..19.8 x 13.2..19.8, r=1.6)
                    "M14.8 13.2H18.2A1.6 1.6 0 0 1 19.8 14.8V18.2A1.6 1.6 0 0 1 18.2 19.8" +
                    "H14.8A1.6 1.6 0 0 1 13.2 18.2V14.8A1.6 1.6 0 0 1 14.8 13.2Z"
            ).toNodes(),
            pathFillType = PathFillType.NonZero,
            fill = SolidColor(Color.Black)
        )
    }.build()
}
