package com.example.connectmind.game

import com.example.connectmind.data.models.CellOwner

data class WinResult(val winner: CellOwner, val cells: List<Pair<Int, Int>>)

object GameEngine {
    const val ROWS = 6
    const val COLS = 7

    /** Returns the row index where a disc lands in the given column, or -1 if full. */
    fun getAvailableRow(board: Array<Array<CellOwner>>, col: Int): Int {
        for (row in ROWS - 1 downTo 0) {
            if (board[row][col] == CellOwner.NONE) return row
        }
        return -1
    }

    /** Returns true if ALL 42 cells are occupied (tie condition). */
    fun isBoardFull(board: Array<Array<CellOwner>>): Boolean =
        board.all { row -> row.all { it != CellOwner.NONE } }

    /**
     * Checks all 4 directions for a 4-in-a-row starting from the last-placed piece.
     * Returns [WinResult] if found, null otherwise.
     */
    fun checkWin(board: Array<Array<CellOwner>>, lastRow: Int, lastCol: Int): WinResult? {
        val owner = board[lastRow][lastCol]
        if (owner == CellOwner.NONE) return null

        val directions = listOf(
            Pair(0, 1),  // horizontal
            Pair(1, 0),  // vertical
            Pair(1, 1),  // diagonal ↘
            Pair(1, -1)  // diagonal ↙
        )

        for ((dr, dc) in directions) {
            val cells = mutableListOf(Pair(lastRow, lastCol))
            // extend forward
            var r = lastRow + dr; var c = lastCol + dc
            while (r in 0 until ROWS && c in 0 until COLS && board[r][c] == owner) {
                cells.add(Pair(r, c)); r += dr; c += dc
            }
            // extend backward
            r = lastRow - dr; c = lastCol - dc
            while (r in 0 until ROWS && c in 0 until COLS && board[r][c] == owner) {
                cells.add(Pair(r, c)); r -= dr; c -= dc
            }
            if (cells.size >= 4) return WinResult(owner, cells)
        }
        return null
    }

    /** Full-board win scan (used for AI evaluation and resume validation). */
    fun checkWinFull(board: Array<Array<CellOwner>>): WinResult? {
        for (r in 0 until ROWS) {
            for (c in 0 until COLS) {
                if (board[r][c] != CellOwner.NONE) {
                    val result = checkWin(board, r, c)
                    if (result != null) return result
                }
            }
        }
        return null
    }

    /** Place a disc on a copy of the board, returns null if column is full. */
    fun applyMove(board: Array<Array<CellOwner>>, col: Int, player: CellOwner): Pair<Array<Array<CellOwner>>, Int>? {
        val row = getAvailableRow(board, col)
        if (row == -1) return null
        val newBoard = Array(ROWS) { r -> Array(COLS) { c -> board[r][c] } }
        newBoard[row][col] = player
        return Pair(newBoard, row)
    }
}
