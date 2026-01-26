package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.utils.JsonReader
import de.thm.soundrush.data.ObstacleData
import de.thm.soundrush.entities.NotePlatform
import de.thm.soundrush.utils.Constants

class LevelManager(
    private val laneSystem: LaneSystem,
    private val speedMultiplier: Float = 1.0f
) {
    private var allObstacles: List<ObstacleData> = emptyList()
    private var nextObstacleIndex = 0
    private var lastObstacleTime = 0f
    private var cleanupThreshold = 1.0f  // Time threshold for cleanup (increased during pause)

    val activeNotes = mutableListOf<NotePlatform>()

    fun loadLevel(jsonPath: String) {
        val jsonFile = Gdx.files.internal(jsonPath)
        val jsonArray = JsonReader().parse(jsonFile)
        val list = mutableListOf<ObstacleData>()

        for (item in jsonArray) {
            list.add(
                ObstacleData(
                    id = item.getInt("id", 0),
                    time = item.getFloat("time"),
                    duration = item.getFloat("duration", 0.1f),
                    lane = item.getInt("lane").coerceIn(0, Constants.LANES - 1)
                )
            )
        }

        allObstacles = list.sortedBy { it.time }
        nextObstacleIndex = 0
        lastObstacleTime = allObstacles.lastOrNull()?.time ?: 0f
        activeNotes.clear()
    }

    fun updateSpawning(currentTime: Float) {
        val spawnUntil = currentTime + Constants.SPAWN_AHEAD_TIME

        while (nextObstacleIndex < allObstacles.size &&
            allObstacles[nextObstacleIndex].time <= spawnUntil) {

            val data = allObstacles[nextObstacleIndex]

            activeNotes.add(
                NotePlatform(
                    id = data.id,
                    targetTime = data.time,
                    duration = data.duration,
                    laneIndex = data.lane,
                    laneSystem = laneSystem,
                    speedMultiplier = speedMultiplier
                )
            )
            nextObstacleIndex++
        }
    }

    fun cleanUp(currentTime: Float) {
        activeNotes.removeAll { note ->
            note.isFinished && (currentTime - note.targetTime) > cleanupThreshold
        }
    }

    fun setPaused(paused: Boolean) {
        // Prevent cleanup during pause to avoid losing notes after long pause
        cleanupThreshold = if (paused) 9999f else 1.0f
    }

    fun getNextUnhitNote(lane: Int): NotePlatform? {
        return activeNotes
            .filter { !it.isFinished && it.laneIndex == lane }
            .minByOrNull { it.targetTime }
    }

    fun getLastNoteTime(): Float {
        return lastObstacleTime
    }
}
