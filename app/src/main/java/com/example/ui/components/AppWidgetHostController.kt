package com.example.ui.components

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.view.children

/**
 * Custom [AppWidgetHostView] that centers child views vertically and horizontally if a widget's
 * inflated RemoteViews uses wrap_content / fixed bounds smaller than its allocated grid square,
 * while letting match_parent resizable widgets fill corner-to-corner.
 */
class NexusAppWidgetHostView(context: Context) : AppWidgetHostView(context) {
    internal var lastUpdatedWidthDp: Int = -1
    internal var lastUpdatedHeightDp: Int = -1
    var onWidgetLongPress: (() -> Unit)? = null

    init {
        clipChildren = true
        clipToPadding = true
        super.setPadding(0, 0, 0, 0)
    }

    override fun setAppWidget(appWidgetId: Int, info: AppWidgetProviderInfo?) {
        lastUpdatedWidthDp = -1
        lastUpdatedHeightDp = -1
        super.setAppWidget(appWidgetId, info)
        super.setPadding(0, 0, 0, 0)
    }

    override fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {
        // Ignore Android's default host widget padding so Material widgets fill corner-to-corner.
        super.setPadding(0, 0, 0, 0)
    }

    override fun setPaddingRelative(start: Int, top: Int, end: Int, bottom: Int) {
        super.setPaddingRelative(0, 0, 0, 0)
    }

    private var hasPerformedLongPress = false
    private var isTouchTracking = false
    private var downX = 0f
    private var downY = 0f
    private val touchSlop = android.view.ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val directionalCancelSlop = (touchSlop * 0.6f).coerceAtLeast(1f)
    internal val longPressTimeoutMs = maxOf(
        android.view.ViewConfiguration.getLongPressTimeout().toLong() + 200L,
        600L
    )
    private val longPressRunnable = Runnable {
        if (isTouchTracking && !hasPerformedLongPress && isAttachedToWindow) {
            hasPerformedLongPress = true
            isTouchTracking = false
            performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
            onWidgetLongPress?.invoke()
        }
    }

    private fun cancelPendingLongPress() {
        isTouchTracking = false
        removeCallbacks(longPressRunnable)
    }

    private val gestureDetector = android.view.GestureDetector(
        context,
        object : android.view.GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: android.view.MotionEvent): Boolean {
                hasPerformedLongPress = false
                if (e.pointerCount == 1 && onWidgetLongPress != null) {
                    isTouchTracking = true
                    downX = e.x
                    downY = e.y
                    removeCallbacks(longPressRunnable)
                    postDelayed(longPressRunnable, longPressTimeoutMs)
                } else {
                    cancelPendingLongPress()
                }
                return false
            }

            override fun onScroll(
                e1: android.view.MotionEvent?,
                e2: android.view.MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                cancelPendingLongPress()
                return false
            }

            override fun onFling(
                e1: android.view.MotionEvent?,
                e2: android.view.MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                cancelPendingLongPress()
                return false
            }

            override fun onSingleTapUp(e: android.view.MotionEvent): Boolean {
                cancelPendingLongPress()
                return false
            }
        }
    ).apply {
        setIsLongpressEnabled(false)
    }

    override fun dispatchTouchEvent(ev: android.view.MotionEvent): Boolean {
        gestureDetector.onTouchEvent(ev)
        when (ev.actionMasked) {
            android.view.MotionEvent.ACTION_POINTER_DOWN -> {
                cancelPendingLongPress()
            }
            android.view.MotionEvent.ACTION_MOVE -> {
                if (isTouchTracking) {
                    if (ev.pointerCount > 1) {
                        cancelPendingLongPress()
                    } else {
                        val dx = ev.x - downX
                        val dy = ev.y - downY
                        if (dx * dx + dy * dy > directionalCancelSlop * directionalCancelSlop) {
                            cancelPendingLongPress()
                        }
                    }
                }
            }
            android.view.MotionEvent.ACTION_UP,
            android.view.MotionEvent.ACTION_CANCEL -> {
                cancelPendingLongPress()
            }
        }
        return if (hasPerformedLongPress) {
            val cancel = android.view.MotionEvent.obtain(ev).apply {
                action = android.view.MotionEvent.ACTION_CANCEL
            }
            super.dispatchTouchEvent(cancel)
            cancel.recycle()
            true
        } else {
            super.dispatchTouchEvent(ev)
        }
    }

    override fun cancelLongPress() {
        cancelPendingLongPress()
        super.cancelLongPress()
    }

    override fun onDetachedFromWindow() {
        cancelPendingLongPress()
        super.onDetachedFromWindow()
    }

    override fun addView(child: View?, index: Int, params: ViewGroup.LayoutParams?) {
        val centeredParams = when (params) {
            is FrameLayout.LayoutParams -> params.apply { gravity = Gravity.CENTER }
            null -> FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
            )
            else -> FrameLayout.LayoutParams(params).apply { gravity = Gravity.CENTER }
        }
        super.addView(child, index, centeredParams)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        children.forEach { child ->
            val lp = child.layoutParams
            if (lp is FrameLayout.LayoutParams && lp.gravity == FrameLayout.LayoutParams.UNSPECIFIED_GRAVITY) {
                lp.gravity = Gravity.CENTER
            }
        }
        super.onLayout(changed, left, top, right, bottom)
    }
}

