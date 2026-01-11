package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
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

    private val noteSize: Float = laneHeight * 0.8f
    private val baseColor: Color = if (laneIndex == 1) Color.CYAN else Color.MAGENTA

    fun getX(currentTime: Float): Float {
        val timeDiff = targetTime - currentTime
        return Constants.HIT_ZONE_X + (timeDiff * Constants.SCROLL_SPEED)
    }

    fun render(batch: SpriteBatch, texture: Texture, currentTime: Float) {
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
        // Fixed: Now accepts batch and texture
        renderTrail(batch, texture, x, radius)

        // === APPROACH RING ===
        // Fixed: Now accepts batch and texture
        renderApproachRing(batch, texture, x, radius, currentTime)

        // === MAIN NOTE ===
        renderMainNote(batch, texture, x, radius)

        // Always reset color to avoid tinting everything else in the game
        batch.setColor(Color.WHITE)
    }

    // --- HELPER METHODS UPDATED TO USE SPRITEBATCH ---

    private fun renderTrail(batch: SpriteBatch, texture: Texture, x: Float, radius: Float) {
        val trailLength = 2.5f
        val trailSegments = 8

        for (i in 0 until trailSegments) {
            val progress = i.toFloat() / trailSegments
            val segmentX = x + (progress * trailLength)
            val segmentAlpha = 0.4f * (1f - progress)
            // Scale the texture down for the tail
            val segmentSize = (radius * 2f) * (0.8f - progress * 0.5f)

            batch.setColor(baseColor.r, baseColor.g, baseColor.b, segmentAlpha)
            drawCentered(batch, texture, segmentX, laneCenterY, segmentSize)
        }

        // Optional: If you want a "core" trail line, you can stretch the texture
        // batch.setColor(1f, 1f, 1f, 0.15f)
        // batch.draw(texture, x, laneCenterY - radius * 0.3f, trailLength * 0.8f, radius * 0.6f)
    }

    private fun renderApproachRing(batch: SpriteBatch, texture: Texture, x: Float, radius: Float, currentTime: Float) {
        val timeDiff = targetTime - currentTime
        if (timeDiff in 0f..0.8f) {
            val scale = 1f + timeDiff * 2f
            val alpha = 0.5f * (timeDiff / 0.8f)

            batch.setColor(baseColor.r, baseColor.g, baseColor.b, alpha)

            // Draw a much larger version of the note texture to simulate a ring closing in
            drawCentered(batch, texture, x, laneCenterY, (radius * 2f) * scale)
        }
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
