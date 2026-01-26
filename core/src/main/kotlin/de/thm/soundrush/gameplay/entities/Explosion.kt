package de.thm.soundrush.gameplay.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer

class Explosion(
    private val x: Float,
    private val y: Float,
    private val color: Color,
    private val hitQuality: String
) {
    private var lifetime: Float = 0f
    private val maxLifetime: Float = 0.4f

    val isFinished: Boolean
        get() = lifetime >= maxLifetime

    fun update(delta: Float) {
        lifetime += delta
    }

    fun render(shapeRenderer: ShapeRenderer) {
        if (isFinished) return

        val progress = lifetime / maxLifetime
        val alpha = 1f - progress

        // Ring expandiert
        val ringRadius = 0.3f + progress * 1.5f
        val ringThickness = 0.15f * (1f - progress)

        shapeRenderer.color = Color(color.r, color.g, color.b, alpha * 0.8f)

        // Äußerer Ring
        drawRing(shapeRenderer, x, y, ringRadius, ringThickness)

        // Innerer Blitz
        if (progress < 0.3f) {
            val flashAlpha = 1f - (progress / 0.3f)
            shapeRenderer.color = Color(1f, 1f, 1f, flashAlpha)
            shapeRenderer.circle(x, y, 0.4f * (1f - progress * 2f))
        }

        // Partikel
        renderParticles(shapeRenderer, progress, alpha)
    }

    private fun drawRing(shapeRenderer: ShapeRenderer, cx: Float, cy: Float, radius: Float, thickness: Float) {
        val segments = 20
        for (i in 0 until segments) {
            val angle1 = (i.toFloat() / segments) * 360f * (Math.PI.toFloat() / 180f)
            val angle2 = ((i + 1).toFloat() / segments) * 360f * (Math.PI.toFloat() / 180f)

            val x1 = cx + kotlin.math.cos(angle1) * radius
            val y1 = cy + kotlin.math.sin(angle1) * radius
            val x2 = cx + kotlin.math.cos(angle2) * radius
            val y2 = cy + kotlin.math.sin(angle2) * radius

            shapeRenderer.rectLine(x1, y1, x2, y2, thickness)
        }
    }

    private fun renderParticles(shapeRenderer: ShapeRenderer, progress: Float, alpha: Float) {
        val particleCount = 8
        val spreadRadius = progress * 2.0f

        for (i in 0 until particleCount) {
            val angle = (i.toFloat() / particleCount) * 360f * (Math.PI.toFloat() / 180f)
            val px = x + kotlin.math.cos(angle) * spreadRadius
            val py = y + kotlin.math.sin(angle) * spreadRadius
            val size = 0.1f * (1f - progress)

            shapeRenderer.color = Color(color.r, color.g, color.b, alpha * 0.6f)
            shapeRenderer.circle(px, py, size)
        }
    }
}
