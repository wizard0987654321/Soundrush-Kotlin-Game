package de.thm.soundrush.entities

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Rectangle
import de.thm.soundrush.systems.LaneSystem

class Player(
    val texture: Texture,
    private val laneSystem: LaneSystem
) {
    // ... (Deine existierenden Variablen: x, y, width, height, bounds) ...
    var x = 0f
    var width = laneSystem.laneHeight
    val height = laneSystem.laneHeight
    private var currentLane = laneSystem.numberOfLanes / 2
    private val maxLane = laneSystem.numberOfLanes
    var y: Float = 0f
        private set
    private var targetY: Float = 0f
    private val moveSpeed = 15f
    val bounds = Rectangle(x, y, width, height)

    // NEU: Wann haben wir uns zuletzt bewegt?
    var lastLaneChangeTime: Float = -100f // Startwert weit in der Vergangenheit
        private set
    var lastTapTime: Float = -100f
        private set

    init {
        setTargetPosition()
        y = targetY
        updateBounds()
    }

    // NEU: moveUp und moveDown brauchen jetzt die aktuelle Zeit!
    fun moveUp(currentTime: Float) {
        if (currentLane < maxLane - 1) {
            currentLane++
            setTargetPosition()
            // Zeitstempel speichern
            lastLaneChangeTime = currentTime
        }
    }

    fun moveDown(currentTime: Float) {
        if (currentLane > 0) {
            currentLane--
            setTargetPosition()
            // Zeitstempel speichern
            lastLaneChangeTime = currentTime
        }
    }

    fun tap() {
        Gdx.app.log("TAP_TRACKER", "Blast at Lane: $currentLane | X-Pos: $x")
    }

    // ... (Restlicher Code: setPositionX, setTargetPosition, update, render bleibt gleich) ...
    fun setPositionX(newX: Float) {
        this.x = newX
        updateBounds()
    }
    private fun updateBounds() { bounds.set(x, y, width, height) }
    private fun setTargetPosition() {
        val lane = laneSystem.getLane(currentLane)
        targetY = lane.centerY - (height / 2f)
    }
    fun getCurrentLaneIndex(): Int = currentLane
    fun update(delta: Float) {
        y = MathUtils.lerp(y, targetY, delta * moveSpeed)
        updateBounds()
    }
    fun render(batch: SpriteBatch) {
        batch.draw(texture, x, y, width, height)
    }
}
