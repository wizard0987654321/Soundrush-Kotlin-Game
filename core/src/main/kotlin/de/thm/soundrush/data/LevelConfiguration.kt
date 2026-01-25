package de.thm.soundrush.data

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.math.Rectangle
import de.thm.soundrush.utils.Constants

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

    fun getHighscore(): Int {
        val prefs = Gdx.app.getPreferences("soundrush_highscores")
        return prefs.getInteger("level_${id}_highscore", 0)
    }

    fun getRank(): String {
        val prefs = Gdx.app.getPreferences("soundrush_highscores")
        return prefs.getString("level_${id}_rank", "-")
    }

    // NEU: Medallien für dieses Level laden
    fun getMedals(): Int {
        val prefs = Gdx.app.getPreferences("soundrush_highscores")
        return prefs.getInteger("level_${id}_medals", 0)
    }

    // NEU: Accuracy für dieses Level laden
    fun getAccuracy(): Float {
        val prefs = Gdx.app.getPreferences("soundrush_highscores")
        return prefs.getFloat("level_${id}_accuracy", 0f)
    }

    // NEU: Dynamisches Unlock-System basierend auf Gesamt-Medallien
    fun isUnlocked(): Boolean {
        if (Constants.ADMIN_UNLOCK_ALL_LEVELS) return true
        val totalMedals = getTotalMedals()
        return when (id) {
            1 -> true              // Level 1: Immer freigeschaltet
            2 -> totalMedals >= 2  // Level 2: Benötigt 2 Medallien
            3 -> totalMedals >= 5  // Level 3: Benötigt 5 Medallien
            4 -> totalMedals >= 9  // Level 4: Benötigt 9 Medallien
            else -> false
        }
    }

    // NEU: Berechne Gesamt-Medallien über alle Levels
    private fun getTotalMedals(): Int {
        val prefs = Gdx.app.getPreferences("soundrush_highscores")
        var total = 0
        for (i in 1..4) {
            total += prefs.getInteger("level_${i}_medals", 0)
        }
        return total
    }

    // NEU: Wie viele Medallien fehlen noch?
    fun getMedalsNeeded(): Int {
        if (Constants.ADMIN_UNLOCK_ALL_LEVELS) return 0
        val totalMedals = getTotalMedals()
        return when (id) {
            1 -> 0
            2 -> maxOf(0, 2 - totalMedals)
            3 -> maxOf(0, 5 - totalMedals)
            4 -> maxOf(0, 9 - totalMedals)
            else -> 0
        }
    }
}

object LevelConfiguration {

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

    // NEU: Gesamt-Medallien über alle Levels
    fun getTotalMedals(): Int {
        val prefs = Gdx.app.getPreferences("soundrush_highscores")
        var total = 0
        for (i in 1..4) {
            total += prefs.getInteger("level_${i}_medals", 0)
        }
        return total
    }
}
