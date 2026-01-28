package de.thm.soundrush.data

import com.badlogic.gdx.graphics.Color

data class GameOptions(
    val levelId: Int,
    val difficulty: Difficulty
)

enum class Difficulty(
    val displayNameKey: String,
    val speedMultiplier: Float,
    val descriptionKey: String,
    val color : Color
) {
    EASY("difficulty.easy", 0.75f, "difficulty.desc.easy",  Color(0.2f, 0.8f, 0.2f, 1f)),
    MEDIUM("difficulty.medium", 1.0f, "difficulty.desc.medium", Color(0.9f, 0.9f, 0.2f, 1f)),
    HARD("difficulty.hard", 1.25f, "difficulty.desc.hard",  Color(0.9f, 0.5f, 0.1f, 1f)),
    EXPERT("difficulty.expert", 1.5f, "difficulty.desc.expert",  Color(0.9f, 0.2f, 0.2f, 1f))
}
