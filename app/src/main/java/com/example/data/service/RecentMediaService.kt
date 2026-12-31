package com.example.data.service

import android.Manifest
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaMetadata
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.MediaStore
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.content.ContextCompat

/** Sources that can supply the recently viewed cards on the TV tab. */
enum class RecentMediaSource(
    val key: String,
    val label: String,
    val description: String,
    val accessHint: String
) {
    WATCH_NEXT(
        key = "watch_next",
        label = "Watch Next",
        description = "Continue watching rows from TV apps",
        accessHint = "Allow TV listings access in Settings"
    ),
    NOW_PLAYING(
        key = "now_playing",
        label = "Now playing",
        description = "Media playing or paused on this TV",
        accessHint = "Allow notification access in Settings"
    ),
    RECENT_APPS(
        key = "recent_apps",
        label = "Recently used apps",
        description = "Apps opened recently on this TV",
        accessHint = "Allow usage access in Settings"
    ),
    LOCAL_MEDIA(
        key = "local_media",
        label = "On this device",
        description = "Recent videos and audio stored on this TV",
        accessHint = "Allow media access in Settings"
    )
}

/** One card shown on the TV tab. */
data class RecentMediaItem(
    val id: String,
    val title: String,
    val source: RecentMediaSource,
    val artworkUri: String? = null,
    val timestampMillis: Long = 0L,
    val packageName: String? = null,
    val intentUri: String? = null,
    val contentUri: String? = null,
    val mimeType: String? = null
)

/**
 * Notification listener used for the TV tab's media sessions and for app icon badges.
 * The system binds it only after the user grants notification access.
 */
class RecentMediaNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        connected = this
        refreshBadges()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        if (connected === this) connected = null
        NotificationBadgeStore.clear()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshBadges()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshBadges()
    }

    override fun onDestroy() {
        if (connected === this) connected = null
        NotificationBadgeStore.clear()
        super.onDestroy()
    }

    internal fun refreshBadges() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        NotificationBadgeStore.update(active.toList(), packageName)
    }

    companion object {
        @Volatile
        private var connected: RecentMediaNotificationListener? = null

        /** Re-reads active notifications when bound, or asks the system to bind the listener. */
        fun requestBadgeRefresh(context: Context) {
            connected?.refreshBadges()
            if (connected == null) {
                runCatching {
                    NotificationListenerService.requestRebind(
                        ComponentName(context, RecentMediaNotificationListener::class.java)
                    )
                }
            }
        }
    }
}

/**
 * Reads recently viewed media from the enabled sources and launches the matching item.
 * Every provider call is best-effort: missing permissions or OEM provider differences
 * return an empty list instead of breaking the launcher.
 */
class RecentMediaService(private val context: Context) {

    fun hasAccess(source: RecentMediaSource): Boolean = when (source) {
        RecentMediaSource.WATCH_NEXT -> hasWatchNextAccess(context)
        RecentMediaSource.NOW_PLAYING -> hasNotificationAccess(context)
        RecentMediaSource.RECENT_APPS -> hasUsageAccess(context)
        RecentMediaSource.LOCAL_MEDIA -> hasLocalMediaAccess(context)
    }

