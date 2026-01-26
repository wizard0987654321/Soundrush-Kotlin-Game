package de.thm.soundrush.data


object LevelCatalog {

    val levels = listOf(
        Level(
            id = 1,
            name = "Neon City",
            difficulty = "Easy",
            stars = 0,
            unlocked = true,

            levelDataPath = "levels/level_1/level_data.json",
            musicBackPath = "levels/level_1/backing.ogg",
            musicLeadPath = "levels/level_1/melody.ogg",

            cardBackgroundPath = "images/backgrounds/test_neon_background.png",

            backLayer1Path = "images/backgrounds/landscape1.png",
            backLayer2Path = "images/backgrounds/landscape1.png",

            middleLayer1Path = "images/backgrounds/area1.1.png",
            middleLayer2Path = "images/backgrounds/area1.2.png",

            frontLayer1Path = "images/backgrounds/sky1.1.png",
            frontLayer2Path = "images/backgrounds/sky1.2.png"
        ),
        Level(
            id = 2,
            name = "Crystal Canyon",
            difficulty = "Medium",
            stars = 0,
            unlocked = false,

            levelDataPath = "levels/level_2/level_data.json",
            musicBackPath = "levels/level_2/backing.ogg",
            musicLeadPath = "levels/level_2/melody.ogg",

            cardBackgroundPath = "images/backgrounds/test_alien_background.png",

            backLayer1Path = "images/backgrounds/landscape2.png",
            backLayer2Path = "images/backgrounds/landscape2.png",

            middleLayer1Path = "images/backgrounds/area2.1.png",
            middleLayer2Path = "images/backgrounds/area2.2.png",

            frontLayer1Path = "images/backgrounds/sky2.1.png",
            frontLayer2Path = "images/backgrounds/sky2.2.png"
        ),
        Level(
            id = 3,
            name = "Cyber Mountains",
            difficulty = "Hard",
            stars = 0,
            unlocked = false,

            levelDataPath = "levels/level_3/level_data.json",
            musicBackPath = "levels/level_3/backing.ogg",
            musicLeadPath = "levels/level_3/melody.ogg",

            cardBackgroundPath = "images/backgrounds/test_neon_background.png",

            backLayer1Path = "images/backgrounds/test_neon_background.png",
            backLayer2Path = "images/backgrounds/test_neon_background.png",

            middleLayer1Path = "images/backgrounds/test_neon_background.png",
            middleLayer2Path = "images/backgrounds/test_neon_background.png",

            frontLayer1Path = "images/backgrounds/test_neon_background.png",
            frontLayer2Path = "images/backgrounds/test_neon_background.png"
        ),
        Level(
            id = 4,
            name = "Dark Void",
            difficulty = "Expert",
            stars = 0,
            unlocked = false,

            levelDataPath = "levels/level_4/level_data.json",
            musicBackPath = "levels/level_4/backing.ogg",
            musicLeadPath = "levels/level_4/melody.ogg",

            cardBackgroundPath = "images/backgrounds/test_neon_background.png",

            backLayer1Path = "images/backgrounds/test_neon_background.png",
            backLayer2Path = "images/backgrounds/test_neon_background.png",

            middleLayer1Path = "images/backgrounds/test_neon_background.png",
            middleLayer2Path = "images/backgrounds/test_neon_background.png",

            frontLayer1Path = "images/backgrounds/test_neon_background.png",
            frontLayer2Path = "images/backgrounds/test_neon_background.png"
        )
    )

    fun getLevelById(id: Int): Level = levels.find { it.id == id }!!


}
