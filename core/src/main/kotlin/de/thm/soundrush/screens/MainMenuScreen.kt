package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.utils.viewport.FillViewport
import de.thm.soundrush.app.Main
import de.thm.soundrush.ui.overlays.SettingsOverlay

class MainMenuScreen(private val game: Main) : Screen {

    private val camera = OrthographicCamera()
    private val viewport = FillViewport(1920f, 1080f, camera)

    private val playButton = Rectangle(0f, 0f, 400f, 400f)
    private val statsButton = Rectangle(0f, 0f, 220f, 220f)
    private val settingsButton = Rectangle(0f, 0f, 220f, 220f) // Renamed back to Settings

    private var stateTime = 0f

    // UI State
    private var isSettingsOpen = false
    private lateinit var settingsOverlay: SettingsOverlay
    private lateinit var settingsStage: Stage

    // --- ASSETS ---
    private val backgroundTexture: Texture get() = game.assets.splashBackgroundTexture
    private val titleTexture: Texture get() = game.assets.titleTexture
    private val play: Texture get() = game.assets.getButton("play")
    private val playPressed: Texture get() = game.assets.getButton("play_pressed")
    private val stats: Texture get() = game.assets.getButton("leaderboard")
    private val statsPressed: Texture get() = game.assets.getButton("leaderboard_pressed")

    // Reverted to Settings Gear Icon
    private val settings: Texture get() = game.assets.getButton("settings")
    private val settingsPressed: Texture get() = game.assets.getButton("settings_pressed")

    override fun show() {
        // Init Overlay
        settingsStage = Stage(viewport, game.batch)
        settingsOverlay = SettingsOverlay(game, viewport, onClose = { closeSettings() })

        // Apply saved volume and start music
        game.assets.menuMusic?.let {
            val savedVolume = de.thm.soundrush.app.PreferencesManager.masterVolume * de.thm.soundrush.app.PreferencesManager.musicVolume
            it.volume = savedVolume
            if (!it.isPlaying && savedVolume > 0f) {
                it.play()
            }
        }

        setupInput()
    }

    private fun setupInput() {
        if (!isSettingsOpen) {
            // Main Menu Input
            Gdx.input.inputProcessor = object : com.badlogic.gdx.InputAdapter() {
                override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                    handleInput(screenX, screenY)
                    return true
                }
            }
        } else {
            // Overlay Input
            settingsOverlay.showOn(settingsStage)
            Gdx.input.inputProcessor = settingsStage
        }
    }

    override fun render(delta: Float) {
        update(delta)

        beginFrame()
        renderUi()

        // Draw Overlay on top if open
        if (isSettingsOpen) {
            settingsStage.act(delta)
            settingsStage.draw()
        }

        endFrame()
    }

    private fun update(delta: Float) {
        if (!isSettingsOpen) {
            stateTime += delta
        }
        updateCamera()
        updateLayout()
    }

    private fun updateCamera() {
        viewport.apply()
        camera.update()
        game.batch.projectionMatrix = camera.combined
    }

    private fun updateLayout() {
        val centerX = 1920f / 2
        val centerY = (1080f / 2) - 150f
        val padding = 30f

        playButton.setPosition(centerX - playButton.width / 2, centerY - playButton.height / 2)
        statsButton.setPosition(playButton.x - statsButton.width - padding, centerY - statsButton.height / 2)
        settingsButton.setPosition(playButton.x + playButton.width + padding, centerY - settingsButton.height / 2)
    }

    private fun beginFrame() {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
    }

    private fun renderUi() {
        val touchPos = getTouchPos()
        val isTouching = Gdx.input.isTouched && !isSettingsOpen // Only animate if not covered by settings

        game.batch.begin()

        // Background
        game.batch.setColor(0.75f, 0.75f, 0.75f, 1f)
        game.batch.draw(backgroundTexture, 0f, 0f, viewport.worldWidth, viewport.worldHeight)
        game.batch.setColor(1f, 1f, 1f, 1f)

        // Buttons
        drawAnimatedButton(statsButton, stats, statsPressed, touchPos, isTouching, false)
        drawAnimatedButton(playButton, play, playPressed, touchPos, isTouching, true)
        drawAnimatedButton(settingsButton, settings, settingsPressed, touchPos, isTouching, false)

        // Logo
        val logoWidth = 1920f * 0.5f
        val logoHeight = logoWidth * (titleTexture.height.toFloat() / titleTexture.width.toFloat())
        val logoX = (1920f - logoWidth) / 2
        val logoY = (1080f / 2) + 150f
        game.batch.draw(titleTexture, logoX, logoY, logoWidth, logoHeight)

        game.batch.end()
    }

    private fun endFrame() {
        game.batch.setColor(1f, 1f, 1f, 1f)
    }

    private fun handleInput(screenX: Int, screenY: Int) {
        val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
        viewport.unproject(touchPos)

        game.assets.playClick()

        when {
            playButton.contains(touchPos.x, touchPos.y) -> {
                game.setScreen(FadeTransitionScreen(game, this, LevelSelectionScreen(game)))
            }
            statsButton.contains(touchPos.x, touchPos.y) -> {
                // ToDo: Stats
            }
            settingsButton.contains(touchPos.x, touchPos.y) -> {
                openSettings()
            }
        }
    }

    private fun openSettings() {
        isSettingsOpen = true
        setupInput() // Switches input processor to Overlay
    }

    private fun closeSettings() {
        isSettingsOpen = false
        setupInput() // Switches input processor back to MainMenu
    }

    private fun getTouchPos(): Vector3 {
        val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
        viewport.unproject(touchPos)
        return touchPos
    }

    private fun drawAnimatedButton(
        rect: Rectangle,
        texUp: Texture,
        texDown: Texture,
        touchPos: Vector3,
        isGlobalTouch: Boolean,
        shouldPulse: Boolean
    ) {
        val isPressed = isGlobalTouch && rect.contains(touchPos.x, touchPos.y)
        val currentScale = when {
            isPressed -> 1.15f
            shouldPulse -> 1.0f + (kotlin.math.sin(stateTime * 5f) * 0.05f).toFloat()
            else -> 1.0f
        }

        val dw = rect.width * currentScale
        val dh = rect.height * currentScale
        val dx = rect.x + (rect.width - dw) / 2
        val dy = rect.y + (rect.height - dh) / 2

        if (isPressed) game.batch.setColor(0.9f, 0.9f, 0.9f, 1f)
        game.batch.draw(if (isPressed) texDown else texUp, dx, dy, dw, dh)
        game.batch.setColor(1f, 1f, 1f, 1f)
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        settingsStage.viewport.update(width, height, true)
        settingsOverlay.resize(width, height)
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}

    override fun dispose() {
        settingsOverlay.dispose()
        settingsStage.dispose()
    }
}
