package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.isTelevisionMode
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.rememberWallpaperSeedColor
import com.example.ui.viewmodel.LauncherViewModel
import com.example.ui.viewmodel.MainLibraryTab

/**
 * Hosts only the games library so it can open in its own window, for example in
 * Android desktop mode. It reuses [DashboardScreen] in games-only mode instead of
 * drawing a second copy of the poster grid.
 */
class GamesActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setTab(MainLibraryTab.GAMES)
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
        window.setBackgroundDrawableResource(android.R.color.transparent)
        enableEdgeToEdge()

        setContent {
            val themeStyle by viewModel.themeStyle.collectAsStateWithLifecycle()
            val tvWallpaperUrl by viewModel.tvWallpaperUrl.collectAsStateWithLifecycle()
            val isTelevision = isTelevisionMode()
            val wallpaperSeed = rememberWallpaperSeedColor(
                tvWallpaperUrl.takeIf { isTelevision }
            )
            MyApplicationTheme(style = themeStyle, wallpaperSeed = wallpaperSeed) {
                DashboardScreen(
                    viewModel = viewModel,
                    gamesOnly = true,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.syncLibraryOnResume()
    }
}
