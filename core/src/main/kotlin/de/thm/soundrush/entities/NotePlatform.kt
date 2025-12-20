package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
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
    val width: Float, // Das ist jetzt die tatsächliche Länge der Note
    val arrow: ArrowDirection,
    val targetTime: Float,
    laneSystem: LaneSystem,
    val isVirus: Boolean
) {
    var hitResult = HitResult.NONE

    val isFinished: Boolean
        get() = hitResult != HitResult.NONE

    private val laneY: Float = laneSystem.getLane(laneIndex).yPosition
    private val laneHeight: Float = laneSystem.laneHeight
    private val APPROACH_DURATION = 2.0f

    fun render(shapeRenderer: ShapeRenderer, currentSongTime: Float) {

        // Höhe der Note (ca. 70% der Lane-Höhe)
        val noteHeight = laneHeight * 0.7f

        // Breite der Note: Mindestens so breit wie hoch (damit es ein Kreis bleibt bei kurzen Noten),
        // aber länger, wenn die Duration (width) größer ist.
        val drawWidth = max(width, noteHeight)

        // Zentrum berechnen (für Pfeil und Animation)
        val centerX = startX + drawWidth / 2f
        val centerY = laneY + laneHeight / 2f

        // Y-Position für Ellipse (linke untere Ecke der Form)
        val drawY = centerY - noteHeight / 2f

        shapeRenderer.color = when (hitResult) {
            HitResult.PERFECT -> Color.GOLD
            HitResult.GOOD    -> Color.GREEN
            HitResult.OKAY    -> Color.YELLOW
            HitResult.MISSED  -> Color.GRAY
            HitResult.NONE    -> {
                // check if its a virus when it hasnt been hit yet
                if (isVirus) Color.RED else Color.CYAN
            }
        }

        // 2. FORM ZEICHNEN (Ellipse statt Circle)
        // Das macht sie langgezogen basierend auf der width
        shapeRenderer.ellipse(startX, drawY, drawWidth, noteHeight)

        // 3. PFEIL ZEICHNEN (Immer mittig)
        if (hitResult == HitResult.NONE) {
            drawArrow(shapeRenderer, centerX, centerY, noteHeight * 0.6f, drawWidth)
        }

        // 4. APPROACH ANIMATION
        if (hitResult == HitResult.NONE) {
            val timeDiff = targetTime - currentSongTime
            if (timeDiff in 0f..APPROACH_DURATION) {
                val scaleFactor = 1f + (timeDiff / APPROACH_DURATION) * 1.5f

                // Der äußere Ring muss proportional skalieren
                val animWidth = drawWidth * scaleFactor
                val animHeight = noteHeight * scaleFactor

                // change the ring color to reddish if its a virus
                if (isVirus) {
                    shapeRenderer.color = Color(1f, 0f, 0f, 0.4f) // Semi-transparent Red
                } else {
                    shapeRenderer.color = Color(0f, 1f, 1f, 0.3f) // Semi-transparent Cyan
                }

                // Zentriert um den Mittelpunkt zeichnen
                shapeRenderer.ellipse(
                    centerX - animWidth / 2f,
                    centerY - animHeight / 2f,
                    animWidth,
                    animHeight
                )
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

        // ai help
        if (isVirus && hitResult == HitResult.NONE) {
            shapeRenderer.color = Color.RED

            val spikeCount = 12 // Increased count for a more "filled" look
            val spikeLength = (size / 0.6f) * 0.15f // Small, sharp spikes
            val radiusX = drawWidth / 2f
            val radiusY = (size / 0.6f)

            // The "width" of the triangle base in radians
            val baseSpread = 0.15f

            for (i in 0 until spikeCount) {
                val angle = (i * (360f / spikeCount)) * (Math.PI.toFloat() / 180f)

                // 1. THE TIP (Outside)
                val tipX = centerX + Math.cos(angle.toDouble()).toFloat() * (radiusX + spikeLength)
                val tipY = centerY + Math.sin(angle.toDouble()).toFloat() * (radiusY + spikeLength)

                // 2. BASE POINT A (On edge, slightly left of angle)
                val baseAX = centerX + Math.cos((angle - baseSpread).toDouble()).toFloat() * radiusX
                val baseAY = centerY + Math.sin((angle - baseSpread).toDouble()).toFloat() * radiusY

                // 3. BASE POINT B (On edge, slightly right of angle)
                val baseBX = centerX + Math.cos((angle + baseSpread).toDouble()).toFloat() * radiusX
                val baseBY = centerY + Math.sin((angle + baseSpread).toDouble()).toFloat() * radiusY

                // Draw the triangle spike
                shapeRenderer.triangle(tipX, tipY, baseAX, baseAY, baseBX, baseBY)
            }
        }
    }
}
