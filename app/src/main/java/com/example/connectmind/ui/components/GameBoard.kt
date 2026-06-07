package com.example.connectmind.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.connectmind.data.models.CellOwner
import com.example.connectmind.data.models.GameState
import com.example.connectmind.game.GameEngine
import com.example.connectmind.ui.theme.ConnectMindColors
import com.example.connectmind.ui.theme.cmColors

@Composable
fun GameBoard(
    gameState: GameState,
    onColumnClick: (Int) -> Unit,
    reducedMotion: Boolean,
    highlightWinningPattern: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = cmColors
    val cols = GameEngine.COLS
    val rows = GameEngine.ROWS

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val discSize: Dp = ((maxWidth - 16.dp) / cols) - 6.dp

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(16.dp))
                .background(colors.boardColor, RoundedCornerShape(16.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (row in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0 until cols) {
                        val cell = gameState.board[row][col]
                        val isWinCell = gameState.winningCells.contains(Pair(row, col))

                        GameCell(
                            cell = cell,
                            isWinCell = isWinCell,
                            discSize = discSize,
                            colors = colors,
                            reducedMotion = reducedMotion,
                            highlightWinningPattern = highlightWinningPattern,
                            onClick = { onColumnClick(col) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameCell(
    cell: CellOwner,
    isWinCell: Boolean,
    discSize: Dp,
    colors: ConnectMindColors,
    reducedMotion: Boolean,
    highlightWinningPattern: Boolean,
    onClick: () -> Unit
) {
    // ── Always define ALL animations — no conditional hook calls ─────────────
    val infiniteTransition = rememberInfiniteTransition(label = "cell_anim")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val glowBorderAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "glow_border"
    )

    // ── Conditionally apply values (safe — no conditional hooks) ─────────────
    val appearScale by animateFloatAsState(
        targetValue = if (cell != CellOwner.NONE) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.55f, // Bouncy pop effect
            stiffness = Spring.StiffnessMedium
        ),
        label = "appear_scale"
    )

    val isHighlighted = isWinCell && highlightWinningPattern

    val effectiveScale = if (isHighlighted && !reducedMotion) pulseScale * appearScale else appearScale

    val baseDiscColor = when (cell) {
        CellOwner.PLAYER -> colors.playerDisc
        CellOwner.AI     -> colors.aiDisc
        CellOwner.NONE   -> colors.boardHole
    }

    // ── Keep the disc's original colour — win highlight uses effects, not colour swap
    val displayColor by animateColorAsState(
        targetValue = baseDiscColor,
        animationSpec = tween(250),
        label = "disc_color"
    )

    // White ring for win cells
    val borderModifier: Modifier = when {
        isHighlighted && !reducedMotion ->
            Modifier.border(
                width = 3.5.dp,
                color = Color.White.copy(alpha = glowBorderAlpha),
                shape = CircleShape
            )
        else -> Modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(discSize)
            .clip(CircleShape)
            .background(colors.boardColor)
            .clickable(onClick = onClick)
    ) {
        // Base hole layer (always visible, gives the appearance of depth)
        Box(
            modifier = Modifier
                .size(discSize - 4.dp)
                .clip(CircleShape)
                .background(colors.boardHole)
        )

        // Disc body — scales in with a spring bounce, always the player's own colour
        Box(
            modifier = Modifier
                .size(discSize - 4.dp)
                .scale(effectiveScale)
                .clip(CircleShape)
                .background(displayColor)
                .then(borderModifier)
        )
        // Win shimmer overlay: a semi-transparent white layer that pulses with the scale
        // This "brightens" the disc without changing its identity colour
        if (isHighlighted && !reducedMotion && cell != CellOwner.NONE) {
            val shimmerAlpha = (glowBorderAlpha - 0.5f).coerceAtLeast(0f) * 0.28f
            Box(
                modifier = Modifier
                    .size(discSize - 4.dp)
                    .scale(effectiveScale)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = shimmerAlpha))
            )
        }
    }
}
