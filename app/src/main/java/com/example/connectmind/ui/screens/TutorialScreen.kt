package com.example.connectmind.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import com.example.connectmind.ui.components.SoundButton
import com.example.connectmind.ui.components.SoundTextButton
import com.example.connectmind.game.LocalSoundManager
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.connectmind.ui.theme.cmColors
import kotlinx.coroutines.delay

// ─────────────────────────────────────────────────────────────────────────────
// Disc colours — always distinct, independent of app theme
// ─────────────────────────────────────────────────────────────────────────────
private val PLAYER_COLOR   = Color(0xFFE53935)  // red    — player's drops
private val OPPONENT_COLOR = Color(0xFFFDD835)  // yellow — opponent's drops
// Win cells keep their original colour; glow/pulse effects mark the winning 4

// Cell types
enum class TC { NONE, PLAYER, OPPONENT }

private fun tcColor(tc: TC): Color = when (tc) {
    TC.PLAYER   -> PLAYER_COLOR
    TC.OPPONENT -> OPPONENT_COLOR
    TC.NONE     -> Color.Transparent
}

// ─────────────────────────────────────────────────────────────────────────────
// Tutorial step content
// ─────────────────────────────────────────────────────────────────────────────
enum class WinPattern { HORIZONTAL, VERTICAL, DIAGONAL_RIGHT, BLOCK_DEMO }

data class TutorialStep(
    val emoji: String,
    val title: String,
    val description: String,
    val winPattern: WinPattern? = null,
    val showScoringBox: Boolean = false
)

val tutorialSteps = listOf(
    TutorialStep("🧠", "Welcome to ConnectMind!",
        "A cognitive training game built on Connect 4. Train your strategic thinking, memory, and focus."),
    TutorialStep("🎮", "How to Play",
        "Tap any column to drop your disc. It falls to the lowest empty row. Players alternate turns."),
    TutorialStep("➡️", "Win Horizontally",
        "Connect 4 discs in a row. Red = you, Yellow = opponent. Your 4 in a row wins — they turn gold!",
        WinPattern.HORIZONTAL),
    TutorialStep("⬆️", "Win Vertically",
        "Stack 4 discs in the same column. Drops alternate — red discs stack up to win!",
        WinPattern.VERTICAL),
    TutorialStep("↗️", "Win Diagonally",
        "Watch the full game build up from an empty board. The opponent fills support columns — you win diagonally!",
        WinPattern.DIAGONAL_RIGHT),
    TutorialStep("🛡", "Block Your Opponent",
        "The opponent builds 3-in-a-row (yellow). Drop your disc (red) to block before they connect 4!",
        WinPattern.BLOCK_DEMO),
    TutorialStep("🤝", "Draw Condition",
        "If all 42 cells fill with no winner, the game ends in a Draw. You still earn points!"),
    TutorialStep("↩️", "Use Undos Wisely",
        "Tap ↩️ Undo to revert your last move. Each undo costs score points — use them carefully!"),
    TutorialStep("💯", "Scoring System",
        "Your final score is calculated based on several factors, and then multiplied by the AI Difficulty level!",
        showScoringBox = true),
    TutorialStep("🏆", "Ready to Play!",
        "Choose your AI difficulty (Level 1–5) and start training your brain. Good luck!")
)

// ─────────────────────────────────────────────────────────────────────────────
// Move sequence model
// ─────────────────────────────────────────────────────────────────────────────
data class TutorialMove(val col: Int, val color: TC)

data class PatternData(
    /** Pre-placed discs shown instantly before animation starts (none for fresh boards). */
    val staticDiscs: Map<Pair<Int, Int>, TC> = emptyMap(),
    /** Ordered drops played one by one with the bouncing dropper animation. */
    val moveSequence: List<TutorialMove>,
    /** Which final cells are part of the winning 4 (transform to gold after allDone). */
    val winCells: Set<Pair<Int, Int>>
)

// ─────────────────────────────────────────────────────────────────────────────
// Pattern boards
// ─────────────────────────────────────────────────────────────────────────────
object PatternBoards {

    // ── HORIZONTAL ────────────────────────────────────────────────────────────
    // Win = row 5 (bottom), cols 2–5.
    // All 7 drops land in the bottom row → no floating, no false 7-in-a-row.
    // Strictly alternates: P→O→P→O→P→O→P (7 moves)
    val horizontal = PatternData(
        moveSequence = listOf(
            TutorialMove(2, TC.PLAYER),   TutorialMove(0, TC.OPPONENT),
            TutorialMove(3, TC.PLAYER),   TutorialMove(6, TC.OPPONENT),
            TutorialMove(4, TC.PLAYER),   TutorialMove(1, TC.OPPONENT),
            TutorialMove(5, TC.PLAYER)    // ← 4 in row → WIN (cols 2–5 in row 5)
        ),
        winCells = setOf(5 to 2, 5 to 3, 5 to 4, 5 to 5)
    )

