package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.utils.JsonReader
import de.thm.soundrush.entities.NotePlatform
import de.thm.soundrush.data.ObstacleData
import de.thm.soundrush.data.ArrowDirection
import de.thm.soundrush.utils.Constants

class LevelManager(private val laneSystem: LaneSystem) {
    private var allObstacles: List<ObstacleData> = emptyList()
    private var nextObstacleIndex = 0

    val activePlatforms = mutableListOf<NotePlatform>()

    fun loadLevel(jsonPath: String) {
        val jsonFile = Gdx.files.internal(jsonPath)
        val jsonArray = JsonReader().parse(jsonFile)
        val list = mutableListOf<ObstacleData>()

        for ((index, item) in jsonArray.withIndex()) {
            val arrowString = item.getString("arrow", "NONE")
            val arrow = when (arrowString) {
                "UP" -> ArrowDirection.UP
                "DOWN" -> ArrowDirection.DOWN
                else -> ArrowDirection.NONE
            }

            val isVirus = (index + 1) % 15 == 0

            list.add(
                ObstacleData(
                    id = item.getInt("id", 0),
                    time = item.getFloat("time"),
                    duration = item.getFloat("duration"),
                    lane = item.getInt("lane"),
                    arrow = arrow,
                    isVirus = isVirus
                )
            )
        }
        allObstacles = list
        nextObstacleIndex = 0
    }

    fun updateSpawning(songTime: Float, spawnAheadTime: Float) {
        val spawnUntilTime = songTime + spawnAheadTime

        while (nextObstacleIndex < allObstacles.size &&
            allObstacles[nextObstacleIndex].time <= spawnUntilTime) {

            val data = allObstacles[nextObstacleIndex]

            val platform = NotePlatform(
                id = data.id,
                startX = data.time * Constants.SCROLL_SPEED,
                laneIndex = data.lane,
                width = data.duration * Constants.SCROLL_SPEED,
                arrow = data.arrow,
                targetTime = data.time,
                laneSystem = laneSystem,
                isVirus = data.isVirus
            )

            activePlatforms.add(platform)
            nextObstacleIndex++
        }
    }

    fun cleanUp(currentX: Float) {
        activePlatforms.removeAll { it.startX < currentX - 15f }
    }
}
