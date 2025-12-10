package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.systems.LaneSystem

enum class HitQuality {
    NONE,       // Neu
    PERFECT,    // Gold
    GOOD,       // Grün
    OKAY,       // Gelb
    MISS        // Rot
}

class NotePlatform(
    val id: Int,
    val startX: Float,
    val laneIndex: Int,
    val width: Float,
    val midiNote: Int,
    val velocity: Int,
    laneSystem: LaneSystem,
    val targetTime: Float
) {
    // Das ist jetzt unser einziger Status!
    var hitQuality = HitQuality.NONE

    // Hilfsvariable: Ist die Note erledigt?
    // Das ersetzt dein altes 'hasBeenPlayed || isMissed'
    val isFinished: Boolean
        get() = hitQuality != HitQuality.NONE

    private val laneY: Float = laneSystem.getLane(laneIndex).yPosition
    private val laneHeight: Float = laneSystem.laneHeight
    private val APPROACH_DURATION = 2.0f // Langsamerer Approach (wie besprochen)

    fun render(shapeRenderer: ShapeRenderer, currentSongTime: Float) {
        val centerX = startX + width / 2f
        val centerY = laneY + laneHeight / 2f
        val baseWidth = width
        val baseHeight = laneHeight * 0.7f

        // 1. FARBE
        when (hitQuality) {
            HitQuality.PERFECT -> shapeRenderer.color = Color.GOLD
            HitQuality.GOOD    -> shapeRenderer.color = Color.LIME
            HitQuality.OKAY    -> shapeRenderer.color = Color.YELLOW
            HitQuality.MISS    -> shapeRenderer.color = Color.RED
            HitQuality.NONE    -> shapeRenderer.color = Color.CYAN
        }

        // 2. BASIS KREIS
        shapeRenderer.ellipse(centerX - baseWidth / 2f, centerY - baseHeight / 2f, baseWidth, baseHeight)

        // 3. ANIMATION (Nur wenn noch nicht eingesammelt)
        if (hitQuality == HitQuality.NONE) {
            val timeDiff = targetTime - currentSongTime
            if (timeDiff in 0f..APPROACH_DURATION) {
                val scaleFactor = 1f + (timeDiff / APPROACH_DURATION) * 1.5f
                val animWidth = baseWidth * scaleFactor
                val animHeight = baseHeight * scaleFactor

                shapeRenderer.ellipse(centerX - animWidth / 2f, centerY - animHeight / 2f, animWidth, animHeight)
            }
        }
    }
}
