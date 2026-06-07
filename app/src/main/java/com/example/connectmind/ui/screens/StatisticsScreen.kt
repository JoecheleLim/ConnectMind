package com.example.connectmind.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import com.example.connectmind.ui.components.SoundIconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.connectmind.data.models.Difficulty
import com.example.connectmind.ui.theme.cmColors
import com.example.connectmind.ui.theme.cmDimens
import com.example.connectmind.viewmodel.AppViewModel

@Composable
fun StatisticsScreen(appViewModel: AppViewModel, onBack: () -> Unit) {
    val colors = cmColors
    val dimens = cmDimens
    val stats by appViewModel.stats.collectAsState()
    val settings by appViewModel.settings.collectAsState()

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
            Text("Statistics", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
        }

        Spacer(Modifier.height(20.dp))

        // Overall stats
        Text("Overall Performance", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("🎮", "Total Games", "${stats.totalGames}", Modifier.weight(1f))
            StatCard("🏆", "Wins", "${stats.totalWins}", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("😔", "Losses", "${stats.totalLosses}", Modifier.weight(1f))
            StatCard("🤝", "Draws", "${stats.totalDraws}", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        val winRate = if (stats.totalGames > 0) (stats.totalWins * 100 / stats.totalGames) else 0
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("📈", "Win Rate", "$winRate%", Modifier.weight(1f))
            if (settings.timerEnabled) {
                StatCard("⚡", "Fastest Win", stats.fastestWinSec?.let { "%02d:%02d".format(it / 60, it % 60) } ?: "–", Modifier.weight(1f))
            } else {
                Spacer(Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(28.dp))

        // Per-difficulty breakdown
        Text("By Difficulty Level", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
        Spacer(Modifier.height(12.dp))
        Difficulty.entries.forEach { diff ->
            val games = stats.gamesByDifficulty[diff.level] ?: 0
            val wins = stats.winsByDifficulty[diff.level] ?: 0
            val rate = if (games > 0) wins * 100 / games else 0
            DifficultyStatRow(diff, games, wins, rate)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StatCard(emoji: String, label: String, value: String, modifier: Modifier = Modifier) {
    val colors = cmColors
    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(colors.surface).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
        Text(label, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
    }
}

@Composable
private fun DifficultyStatRow(diff: Difficulty, games: Int, wins: Int, rate: Int) {
    val colors = cmColors
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(colors.surface).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Lv.${diff.level} ${diff.label}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            Text("$wins wins / $games games", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        }
        Text("$rate%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.primary)
    }
}
