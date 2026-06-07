package com.example.connectmind.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_records")
data class MatchRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochMs: Long,
    val difficultyLevel: Int,
    val gameMode: String, // "VS_AI" or "VS_PLAYER"
    val outcome: String,  // "WIN", "LOSE", "DRAW"
    val score: Int,
    val durationSeconds: Long,
    val moveCount: Int,
    val undosUsed: Int
)
