package de.thm.soundrush.ui.overlays

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.viewport.Viewport
import de.thm.soundrush.gameplay.state.CountdownState
import de.thm.soundrush.util.I18n

class CountdownOverlay(
    private val state: CountdownState,
    private val font: BitmapFont
) {
    init {
        font.data.setScale(8f)
    }

    fun render(batch: SpriteBatch, shapeRenderer: ShapeRenderer, viewport: Viewport) {
        if (state.isFinished) return

        val centerX = viewport.worldWidth / 2f
        val centerY = viewport.worldHeight / 2f
        val displayNumber = state.displayNumber
        val text = if (displayNumber > 0) displayNumber.toString() else I18n.t("countdown.go")

        // Removed dark overlay - no dimming during countdown

        batch.begin()
        font.color = when (displayNumber) {
            3 -> Color.RED
            2 -> Color.YELLOW
            1 -> Color.GREEN
            else -> Color.CYAN
        }

        val textWidth = if (displayNumber > 0) 50f else 150f
        font.draw(batch, text, centerX - textWidth / 2f, centerY + 50f)
        batch.end()
    }

    fun dispose() {}
}
