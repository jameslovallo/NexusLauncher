package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.DrawableWrapper
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.StateListDrawable
import android.view.View
import android.view.ViewGroup
import kotlin.math.max

/**
 * Finds a widget's visible background color from its inflated view hierarchy, then falls back
 * to sampling the rendered view. Returns null when no opaque background is found.
 */
internal fun detectWidgetBackgroundColor(view: View): Int? {
    backgroundFromViewTree(view, depth = 0)?.let { return it }
    return sampleRenderedBackgroundColor(view)
}

private fun backgroundFromViewTree(view: View, depth: Int): Int? {
    if (depth > 12 || view.visibility != View.VISIBLE) return null
    colorFromDrawable(view.background, depth = 0)?.let { return it }
    if (view is ViewGroup) {
        for (i in 0 until view.childCount) {
            val child = view.getChildAt(i)
            backgroundFromViewTree(child, depth + 1)?.let { return it }
        }
    }
    return null
}

private fun colorFromDrawable(drawable: Drawable?, depth: Int): Int? {
    if (drawable == null || depth > 12) return null
    when (drawable) {
        is ColorDrawable -> {
            val color = drawable.color
            if (Color.alpha(color) > 0) return color
        }
        is GradientDrawable -> {
            val color = drawable.color?.defaultColor ?: drawable.colors?.firstOrNull()
            if (color != null && Color.alpha(color) > 0) return color
        }
        is ShapeDrawable -> {
            val color = drawable.paint.color
            if (Color.alpha(color) > 0) return color
        }
        is LayerDrawable -> {
            for (i in 0 until drawable.numberOfLayers) {
                colorFromDrawable(drawable.getDrawable(i), depth + 1)?.let { return it }
            }
        }
        is DrawableWrapper -> {
            colorFromDrawable(drawable.drawable, depth + 1)?.let { return it }
        }
        is StateListDrawable -> {
            colorFromDrawable(drawable.current, depth + 1)?.let { return it }
        }
    }
    return sampleDrawableColor(drawable)
}

private fun sampleDrawableColor(drawable: Drawable): Int? {
    return runCatching {
        val previousBounds = drawable.copyBounds()
        val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        try {
            drawable.setBounds(0, 0, bitmap.width, bitmap.height)
            drawable.draw(Canvas(bitmap))
        } finally {
            drawable.bounds = previousBounds
        }
        sampleBackgroundBitmap(bitmap)
    }.getOrNull()
}

private fun sampleRenderedBackgroundColor(view: View): Int? {
    if (view.width <= 0 || view.height <= 0) return null
    return runCatching {
        val size = 24
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(size.toFloat() / view.width, size.toFloat() / view.height)
        view.draw(canvas)
        sampleBackgroundBitmap(bitmap)
    }.getOrNull()
}

private fun sampleBackgroundBitmap(bitmap: Bitmap): Int? {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= 0 || height <= 0) return null
    val stepX = max(1, width / 12)
    val stepY = max(1, height / 12)
    data class Bucket(var count: Int = 0, var alpha: Long = 0, var red: Long = 0, var green: Long = 0, var blue: Long = 0)

    val buckets = HashMap<Int, Bucket>()
    var totalSamples = 0
    var opaqueSamples = 0
    var y = 0
    while (y < height) {
        var x = 0
        while (x < width) {
            val color = bitmap.getPixel(x, y)
            totalSamples++
            val alpha = Color.alpha(color)
            if (alpha >= 16) {
                opaqueSamples++
                val key = ((Color.red(color) shr 4) shl 8) or
                    ((Color.green(color) shr 4) shl 4) or
                    (Color.blue(color) shr 4)
                val bucket = buckets.getOrPut(key) { Bucket() }
                bucket.count++
                bucket.alpha += alpha
                bucket.red += Color.red(color)
                bucket.green += Color.green(color)
                bucket.blue += Color.blue(color)
            }
            x += stepX
        }
        y += stepY
    }
    if (totalSamples == 0 || opaqueSamples * 5 < totalSamples) return null
    val best = buckets.values.maxByOrNull { it.count } ?: return null
    if (best.count == 0) return null
    return Color.argb(
        (best.alpha / best.count).toInt(),
        (best.red / best.count).toInt(),
        (best.green / best.count).toInt(),
        (best.blue / best.count).toInt()
    )
}
