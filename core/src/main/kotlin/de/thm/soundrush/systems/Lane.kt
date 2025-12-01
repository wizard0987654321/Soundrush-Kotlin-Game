package de.thm.soundrush.entities
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
class Lane(
    val index: Int,           // Welche Lane? (0, 1, 2, 3, 4)
    val yPosition: Float,     // Untere Kante der Lane
    val height: Float         // Höhe der Lane
) {
    // Berechnete Werte
    val bottomY: Float = yPosition
    val topY: Float = yPosition + height
    val centerY: Float = yPosition + (height / 2f)

    override fun toString(): String {
        return "Lane(index=$index, yPos=$yPosition, centerY=$centerY, topY=$topY)"
    }

    fun draw(shapeRenderer: ShapeRenderer, viewportWidth: Float, cameraX: Float) {
        when(index) {
            0 -> shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 0.5f) // Dunkel (Unten)
            2 -> shapeRenderer.setColor(0.5f, 0.5f, 0.5f, 0.5f) // Mitte heller
            4 -> shapeRenderer.setColor(0.8f, 0.8f, 0.8f, 0.5f) // Oben hell
            else -> shapeRenderer.setColor(0.3f, 0.3f, 0.3f, 0.5f)
        }
        shapeRenderer.rectLine(
            cameraX - 5f, yPosition,
            cameraX + viewportWidth + 5f, yPosition,
            0.05f // Dicke der Linie
        )

    }

}
