package com.example.connectmind.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import com.example.connectmind.ui.components.SoundIconButton
import com.example.connectmind.ui.components.soundClickable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.connectmind.data.models.AppSettings
import com.example.connectmind.data.models.Difficulty
import com.example.connectmind.ui.theme.AppThemeType
import com.example.connectmind.ui.theme.cmColors
import com.example.connectmind.ui.theme.cmDimens
import com.example.connectmind.viewmodel.AppViewModel
import com.example.connectmind.game.LocalSoundManager

@Composable
fun SettingsScreen(appViewModel: AppViewModel, onBack: () -> Unit) {
    val colors = cmColors
    val dimens = cmDimens
    val settings by appViewModel.settings.collectAsState()
    val soundManager = LocalSoundManager.current

    Column(
        modifier = Modifier.fillMaxSize().background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(start = dimens.screenPadding, end = dimens.screenPadding, top = 16.dp, bottom = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.offset(x = (-12).dp)) {
            SoundIconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = colors.textPrimary)
            }
            Spacer(Modifier.width(8.dp))
            Text("Settings", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
        }

        Spacer(Modifier.height(20.dp))

        // ── Theme section ─────────────────────────────────────────────────
        SectionHeader("🎨 Theme")
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppThemeType.entries.forEach { theme ->
                ThemeChip(
                    theme = theme,
                    isSelected = settings.theme == theme,
                    onClick = { appViewModel.updateTheme(theme) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── Default Difficulty ────────────────────────────────────────────
        SectionHeader("🎯 Default Difficulty")
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            Slider(
                value = settings.difficulty.level.toFloat(),
                onValueChange = { appViewModel.updateDifficulty(Difficulty.fromLevel(it.toInt())) },
                valueRange = 1f..5f,
                steps = 3,
                colors = SliderDefaults.colors(thumbColor = colors.primary, activeTrackColor = colors.primary),
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            "Level ${settings.difficulty.level}: ${settings.difficulty.label} – ${settings.difficulty.description}",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )

        Spacer(Modifier.height(24.dp))

        // ── Toggles ───────────────────────────────────────────────────────
        SectionHeader("⚙️ Gameplay")
        Spacer(Modifier.height(8.dp))
        SettingsToggle("⏱ Timer", "Show game timer during play", settings.timerEnabled) {
            soundManager.playToggle()
            appViewModel.updateSettings(settings.copy(timerEnabled = it))
        }
        SettingsToggle("🔊 Sound Effects", "Enable disc and victory sounds", settings.soundEnabled) {
            soundManager.playToggle()
            appViewModel.updateSettings(settings.copy(soundEnabled = it))
        }
        SettingsToggle("📳 Haptic Feedback", "Vibration on disc drop and events", settings.hapticsEnabled) {
            soundManager.playToggle()
            appViewModel.updateSettings(settings.copy(hapticsEnabled = it))
        }
        SettingsToggle("✨ Highlight Winning Pattern", "Glow the winning 4 discs", settings.highlightWinningPattern) {
            soundManager.playToggle()
            appViewModel.updateSettings(settings.copy(highlightWinningPattern = it))
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("♿ Accessibility")
        Spacer(Modifier.height(8.dp))
        SettingsToggle("🐢 Reduced Motion", "Disable physics animations", settings.reducedMotion) {
            soundManager.playToggle()
            appViewModel.updateSettings(settings.copy(reducedMotion = it))
        }
        SettingsToggle("🔤 Large Font Mode", "Increase all text sizes", settings.largeFontMode) {
            soundManager.playToggle()
            appViewModel.updateSettings(settings.copy(largeFontMode = it))
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    val colors = cmColors
    Text(text, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
    HorizontalDivider(Modifier.padding(top = 4.dp), color = colors.textSecondary.copy(alpha = 0.2f))
}

@Composable
private fun SettingsToggle(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colors = cmColors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = colors.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = colors.onPrimary, checkedTrackColor = colors.primary)
        )
    }
}

@Composable
private fun ThemeChip(theme: AppThemeType, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = cmColors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) colors.primary.copy(0.15f) else colors.surface)
            .border(if (isSelected) 2.dp else 0.dp, colors.primary, RoundedCornerShape(12.dp))
            .soundClickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(theme.emoji, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(2.dp))
        Text(theme.displayName, style = MaterialTheme.typography.labelSmall, color = if (isSelected) colors.primary else colors.textSecondary)
    }
}
