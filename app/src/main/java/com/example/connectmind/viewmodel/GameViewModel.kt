package com.example.connectmind.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectmind.data.GamePreferences
import com.example.connectmind.data.models.CellOwner
import com.example.connectmind.data.models.Difficulty
import com.example.connectmind.data.models.GameMode
import com.example.connectmind.data.models.GameResult
import com.example.connectmind.data.models.GameState
import com.example.connectmind.game.AiEngine
import com.example.connectmind.game.GameEngine
import com.example.connectmind.game.ScoreCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class GameEvent {
    object DiscDropped : GameEvent()
    data class WinAchieved(val result: GameResult) : GameEvent()
    object DrawAchieved : GameEvent()
    object InvalidMove : GameEvent()
    object UndoPerformed : GameEvent()
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = GamePreferences(application)

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    // ── Separate timer flow so it always emits on every tick ─────────────────
    // (GameState.equals skips elapsedSeconds, so updating it inside GameState
    //  would not trigger recomposition. This dedicated flow always emits.)
    private val _elapsedSeconds = MutableStateFlow(0L)
    val elapsedSeconds: StateFlow<Long> = _elapsedSeconds.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    val events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 8)

    private var timerJob: Job? = null
    private var aiJob: Job? = null

    // ── Game Setup ────────────────────────────────────────────────────────────
    fun startNewGame(
        difficulty: Difficulty,
        gameMode: GameMode,
        player1Name: String = if (gameMode == GameMode.VS_AI) "Player" else "Player 1",
        player2Name: String = if (gameMode == GameMode.VS_AI) difficulty.label else "Player 2",
        aiGoesFirst: Boolean = false
    ) {
        stopTimer()
        aiJob?.cancel()
        _elapsedSeconds.value = 0L
        _gameState.value = GameState(
            board = Array(GameEngine.ROWS) { Array(GameEngine.COLS) { CellOwner.NONE } },
            difficulty = difficulty,
            gameMode = gameMode,
            player1Name = player1Name,
            player2Name = player2Name,
            currentPlayer = if (gameMode == GameMode.VS_AI && aiGoesFirst) CellOwner.AI else CellOwner.PLAYER,
            aiGoesFirst = aiGoesFirst
        )
        startTimer()
        if (gameMode == GameMode.VS_AI && aiGoesFirst) {
            triggerAiMove()
        }
    }

    fun resumeSavedGame() {
        val snapshot = prefs.loadBoardState() ?: return
        val board = Array(GameEngine.ROWS) { r ->
            Array(GameEngine.COLS) { c ->
                when (snapshot.boardFlat[r * GameEngine.COLS + c]) {
                    1 -> CellOwner.PLAYER
                    2 -> CellOwner.AI
                    else -> CellOwner.NONE
                }
            }
        }
        _elapsedSeconds.value = snapshot.elapsedSeconds
        _gameState.value = GameState(
            board = board,
            currentPlayer = if (snapshot.currentPlayer == 1) CellOwner.PLAYER else CellOwner.AI,
            difficulty = Difficulty.fromLevel(snapshot.difficultyLevel),
            gameMode = GameMode.valueOf(snapshot.gameMode),
            elapsedSeconds = snapshot.elapsedSeconds,
            score = snapshot.score,
            undosUsed = snapshot.undosUsed,
            moveHistory = if (snapshot.moveHistoryStr.isNotEmpty()) snapshot.moveHistoryStr.split(",").map { it.toInt() } else emptyList(),
            player1Name = if (GameMode.valueOf(snapshot.gameMode) == GameMode.VS_AI) "Player" else "Player 1",
            player2Name = if (GameMode.valueOf(snapshot.gameMode) == GameMode.VS_AI) Difficulty.fromLevel(snapshot.difficultyLevel).label else "Player 2"
        )
        startTimer()
        if (_gameState.value.currentPlayer == CellOwner.AI && _gameState.value.gameMode == GameMode.VS_AI) {
            triggerAiMove()
        }
    }

    // ── Player Move ───────────────────────────────────────────────────────────
    fun dropDisc(col: Int) {
        val state = _gameState.value
        if (state.result != GameResult.ONGOING || _isAiThinking.value) return
        if (state.gameMode == GameMode.VS_AI && state.currentPlayer == CellOwner.AI) return

        val (newBoard, row) = GameEngine.applyMove(state.board, col, state.currentPlayer)
            ?: run { events.tryEmit(GameEvent.InvalidMove); return }

        events.tryEmit(GameEvent.DiscDropped)
        processMove(newBoard, row, col, state)
    }

    private fun processMove(
        newBoard: Array<Array<CellOwner>>, row: Int, col: Int, prevState: GameState
    ) {
        val winResult = GameEngine.checkWin(newBoard, row, col)
        val isTie = winResult == null && GameEngine.isBoardFull(newBoard)

        var blocksPerformed = prevState.blocksPerformed
        if (prevState.currentPlayer == CellOwner.PLAYER) {
            // Check if this move blocked an immediate AI win
            newBoard[row][col] = CellOwner.AI
            if (GameEngine.checkWin(newBoard, row, col) != null) {
                blocksPerformed++
            }
            newBoard[row][col] = CellOwner.PLAYER // restore
        }

        val newResult = when {
            winResult != null && prevState.currentPlayer == CellOwner.PLAYER -> GameResult.WIN
            winResult != null && prevState.currentPlayer == CellOwner.AI -> GameResult.LOSE
            winResult != null -> GameResult.WIN
            isTie -> GameResult.DRAW
            else -> GameResult.ONGOING
        }

        val currentElapsed = _elapsedSeconds.value
        val finalScore = if (newResult != GameResult.ONGOING) {
            val resultForScore = if (prevState.gameMode == GameMode.VS_PLAYER && newResult == GameResult.LOSE) GameResult.WIN else newResult
            ScoreCalculator.calculate(
                resultForScore, prevState.difficulty, currentElapsed,
                blocksPerformed, prevState.undosUsed, prevState.moveCount + 1
            )
        } else prevState.score

        val newMoveHistory = prevState.moveHistory + col

        _gameState.value = prevState.copy(
            board = newBoard,
            currentPlayer = if (prevState.currentPlayer == CellOwner.PLAYER) CellOwner.AI else CellOwner.PLAYER,
            result = newResult,
            winningCells = winResult?.cells ?: emptyList(),
            score = finalScore,
            blocksPerformed = blocksPerformed,
            moveCount = prevState.moveCount + 1,
            moveHistory = newMoveHistory,
            elapsedSeconds = currentElapsed
        )

        when (newResult) {
            GameResult.WIN, GameResult.LOSE -> {
                stopTimer()
                events.tryEmit(GameEvent.WinAchieved(newResult))
                prefs.clearSavedGame()
            }
            GameResult.DRAW -> {
                stopTimer()
                events.tryEmit(GameEvent.DrawAchieved)
                prefs.clearSavedGame()
            }
            GameResult.ONGOING -> {
                autoSave()
                if (_gameState.value.gameMode == GameMode.VS_AI &&
                    _gameState.value.currentPlayer == CellOwner.AI) {
                    triggerAiMove()
                }
            }
        }
    }

    // ── AI Move ───────────────────────────────────────────────────────────────
    private fun triggerAiMove() {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _isAiThinking.value = true
            val state = _gameState.value
            delay(400L)
            val col = withContext(Dispatchers.Default) {
                AiEngine.getBestMove(state.board, state.difficulty)
            }
            _isAiThinking.value = false
            if (col != -1 && _gameState.value.result == GameResult.ONGOING) {
                val (newBoard, row) = GameEngine.applyMove(_gameState.value.board, col, CellOwner.AI) ?: return@launch
                events.tryEmit(GameEvent.DiscDropped)
                processMove(newBoard, row, col, _gameState.value)
            }
        }
    }

    // ── Undo ──────────────────────────────────────────────────────────────────
    fun requestUndo(): Boolean {
        val state = _gameState.value
        if (state.result != GameResult.ONGOING || _isAiThinking.value) return false
        if (state.moveHistory.isEmpty()) return false

        // In VS AI, undo reverts both AI and player moves (2 drops). In VS PLAYER, reverts 1 move.
        val undoCount = if (state.gameMode == GameMode.VS_AI) 2 else 1
        val actualUndos = minOf(undoCount, state.moveHistory.size)
        
        val newHistory = state.moveHistory.dropLast(actualUndos)
        
        // Rebuild board from history
        val emptyBoard = Array(GameEngine.ROWS) { Array(GameEngine.COLS) { CellOwner.NONE } }
        var currPlayer = if (state.gameMode == GameMode.VS_AI && state.aiGoesFirst) CellOwner.AI else CellOwner.PLAYER
        for (c in newHistory) {
            val availableRow = GameEngine.getAvailableRow(emptyBoard, c)
            if (availableRow != -1) {
                emptyBoard[availableRow][c] = currPlayer
                currPlayer = if (currPlayer == CellOwner.PLAYER) CellOwner.AI else CellOwner.PLAYER
            }
        }

        _gameState.value = state.copy(
            board = emptyBoard,
            currentPlayer = currPlayer,
            moveHistory = newHistory,
            undosUsed = state.undosUsed + 1
            // moveCount doesn't go backwards, undo is considered an action
        )
        events.tryEmit(GameEvent.UndoPerformed)
        autoSave()
        return true
    }

    // ── Pause / Resume ────────────────────────────────────────────────────────
    fun pauseGame() {
        stopTimer()
        _gameState.value = _gameState.value.copy(isPaused = true)
    }

    fun resumeGame() {
        _gameState.value = _gameState.value.copy(isPaused = false)
        startTimer()
    }

    // ── Timer ─────────────────────────────────────────────────────────────────
    // Uses a SEPARATE StateFlow so every 1-second tick always triggers recomposition,
    // bypassing the GameState.equals optimization that ignores elapsedSeconds.
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _gameState.value
                if (!s.isPaused && s.result == GameResult.ONGOING) {
                    _elapsedSeconds.value++
                }
            }
        }
    }

    private fun stopTimer() { timerJob?.cancel() }

    // ── Auto-Save ─────────────────────────────────────────────────────────────
    private fun autoSave() {
        val s = _gameState.value
        if (s.result != GameResult.ONGOING) return
        val flat = IntArray(GameEngine.ROWS * GameEngine.COLS)
        for (r in 0 until GameEngine.ROWS) {
            for (c in 0 until GameEngine.COLS) {
                flat[r * GameEngine.COLS + c] = when (s.board[r][c]) {
                    CellOwner.PLAYER -> 1
                    CellOwner.AI -> 2
                    CellOwner.NONE -> 0
                }
            }
        }
        prefs.saveBoardState(
            flat,
            if (s.currentPlayer == CellOwner.PLAYER) 1 else 2,
            s.difficulty.level,
            s.gameMode.name,
            _elapsedSeconds.value,
            s.score,
            s.undosUsed,
            s.moveHistory.joinToString(",")
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        aiJob?.cancel()
    }
}
