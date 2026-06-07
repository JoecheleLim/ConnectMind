package com.example.connectmind.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import com.example.connectmind.ui.components.SoundButton
import com.example.connectmind.ui.components.SoundIconButton
import com.example.connectmind.ui.components.soundClickable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.connectmind.data.models.Difficulty
import com.example.connectmind.data.models.GameMode
import com.example.connectmind.ui.theme.cmColors
import com.example.connectmind.ui.theme.cmDimens
import com.example.connectmind.viewmodel.AppViewModel

@Composable
fun DifficultySelectScreen(
    appViewModel: AppViewModel,
    gameMode: GameMode,
    onStartGame: (Difficulty, GameMode, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val colors = cmColors
    val dimens = cmDimens
    val settings by appViewModel.settings.collectAsState()
    var selectedDifficulty by remember { mutableStateOf(settings.difficulty) }
    var aiGoesFirst by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(start = dimens.screenPadding, end = dimens.screenPadding, top = 16.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().offset(x = (-12).dp)) {
            SoundIconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = colors.textPrimary)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                if (gameMode == GameMode.VS_AI) "Choose AI Level" else "Pass & Play",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            if (gameMode == GameMode.VS_AI) "Select how challenging the AI should be"
            else "Both players take turns on this device",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))

        if (gameMode == GameMode.VS_AI) {
            Difficulty.entries.forEach { difficulty ->
                DifficultyCard(
                    difficulty = difficulty,
                    isSelected = selectedDifficulty == difficulty,
                    onClick = {
                        selectedDifficulty = difficulty
                        appViewModel.updateDifficulty(difficulty)
                    }
                )
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(16.dp))

            Text(
                "Who goes first?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FirstPlayerCard(
                    title = "Player (You)",
                    isSelected = !aiGoesFirst,
                    onClick = { aiGoesFirst = false },
                    modifier = Modifier.weight(1f)
                )
                FirstPlayerCard(
                    title = "AI (System)",
                    isSelected = aiGoesFirst,
                    onClick = { aiGoesFirst = true },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(24.dp))
        }

        SoundButton(
            onClick = { onStartGame(selectedDifficulty, gameMode, aiGoesFirst) },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("Start Game ▶", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FirstPlayerCard(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = cmColors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) colors.primary.copy(alpha = 0.15f) else colors.surface)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) colors.primary else colors.textSecondary.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp)
            )
            .soundClickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) colors.primary else colors.textSecondary
        )
    }
}

@Composable
private fun DifficultyCard(
    difficulty: Difficulty,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = cmColors
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.03f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy),
        label = "diff_scale"
    )

    val levelEmojis = listOf("🌱", "🌿", "🌳", "🔥", "💀")
    val diffColor = when (difficulty) {
        Difficulty.BEGINNER -> androidx.compose.ui.graphics.Color(0xFF4CAF50)
        Difficulty.EASY     -> androidx.compose.ui.graphics.Color(0xFF8BC34A)
        Difficulty.MEDIUM   -> androidx.compose.ui.graphics.Color(0xFFFFC107)
        Difficulty.HARD     -> androidx.compose.ui.graphics.Color(0xFFFF7043)
        Difficulty.EXPERT   -> androidx.compose.ui.graphics.Color(0xFFE91E63)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) colors.primary.copy(alpha = 0.10f) else colors.surface)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) colors.primary else colors.textSecondary.copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp)
            )
            .soundClickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(diffColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(levelEmojis[difficulty.level - 1], style = MaterialTheme.typography.titleLarge)
        }

        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Level ${difficulty.level} – ${difficulty.label}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "×${difficulty.multiplier}",
                    style = MaterialTheme.typography.labelMedium,
                    color = diffColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(diffColor.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(difficulty.description, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }

        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = colors.primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
