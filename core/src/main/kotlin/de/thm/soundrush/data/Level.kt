package de.thm.soundrush.data

import com.badlogic.gdx.math.Rectangle

data class Level(
    val id: Int,
    val nameKey: String,
    val difficultyKey: String,
    val stars: Int,
    val unlocked: Boolean,

    val levelDataPath: String,
    val musicBackPath: String,
    val musicLeadPath: String,

    val cardBackgroundPath: String,

    val backLayer1Path: String,
    val backLayer2Path: String,

    val middleLayer1Path: String,
    val middleLayer2Path: String,

    val frontLayer1Path: String,
    val frontLayer2Path: String,

    // Audio settings (per-level customization)
    val spotlightVolume: Float = 0.9f,  // Default spotlight instrument volume
    val backgroundVolume: Float = 0.2f,  // Default background music volume
    val musicStartDelay: Float = 0.0f  // Delay before music starts (in seconds, 0 = no delay)
) {
    val bounds: Rectangle = Rectangle()
}
