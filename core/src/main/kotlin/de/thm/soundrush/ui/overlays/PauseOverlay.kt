package de.thm.soundrush.ui.overlays

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.viewport.ScreenViewport
import de.thm.soundrush.app.Main  // NEU: Import Main

class PauseOverlay(
    private val game: Main,  // NEU: Main als Parameter!
    private val onResume: () -> Unit,
    private val onExit: () -> Unit
) : InputAdapter() {

    private val shapeRenderer = ShapeRenderer()
    private val batch = SpriteBatch()

    private val camera = OrthographicCamera()
    private val viewport = ScreenViewport(camera)

    private val resumeBounds = Rectangle()
    private val menuBounds = Rectangle()

    private val buttonSize = 250f

    private val texResume get() = game.assets.getButton("resume")
    private val texMenu get() = game.assets.getButton("menu")

    private val touchPoint = Vector3()

    init {
        // Textures are loaded by AssetManager
    }

    fun show() {
        Gdx.input.inputProcessor = this
    }

    fun hide() {
        // Explicitly reset input processor to prevent race condition
        Gdx.input.inputProcessor = null
    }

    fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)

        val centerX = width / 2f
        val centerY = height / 2f
        val spacing = 60f

        resumeBounds.set(
            centerX - buttonSize - spacing,
            centerY - buttonSize / 2,
            buttonSize,
            buttonSize
        )

        menuBounds.set(
            centerX + spacing,
            centerY - buttonSize / 2,
            buttonSize,
            buttonSize
        )
    }

    fun render() {
        viewport.apply()

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = Color(0f, 0f, 0f, 0.7f)
        shapeRenderer.rect(0f, 0f, viewport.worldWidth, viewport.worldHeight)
        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        batch.projectionMatrix = camera.combined
        batch.begin()
        batch.setColor(Color.WHITE)

        batch.draw(texResume, resumeBounds.x, resumeBounds.y, resumeBounds.width, resumeBounds.height)
        batch.draw(texMenu, menuBounds.x, menuBounds.y, menuBounds.width, menuBounds.height)

        batch.end()
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
        viewport.unproject(touchPos)

        if (resumeBounds.contains(touchPos.x, touchPos.y)) {
            game.assets.playClick()  // NEU: Click-Sound!
            onResume()
            return true
        }
        if (menuBounds.contains(touchPos.x, touchPos.y)) {
            game.assets.playClick()  // NEU: Click-Sound!
            onExit()
            return true
        }
        return true
    }

    fun dispose() {
        shapeRenderer.dispose()
        batch.dispose()
    }
}
