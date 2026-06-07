package com.example.connectmind.game

import com.example.connectmind.data.models.Difficulty
import com.example.connectmind.data.models.GameResult

object ScoreCalculator {
    fun calculate(
        result: GameResult,
        difficulty: Difficulty,
        elapsedSeconds: Long,
        blocksPerformed: Int,
        undosUsed: Int,
        moveCount: Int
    ): Int {
        if (result == GameResult.LOSE) return 0

        val base = when (result) {
            GameResult.WIN -> 100
            GameResult.DRAW -> 20
            else -> 0
        }

        // Speed bonus: under 90 seconds total
        val speedBonus = if (result == GameResult.WIN && elapsedSeconds < 90L) 20 else 0

        // Per-block bonus (capped at 5 blocks to prevent farming)
        val blockBonus = minOf(blocksPerformed, 5) * 10

        // Undo penalty
        val undoPenalty = undosUsed * 10

        val raw = (base + speedBonus + blockBonus - undoPenalty).coerceAtLeast(0)
        return (raw * difficulty.multiplier).toInt()
    }
}
