package com.example.connectmind.data.models

data class DailyRewardState(
    val currentStreak: Int = 0,
    val lastClaimDateEpochDay: Long = -1L,
    val undoBalance: Int = 3,
    val totalUndosEarned: Int = 0
) {
    companion object {
        /** Undos given per streak day (day index 0..6, then resets) */
        fun undosForStreakDay(dayIndex: Int): Int = when (dayIndex % 7) {
            0, 1, 2 -> 1
            3, 4 -> 2
            5 -> 3
            6 -> 5
            else -> 1
        }
    }
}