    // ── VERTICAL ─────────────────────────────────────────────────────────────
    // Win = col 3, rows 5→4→3→2 (bottom first, stacks upward).
    // Opponent drops in cols 0 & 1 as side context.
    // Strictly alternates: P→O→P→O→P→O→P (7 moves)
    val vertical = PatternData(
        moveSequence = listOf(
            TutorialMove(3, TC.PLAYER),   TutorialMove(0, TC.OPPONENT),  // row5  /  row5
            TutorialMove(3, TC.PLAYER),   TutorialMove(1, TC.OPPONENT),  // row4  /  row5
            TutorialMove(3, TC.PLAYER),   TutorialMove(0, TC.OPPONENT),  // row3  /  row4
            TutorialMove(3, TC.PLAYER)    // ← row2 → WIN (col 3, rows 2–5)
        ),
        winCells = setOf(5 to 3, 4 to 3, 3 to 3, 2 to 3)
    )

    // ── DIAGONAL ─────────────────────────────────────────────────────────────
    // Starts from an EMPTY board and builds everything step by step.
    // Win = (5,0)(4,1)(3,2)(2,3).
    //
    // Support required before each win disc:
    //   col 1 needs 1 support (→ row 4 win)
    //   col 2 needs 2 supports (→ row 3 win)
    //   col 3 needs 3 supports (→ row 2 win)
    //
    // Filler player moves (cols 4,5,6) keep the sequence strictly alternating.
    // Gravity trace (verified):
    //   Move  1: P col0 → (5,0) WIN
    //   Move  2: O col1 → (5,1) support
    //   Move  3: P col1 → (4,1) WIN
    //   Move  4: O col2 → (5,2) support
    //   Move  5: P col4 → (5,4) filler
    //   Move  6: O col2 → (4,2) support
    //   Move  7: P col2 → (3,2) WIN
    //   Move  8: O col3 → (5,3) support
    //   Move  9: P col5 → (5,5) filler
    //   Move 10: O col3 → (4,3) support
    //   Move 11: P col6 → (5,6) filler
    //   Move 12: O col3 → (3,3) support
    //   Move 13: P col3 → (2,3) WIN → diagonal complete!
    val diagonal = PatternData(
        staticDiscs = emptyMap(),   // ← start with completely empty board
        moveSequence = listOf(
            TutorialMove(0, TC.PLAYER),   TutorialMove(1, TC.OPPONENT),  //  1  2
            TutorialMove(1, TC.PLAYER),   TutorialMove(2, TC.OPPONENT),  //  3  4
            TutorialMove(4, TC.PLAYER),   TutorialMove(2, TC.OPPONENT),  //  5  6
            TutorialMove(2, TC.PLAYER),   TutorialMove(3, TC.OPPONENT),  //  7  8
            TutorialMove(5, TC.PLAYER),   TutorialMove(3, TC.OPPONENT),  //  9 10
            TutorialMove(6, TC.PLAYER),   TutorialMove(3, TC.OPPONENT),  // 11 12
            TutorialMove(3, TC.PLAYER)    // 13 → (2,3) DIAGONAL WIN
        ),
        winCells = setOf(5 to 0, 4 to 1, 3 to 2, 2 to 3)
    )

    // ── BLOCK DEMO ────────────────────────────────────────────────────────────
    // Opponent builds 3-in-a-row, player drops to block.
    // Strictly alternates P→O→P→O→P→O→P.
    // Player builds a column while Opponent builds a horizontal threat.
    val block = PatternData(
        moveSequence = listOf(
            TutorialMove(2, TC.PLAYER),   TutorialMove(3, TC.OPPONENT),  // P(5,2) O(5,3)
            TutorialMove(2, TC.PLAYER),   TutorialMove(4, TC.OPPONENT),  // P(4,2) O(5,4)
            TutorialMove(2, TC.PLAYER),   TutorialMove(5, TC.OPPONENT),  // P(3,2) O(5,5) -> Threat!
            TutorialMove(6, TC.PLAYER)    // ← BLOCK! at (5,6)
        ),
        winCells = setOf(5 to 6)
    )

