package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx

class ScoreManager {

    // Der aktuelle Score
    var currentScore: Int = 0
        private set  // Nur ScoreManager kann ihn direkt ändern

    // Combo-Zähler
    var combo: Int = 0
        private set

    var maxCombo: Int = 0
        private set

    // Statistiken (optional, für später)
    var perfectHits: Int = 0
        private set
    var goodHits: Int = 0
        private set
    var okayHits: Int = 0
        private set
    var missedNotes: Int = 0
        private set

    /**
     * Füge Punkte hinzu (für getroffene Noten)
     * @param points Die Anzahl der Punkte (z.B. 100 für Perfect, 75 für Good)
     * @param hitType Optional: "PERFECT", "GOOD", "OKAY" für Statistiken
     */
    fun addScore(points: Int, hitType: String = "") {
        currentScore += points
        combo++

        // Statistik tracken
        when (hitType) {
            "PERFECT" -> perfectHits++
            "GOOD" -> goodHits++
            "OKAY" -> okayHits++
        }

        // Max Combo updaten
        if (combo > maxCombo) {
            maxCombo = combo
        }

        Gdx.app.log("Score", "+$points points! Total: $currentScore | Combo: ${combo}x")
    }

    /**
     * Ziehe Punkte ab (für rote Minen)
     * @param points Die Anzahl der abzuziehenden Punkte (z.B. 50)
     */
    fun removeScore(points: Int) {
        currentScore -= points
        combo = 0  // Combo wird unterbrochen!
        missedNotes++

        // Verhindere negativen Score
        if (currentScore < 0) {
            currentScore = 0
        }

        Gdx.app.log("Score", "-$points points! Total: $currentScore | COMBO BROKEN!")
    }

    /**
     * Setze alles zurück (für neues Spiel)
     */
    fun reset() {
        currentScore = 0
        combo = 0
        maxCombo = 0
        perfectHits = 0
        goodHits = 0
        okayHits = 0
        missedNotes = 0
    }

    /**
     * Berechne Rang basierend auf Performance
     */
    fun getRank(): String {
        val totalNotes = perfectHits + goodHits + okayHits + missedNotes
        if (totalNotes == 0) return "?"

        val accuracy = (perfectHits + goodHits + okayHits).toFloat() / totalNotes.toFloat()
        val perfectRatio = perfectHits.toFloat() / totalNotes.toFloat()

        return when {
            perfectRatio >= 0.95f -> "S"  // 95%+ Perfect
            accuracy >= 0.95f -> "A"      // 95%+ Genauigkeit
            accuracy >= 0.85f -> "B"      // 85%+ Genauigkeit
            accuracy >= 0.70f -> "C"      // 70%+ Genauigkeit
            else -> "D"
        }
    }

    /**
     * Speichere Highscore für ein Level
     */
    fun saveHighscore(levelId: Int) {
        val prefs = Gdx.app.getPreferences("soundrush_highscores")
        val currentHighscore = prefs.getInteger("level_${levelId}_highscore", 0)

        if (currentScore > currentHighscore) {
            prefs.putInteger("level_${levelId}_highscore", currentScore)
            prefs.putString("level_${levelId}_rank", getRank())
            prefs.flush()
            Gdx.app.log("Score", "NEW HIGHSCORE for Level $levelId: $currentScore (Rank: ${getRank()})")
        }
    }
}
