package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.badlogic.gdx.utils.viewport.ScreenViewport
import de.thm.soundrush.entities.Background
import de.thm.soundrush.entities.Player
import de.thm.soundrush.utils.Constants

class GameRenderer(
    private val batch: SpriteBatch,
    private val shapeRenderer: ShapeRenderer,
    private val player: Player,
    private val background: Background,
    private val levelManager: LevelManager,
) {

    lateinit var inputSystem: InputSystem

    // NEU: Noten-Textur
    private val noteTexture = Texture("images/notes/note1test.png")

    // Cameras
    val camera = OrthographicCamera()
    val viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)

    val uiCamera = OrthographicCamera()
    val uiViewport = ScreenViewport(uiCamera)

    // Score Font
    private val scoreFont = BitmapFont()

    init {
        scoreFont.data.setScale(2.5f)
    }

    fun render(renderTime: Float, scoreManager: ScoreManager) {
        ScreenUtils.clear(Color.BLACK)

        // 1. WORLD (Images)
        viewport.apply()
        batch.projectionMatrix = camera.combined
        batch.begin()

        // Draw Background
        background.render(batch, camera.position.x, viewport.worldWidth, viewport.worldHeight)

        // Draw Player
        batch.setColor(Color.WHITE)
        player.render(batch)

        // NEU: Draw Platforms mit Textur
        for (platform in levelManager.activePlatforms) {
            if (platform.startX > camera.position.x - viewport.worldWidth &&
                platform.startX < camera.position.x + viewport.worldWidth) {
                platform.renderTexture(batch, noteTexture)
            }
        }

        batch.end()

        // 2. WORLD (Shapes/Platforms)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)

        // NEU: Render Shapes (falls Platform beides braucht)
        for (platform in levelManager.activePlatforms) {
            if (platform.startX > camera.position.x - viewport.worldWidth &&
                platform.startX < camera.position.x + viewport.worldWidth) {
                platform.renderShapes(shapeRenderer, renderTime)
            }
        }

        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        // 3. UI (Score Anzeige)
        uiViewport.apply()
        renderScore(scoreManager)
    }

    fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        uiViewport.update(width, height, true)
    }

    private fun renderScore(scoreManager: ScoreManager) {
        batch.projectionMatrix = uiCamera.combined
        batch.begin()

        scoreFont.color = Color.CYAN

        val scoreText = "SCORE: ${scoreManager.currentScore}"
        val padding = 30f
        val x = uiViewport.worldWidth - 400f
        val y = uiViewport.worldHeight - padding

        scoreFont.draw(batch, scoreText, x, y)

        if (scoreManager.combo > 0) {
            scoreFont.color = Color.YELLOW
            val comboText = "COMBO: ${scoreManager.combo}x"
            scoreFont.draw(batch, comboText, x, y - 60f)
        }

        batch.end()
    }

    fun dispose() {
        noteTexture.dispose()
        scoreFont.dispose()
    }
}
