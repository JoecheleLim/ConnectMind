package com.example.connectmind

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.example.connectmind.game.LocalSoundManager
import com.example.connectmind.game.SoundManager
import com.example.connectmind.ui.navigation.NavGraph
import com.example.connectmind.ui.theme.ConnectMindTheme
import com.example.connectmind.viewmodel.AppViewModel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.connectmind.ui.theme.cmColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: AppViewModel = viewModel()
            val settings by appViewModel.settings.collectAsState()

            val soundManager = remember { SoundManager(applicationContext) }
            soundManager.isSoundEnabled = settings.soundEnabled

            DisposableEffect(Unit) {
                onDispose { soundManager.release() }
            }

            ConnectMindTheme(
                themeType = settings.theme,
                largeFontEnabled = settings.largeFontMode
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = cmColors.background
                ) {
                    Box(modifier = Modifier.systemBarsPadding()) {
                        CompositionLocalProvider(LocalSoundManager provides soundManager) {
                            NavGraph(appViewModel = appViewModel)
                        }
                    }
                }
            }
        }
    }
}