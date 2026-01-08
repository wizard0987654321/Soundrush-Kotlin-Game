package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.data.ArrowDirection
import de.thm.soundrush.systems.LaneSystem
import kotlin.math.max

enum class HitResult {
    NONE,       // Noch unterwegs
    PERFECT,    // Gold (Sehr genau)
    GOOD,       // Grün (Gut)
    OKAY,       // Gelb (Knapp)
    MISSED      // Grau/Rot (Verfehlt)
}

class NotePlatform(
    val id: Int,
    val startX: Float,
    val laneIndex: Int,
    val width: Float,
    val arrow: ArrowDirection,
    val targetTime: Float,
    laneSystem: LaneSystem,
    val isVirus: Boolean
) {
    var hitResult = HitResult.NONE
    val isFinished: Boolean get() = hitResult != HitResult.NONE

    private val laneY: Float = laneSystem.getLane(laneIndex).yPosition
    private val laneHeight: Float = laneSystem.laneHeight
    private val APPROACH_DURATION = 2.0f

    // texture rendre
    fun renderTexture(batch: SpriteBatch, noteTexture: Texture) {
        val noteHeight = laneHeight * 0.7f
        val drawWidth = max(width, noteHeight)
        val centerY = laneY + laneHeight / 2f
        val drawY = centerY - noteHeight / 2f


        batch.color = when (hitResult) {
            HitResult.PERFECT -> Color.GOLD
            HitResult.GOOD    -> Color.GREEN
            HitResult.OKAY    -> Color.YELLOW
            HitResult.MISSED  -> Color.GRAY
            HitResult.NONE    -> if (isVirus) Color.RED else Color.CYAN
        }

        batch.draw(noteTexture, startX, drawY, drawWidth, noteHeight)
        batch.color = Color.WHITE // Always reset
    }

    // 2 shape render (arrows, virus spikes)
    fun renderShapes(shapeRenderer: ShapeRenderer, currentSongTime: Float) {
        val noteHeight = laneHeight * 0.7f
        val drawWidth = max(width, noteHeight)
        val centerX = startX + drawWidth / 2f
        val centerY = laneY + laneHeight / 2f

        // Draw Arrow
        if (hitResult == HitResult.NONE) {
            drawArrow(shapeRenderer, centerX, centerY, noteHeight * 0.6f, drawWidth)
        }

        // Approach Animation
        if (hitResult == HitResult.NONE) {
            val timeDiff = targetTime - currentSongTime
            if (timeDiff in 0f..APPROACH_DURATION) {
                val scaleFactor = 1f + (timeDiff / APPROACH_DURATION) * 1.5f
                val animWidth = drawWidth * scaleFactor
                val animHeight = noteHeight * scaleFactor

                shapeRenderer.color = if (isVirus) Color(1f, 0f, 0f, 0.4f) else Color(0f, 1f, 1f, 0.3f)
                shapeRenderer.ellipse(centerX - animWidth / 2f, centerY - animHeight / 2f, animWidth, animHeight)
            }
        }
    }

    private fun drawArrow(shapeRenderer: ShapeRenderer, centerX: Float, centerY: Float, size: Float, drawWidth: Float) {
        shapeRenderer.color = Color.WHITE
        when (arrow) {
            ArrowDirection.UP -> shapeRenderer.triangle(centerX, centerY + size * 0.5f, centerX - size * 0.5f, centerY - size * 0.5f, centerX + size * 0.5f, centerY - size * 0.5f)
            ArrowDirection.DOWN -> shapeRenderer.triangle(centerX, centerY - size * 0.5f, centerX - size * 0.5f, centerY + size * 0.5f, centerX + size * 0.5f, centerY + size * 0.5f)
            ArrowDirection.NONE -> shapeRenderer.circle(centerX, centerY, size * 0.2f)
        }

        if (isVirus && hitResult == HitResult.NONE) {
            shapeRenderer.color = Color.RED
            val spikeCount = 12
            val radiusX = drawWidth / 2f
            val radiusY = (size / 0.6f)
            val spikeLength = radiusY * 0.15f
            val baseSpread = 0.15f

            for (i in 0 until spikeCount) {
                val angle = (i * (360f / spikeCount)) * (Math.PI.toFloat() / 180f)
                val tipX = centerX + Math.cos(angle.toDouble()).toFloat() * (radiusX + spikeLength)
                val tipY = centerY + Math.sin(angle.toDouble()).toFloat() * (radiusY + spikeLength)
                val baseAX = centerX + Math.cos((angle - baseSpread).toDouble()).toFloat() * radiusX
                val baseAY = centerY + Math.sin((angle - baseSpread).toDouble()).toFloat() * radiusY
                val baseBX = centerX + Math.cos((angle + baseSpread).toDouble()).toFloat() * radiusX
                val baseBY = centerY + Math.sin((angle + baseSpread).toDouble()).toFloat() * radiusY
                shapeRenderer.triangle(tipX, tipY, baseAX, baseAY, baseBX, baseBY)
            }
        }
    }
}
