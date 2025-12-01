package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle

class Obstacle(val lane: Int,
               var x: Float,
               var y: Float,
               private val texture: Texture
) {

    private val width = 0.5f
    private val height = 0.5f
    private val speed = 5f

    val bounds = Rectangle(x, y, width, height)
    fun update(delta: Float) {
        // Bewege nach links
        x -= speed * delta

        // Update bounds
        bounds.set(x, y, width, height)
    }
    fun render(batch: SpriteBatch) {  // ← SpriteBatch!
        batch.draw(texture, x, y, width, height)
    }
    fun isOffScreen(): Boolean {
        return x + width < 0  // Komplett links raus
    }
}

