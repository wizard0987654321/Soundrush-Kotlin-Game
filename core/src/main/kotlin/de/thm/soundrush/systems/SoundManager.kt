package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Sound

class SoundManager {

    private var soundsEnabled = true
    private var volume = 0.7f

    private lateinit var shootSound: Sound
    private lateinit var hitSound: Sound
    private lateinit var clickSound: Sound  // NEU!

    fun load() {
        try {
            shootSound = Gdx.audio.newSound(Gdx.files.internal("sounds/shoot.mp3"))
            hitSound = Gdx.audio.newSound(Gdx.files.internal("sounds/hit.mp3"))
            clickSound = Gdx.audio.newSound(Gdx.files.internal("sounds/click.mp3"))  // NEU!
            Gdx.app.log("SoundManager", "Sounds loaded!")
        } catch (e: Exception) {
            Gdx.app.error("SoundManager", "Error loading sounds: ${e.message}")
        }
    }

    fun playShoot() {
        if (soundsEnabled && ::shootSound.isInitialized) {
            shootSound.play(volume)
        }
    }

    fun playHit() {
        if (soundsEnabled && ::hitSound.isInitialized) {
            hitSound.play(volume)
        }
    }

    fun playClick() {  // NEU!
        if (soundsEnabled && ::clickSound.isInitialized) {
            clickSound.play(volume)
        }
    }

    fun setVolume(newVolume: Float) {
        volume = newVolume.coerceIn(0f, 1f)
    }

    fun setSoundsEnabled(enabled: Boolean) {
        soundsEnabled = enabled
    }

    fun dispose() {
        if (::shootSound.isInitialized) shootSound.dispose()
        if (::hitSound.isInitialized) hitSound.dispose()
        if (::clickSound.isInitialized) clickSound.dispose()  // NEU!
    }
}
