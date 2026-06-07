package com.example.connectmind.game

import com.example.connectmind.data.models.CellOwner
import com.example.connectmind.data.models.Difficulty
import kotlin.random.Random

object AiEngine {
    private val ROWS = GameEngine.ROWS
    private val COLS = GameEngine.COLS

    // Column preference: center columns are inherently stronger in Connect 4
    private val COLUMN_PREFERENCE = intArrayOf(3, 4, 2, 5, 1, 6, 0)

    fun getBestMove(board: Array<Array<CellOwner>>, difficulty: Difficulty): Int {
        val validCols = (0 until COLS).filter { GameEngine.getAvailableRow(board, it) != -1 }
        if (validCols.isEmpty()) return -1

        return when (difficulty) {
            Difficulty.BEGINNER -> validCols.random()
            Difficulty.EASY     -> getEasyMove(board, validCols)
            Difficulty.MEDIUM   -> getMediumMove(board, validCols)
            Difficulty.HARD     -> getHardMove(board, validCols, difficulty.aiDepth)
            Difficulty.EXPERT   -> getExpertMove(board, validCols, difficulty.aiDepth)
        }
    }

    // ── Level 2: Easy – always grabs a free win, but only 50% chance to block ───────────────────
    private fun getEasyMove(board: Array<Array<CellOwner>>, validCols: List<Int>): Int {
        // Always take an immediate win if one exists — even easy AI won't miss a free win
        findWinningMove(board, CellOwner.AI, validCols)?.let { return it }
        // 50% chance: block player's immediate win — otherwise plays randomly
        if (Random.nextFloat() < 0.50f) {
            findWinningMove(board, CellOwner.PLAYER, validCols)?.let { return it }
        }
        return validCols.random()
    }

    // ── Level 3: Medium – always block/attack immediate threats, then use light search ───────────
    private fun getMediumMove(board: Array<Array<CellOwner>>, validCols: List<Int>): Int {
        // 1. Take an immediate win if available
        findWinningMove(board, CellOwner.AI, validCols)?.let { return it }
        // 2. Block an immediate player win (never skip this)
        findWinningMove(board, CellOwner.PLAYER, validCols)?.let { return it }
        // 3. Block a fork: if the player has two separate winning threats, block the best one
        findForkBlock(board, validCols)?.let { return it }
        // 4. Deeper minimax search
        return getBestMinimaxMove(board, validCols, 4)
    }

    // ── Level 4: Hard – immediate win/block + AI fork creation + deeper minimax ─────────────
    private fun getHardMove(board: Array<Array<CellOwner>>, validCols: List<Int>, depth: Int): Int {
        // 1. Win immediately
        findWinningMove(board, CellOwner.AI, validCols)?.let { return it }
        // 2. Block immediate player win
        findWinningMove(board, CellOwner.PLAYER, validCols)?.let { return it }
        // 3. Block player fork
        findForkBlock(board, validCols)?.let { return it }
        // 4. Create an AI fork (offensive — set up two winning threats)
        findAiFork(board, validCols)?.let { return it }
        // 5. Minimax at depth 6
        return getBestMinimaxMove(board, validCols, depth)
    }

    // ── Level 5: Expert – full strategy + deepest minimax ───────────────────────
    private fun getExpertMove(board: Array<Array<CellOwner>>, validCols: List<Int>, depth: Int): Int {
        // 1. Win immediately
        findWinningMove(board, CellOwner.AI, validCols)?.let { return it }
        // 2. Block immediate player win
        findWinningMove(board, CellOwner.PLAYER, validCols)?.let { return it }
        // 3. Block player fork
        findForkBlock(board, validCols)?.let { return it }
        // 4. Create an AI fork offensively
        findAiFork(board, validCols)?.let { return it }
        // 5. Minimax at deepest depth — near-perfect play
        return getBestMinimaxMove(board, validCols, depth)
    }

    // ── Levels 4 & 5: Minimax with Alpha-Beta pruning ─────────────────────
    private fun getBestMinimaxMove(
        board: Array<Array<CellOwner>>,
        validCols: List<Int>,
        depth: Int
    ): Int {
        var bestScore = Int.MIN_VALUE
        var bestCol = validCols.first()

        for (col in COLUMN_PREFERENCE) {
            if (col !in validCols) continue
            val (newBoard, row) = GameEngine.applyMove(board, col, CellOwner.AI) ?: continue
            val score = minimax(newBoard, depth - 1, Int.MIN_VALUE, Int.MAX_VALUE, false)
            if (score > bestScore) {
                bestScore = score
                bestCol = col
            }
        }
        return bestCol
    }

