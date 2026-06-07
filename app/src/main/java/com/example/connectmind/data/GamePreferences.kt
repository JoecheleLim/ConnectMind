package com.example.connectmind.data

import android.content.Context
import android.content.SharedPreferences
import com.example.connectmind.data.models.AppSettings
import com.example.connectmind.data.models.DailyRewardState
import com.example.connectmind.data.models.Difficulty
import com.example.connectmind.ui.theme.AppThemeType

class GamePreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("connectmind_prefs", Context.MODE_PRIVATE)

    // ── Settings ──────────────────────────────────────────────────────────────
    fun saveSettings(settings: AppSettings) = prefs.edit().apply {
        putString("theme", settings.theme.name)
        putInt("difficulty", settings.difficulty.level)
        putBoolean("timer_enabled", settings.timerEnabled)
        putBoolean("sound_enabled", settings.soundEnabled)
        putBoolean("haptics_enabled", settings.hapticsEnabled)
        putBoolean("highlight_win", settings.highlightWinningPattern)
        putBoolean("reduced_motion", settings.reducedMotion)
        putBoolean("large_font", settings.largeFontMode)
    }.apply()

    fun loadSettings(): AppSettings = AppSettings(
        theme = AppThemeType.valueOf(prefs.getString("theme", AppThemeType.LIGHT.name)!!),
        difficulty = Difficulty.fromLevel(prefs.getInt("difficulty", 3)),
        timerEnabled = prefs.getBoolean("timer_enabled", true),
        soundEnabled = prefs.getBoolean("sound_enabled", true),
        hapticsEnabled = prefs.getBoolean("haptics_enabled", true),
        highlightWinningPattern = prefs.getBoolean("highlight_win", true),
        reducedMotion = prefs.getBoolean("reduced_motion", false),
        largeFontMode = prefs.getBoolean("large_font", false)
    )

    // ── Daily Reward ──────────────────────────────────────────────────────────
    fun saveDailyReward(state: DailyRewardState) = prefs.edit().apply {
        putInt("streak", state.currentStreak)
        putLong("last_claim_day", state.lastClaimDateEpochDay)
        putInt("undo_balance", state.undoBalance)
        putInt("total_undos_earned", state.totalUndosEarned)
    }.apply()

    fun loadDailyReward(): DailyRewardState = DailyRewardState(
        currentStreak = prefs.getInt("streak", 0),
        lastClaimDateEpochDay = prefs.getLong("last_claim_day", -1L),
        undoBalance = prefs.getInt("undo_balance", 3),
        totalUndosEarned = prefs.getInt("total_undos_earned", 0)
    )

    // ── Saved Game State ──────────────────────────────────────────────────────
    fun hasSavedGame(): Boolean = prefs.getBoolean("has_saved_game", false)

    fun saveBoardState(
        boardFlat: IntArray, // 42 ints: 0=NONE,1=PLAYER,2=AI
        currentPlayer: Int,
        difficultyLevel: Int,
        gameMode: String,
        elapsedSeconds: Long,
        score: Int,
        undosUsed: Int,
        moveHistory: String // comma-separated column drops
    ) = prefs.edit().apply {
        putString("saved_board", boardFlat.joinToString(","))
        putInt("saved_player", currentPlayer)
        putInt("saved_difficulty", difficultyLevel)
        putString("saved_mode", gameMode)
        putLong("saved_elapsed", elapsedSeconds)
        putInt("saved_score", score)
        putInt("saved_undos_used", undosUsed)
        putString("saved_move_history", moveHistory)
        putBoolean("has_saved_game", true)
    }.apply()

    fun loadBoardState(): SavedGameSnapshot? {
        if (!hasSavedGame()) return null
        val boardStr = prefs.getString("saved_board", null) ?: return null
        return SavedGameSnapshot(
            boardFlat = boardStr.split(",").map { it.toInt() }.toIntArray(),
            currentPlayer = prefs.getInt("saved_player", 1),
            difficultyLevel = prefs.getInt("saved_difficulty", 3),
            gameMode = prefs.getString("saved_mode", "VS_AI") ?: "VS_AI",
            elapsedSeconds = prefs.getLong("saved_elapsed", 0L),
            score = prefs.getInt("saved_score", 0),
            undosUsed = prefs.getInt("saved_undos_used", 0),
            moveHistoryStr = prefs.getString("saved_move_history", "") ?: ""
        )
    }

    fun clearSavedGame() = prefs.edit().putBoolean("has_saved_game", false).apply()

    // ── First Launch ──────────────────────────────────────────────────────────
    fun isFirstLaunch(): Boolean = prefs.getBoolean("is_first_launch", true)
    fun markLaunched() = prefs.edit().putBoolean("is_first_launch", false).apply()
}

data class SavedGameSnapshot(
    val boardFlat: IntArray,
    val currentPlayer: Int,
    val difficultyLevel: Int,
    val gameMode: String,
    val elapsedSeconds: Long,
    val score: Int,
    val undosUsed: Int,
    val moveHistoryStr: String
)
