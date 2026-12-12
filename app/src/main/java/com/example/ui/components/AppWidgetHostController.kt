package com.example.ui.components

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.ContextWrapper
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.core.view.children
import java.util.WeakHashMap
import kotlin.math.roundToInt

/**
 * Custom [AppWidgetHostView] that centers child views vertically and horizontally if a widget's
 * inflated RemoteViews uses wrap_content / fixed bounds smaller than its allocated grid square,
 * while letting match_parent resizable widgets fill corner-to-corner.
 */
class NexusAppWidgetHostView(context: Context) : AppWidgetHostView(context) {
    internal var lastUpdatedWidthDp: Int = -1
    internal var lastUpdatedHeightDp: Int = -1
    internal var internalPaddingOverrideDp: Int? = null
    private val originalInsets = WeakHashMap<View, OriginalViewOverrides>()
    var onWidgetLongPress: (() -> Unit)? = null

    private data class OriginalViewOverrides(
        val paddingLeft: Int,
        val paddingTop: Int,
        val paddingRight: Int,
        val paddingBottom: Int,
        val marginLeft: Int?,
        val marginTop: Int?,
        val marginRight: Int?,
        val marginBottom: Int?,
        val background: Drawable?,
        var backgroundStripped: Boolean,
        val imageDrawable: Drawable?,
        var imageStripped: Boolean,
        val clipToOutline: Boolean
    )

    init {
        clipChildren = true
        clipToPadding = true
        super.setPadding(0, 0, 0, 0)
    }

    override fun setAppWidget(appWidgetId: Int, info: AppWidgetProviderInfo?) {
        lastUpdatedWidthDp = -1
        lastUpdatedHeightDp = -1
        originalInsets.clear()
        super.setAppWidget(appWidgetId, info)
        super.setPadding(0, 0, 0, 0)
    }

    override fun updateAppWidget(remoteViews: RemoteViews?) {
        super.updateAppWidget(remoteViews)
        if (internalPaddingOverrideDp != null) {
            applyInternalPaddingOverride()
        }
    }

    fun setWidgetInternalPaddingDp(paddingDp: Int?) {
        val normalized = paddingDp?.coerceIn(0, 24)
        if (internalPaddingOverrideDp == normalized) return
        internalPaddingOverrideDp = normalized
        applyInternalPaddingOverride()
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
        if (child != null && internalPaddingOverrideDp != null) {
            applyInternalPaddingOverride()
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        children.forEach { child ->
            val lp = child.layoutParams
            if (lp is FrameLayout.LayoutParams && lp.gravity == FrameLayout.LayoutParams.UNSPECIFIED_GRAVITY) {
                lp.gravity = Gravity.CENTER
            }
        }
        super.onLayout(changed, left, top, right, bottom)
        // Android 12+ AppWidgetHostView.onLayout re-enforces corner radius outline clipping on
        // @android:id/background; re-strip it after layout when uniform override is enabled.
        if (internalPaddingOverrideDp != null) {
            getChildAt(0)?.let { root ->
                if (root.clipToOutline) root.clipToOutline = false
                findWidgetBackgroundView(root)?.let { bgView ->
                    stripViewBackgroundAndOutline(bgView)
                }
            }
        }
    }

    private fun captureOriginalOverrides(view: View): OriginalViewOverrides {
        return originalInsets.getOrPut(view) {
            val mlp = view.layoutParams as? ViewGroup.MarginLayoutParams
            OriginalViewOverrides(
                paddingLeft = view.paddingLeft,
                paddingTop = view.paddingTop,
                paddingRight = view.paddingRight,
                paddingBottom = view.paddingBottom,
                marginLeft = mlp?.leftMargin,
                marginTop = mlp?.topMargin,
                marginRight = mlp?.rightMargin,
                marginBottom = mlp?.bottomMargin,
                background = view.background,
                backgroundStripped = false,
                imageDrawable = (view as? ImageView)?.drawable,
                imageStripped = false,
                clipToOutline = view.clipToOutline
            )
        }
    }

    private fun stripViewBackgroundAndOutline(view: View) {
        val orig = captureOriginalOverrides(view)
        if (view.background != null) {
            orig.backgroundStripped = true
            view.background = null
        }
        if (view is ImageView && view.drawable != null) {
            orig.imageStripped = true
            view.setImageDrawable(null)
        }
        if (view.clipToOutline) {
            view.clipToOutline = false
        }
    }

    private fun setViewPaddingIfNeeded(view: View, left: Int, top: Int, right: Int, bottom: Int) {
        if (view.paddingLeft != left ||
            view.paddingTop != top ||
            view.paddingRight != right ||
            view.paddingBottom != bottom
        ) {
            view.setPadding(left, top, right, bottom)
        }
    }

    private fun setViewMarginsIfNeeded(view: View, left: Int, top: Int, right: Int, bottom: Int) {
        val mlp = view.layoutParams as? ViewGroup.MarginLayoutParams ?: return
        if (mlp.leftMargin != left ||
            mlp.topMargin != top ||
            mlp.rightMargin != right ||
            mlp.bottomMargin != bottom
        ) {
            mlp.setMargins(left, top, right, bottom)
            view.layoutParams = mlp
        }
    }

    private fun applyInternalPaddingOverride() {
        val overrideDp = internalPaddingOverrideDp
        if (overrideDp == null) {
            if (originalInsets.isNotEmpty()) {
                originalInsets.forEach { (view, orig) ->
                    setViewPaddingIfNeeded(
                        view,
                        orig.paddingLeft,
                        orig.paddingTop,
                        orig.paddingRight,
                        orig.paddingBottom
                    )
                    if (orig.marginLeft != null &&
                        orig.marginTop != null &&
                        orig.marginRight != null &&
                        orig.marginBottom != null
                    ) {
                        setViewMarginsIfNeeded(
                            view,
                            orig.marginLeft,
                            orig.marginTop,
                            orig.marginRight,
                            orig.marginBottom
                        )
                    }
                    if (orig.backgroundStripped && view.background !== orig.background) {
                        view.background = orig.background
                    }
                    if (orig.imageStripped && view is ImageView && view.drawable !== orig.imageDrawable) {
                        view.setImageDrawable(orig.imageDrawable)
                    }
                    if (view.clipToOutline != orig.clipToOutline) {
                        view.clipToOutline = orig.clipToOutline
                    }
                }
                originalInsets.clear()
                requestLayout()
            }
            return
        }

        val root = getChildAt(0) ?: return
        val padPx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            overrideDp.toFloat(),
            resources.displayMetrics
        ).roundToInt().coerceAtLeast(0)

        // Ensure the inflated widget root fills the host view edge-to-edge without outline clipping.
        captureOriginalOverrides(root)
        setViewMarginsIfNeeded(root, 0, 0, 0, 0)
        if (root.clipToOutline) {
            root.clipToOutline = false
        }

        val bgView = findWidgetBackgroundView(root)
        if (bgView != null) {
            // Strip any invisible outer wrapper padding/margins sitting outside the widget's card.
            var ancestor = bgView.parent as? View
            while (ancestor != null && ancestor !== this) {
                if (ancestor is ViewGroup && ancestor.background == null) {
                    captureOriginalOverrides(ancestor)
                    setViewPaddingIfNeeded(ancestor, 0, 0, 0, 0)
                    setViewMarginsIfNeeded(ancestor, 0, 0, 0, 0)
                    if (ancestor.clipToOutline) {
                        ancestor.clipToOutline = false
                    }
                }
                ancestor = ancestor.parent as? View
            }
            if (bgView !== root) {
                captureOriginalOverrides(bgView)
                setViewMarginsIfNeeded(bgView, 0, 0, 0, 0)
            }

            // Strip the widget's own background and corner radius clipping so our host card frames it cleanly.
            stripViewBackgroundAndOutline(bgView)

            if (bgView is ViewGroup) {
                captureOriginalOverrides(bgView)
                setViewPaddingIfNeeded(bgView, padPx, padPx, padPx, padPx)
                clearStructuralWrapperPadding(bgView)
            } else {
                // Background was a sibling drawable/ImageView (e.g. Glance @android:id/background):
                // keep parent unpadded and pad its content siblings directly.
                val parent = bgView.parent as? ViewGroup
                if (parent != null && parent !== this) {
                    captureOriginalOverrides(parent)
                    setViewPaddingIfNeeded(parent, 0, 0, 0, 0)
                    for (i in 0 until parent.childCount) {
                        val sibling = parent.getChildAt(i)
                        if (sibling !== bgView && sibling.visibility != View.GONE) {
                            captureOriginalOverrides(sibling)
                            setViewMarginsIfNeeded(sibling, 0, 0, 0, 0)
                            setViewPaddingIfNeeded(sibling, padPx, padPx, padPx, padPx)
                            if (sibling is ViewGroup) {
                                clearStructuralWrapperPadding(sibling)
                            }
                        }
                    }
                }
            }
        } else {
            setViewPaddingIfNeeded(root, padPx, padPx, padPx, padPx)
            if (root is ViewGroup) {
                clearStructuralWrapperPadding(root)
            }
        }
        requestLayout()
    }