    private fun minimax(
        board: Array<Array<CellOwner>>,
        depth: Int,
        alpha: Int,
        beta: Int,
        isMaximizing: Boolean
    ): Int {
        val winResult = GameEngine.checkWinFull(board)
        if (winResult != null) {
            return if (winResult.winner == CellOwner.AI) 1000 + depth else -(1000 + depth)
        }
        if (GameEngine.isBoardFull(board)) return 0
        if (depth <= 0) return evaluateBoard(board)

        val validCols = (0 until COLS).filter { GameEngine.getAvailableRow(board, it) != -1 }
        var a = alpha
        var b = beta

        return if (isMaximizing) {
            var maxScore = Int.MIN_VALUE
            for (col in COLUMN_PREFERENCE) {
                if (col !in validCols) continue
                val (newBoard, _) = GameEngine.applyMove(board, col, CellOwner.AI) ?: continue
                val score = minimax(newBoard, depth - 1, a, b, false)
                maxScore = maxOf(maxScore, score)
                a = maxOf(a, score)
                if (b <= a) break
            }
            maxScore
        } else {
            var minScore = Int.MAX_VALUE
            for (col in COLUMN_PREFERENCE) {
                if (col !in validCols) continue
                val (newBoard, _) = GameEngine.applyMove(board, col, CellOwner.PLAYER) ?: continue
                val score = minimax(newBoard, depth - 1, a, b, true)
                minScore = minOf(minScore, score)
                b = minOf(b, score)
                if (b <= a) break
            }
            minScore
        }
    }

    // ── Heuristic board evaluation ─────────────────────────────────────────
    private fun evaluateBoard(board: Array<Array<CellOwner>>): Int {
        var score = 0
        // Center column preference
        val centerCol = COLS / 2
        val centerCount = (0 until ROWS).count { board[it][centerCol] == CellOwner.AI }
        score += centerCount * 4

        // Score all windows
        for (r in 0 until ROWS) {
            for (c in 0 until COLS) {
                score += scoreWindow(board, r, c, 0, 1) // horizontal
                score += scoreWindow(board, r, c, 1, 0) // vertical
                score += scoreWindow(board, r, c, 1, 1) // diagonal ↘
                score += scoreWindow(board, r, c, 1, -1) // diagonal ↙
            }
        }
        return score
    }

    private fun scoreWindow(
        board: Array<Array<CellOwner>>, r: Int, c: Int, dr: Int, dc: Int
    ): Int {
        val cells = mutableListOf<CellOwner>()
        for (i in 0 until 4) {
            val nr = r + i * dr
            val nc = c + i * dc
            if (nr < 0 || nr >= ROWS || nc < 0 || nc >= COLS) return 0
            cells.add(board[nr][nc])
        }
        val aiCount = cells.count { it == CellOwner.AI }
        val playerCount = cells.count { it == CellOwner.PLAYER }
        val emptyCount = cells.count { it == CellOwner.NONE }
        return when {
            aiCount == 4 -> 10000
            aiCount == 3 && emptyCount == 1 -> 50
            aiCount == 2 && emptyCount == 2 -> 10
            playerCount == 4 -> -10000
            playerCount == 3 && emptyCount == 1 -> -80   // strongly penalise player 3-in-a-row
            playerCount == 2 && emptyCount == 2 -> -10
            else -> 0
        }
    }

    private fun findWinningMove(
        board: Array<Array<CellOwner>>, player: CellOwner, validCols: List<Int>
    ): Int? {
        for (col in COLUMN_PREFERENCE) {
            if (col !in validCols) continue
            val (newBoard, row) = GameEngine.applyMove(board, col, player) ?: continue
            if (GameEngine.checkWin(newBoard, row, col) != null) return col
        }
        return null
    }

    /**
     * Detect fork: if the player has 2+ columns that would each give an immediate win,
     * return the column that blocks the most threats (or the highest-priority one).
     */
    private fun findForkBlock(
        board: Array<Array<CellOwner>>, validCols: List<Int>
    ): Int? {
        val playerWinningCols = COLUMN_PREFERENCE.filter { col ->
            if (col !in validCols) return@filter false
            val (newBoard, row) = GameEngine.applyMove(board, col, CellOwner.PLAYER) ?: return@filter false
            GameEngine.checkWin(newBoard, row, col) != null
        }
        // If there are 2+ winning columns for the player, block the center-most one
        return if (playerWinningCols.size >= 2) playerWinningCols.first() else null
    }

    /**
     * AI fork creation: find a move that creates 2+ winning threats for the AI simultaneously.
     * Returns the best such column, or null if none exists.
     */
    private fun findAiFork(
        board: Array<Array<CellOwner>>, validCols: List<Int>
    ): Int? {
        for (col in COLUMN_PREFERENCE) {
            if (col !in validCols) continue
            val (boardAfterMove, _) = GameEngine.applyMove(board, col, CellOwner.AI) ?: continue
            val newValid = (0 until COLS).filter { GameEngine.getAvailableRow(boardAfterMove, it) != -1 }
            val aiWinCount = newValid.count { c2 ->
                val (b2, r2) = GameEngine.applyMove(boardAfterMove, c2, CellOwner.AI) ?: return@count false
                GameEngine.checkWin(b2, r2, c2) != null
            }
            if (aiWinCount >= 2) return col
        }
        return null
    }

}
