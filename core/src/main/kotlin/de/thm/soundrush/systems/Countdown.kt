package de.thm.soundrush.systems

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.viewport.Viewport
import de.thm.soundrush.utils.Constants

class Countdown {
    private var timeRemaining: Float = Constants.COUNTDOWN_DURATION
    private var isActive: Boolean = true

    private val font = BitmapFont()

    init {
        font.data.setScale(8f)
    }

    val isFinished: Boolean
        get() = !isActive

    fun update(delta: Float) {
        if (!isActive) return

        timeRemaining -= delta

        if (timeRemaining <= 0) {
            isActive = false
        }
    }

    fun render(batch: SpriteBatch, shapeRenderer: ShapeRenderer, viewport: Viewport) {
        if (!isActive) return

        val centerX = viewport.worldWidth / 2f
        val centerY = viewport.worldHeight / 2f

        // Hintergrund abdunkeln
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = Color(0f, 0f, 0f, 0.5f)
        shapeRenderer.rect(0f, 0f, viewport.worldWidth, viewport.worldHeight)
        shapeRenderer.end()

        // Countdown Text
        batch.begin()

        val displayNumber = kotlin.math.ceil(timeRemaining).toInt()
        val text = if (displayNumber > 0) displayNumber.toString() else "GO!"

        // Pulsierender Effekt
        val pulse = 1f + (timeRemaining % 1f) * 0.3f
        font.data.setScale(8f * pulse)

        // Farbe basierend auf Zahl
        font.color = when (displayNumber) {
            3 -> Color.RED
            2 -> Color.YELLOW
            1 -> Color.GREEN
            else -> Color.CYAN
        }

        // Text zentrieren (ungefähr)
        val textWidth = if (text == "GO!") 150f else 50f
        font.draw(batch, text, centerX - textWidth / 2f, centerY + 50f)

        batch.end()

        // Scale zurücksetzen
        font.data.setScale(8f)
    }

    fun dispose() {
        font.dispose()
    }
}
