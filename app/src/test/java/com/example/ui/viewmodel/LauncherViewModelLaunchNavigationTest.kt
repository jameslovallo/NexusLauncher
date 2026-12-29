package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.GameItem
import com.example.data.model.GameType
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
class LauncherViewModelLaunchNavigationTest {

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

    private fun appItem() = GameItem(
        id = "app_maps",
        title = "Maps",
        type = GameType.INSTALLED_APP,
        isGame = false,
        packageName = "com.example.maps"
    )

    private fun gameItem() = GameItem(
        id = "game_halo",
        title = "Halo",
        type = GameType.INSTALLED_APP,
        isGame = true,
        packageName = "com.example.halo"
    )

    private fun folderItem() = GameItem(
        id = "folder_tools",
        title = "Tools",
        type = GameType.FOLDER,
        isGame = false
    )

    @Test
    fun `opening an app closes folders and menus and returns to the apps screen`() {
        val viewModel = LauncherViewModel(app).also { createdViewModel = it }
        val folder = folderItem()
        val appEntry = appItem()

        viewModel.setTab(MainLibraryTab.GAMES)
        viewModel.openFolder(folder.id)
        viewModel.openContextMenu(appEntry)
        viewModel.openFavoriteActions(appEntry)
        viewModel.openFolderPicker(appEntry)
        viewModel.openManageFolderApps(folder.id)
        viewModel.openEditCustomizer(appEntry)
        viewModel.openFavoritesEditor()
        viewModel.openAddModal()
        viewModel.openSettingsModal()
        viewModel.openWidgetPicker()

        viewModel.launchItem(appEntry)

        assertEquals(MainLibraryTab.APPS, viewModel.currentTab.value)
        assertNull(viewModel.openFolderId.value)
        assertNull(viewModel.contextMenuItem.value)
        assertNull(viewModel.favoriteActionItem.value)
        assertNull(viewModel.folderPickerTargetItem.value)
        assertNull(viewModel.manageFolderId.value)
        assertNull(viewModel.editingItem.value)
        assertFalse(viewModel.showFavoritesEditor.value)
        assertFalse(viewModel.showAddModal.value)
        assertFalse(viewModel.showSettingsModal.value)
        assertFalse(viewModel.showWidgetPicker.value)
        assertFalse(viewModel.isAnyMenuOrModalOpen())
    }

    @Test
    fun `opening a game stays on the games grid`() {
        val viewModel = LauncherViewModel(app).also { createdViewModel = it }
        val game = gameItem()

        viewModel.setTab(MainLibraryTab.GAMES)
        viewModel.launchItem(game)
        assertEquals(MainLibraryTab.GAMES, viewModel.currentTab.value)

        viewModel.setTab(MainLibraryTab.APPS)
        viewModel.launchItem(game)
        assertEquals(MainLibraryTab.GAMES, viewModel.currentTab.value)
    }
}
