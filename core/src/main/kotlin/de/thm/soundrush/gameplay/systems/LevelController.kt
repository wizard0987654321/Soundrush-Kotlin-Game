package de.thm.soundrush.gameplay.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.utils.JsonReader
import de.thm.soundrush.data.NoteData
import de.thm.soundrush.gameplay.entities.Note
import de.thm.soundrush.util.Constants

class LevelController(
    private val laneLayout: LaneLayout,
    private val speedMultiplier: Float = 1.0f
) {
    private var allObstacles: List<NoteData> = emptyList()
    private var nextObstacleIndex = 0
    private var lastObstacleTime = 0f
    private var cleanupThreshold = 1.0f  // Time threshold for cleanup (increased during pause)

    val activeNotes = mutableListOf<Note>()

    fun loadLevel(jsonPath: String) {
        val jsonFile = Gdx.files.internal(jsonPath)
        val jsonArray = JsonReader().parse(jsonFile)
        val list = mutableListOf<NoteData>()

        for (item in jsonArray) {
            list.add(
                NoteData(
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
                Note(
                    id = data.id,
                    targetTime = data.time,
                    duration = data.duration,
                    laneIndex = data.lane,
                    laneLayout = laneLayout,
                    speedMultiplier = speedMultiplier
                )
            )
            nextObstacleIndex++
        }
    }

    fun cleanUp(currentTime: Float) {
        var i = activeNotes.size - 1
        while (i >= 0) {
            val note = activeNotes[i]
            if (note.isFinished && (currentTime - note.targetTime) > cleanupThreshold) {
                activeNotes.removeAt(i)
            }
            i--
        }
    }

    fun setPaused(paused: Boolean) {
        // Prevent cleanup during pause to avoid losing notes after long pause
        cleanupThreshold = if (paused) 9999f else 1.0f
    }

    fun getNextUnhitNote(lane: Int): Note? {
        var best: Note? = null
        var bestTime = Float.MAX_VALUE
        for (note in activeNotes) {
            if (note.isFinished || note.laneIndex != lane) continue
            if (note.targetTime < bestTime) {
                bestTime = note.targetTime
                best = note
            }
        }
        return best
    }

    fun getLastNoteTime(): Float {
        return lastObstacleTime
    }
}
