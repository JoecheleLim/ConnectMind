package com.example.connectmind.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.connectmind.data.database.MatchRecord
import com.example.connectmind.data.models.GameMode
import com.example.connectmind.data.models.GameResult
import com.example.connectmind.ui.components.GameBoard
import com.example.connectmind.ui.components.SoundButton
import com.example.connectmind.ui.components.SoundOutlinedButton
import com.example.connectmind.ui.theme.DrawGray
import com.example.connectmind.ui.theme.ErrorRed
import com.example.connectmind.ui.theme.SuccessGreen
import com.example.connectmind.ui.theme.cmColors
import com.example.connectmind.viewmodel.AppViewModel
import com.example.connectmind.viewmodel.GameViewModel

@Composable
fun GameResultScreen(
    gameViewModel: GameViewModel,
    appViewModel: AppViewModel,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit
) {
    val colors = cmColors
    val gameState by gameViewModel.gameState.collectAsState()
    val settings by appViewModel.settings.collectAsState()

    // Record match once
    var recorded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!recorded) {
            recorded = true
            appViewModel.recordMatch(
                MatchRecord(
                    dateEpochMs = System.currentTimeMillis(),
                    difficultyLevel = gameState.difficulty.level,
                    gameMode = gameState.gameMode.name,
                    outcome = gameState.result.name,
                    score = gameState.score,
                    durationSeconds = gameState.elapsedSeconds,
                    moveCount = gameState.moveCount,
                    undosUsed = gameState.undosUsed
                )
            )
            appViewModel.refreshSavedGameStatus()
        }
    }

    val (emoji, headline, accentColor) = when {
        gameState.gameMode == GameMode.VS_PLAYER -> when (gameState.result) {
            GameResult.WIN  -> Triple("🏆", "${gameState.player1Name} Won!", SuccessGreen)
            GameResult.LOSE -> Triple("🏆", "${gameState.player2Name} Won!", SuccessGreen)
            GameResult.DRAW -> Triple("🤝", "It's a Draw!", DrawGray)
            else            -> Triple("🎮", "Game Over", colors.primary)
        }
        else -> when (gameState.result) {
            GameResult.WIN  -> Triple("🏆", "${gameState.player1Name} Won!", SuccessGreen)
            GameResult.LOSE -> Triple("😔", "AI Won This Round", ErrorRed)
            GameResult.DRAW -> Triple("🤝", "It's a Draw!", DrawGray)
            else            -> Triple("🎮", "Game Over", colors.primary)
        }
    }

    val scale = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) { scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Result headline ──────────────────────────────────────────────────
        Text(emoji, fontSize = 72.sp, modifier = Modifier.scale(scale.value))
        Spacer(Modifier.height(10.dp))
        Text(
            headline,
            style = MaterialTheme.typography.headlineLarge,
            color = accentColor
        )
        if (gameState.gameMode == GameMode.VS_AI) {
            Text(
                "Level ${gameState.difficulty.level} · ${gameState.difficulty.label}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        Spacer(Modifier.height(20.dp))

        // ── Final board snapshot with glowing winning cells ──────────────────
        if (gameState.winningCells.isNotEmpty() || gameState.result == GameResult.DRAW) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surface)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    when {
                        gameState.gameMode == GameMode.VS_PLAYER -> when (gameState.result) {
                            GameResult.WIN -> "✨ ${gameState.player1Name}'s Winning Connection"
                            GameResult.LOSE -> "✨ ${gameState.player2Name}'s Winning Connection"
                            else -> "🤝 Full Board – Draw!"
                        }
                        else -> when (gameState.result) {
                            GameResult.WIN  -> "✨ ${gameState.player1Name}'s Winning Connection"
                            GameResult.LOSE -> "🔗 AI's Winning Connection"
                            else            -> "🤝 Full Board – Draw!"
                        }
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))
                // Non-interactive board showing the final state
                GameBoard(
                    gameState = gameState,
                    onColumnClick = {},           // result screen – no moves
                    reducedMotion = settings.reducedMotion,
                    highlightWinningPattern = settings.highlightWinningPattern,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(20.dp))
        }

        // ── Stats summary card ───────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (gameState.gameMode == GameMode.VS_PLAYER) {
                if (gameState.result == GameResult.WIN) {
                    ResultRow("🏅 ${gameState.player1Name} Score", "${gameState.score} pts")
                    ResultRow("🏅 ${gameState.player2Name} Score", "0 pts")
                } else if (gameState.result == GameResult.LOSE) {
                    ResultRow("🏅 ${gameState.player1Name} Score", "0 pts")
                    ResultRow("🏅 ${gameState.player2Name} Score", "${gameState.score} pts")
                } else {
                    ResultRow("🏅 ${gameState.player1Name} Score", "${gameState.score} pts")
                    ResultRow("🏅 ${gameState.player2Name} Score", "${gameState.score} pts")
                }
            } else {
                ResultRow("🏅 Final Score", "${gameState.score} pts")
            }
            if (settings.timerEnabled) {
                val m = gameState.elapsedSeconds / 60; val s = gameState.elapsedSeconds % 60
                ResultRow("⏱ Time", "%02d:%02d".format(m, s))
            }
            if (gameState.gameMode == GameMode.VS_PLAYER) {
                val p1Moves = (gameState.moveCount + 1) / 2
                val p2Moves = gameState.moveCount / 2
                ResultRow("🔢 ${gameState.player1Name} Moves", "$p1Moves")
                ResultRow("🔢 ${gameState.player2Name} Moves", "$p2Moves")
            } else {
                ResultRow("🔢 Total Moves", "${gameState.moveCount}")
                ResultRow("↩️ Undos Used", "${gameState.undosUsed}")
            }
            if (gameState.blocksPerformed > 0)
                ResultRow("🛡 Blocks Made", "${gameState.blocksPerformed}")
        }

        Spacer(Modifier.height(24.dp))

        SoundButton(
            onClick = onPlayAgain,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("▶  Play Again", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        SoundOutlinedButton(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("🏠  Main Menu", style = MaterialTheme.typography.titleMedium, color = colors.primary)
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    val colors = cmColors
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
    }
}
