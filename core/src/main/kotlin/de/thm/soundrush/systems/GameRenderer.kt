package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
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

    // Cameras
    val camera = OrthographicCamera()
    val viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)

    val uiCamera = OrthographicCamera()
    val uiViewport = ScreenViewport(uiCamera)

    fun render(renderTime: Float) {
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

        batch.end()

        // 2. WORLD (Shapes/Platforms)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)

        for (platform in levelManager.activePlatforms) {
            // Optimization: Only draw platforms visible on screen
            if (platform.startX > camera.position.x - viewport.worldWidth &&
                platform.startX < camera.position.x + viewport.worldWidth) {
                platform.render(shapeRenderer, renderTime)
            }
        }

        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        // --- REMOVED: renderPauseButton() ---
        // We now rely on GameScreen.kt to draw the button image.
    }

    fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        uiViewport.update(width, height, true)
    }
}
