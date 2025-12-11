package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import kotlin.math.abs

class AudioManager {
    private lateinit var backingMusic: Music
    private lateinit var melodyMusic: Music

    // Status von außen steuerbar
    var isMelodyActive = false

    // Interner Status
    private var isPlaying = false

    // Gibt die aktuelle Zeit zurück (für Spiellogik)
    val position: Float
        get() = if (::backingMusic.isInitialized) backingMusic.position else 0f

    fun load(backingPath: String, melodyPath: String) {
        backingMusic = Gdx.audio.newMusic(Gdx.files.internal(backingPath))
        melodyMusic = Gdx.audio.newMusic(Gdx.files.internal(melodyPath))

        // Beide Spuren laden, aber Loop aus
        backingMusic.isLooping = false
        melodyMusic.isLooping = false

        // Initiale Lautstärke
        backingMusic.volume = 1.0f // Backing immer voll da
        melodyMusic.volume = 0.0f  // Melodie startet stumm
    }

    fun play() {
        if (!::backingMusic.isInitialized) return

        backingMusic.play()
        melodyMusic.play()

        isPlaying = true
    }

    fun update(delta: Float) {
        if (!isPlaying) return

        // 1. HARD SWITCH LAUTSTÄRKE
        // Kein Fading, kein Lerp. Einfach An oder Aus.
        // Das reagiert sofort und macht keine Rechenfehler.
        if (isMelodyActive) {
            if (melodyMusic.volume != 1.0f) melodyMusic.volume = 1.0f
        } else {
            if (melodyMusic.volume != 0.0f) melodyMusic.volume = 0.0f
        }

        // 2. NOTFALL SYNC
        // Wir prüfen nur, ob die Spuren extrem auseinanderlaufen (> 0.1s).
        // Kleine Abweichungen ignorieren wir, weil "seek" (position setzen) teuer ist.
        if (backingMusic.isPlaying && melodyMusic.isPlaying) {
            val drift = abs(backingMusic.position - melodyMusic.position)
            if (drift > 0.1f) {
                melodyMusic.position = backingMusic.position
            }
        }
        // Fallback: Falls Melodie stehen geblieben ist
        else if (backingMusic.isPlaying && !melodyMusic.isPlaying) {
            melodyMusic.play()
            melodyMusic.position = backingMusic.position
        }
    }

    fun pause() {
        if (::backingMusic.isInitialized && backingMusic.isPlaying) backingMusic.pause()
        if (::melodyMusic.isInitialized && melodyMusic.isPlaying) melodyMusic.pause()
    }

    fun resume() {
        if (!::backingMusic.isInitialized) return

        // Beide starten
        backingMusic.play()
        melodyMusic.play()

        // Einmalig hart synchronisieren beim Fortsetzen
        melodyMusic.position = backingMusic.position
    }

    fun stop() {
        if (::backingMusic.isInitialized) backingMusic.stop()
        if (::melodyMusic.isInitialized) melodyMusic.stop()
        isPlaying = false
        isMelodyActive = false
    }

    fun isSongFinished(): Boolean {
        // Wenn wir spielen wollten, aber Backing fertig ist -> Ende
        return isPlaying && !backingMusic.isPlaying && backingMusic.position > 1.0f
    }

    fun dispose() {
        if (::backingMusic.isInitialized) backingMusic.dispose()
        if (::melodyMusic.isInitialized) melodyMusic.dispose()
    }
}
