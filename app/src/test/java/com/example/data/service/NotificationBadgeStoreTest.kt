package com.example.data.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationBadgeStoreTest {

    @Test
    fun `counts only clearable non-summary notifications per package and skips self`() {
        val notifications = listOf(
            BadgeNotification("com.example.chat"),
            BadgeNotification("com.example.chat"),
            BadgeNotification("com.example.chat", isGroupSummary = true),
            BadgeNotification("com.example.mail"),
            BadgeNotification("com.example.music", isOngoing = true),
            BadgeNotification("com.example.locked", isClearable = false),
            BadgeNotification("com.example.self")
        )

        val counts = countNotificationBadges(notifications, selfPackage = "com.example.self")

        assertEquals(
            mapOf("com.example.chat" to 2, "com.example.mail" to 1),
            counts
        )
    }

    @Test
    fun `empty and blank package notifications produce no badges`() {
        val counts = countNotificationBadges(
            listOf(
                BadgeNotification(""),
                BadgeNotification("   "),
                BadgeNotification("com.example.only", isOngoing = true)
            ),
            selfPackage = "com.example.self"
        )

        assertTrue(counts.isEmpty())
    }
}
