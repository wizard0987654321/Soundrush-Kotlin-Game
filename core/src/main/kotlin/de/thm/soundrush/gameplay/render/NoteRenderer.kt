package de.thm.soundrush.gameplay.render

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.gameplay.entities.HitResult
import de.thm.soundrush.gameplay.entities.Note
import de.thm.soundrush.util.Constants

object NoteRenderer {

    fun renderSprite(
        note: Note,
        batch: SpriteBatch,
        texture: Texture,
        currentTime: Float,
        highlight: Boolean
    ) {
        val x = note.getX(currentTime)

        // Culling
        if (x > Constants.WORLD_WIDTH + 2f) return
        if (x < Constants.HIT_ZONE_X - 2f) return

        // If hit successfully, draw a short "pop" effect, then disappear
        if (note.hitResult == HitResult.PERFECT ||
            note.hitResult == HitResult.GOOD ||
            note.hitResult == HitResult.OKAY
        ) {
            val timeSinceHit = currentTime - note.hitTime
            val popDuration = 0.12f
            if (timeSinceHit in 0f..popDuration) {
                val progress = timeSinceHit / popDuration
                val alpha = ((1f - progress) * 0.8f).coerceIn(0f, 1f)
                val popScale = 2.0f - (progress * 0.6f)
                batch.setColor(Color.GOLD.r, Color.GOLD.g, Color.GOLD.b, alpha)
                drawCentered(batch, texture, x, note.laneCenterY, Constants.noteSize * popScale)
                batch.setColor(Color.WHITE)
            }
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

        val baseColor = if (highlight) Color.GOLD else if (note.laneIndex == 1) Color.CYAN else Color.MAGENTA
        val radius = noteSize / 2f
        val outerAlpha = 0.22f
        val outerScale = 1.6f
        val innerScale = 1.2f
        val r = baseColor.r
        val g = baseColor.g
        val b = baseColor.b

        // === MAIN BODY ===
        batch.setColor(r, g, b, outerAlpha)
        drawCentered(batch, texture, x, note.laneCenterY, radius * outerScale)

        batch.setColor(r, g, b, 1f)
        drawCentered(batch, texture, x, note.laneCenterY, radius * innerScale)

        batch.setColor(Color.WHITE)
    }

    fun renderApproachRing(note: Note, shape: ShapeRenderer, currentTime: Float) {
        // Disabled: approach circles removed for cleaner visuals.
        return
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
