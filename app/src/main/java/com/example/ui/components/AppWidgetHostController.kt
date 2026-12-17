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
import android.os.SystemClock
import android.util.SizeF
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.AdapterView
import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.core.view.children
import kotlin.math.abs

/**
 * Custom [AppWidgetHostView] that centers child views vertically and horizontally if a widget's
 * inflated RemoteViews uses wrap_content / fixed bounds smaller than its allocated grid square,
 * while letting match_parent resizable widgets fill corner-to-corner and allowing inner
 * scrollable widgets (such as calendar/task lists) to scroll cleanly inside Compose lists.
 */
class NexusAppWidgetHostView(context: Context) : AppWidgetHostView(context) {
    internal var lastUpdatedWidthDp: Int = -1
    internal var lastUpdatedHeightDp: Int = -1

    private var disallowingParentIntercept = false
    private var suppressTouchUntilNextDown = false
    private var downX = 0f
    private var downY = 0f
    private var scrollableTarget: View? = null
    internal var onWidgetContentChanged: (() -> Unit)? = null
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat().coerceAtLeast(1f)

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

    override fun updateAppWidget(remoteViews: RemoteViews?) {
        super.updateAppWidget(remoteViews)
        onWidgetContentChanged?.invoke()
    }

    /**
     * Cancels any active touch/scroll/press inside the hosted widget when a launcher-level
     * 2-second hold gesture (vertical resize or drag-and-drop reorder) activates.
     */
    fun cancelTouchTrackingForHostGesture() {
        suppressTouchUntilNextDown = true
        scrollableTarget = null
        releaseParentIntercept()
        val now = SystemClock.uptimeMillis()
        val cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0f, 0f, 0)
        super.dispatchTouchEvent(cancel)
        cancel.recycle()
    }

    /** Restores normal touch handling after a launcher drag or resize gesture ends. */
    fun resetAfterHostGesture() {
        suppressTouchUntilNextDown = false
        scrollableTarget = null
        releaseParentIntercept()
    }

    private fun releaseParentIntercept() {
        if (disallowingParentIntercept) {
            disallowingParentIntercept = false
            parent?.requestDisallowInterceptTouchEvent(false)
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                suppressTouchUntilNextDown = false
                downX = ev.x
                downY = ev.y
                val target = findScrollableTargetAt(this, ev.x, ev.y)
                scrollableTarget = target
                if (target != null) {
                    disallowingParentIntercept = true
                    parent?.requestDisallowInterceptTouchEvent(true)
                } else {
                    disallowingParentIntercept = false
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (suppressTouchUntilNextDown) return true
                if (disallowingParentIntercept) {
                    val target = scrollableTarget
                    val dx = ev.x - downX
                    val dy = ev.y - downY
                    val absDx = abs(dx)
                    val absDy = abs(dy)
                    if (target == null || ev.pointerCount > 1) {
                        releaseParentIntercept()
                    } else if (absDx > touchSlop * 0.5f &&
                        absDx > absDy * 1.15f &&
                        !canTargetScrollHorizontally(target, dx)
                    ) {
                        // Let HorizontalPager pick up horizontal swipes back to the home screen.
                        releaseParentIntercept()
                    } else if (absDy > touchSlop * 0.75f &&
                        absDy >= absDx &&
                        !canTargetScrollVertically(target, dy)
                    ) {
                        // Let the outer widget list scroll once the inner widget hits its edge.
                        releaseParentIntercept()
                    }
                }
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                releaseParentIntercept()
            }
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                val wasSuppressed = suppressTouchUntilNextDown
                suppressTouchUntilNextDown = false
                scrollableTarget = null
                releaseParentIntercept()
                if (wasSuppressed) return true
            }
        }
        return if (suppressTouchUntilNextDown) {
            true
        } else {
            super.dispatchTouchEvent(ev)
        }
    }

    override fun onDetachedFromWindow() {
        suppressTouchUntilNextDown = false
        scrollableTarget = null
        releaseParentIntercept()
        super.onDetachedFromWindow()
    }

    override fun addView(child: View?, index: Int, params: ViewGroup.LayoutParams?) {
        val fillParams = when (params) {
            is FrameLayout.LayoutParams -> params.apply {
                width = ViewGroup.LayoutParams.MATCH_PARENT
                height = ViewGroup.LayoutParams.MATCH_PARENT
                gravity = Gravity.CENTER
            }
            null -> FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
            )
            else -> FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
            )
        }
        super.addView(child, index, fillParams)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        children.forEach { child ->
            val lp = child.layoutParams
            if (lp is FrameLayout.LayoutParams && lp.gravity == FrameLayout.LayoutParams.UNSPECIFIED_GRAVITY) {
                lp.gravity = Gravity.CENTER
            }
        }
        super.onLayout(changed, left, top, right, bottom)
        if (changed) {
            onWidgetContentChanged?.invoke()
        }
    }

    private fun findScrollableTargetAt(container: ViewGroup, x: Float, y: Float): View? {
        for (i in container.childCount - 1 downTo 0) {
            val child = container.getChildAt(i)
            if (child.visibility != View.VISIBLE) continue
            val childX = x + container.scrollX - child.left
            val childY = y + container.scrollY - child.top
            if (childX < 0f || childX > child.width.toFloat() ||
                childY < 0f || childY > child.height.toFloat()
            ) {
                continue
            }
            if (child is ViewGroup) {
                findScrollableTargetAt(child, childX, childY)?.let { return it }
            }
            if (isVerticallyScrollableView(child)) {
                return child
            }
        }
        return null
    }

    private fun isVerticallyScrollableView(view: View): Boolean =
        view.canScrollVertically(-1) ||
            view.canScrollVertically(1) ||
            (view is AdapterView<*> && view !is AbsListView && view.count > 0)

    private fun canTargetScrollVertically(target: View, fingerDeltaY: Float): Boolean {
        val scrollDir = if (fingerDeltaY > 0f) -1 else 1
        return if (target is AdapterView<*> && target !is AbsListView) {
            true
        } else {
            target.canScrollVertically(scrollDir)
        }
    }

    private fun canTargetScrollHorizontally(target: View, fingerDeltaX: Float): Boolean {
        val scrollDir = if (fingerDeltaX > 0f) -1 else 1
        return target.canScrollHorizontally(scrollDir)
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
    private val cachedHostViews = mutableMapOf<Int, AppWidgetHostView>()

    fun startListeningSafe() {
        runCatching { host.startListening() }
    }

    fun stopListeningSafe() {
        runCatching { host.stopListening() }
    }

    fun allocateAppWidgetIdSafe(): Int? = runCatching { host.allocateAppWidgetId() }.getOrNull()

    fun deleteAppWidgetIdSafe(appWidgetId: Int) {
        releaseHostView(appWidgetId)
        runCatching { host.deleteAppWidgetId(appWidgetId) }
    }

    fun releaseHostView(appWidgetId: Int) {
        cachedHostViews.remove(appWidgetId)?.let { view ->
            (view.parent as? ViewGroup)?.removeView(view)
        }
    }

    fun resetHostGestureState(appWidgetId: Int) {
        (cachedHostViews[appWidgetId] as? NexusAppWidgetHostView)?.resetAfterHostGesture()
    }

    fun installedProvidersSafe(): List<AppWidgetProviderInfo> =
        runCatching { manager?.installedProviders.orEmpty().filterNotNull() }
            .getOrDefault(emptyList())

    fun getAppWidgetInfoSafe(appWidgetId: Int): AppWidgetProviderInfo? =
        runCatching { manager?.getAppWidgetInfo(appWidgetId) }.getOrNull()

    fun bindAppWidgetIdIfAllowedSafe(appWidgetId: Int, provider: AppWidgetProviderInfo): Boolean =
        runCatching { manager?.bindAppWidgetIdIfAllowed(appWidgetId, provider.provider) == true }
            .getOrDefault(false)

    fun hasConfigureActivity(info: AppWidgetProviderInfo?): Boolean {
        val component = info?.configure ?: return false
        val configureClass = component.className
        return !configureClass.isNullOrBlank()
    }

    fun hasConfigureActivitySafe(appWidgetId: Int): Boolean =
        hasConfigureActivity(getAppWidgetInfoSafe(appWidgetId))

    fun requiresConfiguration(info: AppWidgetProviderInfo): Boolean {
        val configureComponent = info.configure ?: return false
        val configureClass = configureComponent.className ?: return false
        if (configureClass.isBlank()) return false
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
        val cached = cachedHostViews[appWidgetId]?.takeIf { it.context === context }
        val stale = cachedHostViews[appWidgetId]?.takeIf { it !== cached }
        if (stale != null) {
            (stale.parent as? ViewGroup)?.removeView(stale)
            cachedHostViews.remove(appWidgetId)
        }
        val view = if (cached != null) {
            (cached.parent as? ViewGroup)?.removeView(cached)
            cached
        } else {
            host.createView(context, appWidgetId, info).also { created ->
                created.setAppWidget(appWidgetId, info)
                cachedHostViews[appWidgetId] = created
            }
        }
        updateWidgetViewSize(view, widthDp, heightDp)
        view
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
