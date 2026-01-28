package de.thm.soundrush.data

import com.badlogic.gdx.graphics.Color

data class GameOptions(
    val levelId: Int,
    val difficulty: Difficulty
)

enum class Difficulty(
    val displayName: String,
    val speedMultiplier: Float,
    val description: String,
    val color : Color
) {
    EASY("Easy", 0.75f, "0.75x Geschwindigkeit & Score",  Color(0.2f, 0.8f, 0.2f, 1f)),
    MEDIUM("Medium", 1.0f, "1x Geschwindigkeit & Score", Color(0.9f, 0.9f, 0.2f, 1f)),
    HARD("Hard", 1.25f, "1.25x Geschwindigkeit & Score",  Color(0.9f, 0.5f, 0.1f, 1f)),
    EXPERT("Expert", 1.5f, "1.5x Geschwindigkeit & Score",  Color(0.9f, 0.2f, 0.2f, 1f))
}
