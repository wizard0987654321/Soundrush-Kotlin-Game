package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.viewport.ScreenViewport
import de.thm.soundrush.app.Main

class FadeTransitionScreen(
    private val game: Main,
    private val from: Screen,
    private val to: Screen,
    private val fadeOutDuration: Float = 0.3f,
    private val fadeInDuration: Float = 0.3f
) : Screen {

    private val camera = OrthographicCamera()
    private val viewport = ScreenViewport(camera)
    private val shapeRenderer = ShapeRenderer()

    private var time = 0f
    private var didShowTo = false
    private var lastWidth = Gdx.graphics.width
    private var lastHeight = Gdx.graphics.height
    private val totalDuration = fadeOutDuration + fadeInDuration

    override fun show() {
        Gdx.input.inputProcessor = null
    }

    override fun render(delta: Float) {
        time += delta
        val outDur = fadeOutDuration.coerceAtLeast(0.0001f)
        val inDur = fadeInDuration.coerceAtLeast(0.0001f)
        val rawAlpha = when {
            time <= outDur -> (time / outDur).coerceIn(0f, 1f)
            else -> (1f - ((time - outDur) / inDur)).coerceIn(0f, 1f)
        }
        val alpha = smoothStep(rawAlpha)

        if (time <= outDur) {
            from.render(delta)
        } else {
            if (!didShowTo) {
                to.show()
                to.resize(lastWidth, lastHeight)
                didShowTo = true
            }
            to.render(delta)
        }

        // Fade overlay
        viewport.apply()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        shapeRenderer.projectionMatrix = camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = Color(0f, 0f, 0f, alpha)
        shapeRenderer.rect(0f, 0f, viewport.worldWidth, viewport.worldHeight)
        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        if (time >= totalDuration) {
            if (!didShowTo) {
                to.show()
                to.resize(lastWidth, lastHeight)
                didShowTo = true
            }
            // Prevent double show(): to.show() was already called during the fade
            game.setScreenAndDisposeNoShow(to)
            from.dispose()
        }
    }

    override fun resize(width: Int, height: Int) {
        lastWidth = width
        lastHeight = height
        viewport.update(width, height, true)
        if (didShowTo) {
            to.resize(width, height)
        }
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}

    override fun dispose() {
        shapeRenderer.dispose()
    }

    private fun smoothStep(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }
}
