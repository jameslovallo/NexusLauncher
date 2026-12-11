package com.example.ui.components

import android.graphics.Insets
import android.graphics.Rect
import android.view.DisplayCutout
import android.view.View
import android.view.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.roundToInt

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SymmetricCutoutLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = "w915dp-h411dp-xxhdpi")
    fun `symmetricSafeDrawingCutoutPadding keeps content centered under asymmetric camera cutout`() {
        var hostView: View? = null
        var leftCutoutPx = 0
        var topStatusPx = 0

        composeRule.setContent {
            val view = LocalView.current
            val density = LocalDensity.current
            hostView = view
            leftCutoutPx = with(density) { 48f * density.density }.roundToInt()
            topStatusPx = with(density) { 24f * density.density }.roundToInt()
            CenteredCutoutHarness()
        }
        composeRule.waitForIdle()

        composeRule.runOnUiThread {
            val v = requireNotNull(hostView)
            v.dispatchApplyWindowInsets(
                WindowInsets.Builder()
                    .setInsets(WindowInsets.Type.statusBars(), Insets.of(0, topStatusPx, 0, 0))
                    .setInsets(WindowInsets.Type.navigationBars(), Insets.of(0, 0, 0, 0))
                    .setDisplayCutout(
                        DisplayCutout(
                            Insets.of(leftCutoutPx, 0, 0, 0),
                            Rect(0, 0, leftCutoutPx, 200),
                            null,
                            null,
                            null
                        )
                    )
                    .build()
            )
        }
        composeRule.waitForIdle()

        val rootBounds = composeRule.onNodeWithTag("root_container").getUnclippedBoundsInRoot()
        val contentBounds = composeRule.onNodeWithTag("centered_content").getUnclippedBoundsInRoot()

        val leftMargin = contentBounds.left.value - rootBounds.left.value
        val rightMargin = rootBounds.right.value - contentBounds.right.value
        assertEquals(48f, leftMargin, 1.5f)
        assertEquals(leftMargin, rightMargin, 1.5f)

        val rootCenterX = (rootBounds.left.value + rootBounds.right.value) / 2f
        val contentCenterX = (contentBounds.left.value + contentBounds.right.value) / 2f
        assertEquals(rootCenterX, contentCenterX, 1.5f)
    }

    @Composable
    private fun CenteredCutoutHarness() {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("root_container")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .symmetricSafeDrawingCutoutPadding(includeVerticalCutout = false),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("centered_content")
                )
            }
        }
    }
}
