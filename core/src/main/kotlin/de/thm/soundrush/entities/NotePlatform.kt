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
    laneSystem: LaneSystem,
    private val speedMultiplier: Float = 1.0f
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
        return Constants.HIT_ZONE_X + (timeDiff * Constants.SCROLL_SPEED * speedMultiplier)
    }

    fun renderSprite(batch: SpriteBatch, texture: Texture, currentTime: Float) {
        val x = getX(currentTime)

        // Culling
        if (x > Constants.WORLD_WIDTH + 2f) return
        if (x < Constants.HIT_ZONE_X - 2f) return

        // If hit successfully, don't draw (an effect usually plays instead)
        if (hitResult == HitResult.PERFECT || hitResult == HitResult.GOOD || hitResult == HitResult.OKAY) {
            return
        }

        // Miss animation: fade out in place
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

        // === MAIN BODY ===
        // Outer Glow
        batch.setColor(baseColor.r, baseColor.g, baseColor.b, 0.3f)
        drawCentered(batch, texture, x, laneCenterY, radius * 2.8f)

        // Solid Color Body
        batch.setColor(baseColor.r, baseColor.g, baseColor.b, 1f)
        drawCentered(batch, texture, x, laneCenterY, radius * 2f)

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

    private fun drawCentered(batch: SpriteBatch, texture: Texture, cx: Float, cy: Float, size: Float) {
        batch.draw(
            texture,
            cx - size / 2f,
            cy - size / 2f,
            size,
            size
        )
    }

    fun renderApproachRing(shape: ShapeRenderer, currentTime: Float) {
        val x = getX(currentTime)

        // Culling & logic checks
        if (x > Constants.WORLD_WIDTH + 2f) return
        if (x < Constants.HIT_ZONE_X - 2f) return
        if (hitResult != HitResult.NONE) return

        val radius = noteSize / 2f
        val timeDiff = targetTime - currentTime
        if (timeDiff !in 0f..0.8f) return

        // Animation: Shrink from large to exact size
        val t = (timeDiff / 0.8f).coerceIn(0f, 1f)
        val ringRadius = radius + (radius * 1.5f) * t
        val alpha = 0.6f * t

        shape.setColor(baseColor.r, baseColor.g, baseColor.b, alpha)
        shape.circle(x, laneCenterY, ringRadius, 64)
    }
}