class NexusAppWidgetHost(context: Context, hostId: Int) : AppWidgetHost(context, hostId) {
    override fun onCreateView(
        context: Context,
        appWidgetId: Int,
        appWidget: AppWidgetProviderInfo?
    ): AppWidgetHostView = NexusAppWidgetHostView(context)
}

/**
 * Singleton-per-application holder for [AppWidgetHost] and [AppWidgetManager] with safe
 * start/stop listening and pending configure-activity completion tracking.
 */
class AppWidgetHostController private constructor(
    private val appContext: Context
) {
    val host: AppWidgetHost = NexusAppWidgetHost(appContext, APPWIDGET_HOST_ID)
    val manager: AppWidgetManager? = runCatching { AppWidgetManager.getInstance(appContext) }.getOrNull()

    private var pendingConfigureWidgetId: Int? = null
    private var pendingConfigureCallback: ((Boolean) -> Unit)? = null

    fun startListeningSafe() {
        runCatching { host.startListening() }
    }

    fun stopListeningSafe() {
        runCatching { host.stopListening() }
    }

    fun allocateAppWidgetIdSafe(): Int? = runCatching { host.allocateAppWidgetId() }.getOrNull()

    fun deleteAppWidgetIdSafe(appWidgetId: Int) {
        runCatching { host.deleteAppWidgetId(appWidgetId) }
    }

    fun installedProvidersSafe(): List<AppWidgetProviderInfo> =
        runCatching { manager?.installedProviders.orEmpty() }.getOrDefault(emptyList())

    fun getAppWidgetInfoSafe(appWidgetId: Int): AppWidgetProviderInfo? =
        runCatching { manager?.getAppWidgetInfo(appWidgetId) }.getOrNull()

    fun bindAppWidgetIdIfAllowedSafe(appWidgetId: Int, provider: AppWidgetProviderInfo): Boolean =
        runCatching { manager?.bindAppWidgetIdIfAllowed(appWidgetId, provider.provider) == true }
            .getOrDefault(false)

    fun requiresConfiguration(info: AppWidgetProviderInfo): Boolean {
        val configureComponent = info.configure ?: return false
        if (configureComponent.className.isBlank()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val optional = (info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_CONFIGURATION_OPTIONAL) != 0
            if (optional) return false
        }
        return true
    }

    fun isReconfigurable(info: AppWidgetProviderInfo): Boolean {
        if (info.configure == null) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            (info.widgetFeatures and AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE) != 0
        } else {
            false
        }
    }

    fun launchConfigureActivity(
        activity: Activity,
        appWidgetId: Int,
        onResult: (Boolean) -> Unit
    ): Boolean {
        pendingConfigureWidgetId = appWidgetId
        pendingConfigureCallback = onResult
        val launched = runCatching {
            host.startAppWidgetConfigureActivityForResult(
                activity,
                appWidgetId,
                0,
                REQUEST_CONFIGURE_WIDGET,
                null
            )
            true
        }.getOrDefault(false)
        if (!launched) {
            pendingConfigureWidgetId = null
            pendingConfigureCallback = null
        }
        return launched
    }

    fun onActivityResult(requestCode: Int, resultCode: Int): Boolean {
        if (requestCode != REQUEST_CONFIGURE_WIDGET) return false
        val callback = pendingConfigureCallback
        pendingConfigureWidgetId = null
        pendingConfigureCallback = null
        callback?.invoke(resultCode == Activity.RESULT_OK)
        return true
    }

    fun createAndSizeHostView(
        context: Context,
        appWidgetId: Int,
        info: AppWidgetProviderInfo,
        widthDp: Int,
        heightDp: Int
    ): AppWidgetHostView? = runCatching {
        host.createView(context, appWidgetId, info).apply {
            setAppWidget(appWidgetId, info)
            updateWidgetViewSize(this, widthDp, heightDp)
        }
    }.getOrNull()

    fun updateWidgetViewSize(view: AppWidgetHostView, widthDp: Int, heightDp: Int) {
        val w = widthDp.coerceAtLeast(48)
        val h = heightDp.coerceAtLeast(48)
        if (view is NexusAppWidgetHostView) {
            if (view.lastUpdatedWidthDp == w && view.lastUpdatedHeightDp == h) return
            view.lastUpdatedWidthDp = w
            view.lastUpdatedHeightDp = h
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                view.updateAppWidgetSize(Bundle(), listOf(SizeF(w.toFloat(), h.toFloat())))
            } else {
                @Suppress("DEPRECATION")
                view.updateAppWidgetSize(Bundle(), w, h, w, h)
            }
        }
    }

    companion object {
        const val APPWIDGET_HOST_ID = 0x4E585747
        const val REQUEST_CONFIGURE_WIDGET = 9412

        @Volatile
        private var instance: AppWidgetHostController? = null

        fun get(context: Context): AppWidgetHostController =
            instance ?: synchronized(this) {
                instance ?: AppWidgetHostController(context.applicationContext).also { instance = it }
            }
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
