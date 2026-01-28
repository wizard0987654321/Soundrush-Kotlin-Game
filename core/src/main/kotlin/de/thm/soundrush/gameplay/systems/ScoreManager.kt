package de.thm.soundrush.gameplay.systems

import com.badlogic.gdx.Gdx
import de.thm.soundrush.util.Constants
import de.thm.soundrush.util.I18n

class ScoreManager(
    private val scoreMultiplier: Float = 1.0f
) {

    var currentScore: Int = 0
        private set

    var combo: Int = 0
        private set

    var maxCombo: Int = 0
        private set

    var perfectHits: Int = 0
        private set
    var goodHits: Int = 0
        private set
    var okayHits: Int = 0
        private set
    var missedNotes: Int = 0
        private set

    val accuracy: Float
        get() {
            val total = perfectHits + goodHits + okayHits + missedNotes
            if (total == 0) return 100f
            val weighted = (perfectHits * 100f) + (goodHits * 75f) + (okayHits * 50f)
            return weighted / total
        }

    val totalNotes: Int
        get() = perfectHits + goodHits + okayHits + missedNotes

    fun getMedals(): Int {
        return when {
            accuracy >= 95f -> 4  // PLATIN (Entspricht A und höher)
            accuracy >= 85f -> 3  // GOLD (Entspricht B)
            accuracy >= 70f -> 2  // SILBER (Entspricht C)
            accuracy >= 50f -> 1  // BRONZE (Entspricht D)
            else -> 0             // KEINE (Entspricht F)
        }
    }

    // NEU: Medallien-Name als Text
    fun getMedalName(): String {
        return when (getMedals()) {
            4 -> I18n.t("medal.platin")
            3 -> I18n.t("medal.gold")
            2 -> I18n.t("medal.silver")
            1 -> I18n.t("medal.bronze")
            else -> I18n.t("medal.none")
        }
    }

    fun addScore(points: Int, hitType: String = "") {
        currentScore += (points * scoreMultiplier).toInt()
        combo++

        when (hitType) {
            "PERFECT" -> perfectHits++
            "GOOD" -> goodHits++
            "OKAY" -> okayHits++
        }

        if (combo > maxCombo) {
            maxCombo = combo
        }

        if (Constants.DEBUG_LOGS) {
            Gdx.app.log("Score", "+$points points! Total: $currentScore | Combo: ${combo}x")
        }
    }

    fun removeScore(points: Int) {
        currentScore -= (points * scoreMultiplier).toInt()
        combo = 0
        missedNotes++

        if (currentScore < 0) {
            currentScore = 0
        }

        if (Constants.DEBUG_LOGS) {
            Gdx.app.log("Score", "-$points points! Total: $currentScore | COMBO BROKEN!")
        }
    }

    fun reset() {
        currentScore = 0
        combo = 0
        maxCombo = 0
        perfectHits = 0
        goodHits = 0
        okayHits = 0
        missedNotes = 0
    }

    fun getRank(): String {
        val totalNotes = perfectHits + goodHits + okayHits + missedNotes
        if (totalNotes == 0) return "?"

        val acc = accuracy
        val perfectRatio = perfectHits.toFloat() / totalNotes.toFloat()

        // S-Ränge bleiben etwas Besonderes (Full Combo + Perfect Ratio)
        // Aber die Buchstaben-Ränge A-D sind jetzt identisch mit den Medaillen
        return when {
            perfectRatio >= 0.95f && missedNotes == 0 -> "S+"
            perfectRatio >= 0.90f && missedNotes == 0 -> "S"
            acc >= 95f -> "A"
            acc >= 85f -> "B"
            acc >= 70f -> "C"
            acc >= 50f -> "D"
            else -> "F"
        }
    }

    fun saveHighscore(levelId: Int) {
        val prefs = Gdx.app.getPreferences("soundrush_highscores")
        val currentHighscore = prefs.getInteger("level_${levelId}_highscore", 0)
        val medals = getMedals()

        val currentMedals = prefs.getInteger("level_${levelId}_medals", 0)

        if (currentScore > currentHighscore || medals > currentMedals) {
            prefs.putInteger("level_${levelId}_highscore", currentScore)
            prefs.putString("level_${levelId}_rank", getRank())
            prefs.putFloat("level_${levelId}_accuracy", accuracy)

            // NEU: Speichere Medallien
            if (medals > currentMedals) {
                prefs.putInteger("level_${levelId}_medals", medals)
                if (Constants.DEBUG_LOGS) {
                    Gdx.app.log("Score", "NEW MEDALS for Level $levelId: $medals (${getMedalName()})")
                }
            }

            prefs.flush()
            if (Constants.DEBUG_LOGS) {
                Gdx.app.log("Score", "NEW HIGHSCORE for Level $levelId: $currentScore (Rank: ${getRank()})")
            }
        }
    }
}
