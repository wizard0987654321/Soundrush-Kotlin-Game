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
    EASY("Easy", 0.75f, "0.75x Geschwindigkeit & Score"),
    MEDIUM("Medium", 1.0f, "1x Geschwindigkeit & Score"),
    HARD("Hard", 1.25f, "1.25x Geschwindigkeit & Score"),
    EXPERT("Expert", 1.5f, "1.5x Geschwindigkeit & Score")
}
