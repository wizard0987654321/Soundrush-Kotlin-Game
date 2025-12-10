package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.systems.LaneSystem

class NotePlatform(
    val id: Int,
    val startX: Float,
    val laneIndex: Int,
    val width: Float,
    val midiNote: Int,
    val velocity: Int,
    val targetTime: Float,
    laneSystem: LaneSystem

) {
    var hasBeenPlayed = false
    var isMissed = false
    private val laneHeight = 1.5f
    private val platformHeight = 0.3f

    val y: Float = laneSystem.getLane(laneIndex).yPosition
    val height: Float = laneSystem.getLane(laneIndex).height


    // Farbe basierend auf Lane
    fun render(shapeRenderer: ShapeRenderer) {
        // Zeichne Rechteck (Note)
        if (hasBeenPlayed) {
            // ERFOLG: Note wurde getroffen -> Hellgrün
            shapeRenderer.color = Color.LIME
        } else if (isMissed) {
            // FEHLER: Note wurde verpasst -> Rot
            shapeRenderer.color = Color.RED
        } else {
            // NORMAL: Note kommt auf dich zu -> Cyan
            shapeRenderer.color = Color.CYAN
        }

        // Ein kleiner Block auf der Lane
        shapeRenderer.ellipse(startX, y + height * 0.2f, width, height * 0.6f)
    }
}
