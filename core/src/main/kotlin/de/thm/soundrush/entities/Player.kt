package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Rectangle
import de.thm.soundrush.systems.LaneSystem

enum class PlayerColor { CYAN, MAGENTA }

class Player(
    val texture: Texture,
    private val laneSystem: LaneSystem
) {

    var x = 0f
    var width = laneSystem.laneHeight
    val height = laneSystem.laneHeight

    // Logik
    private var currentLane = laneSystem.numberOfLanes / 2
    private val maxLane = laneSystem.numberOfLanes -1
    var currentColor: PlayerColor = PlayerColor.CYAN
        private set
    // Y-Position
    var y: Float = 0f // Alle anderen dürfen lesen
        private set // Nur Player klasse darf ändern

    private var targetY: Float = 0f // Ziel Y --> Für Smoothen Übergang nach oben oder unten
    private val moveSpeed = 15f

    // Collision bounds
    val bounds = Rectangle(x, y, width, height)

    init {
        // Initiale Y-Position setzen
        setTargetPosition()
        y = targetY
        updateBounds()
    }

    fun setPositionX(newX: Float) {
        this.x = newX
        updateBounds()
    }

    private fun updateBounds() {
        bounds.set(x, y, width, height)
    }

    private fun setTargetPosition() {
        val lane = laneSystem.getLane(currentLane)
        targetY = lane.centerY - (height / 2f)
    }

    fun moveUp() {
        if (currentLane < maxLane) {
            currentLane++
            setTargetPosition()
        }
    }

    fun moveDown() {
        if (currentLane > 0) {
            currentLane--
            setTargetPosition()
        }
    }

    fun getCurrentLaneIndex(): Int = currentLane
    fun switchColor() {
        currentColor = if (currentColor == PlayerColor.CYAN)
            PlayerColor.MAGENTA else PlayerColor.CYAN
    }
    fun update(delta: Float) {
        // Y-Animation (Lerp)
        y = MathUtils.lerp(y, targetY, delta * moveSpeed) // Lineare Interpolation
        updateBounds()
    }

    fun render(batch: SpriteBatch) {
        // Farbe basierend auf aktuellem Modus setzen
        when (currentColor) {
            PlayerColor.CYAN -> batch.setColor(0f, 1f, 1f, 1f)
            PlayerColor.MAGENTA -> batch.setColor(1f, 0f, 1f, 1f)
        }

        batch.draw(texture, x, y, width, height)


        batch.setColor(1f, 1f, 1f, 1f)
    }
}
