package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import kotlin.math.abs

class AudioManager {
    private lateinit var backingMusic: Music
    private lateinit var melodyMusic: Music

    private var isPlaying = false
    private var syncCooldown = 0f
    private var savedPosition = 0f

    var isMelodyActive = false

    val position: Float
        get() = if (::backingMusic.isInitialized && backingMusic.isPlaying) backingMusic.position else savedPosition

    fun load(backingPath: String, melodyPath: String) {
        backingMusic = Gdx.audio.newMusic(Gdx.files.internal(backingPath))
        melodyMusic = Gdx.audio.newMusic(Gdx.files.internal(melodyPath))

        backingMusic.isLooping = false
        melodyMusic.isLooping = false

        backingMusic.volume = 0f
        melodyMusic.volume = 0f
    }

    fun play() {
        if (!::backingMusic.isInitialized) return

        backingMusic.volume = 0f
        melodyMusic.volume = 0f

        backingMusic.play()
        melodyMusic.play()

        isPlaying = true
        syncCooldown = 0.5f
    }

    fun pause() {
        if (!::backingMusic.isInitialized) return

        if (isPlaying) {
            savedPosition = backingMusic.position
            backingMusic.pause()
            melodyMusic.pause()
        }
        isPlaying = false
    }

    fun resume() {
        if (!::backingMusic.isInitialized) return

        // Beide Tracks auf die gespeicherte Position setzen
        backingMusic.position = savedPosition
        melodyMusic.position = savedPosition

        backingMusic.play()
        melodyMusic.play()

        isPlaying = true
        // KEIN syncCooldown Reset - Volumes bleiben wo sie waren
    }

    fun update(delta: Float) {
        if (!isPlaying || !backingMusic.isPlaying) return

        // Soft-Start
        if (syncCooldown > 0f) {
            syncCooldown -= delta
            val fadeProgress = 1f - (syncCooldown / 0.5f)
            backingMusic.volume = (fadeProgress * 0.8f).coerceIn(0f, 0.8f)
            melodyMusic.volume = 0f
            return
        }

        backingMusic.volume = 0.8f

        val targetMelodyVolume = if (isMelodyActive) 0.8f else 0.01f
        val currentVolume = melodyMusic.volume
        val fadeSpeed = if (targetMelodyVolume > currentVolume) 8f else 4f
        val newVolume = currentVolume + (targetMelodyVolume - currentVolume) * fadeSpeed * delta
        melodyMusic.volume = newVolume.coerceIn(0.01f, 0.8f)

        // Sync
        if (backingMusic.isPlaying && melodyMusic.isPlaying) {
            val drift = abs(backingMusic.position - melodyMusic.position)
            if (drift > 0.05f) {
                melodyMusic.position = backingMusic.position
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
        return isPlaying && !backingMusic.isPlaying
    }

    fun dispose() {
        if (::backingMusic.isInitialized) backingMusic.dispose()
        if (::melodyMusic.isInitialized) melodyMusic.dispose()
    }
}
