package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import de.thm.soundrush.systems.LaneSystem
import de.thm.soundrush.utils.Constants

class Player(
    val texture: Texture,
    private val laneSystem: LaneSystem
) {
    val x = Constants.PLAYER_X
    val width = laneSystem.laneHeight * 0.9f
    val height = Constants.WORLD_HEIGHT * 0.6f

    val y: Float = (Constants.WORLD_HEIGHT / 2f) - (height / 2f)

    fun getGunPosition(lane: Int): Pair<Float, Float> {
        val gunX = x + width * 0.4f
        val laneData = laneSystem.getLane(lane)
        val gunY = laneData.centerY
        return Pair(gunX, gunY)
    }

    fun render(batch: SpriteBatch) {
        batch.draw(texture, x - width / 2f, y, width, height)
    }
}
