package com.example.connectmind.data.models

enum class Difficulty(
    val level: Int,
    val label: String,
    val description: String,
    val multiplier: Float,
    val aiDepth: Int
) {
    BEGINNER(1, "Beginner", "Completely random moves. Great for learning!", 0.5f, 0),
    EASY(2, "Easy", "Occasionally blocks your threats.", 1.0f, 1),
    MEDIUM(3, "Medium", "Blocks and attacks. A fair challenge.", 1.5f, 2),
    HARD(4, "Hard", "Strategic planning with Minimax AI.", 2.0f, 5),
    EXPERT(5, "Expert", "Deep calculation. Near-perfect play.", 3.0f, 7);

    companion object {
        fun fromLevel(level: Int): Difficulty = entries.firstOrNull { it.level == level } ?: MEDIUM
    }
}
