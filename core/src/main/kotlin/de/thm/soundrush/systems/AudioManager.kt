package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import kotlin.math.abs

class AudioManager {
    private lateinit var backingMusic: Music
    private lateinit var melodyMusic: Music

    var isMelodyActive = false
    private var isPlaying = false

    // Wir merken uns die Position manuell, weil Android manchmal spinnt
    private var savedPosition = 0f

    // Cooldown, damit wir nicht zu oft korrigieren (verhindert Stottern im Spiel)
    private var syncCooldown = 0f

    val position: Float
        get() = if (::backingMusic.isInitialized) backingMusic.position else 0f

    fun load(backingPath: String, melodyPath: String) {
        backingMusic = Gdx.audio.newMusic(Gdx.files.internal(backingPath))
        melodyMusic = Gdx.audio.newMusic(Gdx.files.internal(melodyPath))

        backingMusic.isLooping = false
        melodyMusic.isLooping = false

        // Volume-Trick (0.001 statt 0.0), damit Android den Stream nicht killt
        backingMusic.volume = 1.0f
        melodyMusic.volume = 0.001f
    }

    /**
     * START (Level Anfang): Alles auf 0
     */
    fun start() {
        if (!::backingMusic.isInitialized) return

        stop()

        // Explizit alles auf Anfang
        savedPosition = 0f
        backingMusic.position = 0f
        melodyMusic.position = 0f

        backingMusic.volume = 1.0f
        melodyMusic.volume = 0.001f

        backingMusic.play()
        melodyMusic.play()

        isPlaying = true
        syncCooldown = 2.0f // Am Anfang Ruhe geben (Laderuckler ignorieren)
    }

    /**
     * PAUSE: Wir merken uns, wo wir waren!
     */
    fun pause() {
        if (!::backingMusic.isInitialized) return

        if (isPlaying) {
            // 1. Position speichern (Das ist dein "Lesezeichen")
            // Wir nehmen die Position vom Backing, da das der Master ist.
            savedPosition = backingMusic.position

            // 2. Anhalten
            backingMusic.pause()
            melodyMusic.pause()
        }
        isPlaying = false
    }

    /**
     * RESUME: Wir setzen hart an der gemerkten Stelle fort
     */
    fun resume() {
        if (!::backingMusic.isInitialized) return

        // 1. Beide Spuren auf das Lesezeichen setzen
        // Das verhindert, dass eine Spur bei 0 anfängt, weil Android noch lädt.
        backingMusic.position = savedPosition
        melodyMusic.position = savedPosition

        // 2. Starten
        backingMusic.play()
        melodyMusic.play()

        isPlaying = true

        // 3. WICHTIG: Cooldown setzen!
        // Nach einem "Seek" (setPosition) braucht Audio kurz, um sich zu fangen.
        syncCooldown = 1.0f
    }

    fun update(delta: Float) {
        if (!isPlaying) return

        // --- Lautstärke ---
        if (isMelodyActive) {
            if (melodyMusic.volume < 1.0f) melodyMusic.volume = 1.0f
        } else {
            if (melodyMusic.volume > 0.001f) melodyMusic.volume = 0.001f
        }

        // --- Sync-Check (Nur im laufenden Spiel) ---
        if (syncCooldown > 0) {
            syncCooldown -= delta
        } else {
            // Nur prüfen, wenn der Cooldown vorbei ist
            if (backingMusic.isPlaying && melodyMusic.isPlaying) {

                val drift = backingMusic.position - melodyMusic.position

                // Wenn sie mehr als 50ms auseinander sind -> Drift
                // Wir vertrauen hier auf BackingMusic als Master.
                if (abs(drift) > 0.05f) {

                    // Melodie anpassen
                    melodyMusic.position = backingMusic.position

                    // Wieder kurz Ruhe geben, damit es nicht stottert
                    syncCooldown = 1.0f

                    // Debug Info (kannst du später löschen)
                    Gdx.app.log("Audio", "Resync performed. Drift: $drift")
                }
            }
            // Fallback: Melodie neu starten, falls ausgegangen
            else if (backingMusic.isPlaying && !melodyMusic.isPlaying) {
                melodyMusic.play()
                melodyMusic.position = backingMusic.position
                syncCooldown = 1.0f
            }
        }
    }

    fun stop() {
        if (::backingMusic.isInitialized) backingMusic.stop()
        if (::melodyMusic.isInitialized) melodyMusic.stop()
        isPlaying = false
        isMelodyActive = false
        savedPosition = 0f
    }

    fun isSongFinished(): Boolean {
        // Song ist vorbei, wenn wir spielen wollten, aber Backing fertig ist
        // Und wir müssen mind. 2 Sekunden gespielt haben (damit es nicht direkt beim Start feuert)
        return isPlaying && !backingMusic.isPlaying && backingMusic.position > 2.0f
    }

    fun dispose() {
        if (::backingMusic.isInitialized) backingMusic.dispose()
        if (::melodyMusic.isInitialized) melodyMusic.dispose()
    }
}
