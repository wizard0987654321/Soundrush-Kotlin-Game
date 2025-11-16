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

    fun draw(shapeRenderer: ShapeRenderer, viewportWidth: Float) {
        // Verschiedene Farben pro Lane
        shapeRenderer.color = Color.GREEN


        // Dickeres Rechteck
        Gdx.gl.glLineWidth(5f)  // Dicke einstellen
        shapeRenderer.line(0f, topY, viewportWidth, topY)
        Gdx.app.log("Lane", "Drawing Lane $index at topY=$topY with color")
    }
}
