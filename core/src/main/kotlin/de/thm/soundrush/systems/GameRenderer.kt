package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Circle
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
    private val laneSystem: LaneSystem,
    private val levelManager: LevelManager,
    private val audioManager: AudioManager
    // WICHTIG: inputSystem HIER ENTFERNT!
) {

    // WICHTIG: HIER EINGEFÜGT!
    // Wir versprechen, dass wir diese Variable setzen, BEVOR wir render() aufrufen.
    lateinit var inputSystem: InputSystem

    // Kameras
    val camera = OrthographicCamera()
    val viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)

    val uiCamera = OrthographicCamera()
    val uiViewport = ScreenViewport(uiCamera)

    fun render(renderTime: Float) {
        ScreenUtils.clear(Color.BLACK)

        // 1. WELT (Bilder)
        viewport.apply()
        batch.projectionMatrix = camera.combined
        batch.begin()

        if (audioManager.isMelodyActive) batch.setColor(1f, 1f, 1f, 1f)
        else batch.setColor(0.4f, 0.4f, 0.5f, 1f)

        background.render(batch, camera.position.x, viewport.worldWidth, viewport.worldHeight)
        batch.setColor(Color.WHITE)
        player.render(batch)
        batch.end()

        // 2. WELT (Linien)
        shapeRenderer.projectionMatrix = camera.combined
        Gdx.gl.glLineWidth(4f)
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line)
        laneSystem.render(shapeRenderer, viewport.worldWidth, camera.position.x - viewport.worldWidth/2)

        for (platform in levelManager.activePlatforms) {
            if (platform.startX > camera.position.x - viewport.worldWidth &&
                platform.startX < camera.position.x + viewport.worldWidth) {
                platform.render(shapeRenderer, renderTime)
            }
        }
        shapeRenderer.end()
        Gdx.gl.glLineWidth(1f)

        // 3. UI
        // HIER greifen wir auf inputSystem zu. Bis render() aufgerufen wird,
        // muss es gesetzt sein!
        if (::inputSystem.isInitialized) {
            renderUI()
        }
    }

    private fun renderUI() {
        uiViewport.apply()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = uiCamera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)

        drawButton(inputSystem.actionButton, inputSystem.isActionPressed, Color.CYAN)
        drawButton(inputSystem.upButton, inputSystem.isUpPressed, Color.ORANGE)
        drawButton(inputSystem.downButton, inputSystem.isDownPressed, Color.ORANGE)

        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)
    }

    private fun drawButton(circle: Circle, isPressed: Boolean, color: Color) {
        if(isPressed) shapeRenderer.color = Color(color.r, color.g, color.b, 0.8f)
        else shapeRenderer.color = Color(color.r, color.g, color.b, 0.4f)
        shapeRenderer.circle(circle.x, circle.y, circle.radius)
    }

    fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        uiViewport.update(width, height, true)
    }
}
