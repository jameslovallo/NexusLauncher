package com.example.data.service

import android.app.Notification
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Minimal notification data needed to count icon badges without Android framework types. */
data class BadgeNotification(
    val packageName: String,
    val isGroupSummary: Boolean = false,
    val isOngoing: Boolean = false,
    val isClearable: Boolean = true
)

/**
 * Counts the visible notifications for each app. Group summaries duplicate their children,
 * and ongoing or non-clearable notifications (media players, downloads) do not represent
 * unread items, so both are excluded. The launcher's own package is never badged.
 */
internal fun countNotificationBadges(
    notifications: List<BadgeNotification>,
    selfPackage: String? = null
): Map<String, Int> = notifications
    .asSequence()
    .filter { it.packageName.isNotBlank() && it.packageName != selfPackage }
    .filter { !it.isGroupSummary && !it.isOngoing && it.isClearable }
    .groupingBy { it.packageName }
    .eachCount()

/** Process-wide notification badge counts, updated by [RecentMediaNotificationListener]. */
object NotificationBadgeStore {
    private val _badges = MutableStateFlow<Map<String, Int>>(emptyMap())
    val badges: StateFlow<Map<String, Int>> = _badges.asStateFlow()

    fun update(notifications: List<StatusBarNotification>, selfPackage: String? = null) {
        _badges.value = countNotificationBadges(
            notifications.map { sbn ->
                BadgeNotification(
                    packageName = sbn.packageName,
                    isGroupSummary = sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0,
                    isOngoing = sbn.isOngoing,
                    isClearable = sbn.isClearable
                )
            },
            selfPackage
        )
    }

    fun clear() {
        _badges.value = emptyMap()
    }
}
