package com.example.connectmind.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.connectmind.data.models.CellOwner
import com.example.connectmind.data.models.GameMode
import com.example.connectmind.data.models.GameResult
import com.example.connectmind.game.LocalSoundManager
import com.example.connectmind.ui.components.GameBoard
import com.example.connectmind.ui.components.SoundIconButton
import com.example.connectmind.ui.components.soundClickable
import com.example.connectmind.ui.theme.cmColors
import com.example.connectmind.viewmodel.AppViewModel
import com.example.connectmind.viewmodel.GameEvent
import com.example.connectmind.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Composable
fun GameScreen(
    gameViewModel: GameViewModel,
    appViewModel: AppViewModel,
    onGameEnd: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val colors = cmColors
    val gameState by gameViewModel.gameState.collectAsState()
    val elapsedSeconds by gameViewModel.elapsedSeconds.collectAsState()   // ← dedicated flow
    val settings by appViewModel.settings.collectAsState()
    val dailyReward by appViewModel.dailyReward.collectAsState()
    val isAiThinking by gameViewModel.isAiThinking.collectAsState()
    val haptic = LocalHapticFeedback.current
    val soundManager = LocalSoundManager.current
    var showPause by remember { mutableStateOf(false) }
    var showColumnFull by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        gameViewModel.events.collectLatest { event ->
            when (event) {
                is GameEvent.WinAchieved -> {
                    if (event.result == GameResult.WIN || gameState.gameMode == GameMode.VS_PLAYER) {
                        soundManager.playWin()
                    } else {
                        soundManager.playLose()
                    }
                    if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    // ── Pause here so the player can SEE the glowing winning connection ──
                    delay(2500L)
                    onGameEnd()
                }
                is GameEvent.DrawAchieved -> {
                    soundManager.playDraw()
                    if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    delay(2500L)
                    onGameEnd()
                }
                is GameEvent.DiscDropped -> {
                    soundManager.playDiscDrop()
                    if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                is GameEvent.InvalidMove -> {
                    soundManager.playError()
                    if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showColumnFull = true
                }
                is GameEvent.UndoPerformed -> {
                    // Sound played by the button
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background).systemBarsPadding()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Top bar ──────────────────────────────────────────────────────
            val turnLabel = when {
                gameState.result != GameResult.ONGOING -> when {
                    gameState.gameMode == GameMode.VS_PLAYER -> when (gameState.result) {
                        GameResult.WIN -> "🏆 ${gameState.player1Name} Won!"
                        GameResult.LOSE -> "🏆 ${gameState.player2Name} Won!"
                        GameResult.DRAW -> "🤝 Draw!"
                        else -> ""
                    }
                    else -> when (gameState.result) {
                        GameResult.WIN -> "🏆 ${gameState.player1Name} Won!"
                        GameResult.LOSE -> "😔 AI Won"
                        GameResult.DRAW -> "🤝 Draw!"
                        else -> ""
                    }
                }
                gameState.gameMode == GameMode.VS_AI && gameState.currentPlayer == CellOwner.AI ->
                    "🤖 AI's Turn"
                gameState.currentPlayer == CellOwner.PLAYER ->
                    "🔴 ${gameState.player1Name}"
                else ->
                    "🟡 ${gameState.player2Name}"
            }

            Spacer(Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ── 1. Player Turn ──
                Text(
                    text = turnLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(if (gameState.gameMode == GameMode.VS_PLAYER || gameState.result != GameResult.ONGOING) 2f else 1f),
                    maxLines = 1,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Start
                )

                // ── 2. Difficulty ──
                if (gameState.gameMode == GameMode.VS_AI && gameState.result == GameResult.ONGOING) {
                    Text(
                        text = gameState.difficulty.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                // ── 3. Timer & Controls ──
                Row(
                    verticalAlignment = Alignment.CenterVertically, 
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1f)
                ) {
                    if (settings.timerEnabled) {
                        val minutes = elapsedSeconds / 60
                        val seconds = elapsedSeconds % 60
                        Text(
                            "%02d:%02d".format(minutes, seconds),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(2.dp))
                    }
                    if (gameState.result == GameResult.ONGOING) {
                        IconButton(onClick = { 
                            soundManager.playPause()
                            gameViewModel.pauseGame(); showPause = true 
                        }, modifier = Modifier.size(40.dp)) {
                            Text("⏸", fontSize = 22.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Score chip
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.primary.copy(0.12f))
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Text(
                        "Score: ${gameState.score}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // AI thinking indicator
            if (isAiThinking) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    color = colors.primary
                )
                Spacer(Modifier.height(4.dp))
            }

            // ── Game Board ───────────────────────────────────────────────────
            GameBoard(
                gameState = gameState,
                onColumnClick = { col ->
                    if (gameState.result == GameResult.ONGOING) gameViewModel.dropDisc(col)
                },
                reducedMotion = settings.reducedMotion,
                highlightWinningPattern = settings.highlightWinningPattern,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                if (gameState.gameMode == GameMode.VS_AI) {
                    BadgedBox(
                        badge = {
                            Badge(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary,
                                modifier = Modifier.offset(x = (-8).dp, y = 8.dp)
                            ) {
                                Text("${dailyReward.undoBalance}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    ) {
                        GameControlButton("↩️", "Undo", isUndo = true) {
                            if (gameViewModel.gameState.value.result != GameResult.ONGOING) return@GameControlButton
                            if (gameState.moveHistory.isNotEmpty()) {
                                if (dailyReward.undoBalance > 0) {
                                    if (gameViewModel.requestUndo()) {
                                        soundManager.playButtonClick()
                                        appViewModel.consumeUndo()
                                    } else {
                                        soundManager.playError()
                                    }
                                } else {
                                    soundManager.playError()
                                }
                            } else {
                                soundManager.playError()
                            }
                        }
                    }
                }
                GameControlButton("🔄", "Restart", isUndo = false) {
                    if (gameViewModel.gameState.value.result != GameResult.ONGOING) return@GameControlButton
                    gameViewModel.startNewGame(gameState.difficulty, gameState.gameMode, aiGoesFirst = gameState.aiGoesFirst)
                }
                GameControlButton("🏠", "Home", isUndo = false) {
                    if (gameViewModel.gameState.value.result != GameResult.ONGOING) return@GameControlButton
                    gameViewModel.pauseGame()
                    appViewModel.refreshSavedGameStatus()
                    onNavigateHome()
                }
            }
        }

        if (showPause) {
            PauseDialog(
                onResume = { 
                    soundManager.playResume()
                    gameViewModel.resumeGame(); showPause = false 
                },
                onRestart = {
                    gameViewModel.startNewGame(gameState.difficulty, gameState.gameMode, aiGoesFirst = gameState.aiGoesFirst)
                    showPause = false
                },
                onHome = { 
                    appViewModel.refreshSavedGameStatus()
                    showPause = false
                    onNavigateHome() 
                }
            )
        }

        // ── Column full toast ─────────────────────────────────────────────────
        if (showColumnFull) {
            LaunchedEffect(showColumnFull) {
                delay(1500)
                showColumnFull = false
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Box(
                    Modifier
                        .padding(bottom = 120.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.textPrimary.copy(0.85f))
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        "Column is full! Try another.",
                        color = colors.background,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun GameControlButton(emoji: String, label: String, isUndo: Boolean = false, onClick: () -> Unit) {
    val colors = cmColors
    val soundManager = LocalSoundManager.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .width(72.dp)
    ) {
        IconButton(onClick = {
            if (!isUndo) soundManager.playButtonClick()
            onClick()
        }, modifier = Modifier.size(56.dp)) {
            Text(emoji, fontSize = 22.sp)
        }
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = colors.textSecondary,
            maxLines = 2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
    }
}

