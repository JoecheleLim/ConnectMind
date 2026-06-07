package com.example.connectmind.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.connectmind.data.GamePreferences
import com.example.connectmind.data.database.ConnectMindDatabase
import com.example.connectmind.data.database.MatchRecord
import com.example.connectmind.data.models.AppSettings
import com.example.connectmind.data.models.DailyRewardState
import com.example.connectmind.data.models.Difficulty
import com.example.connectmind.ui.theme.AppThemeType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class StatsSnapshot(
    val totalGames: Int = 0,
    val totalWins: Int = 0,
    val totalLosses: Int = 0,
    val totalDraws: Int = 0,
    val fastestWinSec: Long? = null,
    val winsByDifficulty: Map<Int, Int> = emptyMap(),
    val gamesByDifficulty: Map<Int, Int> = emptyMap()
)

data class DailyStats(
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val undosUsed: Int = 0
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = GamePreferences(application)
    private val db = ConnectMindDatabase.getDatabase(application)
    private val dao = db.matchDao()

    private val _settings = MutableStateFlow(prefs.loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _dailyReward = MutableStateFlow(prefs.loadDailyReward())
    val dailyReward: StateFlow<DailyRewardState> = _dailyReward.asStateFlow()

    private val _showDailyRewardDialog = MutableStateFlow(false)
    val showDailyRewardDialog: StateFlow<Boolean> = _showDailyRewardDialog.asStateFlow()

    private val _pendingRewardUndos = MutableStateFlow(0)
    val pendingRewardUndos: StateFlow<Int> = _pendingRewardUndos.asStateFlow()

    private val _stats = MutableStateFlow(StatsSnapshot())
    val stats: StateFlow<StatsSnapshot> = _stats.asStateFlow()

    private val _calendarHistory = MutableStateFlow<Map<LocalDate, DailyStats>>(emptyMap())
    val calendarHistory: StateFlow<Map<LocalDate, DailyStats>> = _calendarHistory.asStateFlow()

    private val _hasSavedGame = MutableStateFlow(prefs.hasSavedGame())
    val hasSavedGame: StateFlow<Boolean> = _hasSavedGame.asStateFlow()

    private val _isFirstLaunch = MutableStateFlow(prefs.isFirstLaunch())
    val isFirstLaunch: StateFlow<Boolean> = _isFirstLaunch.asStateFlow()

    init {
        if (!prefs.isFirstLaunch()) {
            checkDailyReward()
        }
        loadStats()
        loadCalendarHistory()
    }

    private fun checkDailyReward() {
        val state = _dailyReward.value
        val todayEpoch = LocalDate.now().toEpochDay()
        when {
            state.lastClaimDateEpochDay == todayEpoch -> { /* already claimed today */ }
            state.lastClaimDateEpochDay == todayEpoch - 1 -> {
                // Continue streak
                val newStreak = state.currentStreak + 1
                val undos = DailyRewardState.undosForStreakDay(newStreak - 1)
                val newState = state.copy(
                    currentStreak = newStreak,
                    lastClaimDateEpochDay = todayEpoch,
                    undoBalance = state.undoBalance + undos,
                    totalUndosEarned = state.totalUndosEarned + undos
                )
                _pendingRewardUndos.value = undos
                _dailyReward.value = newState
                prefs.saveDailyReward(newState)
                _showDailyRewardDialog.value = true
            }
            else -> {
                // Missed a day or first time — reset streak
                val undos = DailyRewardState.undosForStreakDay(0)
                val newState = state.copy(
                    currentStreak = 1,
                    lastClaimDateEpochDay = todayEpoch,
                    undoBalance = state.undoBalance + undos,
                    totalUndosEarned = state.totalUndosEarned + undos
                )
                _pendingRewardUndos.value = undos
                _dailyReward.value = newState
                prefs.saveDailyReward(newState)
                _showDailyRewardDialog.value = true
            }
        }
    }

    fun dismissDailyRewardDialog() { _showDailyRewardDialog.value = false }

    fun consumeUndo(): Boolean {
        val current = _dailyReward.value
        if (current.undoBalance <= 0) return false
        val newState = current.copy(undoBalance = current.undoBalance - 1)
        _dailyReward.value = newState
        prefs.saveDailyReward(newState)
        return true
    }

    fun updateTheme(theme: AppThemeType) {
        val newSettings = _settings.value.copy(theme = theme)
        _settings.value = newSettings
        prefs.saveSettings(newSettings)
    }

    fun updateDifficulty(difficulty: Difficulty) {
        val newSettings = _settings.value.copy(difficulty = difficulty)
        _settings.value = newSettings
        prefs.saveSettings(newSettings)
    }

    fun updateSettings(settings: AppSettings) {
        _settings.value = settings
        prefs.saveSettings(settings)
    }

    fun recordMatch(record: MatchRecord) {
        viewModelScope.launch {
            dao.insertMatch(record)
            loadStats()
            loadCalendarHistory()
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            val wins = dao.totalWins()
            val losses = dao.totalLosses()
            val draws = dao.totalDraws()
            val total = dao.totalGames()
            val fastest = dao.fastestWinSeconds()
            val winsByDiff = Difficulty.entries.associate { it.level to dao.winsForDifficulty(it.level) }
            val gamesByDiff = Difficulty.entries.associate { it.level to dao.gamesForDifficulty(it.level) }
            _stats.value = StatsSnapshot(total, wins, losses, draws, fastest, winsByDiff, gamesByDiff)
        }
    }

    private fun loadCalendarHistory() {
        viewModelScope.launch {
            dao.getAllMatches().collect { records ->
                val grouped = records.groupBy { 
                    java.time.Instant.ofEpochMilli(it.dateEpochMs)
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate()
                }
                
                val history = grouped.mapValues { (_, dayRecords) ->
                    DailyStats(
                        gamesPlayed = dayRecords.size,
                        wins = dayRecords.count { it.outcome == "WIN" },
                        undosUsed = dayRecords.sumOf { it.undosUsed }
                    )
                }
                _calendarHistory.value = history
            }
        }
    }

    fun markTutorialSeen() {
        _isFirstLaunch.value = false
        prefs.markLaunched()
        checkDailyReward()
    }

    fun refreshSavedGameStatus() {
        _hasSavedGame.value = prefs.hasSavedGame()
    }

    fun clearSavedGame() {
        prefs.clearSavedGame()
        _hasSavedGame.value = false
    }
}
