package com.example.connectmind.data.models

enum class CellOwner { NONE, PLAYER, AI }
enum class GameMode { VS_AI, VS_PLAYER }
enum class GameResult { WIN, LOSE, DRAW, ONGOING }

data class GameState(
    val board: Array<Array<CellOwner>> = Array(6) { Array(7) { CellOwner.NONE } },
    val currentPlayer: CellOwner = CellOwner.PLAYER,
    val result: GameResult = GameResult.ONGOING,
    val winningCells: List<Pair<Int, Int>> = emptyList(),
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val gameMode: GameMode = GameMode.VS_AI,
    val score: Int = 0,
    val undosUsed: Int = 0,
    val moveHistory: List<Int> = emptyList(), // stores columns played
    val blocksPerformed: Int = 0,
    val moveCount: Int = 0,
    val elapsedSeconds: Long = 0L,
    val isPaused: Boolean = false,
    val player1Name: String = "Player",
    val player2Name: String = "AI",
    val aiGoesFirst: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GameState) return false
        if (!board.contentDeepEquals(other.board)) return false
        if (currentPlayer != other.currentPlayer) return false
        if (result != other.result) return false
        if (winningCells != other.winningCells) return false
        if (difficulty != other.difficulty) return false
        if (gameMode != other.gameMode) return false
        if (score != other.score) return false
        if (undosUsed != other.undosUsed) return false
        if (moveHistory != other.moveHistory) return false
        if (blocksPerformed != other.blocksPerformed) return false
        if (moveCount != other.moveCount) return false
        if (elapsedSeconds != other.elapsedSeconds) return false
        if (isPaused != other.isPaused) return false
        if (player1Name != other.player1Name) return false
        if (player2Name != other.player2Name) return false
        return true
    }

    override fun hashCode(): Int {
        var result1 = board.contentDeepHashCode()
        result1 = 31 * result1 + currentPlayer.hashCode()
        result1 = 31 * result1 + result.hashCode()
        result1 = 31 * result1 + winningCells.hashCode()
        result1 = 31 * result1 + difficulty.hashCode()
        result1 = 31 * result1 + gameMode.hashCode()
        result1 = 31 * result1 + score
        result1 = 31 * result1 + undosUsed
        result1 = 31 * result1 + moveHistory.hashCode()
        result1 = 31 * result1 + blocksPerformed
        result1 = 31 * result1 + moveCount
        result1 = 31 * result1 + elapsedSeconds.hashCode()
        result1 = 31 * result1 + isPaused.hashCode()
        result1 = 31 * result1 + player1Name.hashCode()
        result1 = 31 * result1 + player2Name.hashCode()
        return result1
    }

    fun copyBoard(): Array<Array<CellOwner>> = Array(6) { r -> Array(7) { c -> board[r][c] } }
}
