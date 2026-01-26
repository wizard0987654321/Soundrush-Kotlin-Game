package de.thm.soundrush.gameplay.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer

class MuzzleFlash(
    private val x: Float,
    private val y: Float,
    private val lane: Int
) {
    private var lifetime: Float = 0f
    private val maxLifetime: Float = 0.08f

    val isFinished: Boolean
        get() = lifetime >= maxLifetime

    fun update(delta: Float) {
        lifetime += delta
    }

    fun render(shapeRenderer: ShapeRenderer) {
        if (isFinished) return

        val progress = lifetime / maxLifetime
        val alpha = 1f - progress
        val size = 0.3f + progress * 0.3f

        // Flash Farbe basierend auf Lane
        val color = if (lane == 1) Color.CYAN else Color.MAGENTA

        // Heller Kern
        shapeRenderer.color = Color(1f, 1f, 1f, alpha)
        shapeRenderer.circle(x, y, size * 0.5f)

        // Farbiger Glow
        shapeRenderer.color = Color(color.r, color.g, color.b, alpha * 0.7f)
        shapeRenderer.circle(x, y, size)
    }
}
