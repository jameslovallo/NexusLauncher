package com.example.data.service

import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CalendarIntentTest {

    @Test
    fun `custom calendar intent is constrained to the selected package`() {
        val intent = buildCalendarIntent(packageName = "com.example.calendar", timeMillis = 12345L)

        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("content://com.android.calendar/time/12345", intent.dataString)
        assertEquals("com.example.calendar", intent.`package`)
        assertTrue(intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
    }

    @Test
    fun `default calendar intent leaves package resolution to Android`() {
        val intent = buildCalendarIntent(timeMillis = 12345L)

        assertNull(intent.`package`)
        assertEquals("content://com.android.calendar/time/12345", intent.dataString)
    }
}