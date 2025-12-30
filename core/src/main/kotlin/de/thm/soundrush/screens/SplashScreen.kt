package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.utils.viewport.FillViewport
import de.thm.soundrush.Main

class SplashScreen(private val game: Main) : Screen {

    private val batch = SpriteBatch()
    private val camera = OrthographicCamera()
    private val viewport = FillViewport(1920f, 1080f, camera)

    private var splashTexture: Texture? = null

    private var timer = 0f
    private val SPLASH_DURATION = 2.5f

    override fun show() {
        try {
            splashTexture = Texture(Gdx.files.internal("images/backgrounds/splash_background.jpeg"))

            if (game.menuMusic == null) {
                game.menuMusic = Gdx.audio.newMusic(Gdx.files.internal("music/mainmenu_soundtrack.ogg"))
                game.menuMusic?.isLooping = true
                game.menuMusic?.volume = 0.5f
            }

        } catch (e: Exception) {
            Gdx.app.error("SplashScreen", "Fehler", e)
        }
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        timer += delta

        if (timer > 1.0f && game.menuMusic?.isPlaying == false) {
            game.menuMusic?.play()
        }

        // --- ÜBERGANG ZUM MENÜ ---
        if (timer > SPLASH_DURATION) {
            game.setScreen(MainMenuScreen(game))
            dispose()
            return
        }

        viewport.apply()
        batch.projectionMatrix = camera.combined

        batch.begin()
        if (splashTexture != null) {
            batch.draw(splashTexture, 0f, 0f, viewport.worldWidth, viewport.worldHeight)
        }
        batch.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}

    override fun dispose() {
        batch.dispose()
        splashTexture?.dispose()
    }
}
