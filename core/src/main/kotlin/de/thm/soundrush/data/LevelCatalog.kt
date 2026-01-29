package de.thm.soundrush.data


object LevelCatalog {

    val levels = listOf(
        Level(
            id = 1,
            nameKey = "level.name.1",
            difficultyKey = "level.difficulty.easy",
            stars = 0,
            unlocked = true,

            levelDataPath = "levels/level_1/level_data.json",
            musicBackPath = "levels/level_1/backing.ogg",
            musicLeadPath = "levels/level_1/melody.ogg",

            cardBackgroundPath = "images/backgrounds/levelPic1.png",

            backLayer1Path = "images/backgrounds/landscape1.png",
            backLayer2Path = "images/backgrounds/landscape1.png",

            middleLayer1Path = "images/backgrounds/area1.1.png",
            middleLayer2Path = "images/backgrounds/area1.2.png",

            frontLayer1Path = "images/backgrounds/sky1.1.png",
            frontLayer2Path = "images/backgrounds/sky1.2.png",
                // Custom audio mix: Background louder than default, 6s delay
            spotlightVolume = 0.9f,
            backgroundVolume = 0.9f,  // Increased from default 0.2f
            musicStartDelay = 3.5f, // 3s countdown + 3s note spawn delay

        ),
        Level(
            id = 2,
            nameKey = "level.name.2",
            difficultyKey = "level.difficulty.medium",
            stars = 0,
            unlocked = false,

            levelDataPath = "levels/level_2/level_data.json",
            musicBackPath = "levels/level_2/backing.ogg",
            musicLeadPath = "levels/level_2/melody.ogg",

            cardBackgroundPath = "images/backgrounds/levelPic2.png",

            backLayer1Path = "images/backgrounds/landscape2.png",
            backLayer2Path = "images/backgrounds/landscape2.png",

            middleLayer1Path = "images/backgrounds/area2.1.png",
            middleLayer2Path = "images/backgrounds/area2.2.png",

            frontLayer1Path = "images/backgrounds/sky2.1.png",
            frontLayer2Path = "images/backgrounds/sky2.2.png",
            spotlightVolume = 0.9f,
            backgroundVolume = 0.9f,  // Increased from default 0.2f
            musicStartDelay = 3.5f  // 3s countdown + 3s note spawn delay
        ),
        Level(
            id = 3,
            nameKey = "level.name.3",
            difficultyKey = "level.difficulty.hard",
            stars = 0,
            unlocked = false,

            levelDataPath = "levels/level_3/level_data.json",
            musicBackPath = "levels/level_3/backing.ogg",
            musicLeadPath = "levels/level_3/melody.ogg",

            cardBackgroundPath = "images/backgrounds/levelPic3.png",

            backLayer1Path = "images/backgrounds/landscape3.png",
            backLayer2Path = "images/backgrounds/landscape3.png",

            middleLayer1Path = "images/backgrounds/area3.1.png",
            middleLayer2Path = "images/backgrounds/area3.2.png",

            frontLayer1Path = "images/backgrounds/sky3.1.png",
            frontLayer2Path = "images/backgrounds/sky3.2.png",


        ),
        Level(
            id = 4,
            nameKey = "level.name.4",
            difficultyKey = "level.difficulty.expert",
            stars = 0,
            unlocked = false,

            levelDataPath = "levels/level_4/level_data.json",
            musicBackPath = "levels/level_4/backing.ogg",
            musicLeadPath = "levels/level_4/melody.ogg",

            cardBackgroundPath = "images/backgrounds/levelPic4.png",

            backLayer1Path = "images/backgrounds/landscape4.png",
            backLayer2Path = "images/backgrounds/landscape4.png",

            middleLayer1Path = "images/backgrounds/area4.1.png",
            middleLayer2Path = "images/backgrounds/area4.2.png",

            frontLayer1Path = "images/backgrounds/sky4.1.png",
            frontLayer2Path = "images/backgrounds/sky4.2.png",

        )
    )

    fun getLevelById(id: Int): Level = levels.find { it.id == id }!!


}
