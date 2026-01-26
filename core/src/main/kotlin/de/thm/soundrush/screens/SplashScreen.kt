package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.utils.viewport.FillViewport
import de.thm.soundrush.app.Main

class SplashScreen(private val game: Main) : Screen {

    private val camera = OrthographicCamera()
    private val viewport = FillViewport(1920f, 1080f, camera)

    private var timer = 0f
    private val SPLASH_DURATION = 1.5f
    private var assetsLoaded = false

    override fun show() {
        // Assets im Hintergrund laden
    }

    override fun render(delta: Float) {


        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        timer += delta

        // Assets laden nach kurzer Verzögerung (damit Splash sichtbar ist)
        if (!assetsLoaded && timer > 0.1f) {
            game.assets.loadAll()
            assetsLoaded = true
        }

        // Musik starten
        if (assetsLoaded && game.assets.menuMusic?.isPlaying == false) {
            game.assets.menuMusic?.play()
        }

        // Übergang zum Menü
        if (timer > SPLASH_DURATION && assetsLoaded) {
            game.setScreenAndDispose(MainMenuScreen(game))
            return
        }


        viewport.apply()
        camera.update()
        game.batch.projectionMatrix = camera.combined


        game.batch.begin()

        game.batch.draw(
            game.splashTexture,
            0f, 0f,
            viewport.worldWidth, viewport.worldHeight
        )
        game.batch.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
    override fun dispose() {}
}
