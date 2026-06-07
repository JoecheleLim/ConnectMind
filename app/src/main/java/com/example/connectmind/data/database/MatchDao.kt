package com.example.connectmind.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Insert
    suspend fun insertMatch(record: MatchRecord)

    @Query("SELECT * FROM match_records ORDER BY dateEpochMs DESC")
    fun getAllMatches(): Flow<List<MatchRecord>>

    @Query("SELECT COUNT(*) FROM match_records WHERE outcome = 'WIN'")
    suspend fun totalWins(): Int

    @Query("SELECT COUNT(*) FROM match_records WHERE outcome = 'LOSE'")
    suspend fun totalLosses(): Int

    @Query("SELECT COUNT(*) FROM match_records WHERE outcome = 'DRAW'")
    suspend fun totalDraws(): Int

    @Query("SELECT COUNT(*) FROM match_records")
    suspend fun totalGames(): Int

    @Query("SELECT MIN(durationSeconds) FROM match_records WHERE outcome = 'WIN'")
    suspend fun fastestWinSeconds(): Long?

    @Query("SELECT COUNT(*) FROM match_records WHERE difficultyLevel = :level AND outcome = 'WIN'")
    suspend fun winsForDifficulty(level: Int): Int

    @Query("SELECT COUNT(*) FROM match_records WHERE difficultyLevel = :level")
    suspend fun gamesForDifficulty(level: Int): Int

    @Query("DELETE FROM match_records")
    suspend fun deleteAll()
}
