package de.thm.soundrush.utils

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

object LevelConfiguration {

    val levels = listOf(
        Level(
            id = 1,
            name = "Neon City",
            difficulty = "Easy",
            stars = 0,
            unlocked = true,
            levelDataPath = "music/levels/level_data.json",
            musicBackPath = "music/levels/tetris_background.ogg",
            musicLeadPath = "music/levels/tetris_melody.ogg",
            cardBackgroundPath = "images/backgrounds/sharedLandscape.png",

            backLayer1Path = "images/backgrounds/sharedLandscape.png",
            backLayer2Path = "images/backgrounds/sharedLandscape.png",

            middleLayer1Path = "images/backgrounds/mountains1.1.png",
            middleLayer2Path = "images/backgrounds/mountains1.2.png",

            frontLayer1Path = "images/backgrounds/cloudsAndDrones1.1.png",
            frontLayer2Path = "images/backgrounds/cloudsAndDrones1.2.png"
        ),
        Level(
            id = 2,
            name = "Crystal Canyon",
            difficulty = "Medium",
            stars = 0,
            unlocked = true,
            levelDataPath = "music/levels/level_data.json",
            musicBackPath = "music/levels/tetris_background.ogg",
            musicLeadPath = "music/levels/tetris_melody.ogg",
            cardBackgroundPath = "images/backgrounds/test_forest_background.png",

            backLayer1Path = "images/backgrounds/test_forest_background.png",
            backLayer2Path = "images/backgrounds/test_forest_background.png",

            middleLayer1Path = "images/backgrounds/mountains1.1.png",
            middleLayer2Path = "images/backgrounds/mountains1.2.png",

            frontLayer1Path = "images/backgrounds/cloudsAndDrones1.1.png",
            frontLayer2Path = "images/backgrounds/cloudsAndDrones1.2.png"
        ),
        // Das muss noch gemacht werden
        Level(
            id = 3,
            name = "Cyber Mountains",
            difficulty = "Hard",
            stars = 0,
            unlocked = false,
            levelDataPath = "music/levels/level_data.json",
            musicBackPath = "music/levels/tetris_background.ogg",
            musicLeadPath = "music/levels/tetris_melody.ogg",
            cardBackgroundPath = "images/backgrounds/test_neon_background.png",

            backLayer1Path = "images/backgrounds/test_neon_background.png",
            backLayer2Path = "images/backgrounds/test_neon_background.png",

            middleLayer1Path = "images/backgrounds/mountains1.1.png",
            middleLayer2Path = "images/backgrounds/mountains1.2.png",

            frontLayer1Path = "images/backgrounds/cloudsAndDrones1.1.png",
            frontLayer2Path = "images/backgrounds/cloudsAndDrones1.2.png"
        ),
        Level(
            id = 4,
            name = "Dark Void",
            difficulty = "Expert",
            stars = 0,
            unlocked = false,
            levelDataPath = "music/levels/level_data.json",
            musicBackPath = "music/levels/tetris_background.ogg",
            musicLeadPath = "music/levels/tetris_melody.ogg",
            cardBackgroundPath = "images/backgrounds/test_neon_background.png",

            backLayer1Path = "images/backgrounds/test_neon_background.png",
            backLayer2Path = "images/backgrounds/test_neon_background.png",

            middleLayer1Path = "images/backgrounds/mountains1.1.png",
            middleLayer2Path = "images/backgrounds/mountains1.2.png",

            frontLayer1Path = "images/backgrounds/cloudsAndDrones1.1.png",
            frontLayer2Path = "images/backgrounds/cloudsAndDrones1.2.png"
        )
    )

    fun getLevelById(id: Int): Level = levels.find { it.id == id }!!
}
