package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.badlogic.gdx.utils.viewport.Viewport
import de.thm.soundrush.Main

class MainMenuScreen(private val game: Main) : Screen {

    private lateinit var backgroundTexture: Texture
    private lateinit var titleTexture: Texture

    private val camera = OrthographicCamera()
    private val viewport: Viewport
    private val MIN_WORLD_WIDTH = 1920f
    private val MIN_WORLD_HEIGHT = 1080f

    private val playButton = Rectangle(0f, 0f, 400f, 400f)
    private val statsButton = Rectangle(0f, 0f, 220f, 220f)
    private val settingsButton = Rectangle(0f, 0f, 220f, 220f)

    private var stateTime = 0f

    private lateinit var play: Texture
    private lateinit var playPressed: Texture
    private lateinit var stats: Texture
    private lateinit var statsPressed: Texture
    private lateinit var settings: Texture
    private lateinit var settingsPressed: Texture

    init {
        viewport = ExtendViewport(MIN_WORLD_WIDTH, MIN_WORLD_HEIGHT, camera)

        backgroundTexture = Texture(Gdx.files.internal("images/backgrounds/mainmenu_background.png"))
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
        Gdx.gl.glClearColor(0.15f, 0.1f, 0.3f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        stateTime += delta

        viewport.apply()
        camera.update()
        game.batch.projectionMatrix = camera.combined
        game.batch.begin()

        val worldWidth = viewport.worldWidth
        val worldHeight = viewport.worldHeight
        game.batch.draw(backgroundTexture, camera.position.x - worldWidth / 2, camera.position.y - worldHeight / 2, worldWidth, worldHeight)

        val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
        viewport.unproject(touchPos)
        val isTouching = Gdx.input.isTouched

        drawAnimatedButton(game.batch, statsButton, stats, statsPressed, touchPos, isTouching, false)
        drawAnimatedButton(game.batch, playButton, play, playPressed, touchPos, isTouching, true)
        drawAnimatedButton(game.batch, settingsButton, settings, settingsPressed, touchPos, isTouching, false)

        val logoWidth = MIN_WORLD_WIDTH * 0.5f
        val logoHeight = logoWidth * (titleTexture.height.toFloat() / titleTexture.width.toFloat())
        game.batch.draw(titleTexture, camera.position.x - logoWidth/2, camera.position.y + MIN_WORLD_HEIGHT/2 - logoHeight - 100f, logoWidth, logoHeight)

        game.batch.end()

        val centerX = camera.position.x
        val centerY = camera.position.y - 150f
        val padding = 30f
        playButton.setPosition(centerX - playButton.width / 2, centerY - playButton.height / 2)
        statsButton.setPosition(playButton.x - statsButton.width - padding, centerY - statsButton.height / 2)
        settingsButton.setPosition(playButton.x + playButton.width + padding, centerY - settingsButton.height / 2)

        if (Gdx.input.justTouched()) {
            if (playButton.contains(touchPos.x, touchPos.y)) {
                // WICHTIG: Musik NICHT stoppen. Einfach weitergeben.
                game.setScreen(LevelSelectionScreen(game))
            }
            if (statsButton.contains(touchPos.x, touchPos.y)) println("Stats clicked")
            if (settingsButton.contains(touchPos.x, touchPos.y)) println("Settings clicked")
        }
    }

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

    override fun resize(width: Int, height: Int) { viewport.update(width, height, true) }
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
