package de.thm.soundrush.data

import com.badlogic.gdx.math.Rectangle

data class Level(
    val id: Int,
    val name: String,
    val difficulty: String,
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
    val frontLayer2Path: String
) {
    val bounds: Rectangle = Rectangle()
}
