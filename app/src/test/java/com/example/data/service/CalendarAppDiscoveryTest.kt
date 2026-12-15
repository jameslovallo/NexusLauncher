package com.example.data.service

import android.app.Application
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.ResolveInfo
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CalendarAppDiscoveryTest {

    @Test
    fun `calendar app picker includes launchable user apps without calendar uri handlers`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val shadowPackageManager = shadowOf(context.packageManager)
        val userApp = "com.example.calendar"
        val systemApp = "com.example.systemcalendar"
        val updatedSystemApp = "com.example.updatedcalendar"
        addLauncherApp(shadowPackageManager, userApp, flags = 0)
        addLauncherApp(shadowPackageManager, systemApp, flags = ApplicationInfo.FLAG_SYSTEM)
        addLauncherApp(
            shadowPackageManager,
            updatedSystemApp,
            flags = ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP
        )

        val apps = InstalledAppsManager(context).getCalendarApps()
        val packages = apps.map { it.packageName }

        assertTrue(userApp in packages)
        assertTrue(updatedSystemApp in packages)
        assertFalse(systemApp in packages)
    }

    private fun addLauncherApp(
        shadowPackageManager: org.robolectric.shadows.ShadowPackageManager,
        packageName: String,
        flags: Int
    ) {
        val applicationInfo = ApplicationInfo().apply {
            this.packageName = packageName
            this.flags = flags
            nonLocalizedLabel = packageName
        }
        shadowPackageManager.installPackage(PackageInfo().apply {
            this.packageName = packageName
            this.applicationInfo = applicationInfo
        })
        val launcherActivity = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                this.packageName = packageName
                name = "$packageName.MainActivity"
                this.applicationInfo = applicationInfo
            }
        }
        @Suppress("DEPRECATION")
        shadowPackageManager.addResolveInfoForIntent(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
            launcherActivity
        )
    }
}