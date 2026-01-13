package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import de.thm.soundrush.systems.LaneSystem
import de.thm.soundrush.utils.Constants

class Player(
    private val textureCyan: Texture,
    private val textureMagenta: Texture,
    private val laneSystem: LaneSystem
) {
    val x = Constants.PLAYER_X
    val width = laneSystem.laneHeight * 0.9f
    val height = Constants.WORLD_HEIGHT * 0.4f

    val y: Float = (Constants.WORLD_HEIGHT / 2f) - (height / 2f)


    var currentLane: Int = 1

    fun getGunPosition(lane: Int): Pair<Float, Float> {
        val gunX = x + width * 0.4f
        val laneData = laneSystem.getLane(lane)
        val gunY = laneData.centerY
        return Pair(gunX, gunY)
    }

    fun render(batch: SpriteBatch) {
        val activeTexture = if (currentLane == 1) textureCyan else textureMagenta
        batch.draw(activeTexture, x - width / 2f, y, width, height)
    }

    fun dispose() {
        textureCyan.dispose()
        textureMagenta.dispose()
    }
}
