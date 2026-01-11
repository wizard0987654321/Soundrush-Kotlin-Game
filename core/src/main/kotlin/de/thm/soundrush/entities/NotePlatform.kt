package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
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

    private val baseColor: Color = if (laneIndex == 1) Color.CYAN else Color.MAGENTA

    fun getX(currentTime: Float): Float {
        val timeDiff = targetTime - currentTime
        return Constants.HIT_ZONE_X + (timeDiff * Constants.SCROLL_SPEED)
    }

    fun render(shapeRenderer: ShapeRenderer, currentTime: Float) {
        val x = getX(currentTime)

        if (x > Constants.WORLD_WIDTH + 2f) return
        if (x < Constants.HIT_ZONE_X - 2f) return

        // Getroffen - nicht mehr rendern
        if (hitResult == HitResult.PERFECT || hitResult == HitResult.GOOD || hitResult == HitResult.OKAY) {
            return
        }

        // Miss - grau und verblassend
        if (hitResult == HitResult.MISSED) {
            val timeSinceMiss = currentTime - hitTime
            val alpha = (1f - timeSinceMiss * 2f).coerceIn(0f, 1f)
            if (alpha <= 0f) return

            shapeRenderer.color = Color(0.4f, 0.4f, 0.4f, alpha)
            shapeRenderer.circle(x, laneCenterY, laneHeight * 0.2f)
            return
        }

        val radius = laneHeight * 0.25f

        // === TRAIL (Schweif) ===
        renderTrail(shapeRenderer, x, radius)

        // === APPROACH RING ===
        renderApproachRing(shapeRenderer, x, radius, currentTime)

        // === HAUPTNOTE ===
        renderMainNote(shapeRenderer, x, radius)
    }

    private fun renderTrail(shapeRenderer: ShapeRenderer, x: Float, radius: Float) {
        val trailLength = 2.5f
        val trailSegments = 8

        for (i in 0 until trailSegments) {
            val progress = i.toFloat() / trailSegments
            val segmentX = x + (progress * trailLength)
            val segmentAlpha = 0.4f * (1f - progress)
            val segmentRadius = radius * (0.8f - progress * 0.5f)

            shapeRenderer.color = Color(baseColor.r, baseColor.g, baseColor.b, segmentAlpha)
            shapeRenderer.circle(segmentX, laneCenterY, segmentRadius)
        }

        // Leuchtender Kern-Trail
        shapeRenderer.color = Color(1f, 1f, 1f, 0.15f)
        shapeRenderer.rect(x, laneCenterY - radius * 0.3f, trailLength * 0.8f, radius * 0.6f)
    }

    private fun renderApproachRing(shapeRenderer: ShapeRenderer, x: Float, radius: Float, currentTime: Float) {
        val timeDiff = targetTime - currentTime
        if (timeDiff in 0f..0.8f) {
            val scale = 1f + timeDiff * 2f
            val alpha = 0.5f * (timeDiff / 0.8f)
            shapeRenderer.color = Color(baseColor.r, baseColor.g, baseColor.b, alpha)
            drawRing(shapeRenderer, x, laneCenterY, radius * scale, 0.08f)
        }
    }

    private fun renderMainNote(shapeRenderer: ShapeRenderer, x: Float, radius: Float) {
        // Äußerer Glow
        shapeRenderer.color = Color(baseColor.r, baseColor.g, baseColor.b, 0.3f)
        shapeRenderer.circle(x, laneCenterY, radius * 1.4f)

        // Hauptkreis
        shapeRenderer.color = baseColor
        shapeRenderer.circle(x, laneCenterY, radius)

        // Innerer heller Kern
        shapeRenderer.color = Color.WHITE
        shapeRenderer.circle(x, laneCenterY, radius * 0.4f)
    }

    private fun drawRing(shapeRenderer: ShapeRenderer, cx: Float, cy: Float, radius: Float, thickness: Float) {
        val segments = 24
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
}
