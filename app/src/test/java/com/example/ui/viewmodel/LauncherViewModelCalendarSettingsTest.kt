package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LauncherViewModelCalendarSettingsTest {

    private lateinit var app: Application
    private var createdViewModel: LauncherViewModel? = null

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        app.getSharedPreferences("nexus_launcher_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        runBlocking(Dispatchers.IO) {
            AppDatabase.getDatabase(app).clearAllTables()
        }
    }

    @After
    fun tearDown() {
        createdViewModel?.viewModelScope?.cancel()
        createdViewModel = null
    }

    @Test
    fun `selected calendar package is persisted and can be reset`() {
        val prefs = app.getSharedPreferences("nexus_launcher_prefs", Context.MODE_PRIVATE)
        val viewModel = LauncherViewModel(app).also { createdViewModel = it }

        assertNull(viewModel.calendarAppPackage.value)

        viewModel.setCalendarAppPackage("com.example.calendar")
        assertEquals("com.example.calendar", viewModel.calendarAppPackage.value)
        assertEquals("com.example.calendar", prefs.getString("calendar_app_package", null))

        viewModel.setCalendarAppPackage(null)
        assertNull(viewModel.calendarAppPackage.value)
        assertFalse(prefs.contains("calendar_app_package"))
    }
}