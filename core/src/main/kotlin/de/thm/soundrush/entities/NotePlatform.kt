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
            shapeRenderer.setColor(Color.GREEN) // Treffer Feedback
        } else {
            shapeRenderer.setColor(Color.CYAN)
        }

        // Ein kleiner Block auf der Lane
        shapeRenderer.ellipse(startX, y + height * 0.2f, width, height * 0.6f)
    }
}
