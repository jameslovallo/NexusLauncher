package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Material Symbols `stadia_controller` icon representing the Google Stadia controller silhouette
 * with D-pad, center button, face button diamond, and dual symmetrical thumbsticks.
 */
val StadiaControllerIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "StadiaController",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = PathParser().parsePathString(
                // Outer ergonomic Stadia controller body
                "M6.4 6.2C4.9 6.2 3.8 7.3 3.4 8.8L2.1 14.9C1.8 16.5 2.7 18.0 4.2 18.3" +
                    "C5.1 18.5 6.0 18.1 6.6 17.3L8.2 15.2H15.8L17.4 17.3" +
                    "C18.0 18.1 18.9 18.5 19.8 18.3C21.3 18.0 22.2 16.5 21.9 14.9" +
                    "L20.6 8.8C20.2 7.3 19.1 6.2 17.6 6.2H15.2C14.7 6.2 14.3 6.5 14.0 6.8" +
                    "L13.6 7.2H10.4L10.0 6.8C9.7 6.5 9.3 6.2 8.8 6.2Z" +
                    // Left D-pad cross cutout
                    "M6.5 8.8H7.7V10.1H9.0V11.3H7.7V12.6H6.5V11.3H5.2V10.1H6.5Z" +
                    // Left thumbstick cutout
                    "M9.7 12.1A1.2 1.2 0 1 0 9.7 14.5A1.2 1.2 0 1 0 9.7 12.1Z" +
                    // Right thumbstick cutout
                    "M14.3 12.1A1.2 1.2 0 1 0 14.3 14.5A1.2 1.2 0 1 0 14.3 12.1Z" +
                    // Right face buttons diamond (top, bottom, left, right dots)
                    "M16.9 8.5A0.7 0.7 0 1 0 16.9 9.9A0.7 0.7 0 1 0 16.9 8.5Z" +
                    "M16.9 11.4A0.7 0.7 0 1 0 16.9 12.8A0.7 0.7 0 1 0 16.9 11.4Z" +
                    "M15.4 10.0A0.7 0.7 0 1 0 15.4 11.4A0.7 0.7 0 1 0 15.4 10.0Z" +
                    "M18.4 10.0A0.7 0.7 0 1 0 18.4 11.4A0.7 0.7 0 1 0 18.4 10.0Z"
            ).toNodes(),
            pathFillType = PathFillType.EvenOdd,
            fill = SolidColor(Color.Black)
        )
    }.build()
}
