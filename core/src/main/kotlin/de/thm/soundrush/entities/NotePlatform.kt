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
    laneSystem: LaneSystem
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
            HitResult.PERFECT -> Color.GOLD   // Super!
            HitResult.GOOD    -> Color.GREEN  // Gut
            HitResult.OKAY    -> Color.YELLOW // Okay/Knapp
            HitResult.MISSED  -> Color.GRAY   // Verpasst
            HitResult.NONE    -> Color.CYAN   // Normal
        }

        // 2. FORM ZEICHNEN (Ellipse statt Circle)
        // Das macht sie langgezogen basierend auf der width
        shapeRenderer.ellipse(startX, drawY, drawWidth, noteHeight)

        // 3. PFEIL ZEICHNEN (Immer mittig)
        if (hitResult == HitResult.NONE) {
            drawArrow(shapeRenderer, centerX, centerY, noteHeight * 0.6f)
        }

        // 4. APPROACH ANIMATION
        if (hitResult == HitResult.NONE) {
            val timeDiff = targetTime - currentSongTime
            if (timeDiff in 0f..APPROACH_DURATION) {
                val scaleFactor = 1f + (timeDiff / APPROACH_DURATION) * 1.5f

                // Der äußere Ring muss proportional skalieren
                val animWidth = drawWidth * scaleFactor
                val animHeight = noteHeight * scaleFactor

                shapeRenderer.color = Color(0f, 1f, 1f, 0.3f)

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

    private fun drawArrow(shapeRenderer: ShapeRenderer, centerX: Float, centerY: Float, size: Float) {
        shapeRenderer.color = Color.WHITE
        when (arrow) {
            ArrowDirection.UP -> shapeRenderer.triangle(centerX, centerY + size * 0.5f, centerX - size * 0.5f, centerY - size * 0.5f, centerX + size * 0.5f, centerY - size * 0.5f)
            ArrowDirection.DOWN -> shapeRenderer.triangle(centerX, centerY - size * 0.5f, centerX - size * 0.5f, centerY + size * 0.5f, centerX + size * 0.5f, centerY + size * 0.5f)
            ArrowDirection.NONE -> shapeRenderer.circle(centerX, centerY, size * 0.2f)
        }
    }
}
