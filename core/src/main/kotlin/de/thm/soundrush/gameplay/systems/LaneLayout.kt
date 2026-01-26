package de.thm.soundrush.gameplay.systems

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.data.Lane
import de.thm.soundrush.util.Constants

class LaneLayout(
    private val worldHeight: Float,
    numberOfLanes: Int = Constants.LANES
) {
    private val lanes: MutableList<Lane> = mutableListOf()
    val laneHeight: Float
    val numberOfLanes: Int = Constants.LANES

    init {
        laneHeight = worldHeight / this.numberOfLanes
        createLanes()
    }

    private fun createLanes() {
        lanes.clear()
        for (i in 0 until numberOfLanes) {
            val yPos = i * laneHeight
            lanes.add(Lane(i, yPos, laneHeight))
        }
    }

    fun getLane(index: Int): Lane {
        return lanes[index.coerceIn(0, numberOfLanes - 1)]
    }

    fun render(shapeRenderer: ShapeRenderer, screenWidth: Float, cameraX: Float) {
        // Trennlinie zwischen den Lanes
        shapeRenderer.color = Color(1f, 1f, 1f, 0.1f)
        val y = laneHeight
        shapeRenderer.rect(cameraX, y - 0.02f, screenWidth, 0.04f)
    }
}
