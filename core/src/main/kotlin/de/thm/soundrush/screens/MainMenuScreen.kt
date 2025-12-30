package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.viewport.FillViewport
import com.badlogic.gdx.utils.viewport.Viewport
import de.thm.soundrush.Main

class MainMenuScreen(private val game: Main) : Screen {

    private var backgroundTexture: Texture
    private var titleTexture: Texture

    private val camera = OrthographicCamera()
    private val viewport: Viewport
    private val WORLD_WIDTH = 1920f
    private val WORLD_HEIGHT = 1080f

    private val playButton = Rectangle(0f, 0f, 400f, 400f)
    private val statsButton = Rectangle(0f, 0f, 220f, 220f)
    private val settingsButton = Rectangle(0f, 0f, 220f, 220f)

    private var stateTime = 0f

    private var play: Texture
    private var playPressed: Texture
    private var stats: Texture
    private var statsPressed: Texture
    private var settings: Texture
    private var settingsPressed: Texture

    init {
        viewport = FillViewport(WORLD_WIDTH, WORLD_HEIGHT, camera)

        backgroundTexture = Texture(Gdx.files.internal("images/backgrounds/splash_background.jpeg"))
        titleTexture = Texture(Gdx.files.internal("images/title.png"))

        play = Texture(Gdx.files.internal("images/buttons/btn_play.png"))
        playPressed = Texture(Gdx.files.internal("images/buttons/btn_play_pressed.png"))

        stats = Texture(Gdx.files.internal("images/buttons/btn_leaderboard.png"))
        statsPressed = Texture(Gdx.files.internal("images/buttons/btn_leaderboard_pressed.png"))

        settings = Texture(Gdx.files.internal("images/buttons/btn_settings.png"))
        settingsPressed = Texture(Gdx.files.internal("images/buttons/btn_settings_pressed.png"))
    }

    override fun show() {
        if (game.menuMusic?.isPlaying == false) {
            game.menuMusic?.play()
        }
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        stateTime += delta

        viewport.apply()

        // Fix: Use game.batch instead of just batch
        game.batch.projectionMatrix = camera.combined

        game.batch.begin()

        // Draw Background (Darker)
        game.batch.setColor(0.75f, 0.75f, 0.75f, 1f)
        game.batch.draw(backgroundTexture, 0f, 0f, viewport.worldWidth, viewport.worldHeight)

        // Reset Color
        game.batch.setColor(1f, 1f, 1f, 1f)

        val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
        viewport.unproject(touchPos)

        val isTouching = Gdx.input.isTouched

        // This function was missing before!
        drawAnimatedButton(game.batch, statsButton, stats, statsPressed, touchPos, isTouching, false)
        drawAnimatedButton(game.batch, playButton, play, playPressed, touchPos, isTouching, true)
        drawAnimatedButton(game.batch, settingsButton, settings, settingsPressed, touchPos, isTouching, false)

        // Logo Logic
        val logoWidth = WORLD_WIDTH * 0.5f
        val logoHeight = logoWidth * (titleTexture.height.toFloat() / titleTexture.width.toFloat())
        val logoX = (WORLD_WIDTH - logoWidth) / 2
        val logoY = (WORLD_HEIGHT / 2) + 150f

        game.batch.draw(titleTexture, logoX, logoY, logoWidth, logoHeight)

        game.batch.end()

        // Button Positions
        val centerX = WORLD_WIDTH / 2
        val centerY = (WORLD_HEIGHT / 2) - 150f
        val padding = 30f

        playButton.setPosition(centerX - playButton.width / 2, centerY - playButton.height / 2)
        statsButton.setPosition(playButton.x - statsButton.width - padding, centerY - statsButton.height / 2)
        settingsButton.setPosition(playButton.x + playButton.width + padding, centerY - settingsButton.height / 2)

        if (Gdx.input.justTouched()) {
            if (playButton.contains(touchPos.x, touchPos.y)) {
                game.setScreen(LevelSelectionScreen(game))
            }
            if (statsButton.contains(touchPos.x, touchPos.y)) println("Stats clicked")
            if (settingsButton.contains(touchPos.x, touchPos.y)) println("Settings clicked")
        }
    }

    // --- HELPER FUNCTION WAS MISSING ---
    private fun drawAnimatedButton(batch: com.badlogic.gdx.graphics.g2d.SpriteBatch, rect: Rectangle, texUp: Texture, texDown: Texture, touchPos: Vector3, isGlobalTouch: Boolean, shouldPulse: Boolean) {
        val isPressed = isGlobalTouch && rect.contains(touchPos.x, touchPos.y)
        val currentScale = if (isPressed) 1.15f else if (shouldPulse) 1.0f + (kotlin.math.sin(stateTime * 5f) * 0.05f) else 1.0f
        val dw = rect.width * currentScale
        val dh = rect.height * currentScale
        val dx = rect.x + (rect.width - dw) / 2
        val dy = rect.y + (rect.height - dh) / 2

        if (isPressed) batch.setColor(0.9f, 0.9f, 0.9f, 1f)
        batch.draw(if (isPressed) texDown else texUp, dx, dy, dw, dh)
        batch.setColor(1f, 1f, 1f, 1f)
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}

    override fun dispose() {
        backgroundTexture.dispose()
        titleTexture.dispose()
        play.dispose()
        playPressed.dispose()
        stats.dispose()
        statsPressed.dispose()
        settings.dispose()
        settingsPressed.dispose()
    }
}
