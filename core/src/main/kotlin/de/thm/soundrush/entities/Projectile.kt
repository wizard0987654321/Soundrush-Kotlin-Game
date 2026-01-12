package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.utils.Constants
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Vector2

class Projectile(
    val lane: Int,
    private val startX: Float,
    private val startY: Float,
    private val targetX: Float,
    private val targetCenterY: Float,
    private val laneHeight: Float
) {
    var x: Float = startX
    var y: Float = startY

    var isFinished: Boolean = false
    var hasHit: Boolean = false

    private val speed = Constants.PROJECTILE_SPEED
    private val width = 0.8f
    private val height = laneHeight * 0.15f

    private val velocityX: Float
    private val velocityY: Float
    private val rotation: Float

    init {
        val dx = targetX - startX
        val realDy = targetCenterY - startY

        val flatnessFactor = 0.6f
        val dy = realDy * flatnessFactor

        val distance = kotlin.math.sqrt(dx * dx + dy * dy)

        velocityX = (dx / distance) * speed
        velocityY = (dy / distance) * speed

        rotation = MathUtils.atan2(velocityY, velocityX) * MathUtils.radiansToDegrees
    }

    fun update(delta: Float) {
        if (isFinished) return

        x += velocityX * delta
        y += velocityY * delta

        // Projektil hat Ziel erreicht oder ist zu weit
        if (x >= targetX) {
            x = targetX
            y = targetCenterY
            isFinished = true
        }
    }

    fun render(shapeRenderer: ShapeRenderer) {
        if (isFinished) return

        // Laser-Glow (farbig)
        val glowColor = if (lane == 1) Color.CYAN else Color.MAGENTA
        shapeRenderer.color = Color(glowColor.r, glowColor.g, glowColor.b, 0.4f)
        shapeRenderer.rect(
            x - width / 2f, y - height * 1.5f,
            width / 2f, height * 1.5f,
            width + 0.2f, height * 3f,
            1f, 1f, rotation
        )

        shapeRenderer.color = Color.WHITE
        shapeRenderer.rect(
            x - width / 2f, y - height / 2f,
            width / 2f, height / 2f,
            width, height,
            1f, 1f, rotation
        )
    }
}
