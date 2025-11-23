package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Texture

import com.badlogic.gdx.graphics.g2d.SpriteBatch
import de.thm.soundrush.utils.Constants
class Background (
    private val texture1: Texture,
    private val texture2: Texture,
    private val worldHeight: Float
) {
    private var x1 = 0f
    private var x2 = Constants.WORLD_WIDTH
    private var scrollSpeed = Constants.SCROLL_SPEED
    private var isInitialized = false

    fun initialize(viewportWidth : Float){
        if (!isInitialized){
            x1 = 0f
            x2 = viewportWidth
            isInitialized = true
        }
    }
    fun update(delta: Float, viewportWidth: Float) {
        x1 -= scrollSpeed * delta
        x2 -= scrollSpeed * delta

        if (x1 <= -viewportWidth) {
            x1 = x2 + viewportWidth
        }
        if (x2 <= -viewportWidth) {
            x2 = x1 + viewportWidth
        }
    }

    fun render(batch: SpriteBatch, viewportWidth: Float, worldHeight: Float) {
        batch.draw(texture1, x1, 0f, viewportWidth, worldHeight)
        batch.draw(texture2, x2, 0f, viewportWidth, worldHeight)
    }

    fun setSpeed(speed: Float) {
        scrollSpeed = speed
    }

    fun dispose() {
        texture1.dispose()
        texture2.dispose()
    }
}
