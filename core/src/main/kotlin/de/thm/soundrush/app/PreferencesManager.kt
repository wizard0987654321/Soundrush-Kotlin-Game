package de.thm.soundrush.app

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Preferences
import java.util.Locale

/**
 * Verwaltet alle gespeicherten Daten (Highscores, Settings)
 */
object PreferencesManager {

    private const val PREFS_NAME = "soundrush_data"

    private val prefs: Preferences by lazy {
        Gdx.app.getPreferences(PREFS_NAME)
    }

    // === HIGHSCORES ===

    fun getHighscore(levelId: Int): Int {
        return prefs.getInteger("level_${levelId}_highscore", 0)
    }

    fun saveHighscore(levelId: Int, score: Int): Boolean {
        val current = getHighscore(levelId)
        if (score > current) {
            prefs.putInteger("level_${levelId}_highscore", score)
            prefs.flush()
            return true // Neuer Rekord!
        }
        return false
    }

    fun getRank(levelId: Int): String {
        return prefs.getString("level_${levelId}_rank", "-")
    }

    fun saveRank(levelId: Int, rank: String) {
        prefs.putString("level_${levelId}_rank", rank)
        prefs.flush()
    }

    fun getAccuracy(levelId: Int): Float {
        return prefs.getFloat("level_${levelId}_accuracy", 0f)
    }

    fun saveAccuracy(levelId: Int, accuracy: Float) {
        prefs.putFloat("level_${levelId}_accuracy", accuracy)
        prefs.flush()
    }

    // === SETTINGS ===

    var musicVolume: Float
        get() = prefs.getFloat("music_volume", 0.7f)
        set(value) {
            prefs.putFloat("music_volume", value.coerceIn(0f, 1f))
            prefs.flush()
        }

    var sfxVolume: Float
        get() = prefs.getFloat("sfx_volume", 1.0f)
        set(value) {
            prefs.putFloat("sfx_volume", value.coerceIn(0f, 1f))
            prefs.flush()
        }

    var masterVolume: Float
        get() = prefs.getFloat("master_volume", 1.0f)
        set(value) {
            prefs.putFloat("master_volume", value.coerceIn(0f, 1f))
            prefs.flush()
        }

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration", true)
        set(value) {
            prefs.putBoolean("vibration", value)
            prefs.flush()
        }

    var adminMode: Boolean
        get() = prefs.getBoolean("admin_mode", false)
        set(value) {
            prefs.putBoolean("admin_mode", value)
            prefs.flush()
        }

    var languageCode: String
        get() = prefs.getString("language_code", "system")
        set(value) {
            prefs.putString("language_code", value)
            prefs.flush()
        }

    // === PROGRESS ===

    fun isLevelUnlocked(levelId: Int): Boolean {
        if (levelId == 1) return true // Erstes Level immer offen
        return prefs.getBoolean("level_${levelId}_unlocked", false)
    }

    fun unlockLevel(levelId: Int) {
        prefs.putBoolean("level_${levelId}_unlocked", true)
        prefs.flush()
    }

    fun getPreferredLocale(): Locale {
        return when (languageCode.lowercase()) {
            "de" -> Locale.GERMAN
            "en" -> Locale.ENGLISH
            else -> Locale.getDefault()
        }
    }

    // === DEBUG ===

    fun clearAll() {
        prefs.clear()
        prefs.flush()
    }
}
