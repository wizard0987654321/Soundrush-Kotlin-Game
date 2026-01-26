package de.thm.soundrush.gameplay.effects

import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.math.MathUtils
import de.thm.soundrush.util.Constants

class ScreenShake {
    private var duration: Float = 0f
    private var intensity: Float = 0f
    private var originalX: Float = 0f
    private var originalY: Float = 0f
    private var isShaking: Boolean = false

    fun shake(intensity: Float = Constants.SHAKE_INTENSITY, duration: Float = Constants.SHAKE_DURATION) {
        this.intensity = intensity
        this.duration = duration
        this.isShaking = true
    }

    fun update(delta: Float, camera: OrthographicCamera) {
        if (!isShaking) return

        if (duration > 0) {
            duration -= delta

            // Zufällige Verschiebung
            val shakeX = MathUtils.random(-intensity, intensity)
            val shakeY = MathUtils.random(-intensity, intensity)

            // Intensität nimmt ab
            val progress = duration / Constants.SHAKE_DURATION
            camera.position.x += shakeX * progress
            camera.position.y += shakeY * progress
        } else {
            isShaking = false
        }
    }
}
