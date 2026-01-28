package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.viewport.FillViewport
import de.thm.soundrush.app.Main
import de.thm.soundrush.util.Constants

class SplashScreen(private val game: Main) : Screen {

    private val camera = OrthographicCamera()
    private val viewport = FillViewport(1920f, 1080f, camera)
    private val shapeRenderer = ShapeRenderer()

    private var timer = 0f
    private val SPLASH_DURATION = 1.5f
    private val FADE_IN_DURATION = 0.6f
    private var fadeInTime = 0f
    private var assetsLoaded = false
    private var loadStarted = false
    private var transitionStarted = false

    override fun show() {
        // Assets im Hintergrund laden
    }

    override fun render(delta: Float) {


        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        timer += delta
        fadeInTime += delta

        // Assets erst nach dem Fade-In laden, damit der Fade nicht "einfriert"
        if (!assetsLoaded && !loadStarted && fadeInTime >= FADE_IN_DURATION) {
            loadStarted = true
            game.assets.loadAll()
            assetsLoaded = true
        }

        // Musik starten
        if (assetsLoaded && game.assets.menuMusic?.isPlaying == false) {
            game.assets.menuMusic?.play()
        }

        // Übergang zum Menü
        if (timer > SPLASH_DURATION && assetsLoaded && !transitionStarted) {
            transitionStarted = true
            val nextScreen = if (Constants.DEBUG_START_RESULT_SCREEN) {
                ResultScreen.withTestData(game)
            } else {
                MainMenuScreen(game)
            }
            game.setScreen(FadeTransitionScreen(game, this, nextScreen))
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

        // Smooth fade-in overlay (black -> transparent)
        val progress = (fadeInTime / FADE_IN_DURATION).coerceIn(0f, 1f)
        val overlayAlpha = 1f - smoothStep(progress)
        if (overlayAlpha > 0f) {
            Gdx.gl.glEnable(GL20.GL_BLEND)
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
            shapeRenderer.projectionMatrix = camera.combined
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
            shapeRenderer.color = Color(0f, 0f, 0f, overlayAlpha)
            shapeRenderer.rect(0f, 0f, viewport.worldWidth, viewport.worldHeight)
            shapeRenderer.end()
            Gdx.gl.glDisable(GL20.GL_BLEND)
        }
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
    override fun dispose() {
        shapeRenderer.dispose()
    }

    private fun smoothStep(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }
}
