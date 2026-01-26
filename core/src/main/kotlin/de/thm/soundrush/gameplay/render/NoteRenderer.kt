package de.thm.soundrush.gameplay.render

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.gameplay.entities.HitResult
import de.thm.soundrush.gameplay.entities.Note
import de.thm.soundrush.util.Constants

object NoteRenderer {

    fun renderSprite(note: Note, batch: SpriteBatch, texture: Texture, currentTime: Float) {
        val x = note.getX(currentTime)

        // Culling
        if (x > Constants.WORLD_WIDTH + 2f) return
        if (x < Constants.HIT_ZONE_X - 2f) return

        // If hit successfully, don't draw (an effect usually plays instead)
        if (note.hitResult == HitResult.PERFECT ||
            note.hitResult == HitResult.GOOD ||
            note.hitResult == HitResult.OKAY
        ) {
            return
        }

        val noteSize = Constants.noteSize

        // Miss animation: fade out in place
        if (note.hitResult == HitResult.MISSED) {
            val timeSinceMiss = currentTime - note.hitTime
            val alpha = (1f - timeSinceMiss * 2f).coerceIn(0f, 1f)
            if (alpha <= 0f) return

            batch.setColor(0.4f, 0.4f, 0.4f, alpha)
            drawCentered(batch, texture, x, note.laneCenterY, noteSize * 0.8f)
            batch.setColor(Color.WHITE)
            return
        }

        val baseColor = if (note.laneIndex == 1) Color.CYAN else Color.MAGENTA
        val radius = noteSize / 2f

        // === TRAIL ===
        renderTrail(note, batch, texture, x, radius, baseColor)

        // === MAIN BODY ===
        batch.setColor(baseColor.r, baseColor.g, baseColor.b, 0.3f)
        drawCentered(batch, texture, x, note.laneCenterY, radius * 2.8f)

        batch.setColor(baseColor.r, baseColor.g, baseColor.b, 1f)
        drawCentered(batch, texture, x, note.laneCenterY, radius * 2f)

        batch.setColor(Color.WHITE)
    }

    fun renderApproachRing(note: Note, shape: ShapeRenderer, currentTime: Float) {
        val x = note.getX(currentTime)

        // Culling & logic checks
        if (x > Constants.WORLD_WIDTH + 2f) return
        if (x < Constants.HIT_ZONE_X - 2f) return
        if (note.hitResult != HitResult.NONE) return

        val timeDiff = note.targetTime - currentTime
        if (timeDiff !in 0f..0.8f) return

        val noteSize = Constants.noteSize
        val radius = noteSize / 2f

        val t = (timeDiff / 0.8f).coerceIn(0f, 1f)
        val ringRadius = radius + (radius * 1.5f) * t
        val alpha = 0.9f * t

        val baseColor = if (note.laneIndex == 1) Color.CYAN else Color.MAGENTA

        shape.setColor(baseColor.r, baseColor.g, baseColor.b, alpha)
        shape.circle(x, note.laneCenterY, ringRadius, 32)

        shape.setColor(baseColor.r, baseColor.g, baseColor.b, alpha * 0.3f)
        shape.circle(x, note.laneCenterY, ringRadius * 1.2f, 32)
    }

    private fun renderTrail(
        note: Note,
        batch: SpriteBatch,
        texture: Texture,
        x: Float,
        radius: Float,
        baseColor: Color
    ) {
        val trailLength = 1.8f
        val trailSegments = 4

        for (i in 0 until trailSegments) {
            val progress = i.toFloat() / trailSegments
            val segmentX = x + (progress * trailLength)
            val segmentAlpha = 0.4f * (1f - progress)
            val segmentSize = (radius * 2f) * (0.8f - progress * 0.5f)

            batch.setColor(baseColor.r, baseColor.g, baseColor.b, segmentAlpha)
            drawCentered(batch, texture, segmentX, note.laneCenterY, segmentSize)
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
}
