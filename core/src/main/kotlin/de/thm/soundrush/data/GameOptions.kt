package de.thm.soundrush.data

data class GameOptions(
    val levelId: Int,
    val difficulty: Difficulty
)

enum class Difficulty(
    val displayName: String,
    val speedMultiplier: Float,
    val description: String
) {
    EASY("Easy", 1.0f, "Normale Geschwindigkeit"),
    MEDIUM("Medium", 1.5f, "1.5x Geschwindigkeit & Score"),
    HARD("Hard", 2.0f, "2x Geschwindigkeit & Score"),
    EXPERT("Expert", 2.5f, "2.5x Geschwindigkeit & Score")
}
