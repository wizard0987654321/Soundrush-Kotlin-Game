package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.math.MathUtils

class AudioManager {
    private lateinit var backingMusic: Music
    private lateinit var melodyMusic: Music

    // Status
    var isMelodyActive = false

    // Zeit tracking für den Soft-Start
    private var timeSinceStart = 0f
    private var isPlaying = false

    val position: Float
        get() = if (::backingMusic.isInitialized && backingMusic.isPlaying) backingMusic.position else 0f

    fun load(backingPath: String, melodyPath: String) {
        backingMusic = Gdx.audio.newMusic(Gdx.files.internal(backingPath))
        melodyMusic = Gdx.audio.newMusic(Gdx.files.internal(melodyPath))

        // WICHTIG: Wir laden sie, aber setzen Volume auf 0 (Absolute Stille)
        backingMusic.volume = 0.0f
        melodyMusic.volume = 0.0f

        // Loop aktivieren, falls gewünscht (meistens sicherer)
        backingMusic.isLooping = false
        melodyMusic.isLooping = false
    }

    fun play() {
        // Starten mit Lautstärke 0 -> Verhindert das Start-Ploppen physikalisch!
        backingMusic.volume = 0.0f
        melodyMusic.volume = 0.0f

        backingMusic.play()
        melodyMusic.play()

        isPlaying = true
        timeSinceStart = 0f
    }

    fun update(delta: Float) {
        if (!isPlaying || !backingMusic.isPlaying) return

        timeSinceStart += delta

        // --- 1. SOFT START (Das Maskieren des Ploppens) ---
        // In den ersten 0.5 Sekunden faden wir die Backing Music von 0.0 auf 0.8
        if (timeSinceStart < 0.5f) {
            // Backing einfaden
            backingMusic.volume = MathUtils.lerp(0.0f, 0.8f, timeSinceStart / 0.5f)
            // Melodie bleibt stumm (0.0), um Artefakte zu vermeiden
            melodyMusic.volume = 0.0f
            return
        } else {
            // Sicherstellen, dass Backing auf Standard ist
            if (backingMusic.volume < 0.8f) backingMusic.volume = 0.8f
        }

        // --- 2. DRIFT KORREKTUR (Sync) ---
        if (melodyMusic.isPlaying) {
            val drift = Math.abs(backingMusic.position - melodyMusic.position)
            // Nur korrigieren, wenn der Fehler groß ist (> 50ms), sonst erzeugt das "Seek" selbst ein Knacken
            if (drift > 0.05f) {
                melodyMusic.position = backingMusic.position
            }
        }

        // --- 3. MELODIE REGELUNG (Active Mute) ---

        // ZIEL: 0.8f (An) oder 0.01f (Standby). NIEMALS 0.0f im laufenden Betrieb!
        // Das 0.01f verhindert, dass Android den Kanal schlafen legt (Ursache für In-Game Ploppen).
        val targetVolume = if (isMelodyActive) 0.8f else 0.01f

        // Weicheres Fading (3f statt 10f)
        val fadeSpeed = if (targetVolume > melodyMusic.volume) 5.0f else 3.0f

        val newVolume = MathUtils.lerp(melodyMusic.volume, targetVolume, fadeSpeed * delta)

        // Performance & Anti-Zipper Noise: Nur setzen, wenn Änderung signifikant
        if (Math.abs(melodyMusic.volume - newVolume) > 0.001f) {
            melodyMusic.volume = newVolume
        }
    }
    fun stop() {
        // Prüfen, ob initialisiert, um Crashes zu vermeiden
        if (::backingMusic.isInitialized && backingMusic.isPlaying) {
            backingMusic.stop()
        }
        if (::melodyMusic.isInitialized && melodyMusic.isPlaying) {
            melodyMusic.stop()
        }

        // WICHTIG: Status zurücksetzen
        isPlaying = false
        isMelodyActive = false
        timeSinceStart = 0f
    }
    fun isSongFinished(): Boolean {
        // Der Song ist fertig, wenn wir den "Play"-Knopf gedrückt hatten (isPlaying = true),
        // aber die LibGDX Musik-Datei nicht mehr abspielt (weil sie am Ende angekommen ist).
        return isPlaying && !backingMusic.isPlaying
    }
    fun dispose() {
        if (::backingMusic.isInitialized) backingMusic.dispose()
        if (::melodyMusic.isInitialized) melodyMusic.dispose()
    }
}
