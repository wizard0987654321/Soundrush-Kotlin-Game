package de.thm.soundrush.data

import com.badlogic.gdx.Gdx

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
        for (i in 1..4) total += getMedals(i)
        return total
    }

    fun isUnlocked(levelId: Int): Boolean {
        val total = getTotalMedals()
        return when (levelId) {
            1 -> true
            2 -> total >= 2
            3 -> total >= 5
            4 -> total >= 9
            else -> false
        }
    }

    fun getMedalsNeeded(levelId: Int): Int {
        val total = getTotalMedals()
        return when (levelId) {
            1 -> 0
            2 -> maxOf(0, 2 - total)
            3 -> maxOf(0, 5 - total)
            4 -> maxOf(0, 9 - total)
            else -> 0
        }
    }
}
