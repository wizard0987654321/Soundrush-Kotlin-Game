package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Circle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.viewport.ScreenViewport

class PauseOverlay(
    private val onResume: () -> Unit,
    private val onExit: () -> Unit
) : InputAdapter() {

    private val shapeRenderer = ShapeRenderer()
    private val font = BitmapFont()

    private val camera = OrthographicCamera()
    private val viewport = ScreenViewport(camera)

    // Buttons
    private val resumeButton = Circle()
    private val exitButton = Circle()

    init {
        font.data.setScale(2f)
    }

    fun show() {
        Gdx.input.inputProcessor = this
    }

    fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)

        val centerX = width / 2f
        val centerY = height / 2f
        val buttonRadius = 80f
        val spacing = 200f

        // Resume links, Exit rechts
        resumeButton.set(centerX - spacing / 2, centerY, buttonRadius)
        exitButton.set(centerX + spacing / 2, centerY, buttonRadius)
    }

    fun render() {
        viewport.apply()

        // Dunkler Overlay-Hintergrund
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)

        // Halbtransparenter schwarzer Hintergrund
        shapeRenderer.color = Color(0f, 0f, 0f, 0.7f)
        shapeRenderer.rect(0f, 0f, viewport.worldWidth, viewport.worldHeight)

        // Resume Button (Grün)
        shapeRenderer.color = Color.GREEN
        shapeRenderer.circle(resumeButton.x, resumeButton.y, resumeButton.radius)

        // Exit Button (Rot)
        shapeRenderer.color = Color.RED
        shapeRenderer.circle(exitButton.x, exitButton.y, exitButton.radius)

        shapeRenderer.end()

        // Icons zeichnen
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)

        // Play-Symbol im Resume Button (Dreieck)
        shapeRenderer.color = Color.WHITE
        val playSize = resumeButton.radius * 0.5f
        shapeRenderer.triangle(
            resumeButton.x - playSize * 0.5f, resumeButton.y - playSize,
            resumeButton.x - playSize * 0.5f, resumeButton.y + playSize,
            resumeButton.x + playSize, resumeButton.y
        )

        // Liste-Symbol im Exit Button (3 Linien)
        shapeRenderer.color = Color.WHITE
        val lineWidth = exitButton.radius * 0.6f
        val lineHeight = 8f
        val lineSpacing = 20f

        shapeRenderer.rect(exitButton.x - lineWidth / 2, exitButton.y + lineSpacing - lineHeight / 2, lineWidth, lineHeight)
        shapeRenderer.rect(exitButton.x - lineWidth / 2, exitButton.y - lineHeight / 2, lineWidth, lineHeight)
        shapeRenderer.rect(exitButton.x - lineWidth / 2, exitButton.y - lineSpacing - lineHeight / 2, lineWidth, lineHeight)

        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
        viewport.unproject(touchPos)

        if (resumeButton.contains(touchPos.x, touchPos.y)) {
            onResume()
            return true
        }
        if (exitButton.contains(touchPos.x, touchPos.y)) {
            onExit()
            return true
        }
        return false
    }

    fun dispose() {
        shapeRenderer.dispose()
        font.dispose()
    }
}
