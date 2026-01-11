package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.utils.Constants

class Projectile(
    val lane: Int,
    private val startX: Float,
    private val targetX: Float,
    private val laneY: Float,
    private val laneHeight: Float
) {
    var x: Float = startX
    var isFinished: Boolean = false
    var hasHit: Boolean = false

    private val speed = Constants.PROJECTILE_SPEED
    private val width = 0.8f
    private val height = laneHeight * 0.15f

    fun update(delta: Float) {
        if (isFinished) return

        x += speed * delta

        // Projektil hat Ziel erreicht oder ist zu weit
        if (x >= targetX) {
            isFinished = true
        }
    }

    fun render(shapeRenderer: ShapeRenderer) {
        if (isFinished) return

        val centerY = laneY + laneHeight / 2f

        // Laser-Kern (hell)
        shapeRenderer.color = Color.WHITE
        shapeRenderer.rect(x - width / 2f, centerY - height / 2f, width, height)

        // Laser-Glow (farbig)
        val glowColor = if (lane == 1) Color.CYAN else Color.MAGENTA
        shapeRenderer.color = Color(glowColor.r, glowColor.g, glowColor.b, 0.5f)
        shapeRenderer.rect(x - width / 2f - 0.1f, centerY - height - 0.05f, width + 0.2f, height * 3f)

        // Trail (Schweif)
        shapeRenderer.color = Color(glowColor.r, glowColor.g, glowColor.b, 0.3f)
        shapeRenderer.rect(x - width * 2f, centerY - height / 2f, width * 1.5f, height)
    }
}
