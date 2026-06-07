package com.example.connectmind.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppThemeType(val displayName: String, val emoji: String) {
    LIGHT("Light", "☀️"),
    DARK("Dark", "🌙"),
    GREEN("Nature", "🌿"),
    BEIGE("Warm", "🍂"),
    BLUE("Ocean", "🌊")
}

data class ConnectMindColors(
    val background: Color,
    val surface: Color,
    val boardColor: Color,
    val boardHole: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val playerDisc: Color,
    val aiDisc: Color,
    val winGlow: Color,
    val isDark: Boolean
)

fun connectMindColorsFor(theme: AppThemeType): ConnectMindColors = when (theme) {
    AppThemeType.LIGHT -> ConnectMindColors(
        background = LightBackground, surface = LightSurface,
        boardColor = LightBoard, boardHole = LightBoardHole,
        primary = LightPrimary, onPrimary = LightOnPrimary,
        secondary = LightSecondary, textPrimary = LightText, textSecondary = LightSubText,
        playerDisc = PlayerRed, aiDisc = PlayerYellow, winGlow = WinGlow,
        isDark = false
    )
    AppThemeType.DARK -> ConnectMindColors(
        background = DarkBackground, surface = DarkSurface,
        boardColor = DarkBoard, boardHole = DarkBoardHole,
        primary = DarkPrimary, onPrimary = DarkOnPrimary,
        secondary = DarkSecondary, textPrimary = DarkText, textSecondary = DarkSubText,
        playerDisc = PlayerRed, aiDisc = PlayerYellow, winGlow = WinGlow,
        isDark = true
    )
    AppThemeType.GREEN -> ConnectMindColors(
        background = GreenBackground, surface = GreenSurface,
        boardColor = GreenBoard, boardHole = GreenBoardHole,
        primary = GreenPrimary, onPrimary = GreenOnPrimary,
        secondary = GreenSecondary, textPrimary = GreenText, textSecondary = GreenSubText,
        playerDisc = PlayerRed, aiDisc = PlayerYellow, winGlow = WinGlow,
        isDark = false
    )
    AppThemeType.BEIGE -> ConnectMindColors(
        background = BeigeBackground, surface = BeigeSurface,
        boardColor = BeigeBoard, boardHole = BeigeBoardHole,
        primary = BeigePrimary, onPrimary = BeigeOnPrimary,
        secondary = BeigeSecondary, textPrimary = BeigeText, textSecondary = BeigeSubText,
        playerDisc = PlayerRed, aiDisc = PlayerYellow, winGlow = WinGlow,
        isDark = false
    )
    AppThemeType.BLUE -> ConnectMindColors(
        background = BlueBackground, surface = BlueSurface,
        boardColor = BlueBoard, boardHole = BlueBoardHole,
        primary = BluePrimary, onPrimary = BlueOnPrimary,
        secondary = BlueSecondary, textPrimary = BlueText, textSecondary = BlueSubText,
        playerDisc = PlayerRed, aiDisc = PlayerYellow, winGlow = WinGlow,
        isDark = false
    )
}