    fun openAccessSettings(source: RecentMediaSource) {
        if (source == RecentMediaSource.NOW_PLAYING) {
            openNotificationAccessSettings()
            return
        }
        val intent = when (source) {
            RecentMediaSource.RECENT_APPS ->
                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            RecentMediaSource.WATCH_NEXT,
            RecentMediaSource.LOCAL_MEDIA -> Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
            RecentMediaSource.NOW_PLAYING -> return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    /** Syncs the badge store with the listener, which needs notification access to read posts. */
    fun refreshNotificationBadges() {
        if (hasNotificationAccess(context)) {
            RecentMediaNotificationListener.requestBadgeRefresh(context)
        } else {
            NotificationBadgeStore.clear()
        }
    }

    /** Opens the system notification-access screen for this app. */
    fun openNotificationAccessSettings() {
        val component = ComponentName(context, RecentMediaNotificationListener::class.java)
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).apply {
                putExtra(
                    Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                    component.flattenToString()
                )
            }
        } else {
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (runCatching { context.startActivity(intent) }.isFailure) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    fun fetch(enabledSources: Set<RecentMediaSource>): List<RecentMediaItem> {
        if (enabledSources.isEmpty()) return emptyList()
        val items = buildList<RecentMediaItem> {
            if (RecentMediaSource.WATCH_NEXT in enabledSources) addAll(readWatchNext())
            if (RecentMediaSource.NOW_PLAYING in enabledSources) addAll(readNowPlaying())
            if (RecentMediaSource.RECENT_APPS in enabledSources) addAll(readRecentApps())
            if (RecentMediaSource.LOCAL_MEDIA in enabledSources) addAll(readLocalMedia())
        }
        return items
            .sortedByDescending { it.timestampMillis }
            .distinctBy { it.id }
            .take(MAX_ITEMS)
    }

    fun open(item: RecentMediaItem) {
        when (item.source) {
            RecentMediaSource.WATCH_NEXT -> openWatchNext(item)
            RecentMediaSource.NOW_PLAYING, RecentMediaSource.RECENT_APPS ->
                launchPackage(item.packageName)
            RecentMediaSource.LOCAL_MEDIA -> openLocalMedia(item)
        }
    }

    private fun readWatchNext(): List<RecentMediaItem> {
        // The provider itself filters rows by caller permission; an explicit query also
        // works on older TV builds where READ_TV_LISTINGS is not available.
        val projection = arrayOf(
            "_id",
            "package_name",
            "title",
            "episode_title",
            "last_engagement_time_utc_millis",
            "poster_art_uri",
            "intent_uri"
        )
        val items = mutableListOf<RecentMediaItem>()
        runCatching {
            context.contentResolver.query(
                WATCH_NEXT_URI,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                val idIndex = cursor.getColumnIndex("_id")
                val packageIndex = cursor.getColumnIndex("package_name")
                val titleIndex = cursor.getColumnIndex("title")
                val episodeIndex = cursor.getColumnIndex("episode_title")
                val engagementIndex = cursor.getColumnIndex("last_engagement_time_utc_millis")
                val posterIndex = cursor.getColumnIndex("poster_art_uri")
                val intentIndex = cursor.getColumnIndex("intent_uri")
                while (cursor.moveToNext()) {
                    val title = cursor.stringAt(titleIndex)
                        ?: cursor.stringAt(episodeIndex)
                        ?: continue
                    if (title.isBlank()) continue
                    val rowId = if (idIndex >= 0 && !cursor.isNull(idIndex)) {
                        cursor.getLong(idIndex)
                    } else {
                        title.hashCode().toLong()
                    }
                    val packageName = cursor.stringAt(packageIndex)
                    val engagement = if (
                        engagementIndex >= 0 && !cursor.isNull(engagementIndex)
                    ) {
                        cursor.getLong(engagementIndex)
                    } else {
                        0L
                    }
                    items += RecentMediaItem(
                        id = "watch_next_${rowId}_${title.hashCode()}",
                        title = title,
                        source = RecentMediaSource.WATCH_NEXT,
                        artworkUri = cursor.stringAt(posterIndex),
                        timestampMillis = engagement,
                        packageName = packageName,
                        intentUri = cursor.stringAt(intentIndex)
                    )
                }
            }
        }
        return items.sortedByDescending { it.timestampMillis }.take(MAX_ITEMS)
    }

    private fun readNowPlaying(): List<RecentMediaItem> {
        if (!hasNotificationAccess(context)) return emptyList()
        val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            ?: return emptyList()
        val listenerComponent = ComponentName(context, RecentMediaNotificationListener::class.java)
        val controllers = runCatching {
            manager.getActiveSessions(listenerComponent)
        }.getOrElse { return emptyList() }
        val now = System.currentTimeMillis()
        return controllers.mapNotNull { controller ->
            if (controller.packageName == context.packageName) return@mapNotNull null
            val state = controller.playbackState?.state
            if (state != PlaybackState.STATE_PLAYING && state != PlaybackState.STATE_PAUSED) {
                return@mapNotNull null
            }
            val metadata = controller.metadata ?: return@mapNotNull null
            val title = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?: metadata.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: return@mapNotNull null
            if (title.isBlank()) return@mapNotNull null
            val artwork = metadata.getString(MediaMetadata.METADATA_KEY_ART_URI)
                ?: metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI)
                ?: metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI)
            RecentMediaItem(
                id = "now_playing_${controller.packageName}_${title.hashCode()}",
                title = title,
                source = RecentMediaSource.NOW_PLAYING,
                artworkUri = artwork,
                timestampMillis = now,
                packageName = controller.packageName
            )
        }.distinctBy { it.id }.take(MAX_ITEMS)
    }

