package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.entities.Lane

class LaneSystem (
    private val worldHeight: Float,
    var numberOfLanes: Int
) {
    private val lanes: MutableList<Lane>
    var laneHeight: Float

    init{
        laneHeight = calculateLaneHeight()
        lanes = mutableListOf<Lane>()
        createLanes()
    }
    private fun calculateLaneHeight(): Float {
        return worldHeight / numberOfLanes // Abhängig von Höhe des Bildschirms
    }

    private fun createLanes() {
        lanes.clear() // Cleart akutelle List komplett
        for (i in 0 until numberOfLanes) {
            val yPos = i * laneHeight
            lanes.add(Lane(i, yPos, laneHeight))
        }
    }
    fun render(shapeRenderer: ShapeRenderer, viewportWidth:Float, startX: Float) {

        for (lane in lanes) {
            lane.draw(shapeRenderer, viewportWidth, startX)
        }
    }
    fun getLane(index: Int): Lane {
        require(index in 0 until numberOfLanes) {
            "Lane index $index out of bounds (0-${numberOfLanes - 1})"
        }
        return lanes[index]
    }
}