    private fun clearStructuralWrapperPadding(container: ViewGroup) {
        var current: ViewGroup = container
        repeat(2) {
            val wrapper = singleVisibleStructuralWrapper(current) ?: return
            captureOriginalOverrides(wrapper)
            setViewPaddingIfNeeded(wrapper, 0, 0, 0, 0)
            setViewMarginsIfNeeded(wrapper, 0, 0, 0, 0)
            if (wrapper.clipToOutline) {
                wrapper.clipToOutline = false
            }
            current = wrapper
        }
    }

    private fun singleVisibleStructuralWrapper(parent: ViewGroup): ViewGroup? {
        if (parent is AdapterView<*>) return null
        var candidate: ViewGroup? = null
        var visibleNonBgCount = 0
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)
            if (child.visibility == View.GONE || child.id == android.R.id.background) continue
            visibleNonBgCount++
            if (visibleNonBgCount > 1) return null
            if (child is ViewGroup && child !is AdapterView<*> && child.background == null) {
                candidate = child
            }
        }
        return if (visibleNonBgCount == 1) candidate else null
    }

    private fun findWidgetBackgroundView(root: View): View? {
        // 1. Android 12+ standard @android:id/background container/view (BFS up to depth 3).
        findViewBfs(root, maxDepth = 3) { it.id == android.R.id.background }?.let { return it }
        // 2. Shallowest ViewGroup with an explicit background drawable (depth <= 2).
        findViewBfs(root, maxDepth = 2) {
            it is ViewGroup && it !is AdapterView<*> && it.background != null
        }?.let { return it }
        // 3. Shallow background View fallback (depth <= 1).
        return findViewBfs(root, maxDepth = 1) { it.background != null }
    }

    private fun findViewBfs(root: View, maxDepth: Int, predicate: (View) -> Boolean): View? {
        val queue = ArrayDeque<Pair<View, Int>>()
        queue.add(root to 0)
        var visited = 0
        while (queue.isNotEmpty() && visited < 32) {
            val (view, depth) = queue.removeFirst()
            visited++
            if (predicate(view)) return view
            if (depth < maxDepth && view is ViewGroup && view !is AdapterView<*>) {
                for (i in 0 until view.childCount) {
                    queue.add(view.getChildAt(i) to depth + 1)
                }
            }
        }
        return null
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
