package de.thm.soundrush.gameplay.systems

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer

class ComboMilestone(
    private val onShieldTrigger: () -> Unit = {}  // Callback for shield activation
) {

    private var currentMilestoneText: String = ""
    private var milestoneTime: Float = 0f
    private var milestoneColor: Color = Color.WHITE

    private val milestones = listOf(10, 25, 50, 100, 150, 200, 300, 500)
    private var lastCombo: Int = 0

    fun checkMilestone(combo: Int) {
        if (combo <= lastCombo) {
            lastCombo = combo
            return
        }

        for (milestone in milestones) {
            if (combo >= milestone && lastCombo < milestone) {
                triggerMilestone(milestone)
                break
            }
        }

        lastCombo = combo
    }

    private fun triggerMilestone(milestone: Int) {
        currentMilestoneText = when (milestone) {
            10 -> "NICE! 10x"
            25 -> {
                onShieldTrigger()  // Activate shield at 25x!
                "SHIELD ACTIVATED! 25x"
            }
            50 -> {
                onShieldTrigger()  // Activate shield at 50x!
                "DOUBLE SHIELD! 50x"
            }
            100 -> "INCREDIBLE! 100x"
            150 -> "UNSTOPPABLE! 150x"
            200 -> "GODLIKE! 200x"
            300 -> "LEGENDARY! 300x"
            500 -> "IMPOSSIBLE! 500x"
            else -> "${milestone}x COMBO!"
        }

        milestoneColor = when {
            milestone == 25 || milestone == 50 -> Color(0f, 1f, 1f, 1f)  // Cyan for shield!
            milestone >= 200 -> Color.GOLD
            milestone >= 100 -> Color.MAGENTA
            else -> Color.YELLOW
        }

        milestoneTime = 1.5f
    }

    fun update(delta: Float) {
        if (milestoneTime > 0f) {
            milestoneTime -= delta
        }
    }

    fun render(shapeRenderer: ShapeRenderer, batch: SpriteBatch, font: BitmapFont, screenWidth: Float, screenHeight: Float) {
        if (milestoneTime <= 0f) return

        val progress = milestoneTime / 1.5f
        val alpha = if (progress > 0.7f) {
            (1f - progress) / 0.3f
        } else {
            (progress / 0.7f).coerceAtMost(1f)
        }

        // Hintergrund-Flash
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = Color(milestoneColor.r, milestoneColor.g, milestoneColor.b, alpha * 0.15f)
        shapeRenderer.rect(0f, screenHeight / 2f - 60f, screenWidth, 120f)
        shapeRenderer.end()

        // Text
        val scale = 3f + (1f - progress) * 1f
        font.data.setScale(scale)
        font.color = Color(milestoneColor.r, milestoneColor.g, milestoneColor.b, alpha)

        batch.begin()
        val textWidth = currentMilestoneText.length * 25f * scale / 3f
        font.draw(batch, currentMilestoneText, screenWidth / 2f - textWidth / 2f, screenHeight / 2f + 20f)
        batch.end()

        font.data.setScale(2f)
    }

    fun reset() {
        lastCombo = 0
        milestoneTime = 0f
        currentMilestoneText = ""
    }
}
