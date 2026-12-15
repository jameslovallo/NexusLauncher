package com.example.data.service

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.ResolveInfo
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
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

    @Test
    fun `selected app without calendar uri handler is launched instead of system default`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val selectedPackage = "com.example.selectedcalendar"
        val applicationInfo = ApplicationInfo().apply {
            packageName = selectedPackage
            enabled = true
        }
        val activityInfo = ActivityInfo().apply {
            packageName = selectedPackage
            name = "$selectedPackage.MainActivity"
            enabled = true
            exported = true
            this.applicationInfo = applicationInfo
        }
        shadowOf(app.packageManager).installPackage(PackageInfo().apply {
            packageName = selectedPackage
            this.applicationInfo = applicationInfo
            activities = arrayOf(activityInfo)
        })
        val launcherActivity = ResolveInfo().apply {
            this.activityInfo = activityInfo
        }
        @Suppress("DEPRECATION")
        shadowOf(app.packageManager).addResolveInfoForIntent(
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setPackage(selectedPackage)
            },
            launcherActivity
        )

        val launchContext = RejectSelectedCalendarUriContext(app, selectedPackage)
        val launched = InstalledAppsManager(launchContext).openCalendar(selectedPackage)

        assertTrue(launched)
        assertEquals(1, launchContext.startedIntents.size)
        val startedIntent = launchContext.startedIntents.single()
        assertEquals(Intent.ACTION_MAIN, startedIntent.action)
        assertEquals(selectedPackage, startedIntent.component?.packageName)
    }

    private class RejectSelectedCalendarUriContext(
        base: Context,
        private val selectedPackage: String
    ) : ContextWrapper(base) {
        val startedIntents = mutableListOf<Intent>()

        override fun startActivity(intent: Intent) {
            if (intent.action == Intent.ACTION_VIEW && intent.`package` == selectedPackage) {
                throw ActivityNotFoundException()
            }
            startedIntents += intent
        }
    }
}