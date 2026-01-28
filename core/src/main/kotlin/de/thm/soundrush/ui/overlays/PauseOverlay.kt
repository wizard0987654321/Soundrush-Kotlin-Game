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
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.utils.viewport.ScreenViewport
import de.thm.soundrush.app.Main

class PauseOverlay(
    private val game: Main,
    private val onResume: () -> Unit,
    private val onExit: () -> Unit
) : InputAdapter() {

    private val camera = OrthographicCamera()
    private val viewport = ScreenViewport(camera)

    private val resumeBounds = Rectangle()
    private val menuBounds = Rectangle()
    private val settingsBounds = Rectangle()

    private val buttonSize = 250f
    private val settingsButtonSize = 120f

    private val texResume get() = game.assets.getButton("resume")
    private val texMenu get() = game.assets.getButton("menu")
    private val texSettings get() = game.assets.getButton("settings")
    private val texSettingsPressed get() = game.assets.getButton("settings_pressed")

    private val touchPoint = Vector3()

    // Settings overlay state
    private var isSettingsOpen = false
    private val settingsOverlay = SettingsOverlay(game, viewport, onClose = { closeSettings() })
    private var settingsStage: Stage? = null

    init {
        // Textures are loaded by AssetManager
    }

    fun show() {
        isSettingsOpen = false
        if (settingsStage == null) {
            settingsStage = Stage(viewport)
        }
        Gdx.input.inputProcessor = this
    }

    fun hide() {
        // Explicitly reset input processor to prevent race condition
        Gdx.input.inputProcessor = null
    }

    fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        settingsOverlay.resize(width, height)
        settingsStage?.viewport?.update(width, height, true)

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

        // Settings button - top right corner with padding
        val padding = 40f
        settingsBounds.set(
            width - settingsButtonSize - padding,
            height - settingsButtonSize - padding,
            settingsButtonSize,
            settingsButtonSize
        )
    }

    private fun openSettings() {
        isSettingsOpen = true
        settingsStage?.let { stage ->
            settingsOverlay.showOn(stage)
            Gdx.input.inputProcessor = stage
        }
    }

    private fun closeSettings() {
        isSettingsOpen = false
        Gdx.input.inputProcessor = this
    }

    fun render(batch: SpriteBatch, shapeRenderer: ShapeRenderer) {
        // If settings is open, render settings overlay instead
        if (isSettingsOpen) {
            settingsStage?.act(Gdx.graphics.deltaTime)
            settingsStage?.draw()
            return
        }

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

        // Main pause buttons
        batch.draw(texResume, resumeBounds.x, resumeBounds.y, resumeBounds.width, resumeBounds.height)
        batch.draw(texMenu, menuBounds.x, menuBounds.y, menuBounds.width, menuBounds.height)

        // Settings button (top right) - check if hovered
        val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
        viewport.unproject(touchPos)
        val isSettingsHovered = Gdx.input.isTouched && settingsBounds.contains(touchPos.x, touchPos.y)
        batch.draw(
            if (isSettingsHovered) texSettingsPressed else texSettings,
            settingsBounds.x, settingsBounds.y, settingsBounds.width, settingsBounds.height
        )

        batch.end()
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        // Don't handle input if settings is open (SettingsOverlay handles its own input)
        if (isSettingsOpen) return false

        val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
        viewport.unproject(touchPos)

        if (resumeBounds.contains(touchPos.x, touchPos.y)) {
            game.assets.playClick()
            onResume()
            return true
        }
        if (menuBounds.contains(touchPos.x, touchPos.y)) {
            game.assets.playClick()
            onExit()
            return true
        }
        if (settingsBounds.contains(touchPos.x, touchPos.y)) {
            game.assets.playClick()
            openSettings()
            return true
        }
        return true
    }

    fun dispose() {
        settingsOverlay.dispose()
        settingsStage?.dispose()
    }
}
