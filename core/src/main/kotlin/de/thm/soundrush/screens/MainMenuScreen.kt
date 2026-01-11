package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.viewport.FillViewport
import de.thm.soundrush.Main

class MainMenuScreen(private val game: Main) : Screen {

    private val camera = OrthographicCamera()
    private val viewport = FillViewport(1920f, 1080f, camera)

    private val playButton = Rectangle(0f, 0f, 400f, 400f)
    private val statsButton = Rectangle(0f, 0f, 220f, 220f)
    private val settingsButton = Rectangle(0f, 0f, 220f, 220f)

    private var stateTime = 0f

    // Texturen aus AssetManager holen
    private val backgroundTexture: Texture get() = game.assets.splashBackgroundTexture
    private val titleTexture: Texture get() = game.assets.titleTexture
    private val play: Texture get() = game.assets.getButton("play")
    private val playPressed: Texture get() = game.assets.getButton("play_pressed")
    private val stats: Texture get() = game.assets.getButton("leaderboard")
    private val statsPressed: Texture get() = game.assets.getButton("leaderboard_pressed")
    private val settings: Texture get() = game.assets.getButton("settings")
    private val settingsPressed: Texture get() = game.assets.getButton("settings_pressed")

    override fun show() {
        game.assets.menuMusic?.let {
            if (!it.isPlaying) it.play()
        }
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        stateTime += delta
        viewport.apply()
        game.batch.projectionMatrix = camera.combined

        val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
        viewport.unproject(touchPos)
        val isTouching = Gdx.input.isTouched

        // Button Positions
        val centerX = 1920f / 2
        val centerY = (1080f / 2) - 150f
        val padding = 30f

        playButton.setPosition(centerX - playButton.width / 2, centerY - playButton.height / 2)
        statsButton.setPosition(playButton.x - statsButton.width - padding, centerY - statsButton.height / 2)
        settingsButton.setPosition(playButton.x + playButton.width + padding, centerY - settingsButton.height / 2)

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

        // Input
        if (Gdx.input.justTouched()) {
            when {
                playButton.contains(touchPos.x, touchPos.y) -> {
                    game.setScreen(LevelSelectionScreen(game))
                }
                statsButton.contains(touchPos.x, touchPos.y) -> {
                    println("Stats clicked")
                }
                settingsButton.contains(touchPos.x, touchPos.y) -> {
                    println("Settings clicked")
                }
            }
        }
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
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}

    // KEIN dispose() für Texturen - AssetManager macht das!
    override fun dispose() {}
}
