package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.systems.LaneSystem
import de.thm.soundrush.utils.Constants

enum class HitResult {
    NONE,
    PERFECT,
    GOOD,
    OKAY,
    MISSED
}

class NotePlatform(
    val id: Int,
    val targetTime: Float,
    val duration: Float,
    val laneIndex: Int,
    laneSystem: LaneSystem
) {
    var hitResult = HitResult.NONE
    var hitTime: Float = 0f

    val isFinished: Boolean
        get() = hitResult != HitResult.NONE

    val laneY: Float = laneSystem.getLane(laneIndex).yPosition
    val laneHeight: Float = laneSystem.laneHeight
    val laneCenterY: Float = laneY + laneHeight / 2f

    private val noteSize: Float = Constants.noteSize
    private val baseColor: Color = if (laneIndex == 1) Color.CYAN else Color.MAGENTA

    fun getX(currentTime: Float): Float {
        val timeDiff = targetTime - currentTime
        return Constants.HIT_ZONE_X + (timeDiff * Constants.SCROLL_SPEED)
    }

    fun render(batch: SpriteBatch, texture: Texture, currentTime: Float, shape: ShapeRenderer) {
        val x = getX(currentTime)

        // Culling
        if (x > Constants.WORLD_WIDTH + 2f) return
        if (x < Constants.HIT_ZONE_X - 2f) return

        if (hitResult == HitResult.PERFECT || hitResult == HitResult.GOOD || hitResult == HitResult.OKAY) {
            return
        }

        // Miss animation
        if (hitResult == HitResult.MISSED) {
            val timeSinceMiss = currentTime - hitTime
            val alpha = (1f - timeSinceMiss * 2f).coerceIn(0f, 1f)
            if (alpha <= 0f) return

            batch.setColor(0.4f, 0.4f, 0.4f, alpha)
            drawCentered(batch, texture, x, laneCenterY, noteSize * 0.8f)
            batch.setColor(Color.WHITE)
            return
        }

        val radius = noteSize / 2f

        // === TRAIL ===
        renderTrail(batch, texture, x, radius)

        // === APPROACH RING ===
        renderApproachRing(shape, batch, x, radius, currentTime)

        // === MAIN NOTE ===
        renderCircle(shape, batch,currentTime)

        batch.setColor(Color.WHITE)
    }


    private fun renderTrail(batch: SpriteBatch, texture: Texture, x: Float, radius: Float) {
        val trailLength = 2.5f
        val trailSegments = 8

        for (i in 0 until trailSegments) {
            val progress = i.toFloat() / trailSegments
            val segmentX = x + (progress * trailLength)
            val segmentAlpha = 0.4f * (1f - progress)
            // Scaling the texture down for the tail
            val segmentSize = (radius * 2f) * (0.8f - progress * 0.5f)

            batch.setColor(baseColor.r, baseColor.g, baseColor.b, segmentAlpha)
            drawCentered(batch, texture, segmentX, laneCenterY, segmentSize)
        }


    }

    private fun renderApproachRing(shape: ShapeRenderer, batch: SpriteBatch, x: Float, radius: Float, currentTime: Float) {
        val timeDiff = targetTime - currentTime
        if (timeDiff !in 0f..0.8f) return

        // außen -> innen: bei 0.8s vorher groß, bei 0s = exakt Note-Radius
        val t = (timeDiff / 0.8f).coerceIn(0f, 1f)          // 1 -> 0
        val ringRadius = radius + (radius * 1.5f) * t       // außen -> innen
        val alpha = 0.6f * t                                // fade-in beim Näherkommen

        batch.end()

        shape.projectionMatrix = batch.projectionMatrix

        // Outline-Ring
        shape.begin(ShapeRenderer.ShapeType.Line)
        shape.setColor(baseColor.r, baseColor.g, baseColor.b, alpha)
        shape.circle(x, laneCenterY, ringRadius, 64)
        shape.end()

        batch.begin()
    }
    private fun renderCircle(shape: ShapeRenderer, batch: SpriteBatch, currentTime: Float) {
        val x = getX(currentTime)
        val radius = noteSize / 2f

        batch.end()

        shape.projectionMatrix = batch.projectionMatrix
        shape.begin(ShapeRenderer.ShapeType.Filled)


        shape.setColor(baseColor.r, baseColor.g, baseColor.b, 1f)

        shape.circle(x, laneCenterY, radius, 32)
        shape.end()

        batch.begin()
    }
    private fun renderMainNote(batch: SpriteBatch, texture: Texture, x: Float, radius: Float) {
        val diameter = radius * 2f

        // 1. Outer Glow
        batch.setColor(baseColor.r, baseColor.g, baseColor.b, 0.3f)
        drawCentered(batch, texture, x, laneCenterY, diameter * 1.4f)

        // 2. Main Body
        batch.setColor(baseColor.r, baseColor.g, baseColor.b, 1f)
        drawCentered(batch, texture, x, laneCenterY, diameter)

        // 3. Inner Core
        batch.setColor(Color.WHITE)
        drawCentered(batch, texture, x, laneCenterY, diameter * 0.4f)
    }

    private fun drawCentered(batch: SpriteBatch, texture: Texture, cx: Float, cy: Float, size: Float) {
        batch.draw(
            texture,
            cx - size / 2f,
            cy - size / 2f,
            size,
            size
        )
    }
}
