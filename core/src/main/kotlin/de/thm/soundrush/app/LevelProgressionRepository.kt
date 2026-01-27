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
            2 -> total >= 2
            3 -> total >= 6
            4 -> total >= 10
            else -> false
        }
    }

    // Zeigt jetzt den festen Schwellenwert an (z.B. "6"), nicht die Differenz
    fun getRequiredThreshold(levelId: Int): Int {
        return when (levelId) {
            1 -> 0
            2 -> 2
            3 -> 6 // Geändert auf 6
            4 -> 10
            else -> 0
        }
    }
}
