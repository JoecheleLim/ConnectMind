package com.example.connectmind.data.models

import com.example.connectmind.ui.theme.AppThemeType

data class AppSettings(
    val theme: AppThemeType = AppThemeType.LIGHT,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val timerEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val highlightWinningPattern: Boolean = true,
    val reducedMotion: Boolean = false,
    val largeFontMode: Boolean = false
)
