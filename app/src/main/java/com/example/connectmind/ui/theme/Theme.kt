package com.example.connectmind.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

data class AppDimens(
    val screenPadding: androidx.compose.ui.unit.Dp = 24.dp,
    val buttonHeight: androidx.compose.ui.unit.Dp = 56.dp,
    val buttonShape: androidx.compose.ui.unit.Dp = 18.dp,
    val navBarSpacing: androidx.compose.ui.unit.Dp = 16.dp,
    val navItemPaddingV: androidx.compose.ui.unit.Dp = 12.dp
)

val LocalAppDimens = compositionLocalOf { AppDimens() }
val LocalConnectMindColors = compositionLocalOf { connectMindColorsFor(AppThemeType.LIGHT) }

@Composable
fun ConnectMindTheme(
    themeType: AppThemeType = AppThemeType.LIGHT,
    largeFontEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val cmColors = remember(themeType) { connectMindColorsFor(themeType) }

    val currentDensity = LocalDensity.current
    val customDensity = if (largeFontEnabled) {
        Density(density = currentDensity.density, fontScale = currentDensity.fontScale * 1.15f) // We already use larger SP values, so 1.15 is enough extra scale
    } else {
        currentDensity
    }

    val typography = ConnectMindTypography

    val dimens = if (largeFontEnabled) {
        AppDimens(
            screenPadding = 32.dp,
            buttonHeight = 68.dp,
            buttonShape = 24.dp,
            navBarSpacing = 24.dp,
            navItemPaddingV = 16.dp
        )
    } else {
        AppDimens()
    }

    val colorScheme = if (cmColors.isDark) {
        darkColorScheme(
            primary = cmColors.primary,
            onPrimary = cmColors.onPrimary,
            background = cmColors.background,
            surface = cmColors.surface,
            secondary = cmColors.secondary,
            onBackground = cmColors.textPrimary,
            onSurface = cmColors.textPrimary
        )
    } else {
        lightColorScheme(
            primary = cmColors.primary,
            onPrimary = cmColors.onPrimary,
            background = cmColors.background,
            surface = cmColors.surface,
            secondary = cmColors.secondary,
            onBackground = cmColors.textPrimary,
            onSurface = cmColors.textPrimary
        )
    }

    CompositionLocalProvider(
        LocalConnectMindColors provides cmColors,
        LocalDensity provides customDensity,
        LocalAppDimens provides dimens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}

/** Shortcut to access custom colors from any composable. */
val cmColors @Composable get() = LocalConnectMindColors.current

/** Shortcut to access custom dimensions from any composable. */
val cmDimens @Composable get() = LocalAppDimens.current