    fun dataFor(p: WinPattern): PatternData = when (p) {
        WinPattern.HORIZONTAL     -> horizontal
        WinPattern.VERTICAL       -> vertical
        WinPattern.DIAGONAL_RIGHT -> diagonal
        WinPattern.BLOCK_DEMO     -> block
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Helpers
// ─────────────────────────────────────────────────────────────────────────────
private fun buildBoard(
    staticDiscs: Map<Pair<Int, Int>, TC>,
    placed: List<Triple<Int, Int, TC>>
): List<List<TC>> {
    val grid = Array(6) { r -> Array(7) { c -> staticDiscs[Pair(r, c)] ?: TC.NONE } }
    for ((r, c, tc) in placed) grid[r][c] = tc
    return grid.map { it.toList() }
}

private fun initialHeights(staticDiscs: Map<Pair<Int, Int>, TC>): IntArray {
    val h = IntArray(7)
    for ((pos) in staticDiscs) h[pos.second]++
    return h
}

// ─────────────────────────────────────────────────────────────────────────────
// WinPatternBoard
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun WinPatternBoard(pattern: WinPattern) {
    val colors = cmColors
    val data = remember(pattern) { PatternBoards.dataFor(pattern) }
    val soundManager = LocalSoundManager.current

    // Column heights for gravity simulation (seeded by static pre-placed discs)
    val colHeights = remember(pattern) { initialHeights(data.staticDiscs) }

    // Accumulates placed discs; SnapshotStateList triggers recomposition
    val placedDiscs = remember(pattern) { mutableStateListOf<Triple<Int, Int, TC>>() }

    // Derived board — recomputes automatically when placedDiscs changes
    val boardGrid by remember(data) {
        derivedStateOf { buildBoard(data.staticDiscs, placedDiscs) }
    }

    // Dropper + turn state
    var droppingCol   by remember(pattern) { mutableStateOf<Int?>(null) }
    var droppingColor by remember(pattern) { mutableStateOf(TC.PLAYER) }
    var moverIsPlayer by remember(pattern) { mutableStateOf(true) }
    var allDone       by remember(pattern) { mutableStateOf(false) }

    // Play move sequence
    LaunchedEffect(pattern) {
        placedDiscs.clear()
        droppingCol = null
        allDone = false
        delay(600L)

        for (move in data.moveSequence) {
            moverIsPlayer = (move.color == TC.PLAYER)
            droppingCol   = move.col
            droppingColor = move.color
            delay(480L)       // dropper visible & bouncing

            val row = 5 - colHeights[move.col]
            if (row >= 0) {
                colHeights[move.col]++
                placedDiscs.add(Triple(row, move.col, move.color))
                soundManager.playDiscDrop()
            }
            droppingCol = null
            delay(200L)       // brief settle
        }
        allDone = true
        soundManager.playWin()
    }

    // Shared animations (always running — applied conditionally)
    val infinite = rememberInfiniteTransition(label = "board_anim")
    val pulseScale by infinite.animateFloat(
        1f, 1.22f,
        infiniteRepeatable(tween(480, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val glowAlpha by infinite.animateFloat(
        0.5f, 1f, infiniteRepeatable(tween(480), RepeatMode.Reverse),
        label = "glow"
    )
    val bounce by infinite.animateFloat(
        0f, 7f, infiniteRepeatable(tween(250), RepeatMode.Reverse),
        label = "bounce"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.boardColor)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        // ── Turn label ────────────────────────────────────────────────────────
        val labelAlpha by animateFloatAsState(
            if (droppingCol != null) 1f else 0f, tween(160), label = "lbl"
        )
        Text(
            text  = if (moverIsPlayer) "▶ Player's move" else "▶ Opponent's move",
            color = if (moverIsPlayer) PLAYER_COLOR else OPPONENT_COLOR,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.CenterHorizontally).alpha(labelAlpha)
        )
        Spacer(Modifier.height(2.dp))

        // ── Dropper row ───────────────────────────────────────────────────────
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(7) { col ->
                val isDropping = droppingCol == col
                val dropAlpha by animateFloatAsState(
                    if (isDropping) 1f else 0f, tween(150), label = "da$col"
                )
                Box(
                    modifier = Modifier.weight(1f).aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (dropAlpha > 0.01f) {
                        Box(
                            Modifier
                                .fillMaxSize(0.80f)
                                .offset(y = bounce.dp)
                                .clip(CircleShape)
                                .alpha(dropAlpha)
                                .background(tcColor(droppingColor))
                                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                        )
                    }
                }
            }
        }

        // ── 6 × 7 board ───────────────────────────────────────────────────────
        for (row in 0 until 6) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (col in 0 until 7) {
                    val cell       = boardGrid[row][col]
                    val isWinCell  = data.winCells.contains(Pair(row, col))
                    val isRevealed = isWinCell && cell == TC.PLAYER

                    MiniDisc(
                        cell       = cell,
                        isWinCell  = isWinCell,
                        isRevealed = isRevealed,
                        allDone    = allDone,
                        pulseScale = pulseScale,
                        glowAlpha  = glowAlpha,
                        modifier   = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Single disc cell
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun MiniDisc(
    cell: TC,
    isWinCell: Boolean,
    isRevealed: Boolean,
    allDone: Boolean,
    pulseScale: Float,
    glowAlpha: Float,
    modifier: Modifier = Modifier
) {
    val colors = cmColors

    // Win cells keep their original colour — colour identity is preserved
    val targetColor = tcColor(cell)
    val discColor by animateColorAsState(targetColor, tween(180), label = "dc")

    val discAlpha by animateFloatAsState(
        if (cell == TC.NONE) 0f else 1f, tween(200), label = "da"
    )

    val effectiveScale = if (isRevealed && allDone) pulseScale else 1f
    val showGlow       = isRevealed && allDone

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(colors.boardHole.copy(alpha = 0.45f))
    ) {
        if (discAlpha > 0.01f) {
            Box(
                Modifier
                    .fillMaxSize(0.82f)
                    .scale(effectiveScale)
                    .clip(CircleShape)
                    .alpha(discAlpha)
                    .background(discColor)
            )
        }
        // White glow ring for the winning 4 (separate Box avoids .then() type issue)
        if (showGlow) {
            Box(
                Modifier
                    .fillMaxSize(0.82f)
                    .scale(effectiveScale)
                    .clip(CircleShape)
                    .border(2.dp, Color.White.copy(alpha = glowAlpha * 0.85f), CircleShape)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tutorial screen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun TutorialScreen(onFinish: () -> Unit) {
    val colors = cmColors
    val dimens = com.example.connectmind.ui.theme.cmDimens
    var step by remember { mutableIntStateOf(0) }
    val current = tutorialSteps[step]

    val emojiScale   = remember { Animatable(0.7f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(step) {
        emojiScale.snapTo(0.7f); contentAlpha.snapTo(0f)
        emojiScale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy))
        contentAlpha.animateTo(1f, tween(300))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(start = dimens.screenPadding, end = dimens.screenPadding, top = 16.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Progress dots
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            tutorialSteps.forEachIndexed { i, _ ->
                val sz by animateDpAsState(if (i == step) 12.dp else 7.dp, label = "d$i")
                Box(
                    Modifier.size(sz).clip(CircleShape).background(
                        when {
                            i == step -> colors.primary
                            i < step  -> colors.primary.copy(alpha = 0.4f)
                            else      -> colors.textSecondary.copy(alpha = 0.18f)
                        }
                    )
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            current.emoji,
            fontSize = if (current.winPattern != null) 38.sp else 56.sp,
            modifier = Modifier.scale(emojiScale.value)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            current.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.alpha(contentAlpha.value)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            current.description,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            modifier = Modifier.alpha(contentAlpha.value)
        )

        Spacer(Modifier.height(14.dp))

        if (current.winPattern != null) {
            Box(Modifier.fillMaxWidth().alpha(contentAlpha.value)) {
                WinPatternBoard(pattern = current.winPattern)
            }
            Spacer(Modifier.height(10.dp))
            // Persistent legend — always fully visible, no fade-out
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                LegendChip(PLAYER_COLOR,   "You")
                LegendChip(OPPONENT_COLOR, "Opponent")
            }
        } else if (current.showScoringBox) {
            Spacer(Modifier.weight(0.5f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(contentAlpha.value)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.primary.copy(alpha = 0.1f))
                    .border(2.dp, colors.primary, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "• Win: 100 pts | Draw: 20 pts\n\n• Speed Bonus (<90s): +20 pts\n\n• Blocks: +10 pts each\n\n• Undo Penalty: -10 pts each",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Start,
                    lineHeight = 28.sp
                )
            }
            Spacer(Modifier.weight(0.5f))
        }

        Spacer(Modifier.weight(1f))

        if (step < tutorialSteps.lastIndex) {
            SoundButton(
                onClick = { step++ },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Next  →", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            SoundTextButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                Text("Skip Tutorial", color = colors.textSecondary)
            }
        } else {
            val soundManager = LocalSoundManager.current
            Button(
                onClick = {
                    soundManager.playReward()
                    onFinish()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Let's Play! 🎮", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    val colors = cmColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Disc circle — sized and outlined to resemble an actual game disc
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(color)
                .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
        )
        Text(
            text  = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )
    }
}