    private fun readRecentApps(): List<RecentMediaItem> {
        if (!hasUsageAccess(context)) return emptyList()
        val usageManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyList()
        val end = System.currentTimeMillis()
        val start = end - RECENT_APPS_LOOKBACK_MS
        val stats = runCatching {
            usageManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
        }.getOrNull().orEmpty()
        val packageManager = context.packageManager
        return stats
            .asSequence()
            .filter { it.lastTimeUsed > 0L && it.packageName != context.packageName }
            .sortedByDescending { it.lastTimeUsed }
            .distinctBy { it.packageName }
            .mapNotNull { stat ->
                val launchIntent = runCatching {
                    packageManager.getLaunchIntentForPackage(stat.packageName)
                }.getOrNull() ?: return@mapNotNull null
                val label = runCatching {
                    val info = packageManager.getApplicationInfo(stat.packageName, 0)
                    packageManager.getApplicationLabel(info).toString()
                }.getOrNull()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                RecentMediaItem(
                    id = "recent_app_${stat.packageName}",
                    title = label,
                    source = RecentMediaSource.RECENT_APPS,
                    timestampMillis = stat.lastTimeUsed,
                    packageName = stat.packageName
                )
            }
            .take(MAX_ITEMS)
            .toList()
    }

    private fun readLocalMedia(): List<RecentMediaItem> {
        if (!hasLocalMediaAccess(context)) return emptyList()
        val items = mutableListOf<RecentMediaItem>()
        if (canReadVideos()) {
            runCatching {
                context.contentResolver.query(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    arrayOf(
                        MediaStore.Video.Media._ID,
                        MediaStore.Video.Media.TITLE,
                        MediaStore.Video.Media.DATE_ADDED
                    ),
                    null,
                    null,
                    "${MediaStore.Video.Media.DATE_ADDED} DESC"
                )?.use { cursor ->
                    val idIndex = cursor.getColumnIndex(MediaStore.Video.Media._ID)
                    val nameIndex = cursor.getColumnIndex(MediaStore.Video.Media.TITLE)
                    val dateIndex = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
                    while (cursor.moveToNext() && items.size < MAX_ITEMS) {
                        if (idIndex < 0) continue
                        val id = cursor.getLong(idIndex)
                        val title = cleanMediaTitle(cursor.stringAt(nameIndex))
                        val dateAdded = if (dateIndex >= 0 && !cursor.isNull(dateIndex)) {
                            cursor.getLong(dateIndex) * 1000L
                        } else {
                            0L
                        }
                        val uri = Uri.withAppendedPath(
                            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                            id.toString()
                        )
                        items += RecentMediaItem(
                            id = "local_video_$id",
                            title = title,
                            source = RecentMediaSource.LOCAL_MEDIA,
                            timestampMillis = dateAdded,
                            contentUri = uri.toString(),
                            mimeType = context.contentResolver.getType(uri) ?: "video/*"
                        )
                    }
                }
            }
        }
        if (canReadAudio()) {
            runCatching {
                context.contentResolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    arrayOf(
                        MediaStore.Audio.Media._ID,
                        MediaStore.Audio.Media.TITLE,
                        MediaStore.Audio.Media.DATE_ADDED
                    ),
                    "${MediaStore.Audio.Media.IS_MUSIC} != 0",
                    null,
                    "${MediaStore.Audio.Media.DATE_ADDED} DESC"
                )?.use { cursor ->
                    val idIndex = cursor.getColumnIndex(MediaStore.Audio.Media._ID)
                    val nameIndex = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                    val dateIndex = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                    while (cursor.moveToNext() && items.size < MAX_ITEMS) {
                        if (idIndex < 0) continue
                        val id = cursor.getLong(idIndex)
                        val title = cleanMediaTitle(cursor.stringAt(nameIndex))
                        val dateAdded = if (dateIndex >= 0 && !cursor.isNull(dateIndex)) {
                            cursor.getLong(dateIndex) * 1000L
                        } else {
                            0L
                        }
                        val uri = Uri.withAppendedPath(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                            id.toString()
                        )
                        items += RecentMediaItem(
                            id = "local_audio_$id",
                            title = title,
                            source = RecentMediaSource.LOCAL_MEDIA,
                            timestampMillis = dateAdded,
                            contentUri = uri.toString(),
                            mimeType = context.contentResolver.getType(uri) ?: "audio/*"
                        )
                    }
                }
            }
        }
        return items.sortedByDescending { it.timestampMillis }.take(MAX_ITEMS)
    }

    private fun openWatchNext(item: RecentMediaItem) {
        val uri = item.intentUri
        if (!uri.isNullOrBlank()) {
            val intent = runCatching {
                Intent.parseUri(uri, Intent.URI_INTENT_SCHEME)
            }.getOrNull()
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (runCatching { context.startActivity(intent) }.isSuccess) return
            }
        }
        launchPackage(item.packageName)
    }

    private fun openLocalMedia(item: RecentMediaItem) {
        val uri = item.contentUri?.let(Uri::parse) ?: return
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, item.mimeType ?: "*/*")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    private fun launchPackage(packageName: String?) {
        if (packageName.isNullOrBlank()) return
        val intent = runCatching {
            context.packageManager.getLaunchIntentForPackage(packageName)
        }.getOrNull() ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    private fun canReadVideos(): Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        hasRuntimePermission(Manifest.permission.READ_MEDIA_VIDEO)
    } else {
        hasRuntimePermission(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    private fun canReadAudio(): Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        hasRuntimePermission(Manifest.permission.READ_MEDIA_AUDIO)
    } else {
        hasRuntimePermission(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    private fun hasRuntimePermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    companion object {
        const val MAX_ITEMS = 24
        const val WATCH_NEXT_PERMISSION = "android.permission.READ_TV_LISTINGS"
        private const val RECENT_APPS_LOOKBACK_MS = 7L * 24L * 60L * 60L * 1000L
        private val WATCH_NEXT_URI: Uri = Uri.parse("content://android.media.tv/watch_next_program")

        fun hasWatchNextAccess(context: Context): Boolean =
            ContextCompat.checkSelfPermission(
                context,
                WATCH_NEXT_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED

        fun hasNotificationAccess(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            return enabled.split(':').any { entry ->
                ComponentName.unflattenFromString(entry)?.packageName == context.packageName
            }
        }

        fun hasUsageAccess(context: Context): Boolean {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
                ?: return false
            val mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
            return mode == AppOpsManager.MODE_ALLOWED
        }

        fun hasLocalMediaAccess(context: Context): Boolean {
            val hasVideo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_VIDEO
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            }
            val hasAudio = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                hasVideo
            }
            return hasVideo || hasAudio
        }

    }
}

private fun cleanMediaTitle(name: String?): String {
    val trimmed = name?.trim().orEmpty()
    if (trimmed.isBlank()) return "Untitled"
    val dot = trimmed.lastIndexOf('.')
    return if (dot > 0) trimmed.substring(0, dot) else trimmed
}

private fun android.database.Cursor.stringAt(index: Int): String? =
    if (index >= 0 && !isNull(index)) getString(index)?.trim()?.takeIf { it.isNotBlank() } else null
