package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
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
    private val muteButton = Rectangle(0f, 0f, 220f, 220f)

    private var stateTime = 0f
    private var isMuted = false

    // --- EXISTING ASSETS (From AssetManager) ---
    private val backgroundTexture: Texture get() = game.assets.splashBackgroundTexture
    private val titleTexture: Texture get() = game.assets.titleTexture
    private val play: Texture get() = game.assets.getButton("play")
    private val playPressed: Texture get() = game.assets.getButton("play_pressed")
    private val stats: Texture get() = game.assets.getButton("leaderboard")
    private val statsPressed: Texture get() = game.assets.getButton("leaderboard_pressed")

    // --- NEW ASSETS (Loaded Locally) ---
    private lateinit var btnUnmute: Texture
    private lateinit var btnUnmutePressed: Texture
    private lateinit var btnMute: Texture
    private lateinit var btnMutePressed: Texture

    init {
        try {
            btnUnmute = Texture(Gdx.files.internal("images/buttons/btn_unmute.png"))
            btnUnmutePressed = Texture(Gdx.files.internal("images/buttons/btn_unmute_pressed.png"))
            btnMute = Texture(Gdx.files.internal("images/buttons/btn_mute.png"))
            btnMutePressed = Texture(Gdx.files.internal("images/buttons/btn_mute_pressed.png"))
        } catch (e: Exception) {
            Gdx.app.error("MainMenu", "Mute buttons missing!", e)
            val pix = com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888)
            pix.setColor(Color.WHITE); pix.fill()
            btnUnmute = Texture(pix)
            btnUnmutePressed = btnUnmute
            btnMute = btnUnmute
            btnMutePressed = btnUnmute
        }
    }

    override fun show() {
        if (!isMuted) {
            game.assets.menuMusic?.let {
                if (!it.isPlaying) {
                    it.volume = 1f
                    it.play()
                }
            }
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

        // --- Layout ---
        val centerX = 1920f / 2
        val centerY = (1080f / 2) - 150f
        val padding = 30f

        playButton.setPosition(centerX - playButton.width / 2, centerY - playButton.height / 2)
        statsButton.setPosition(playButton.x - statsButton.width - padding, centerY - statsButton.height / 2)
        muteButton.setPosition(playButton.x + playButton.width + padding, centerY - muteButton.height / 2)

        game.batch.begin()

        // Background
        game.batch.setColor(0.75f, 0.75f, 0.75f, 1f)
        game.batch.draw(backgroundTexture, 0f, 0f, viewport.worldWidth, viewport.worldHeight)
        game.batch.setColor(1f, 1f, 1f, 1f)

        // --- BUTTONS ---
        drawAnimatedButton(statsButton, stats, statsPressed, touchPos, isTouching, false)
        drawAnimatedButton(playButton, play, playPressed, touchPos, isTouching, true)

        val currentMuteNormal = if (isMuted) btnMute else btnUnmute
        val currentMutePressed = if (isMuted) btnMutePressed else btnUnmutePressed

        drawAnimatedButton(muteButton, currentMuteNormal, currentMutePressed, touchPos, isTouching, false)

        // Logo
        val logoWidth = 1920f * 0.5f
        val logoHeight = logoWidth * (titleTexture.height.toFloat() / titleTexture.width.toFloat())
        val logoX = (1920f - logoWidth) / 2
        val logoY = (1080f / 2) + 150f

        game.batch.draw(titleTexture, logoX, logoY, logoWidth, logoHeight)

        game.batch.end()

        // --- INPUT HANDLING (NEU: Mit Click-Sounds!) ---
        if (Gdx.input.justTouched()) {
            when {
                playButton.contains(touchPos.x, touchPos.y) -> {
                    game.assets.playClick()  // NEU: Click-Sound!
                    game.setScreenAndDispose(LevelSelectionScreen(game))
                }
                statsButton.contains(touchPos.x, touchPos.y) -> {
                    game.assets.playClick()  // NEU: Click-Sound!
                    println("Stats clicked")
                }
                muteButton.contains(touchPos.x, touchPos.y) -> {
                    game.assets.playClick()  // NEU: Click-Sound!
                    toggleMute()
                }
            }
        }
    }

    private fun toggleMute() {
        isMuted = !isMuted
        val music = game.assets.menuMusic

        if (isMuted) {
            music?.volume = 0f
            game.assets.setSoundsEnabled(false)  // NEU: Deaktiviert auch die Sound-Effekte!
        } else {
            music?.volume = 1f
            game.assets.setSoundsEnabled(true)   // NEU: Aktiviert Sound-Effekte wieder!
            if (music?.isPlaying == false) music.play()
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

    override fun dispose() {
        if (::btnUnmute.isInitialized) btnUnmute.dispose()
        if (::btnUnmutePressed.isInitialized) btnUnmutePressed.dispose()
        if (::btnMute.isInitialized) btnMute.dispose()
        if (::btnMutePressed.isInitialized) btnMutePressed.dispose()
    }
}
