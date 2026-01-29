package de.thm.soundrush.data

import com.badlogic.gdx.Gdx
import de.thm.soundrush.app.PreferencesManager

object LevelProgressRepository {

    private fun prefs() = Gdx.app.getPreferences("soundrush_highscores")

    fun getHighscore(levelId: Int): Int =
        prefs().getInteger("level_${levelId}_highscore", 0)

    fun getRank(levelId: Int): String =
        prefs().getString("level_${levelId}_rank", "-")

    fun getMedals(levelId: Int): Int =
        prefs().getInteger("level_${levelId}_medals", 0)

    fun getAccuracy(levelId: Int): Float =
        prefs().getFloat("level_${levelId}_accuracy", 0f)

    fun getTotalMedals(): Int {
        var total = 0
        // Erhöht auf 10, falls du mal mehr Level hinzufügst
        for (i in 1..10) total += getMedals(i)
        return total
    }

    fun isUnlocked(levelId: Int): Boolean {
        if (PreferencesManager.adminMode) return true

        val total = getTotalMedals()
        return when (levelId) {
            1 -> true
            2 -> total >= 2  // 2 Medaillen (z.B. Silber + Bronze vom ersten Level)
            3 -> total >= 5  // 5 Medaillen (z.B. Level 1 + 2 mit guter Performance)
            4 -> total >= 9  // 9 Medaillen (braucht sehr gute Performance)
            else -> false
        }
    }

    // Zeigt jetzt den festen Schwellenwert an
    fun getRequiredThreshold(levelId: Int): Int {
        return when (levelId) {
            1 -> 0
            2 -> 2
            3 -> 5
            4 -> 9
            else -> 0
        }
    }
}
