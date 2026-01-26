package de.thm.soundrush.ui.overlays

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.gameplay.state.ComboMilestoneTracker

class ComboMilestoneOverlay(
    private val tracker: ComboMilestoneTracker
) {
    fun render(
        shapeRenderer: ShapeRenderer,
        batch: SpriteBatch,
        font: BitmapFont,
        screenWidth: Float,
        screenHeight: Float
    ) {
        if (!tracker.isActive) return

        val progress = tracker.timeLeft / 1.5f
        val alpha = if (progress > 0.7f) {
            (1f - progress) / 0.3f
        } else {
            (progress / 0.7f).coerceAtMost(1f)
        }

        val color = tracker.currentColor

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = Color(color.r, color.g, color.b, alpha * 0.15f)
        shapeRenderer.rect(0f, screenHeight / 2f - 60f, screenWidth, 120f)
        shapeRenderer.end()

        val scale = 3f + (1f - progress) * 1f
        font.data.setScale(scale)
        font.color = Color(color.r, color.g, color.b, alpha)

        batch.begin()
        val textWidth = tracker.currentText.length * 25f * scale / 3f
        font.draw(batch, tracker.currentText, screenWidth / 2f - textWidth / 2f, screenHeight / 2f + 20f)
        batch.end()

        font.data.setScale(2f)
    }
}
