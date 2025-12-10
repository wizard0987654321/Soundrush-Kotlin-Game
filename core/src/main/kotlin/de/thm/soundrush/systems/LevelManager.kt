package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.utils.JsonReader
import de.thm.soundrush.entities.NotePlatform
import de.thm.soundrush.entities.ObstacleData
import de.thm.soundrush.systems.LaneSystem
import de.thm.soundrush.utils.Constants



class LevelManager(private val laneSystem: LaneSystem) {
    private var allObstacles: List<ObstacleData> = emptyList()
    private var nextObstacleIndex = 0

    // Liste der aktiven Objekte im Spiel (wird vom GameScreen genutzt)
    val activePlatforms = mutableListOf<NotePlatform>()

    fun loadLevel(jsonPath: String) {
        val jsonFile = Gdx.files.internal(jsonPath)
        val jsonArray = JsonReader().parse(jsonFile)
        val list = mutableListOf<ObstacleData>()

        for (item in jsonArray) {
            list.add(ObstacleData(
                id = item.getInt("id", 0),
                time = item.getFloat("time"),
                duration = item.getFloat("duration"),
                lane = item.getInt("lane"),
                note = item.getInt("note"),
                velocity = item.getInt("velocity")
            ))
        }
        allObstacles = list
        nextObstacleIndex = 0
    }

    fun updateSpawning(songTime: Float, spawnAheadTime: Float) {
        val spawnUntilTime = songTime + spawnAheadTime

        while (nextObstacleIndex < allObstacles.size &&
            allObstacles[nextObstacleIndex].time <= spawnUntilTime) {

            val data = allObstacles[nextObstacleIndex]

            // Note erstellen
            val platform = NotePlatform(
                id = data.id,
                startX = data.time * Constants.SCROLL_SPEED,
                laneIndex = data.lane,
                width = data.duration * Constants.SCROLL_SPEED,
                midiNote = data.note,
                velocity = data.velocity,
                targetTime = data.time,
                laneSystem = laneSystem
            )

            activePlatforms.add(platform)
            nextObstacleIndex++
        }
    }

    fun cleanUp(currentX: Float) {
        activePlatforms.removeAll { it.startX < currentX - 15f }
    }
}
