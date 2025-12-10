package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.entities.Background
import de.thm.soundrush.entities.Player
import de.thm.soundrush.systems.*
import de.thm.soundrush.utils.Constants
import de.thm.soundrush.utils.Constants.AUDIO_LATENCY_OFFSET // Import prüfen
import kotlin.math.max

class GameScreen(val levelPath: String, val audioBackPath: String, val audioLeadPath: String, val levelId: Int) : Screen {

    private val batch = SpriteBatch()
    private val shapeRenderer = ShapeRenderer()

    private val laneSystem = LaneSystem(Constants.WORLD_HEIGHT, 5)
    private val audioManager = AudioManager()
    private val levelManager = LevelManager(laneSystem)

    private lateinit var player: Player
    private lateinit var background: Background

    // Systeme
    private lateinit var inputSystem: InputSystem
    private lateinit var collisionSystem: CollisionSystem
    private lateinit var gameRenderer: GameRenderer

    private var isPlaying = false
    private var startTimer = 0f

    override fun show() {
        // 1. Entities
        player = Player(Texture("sprites/testimage.png"), laneSystem)
        val bgTex = Texture("images/backgrounds/test_forest_background.png")
        background = Background(bgTex, bgTex, bgTex, bgTex, bgTex, bgTex, Constants.WORLD_HEIGHT)

        // 2. Manager laden
        levelManager.loadLevel(levelPath)
        audioManager.load(audioBackPath, audioLeadPath)

        // --- HIER IST DER FIX: KORREKTE REIHENFOLGE ---

        // SCHRITT A: Renderer erstellen (OHNE InputSystem).
        // Das erstellt uiViewport und uiCamera.
        gameRenderer = GameRenderer(batch, shapeRenderer, player, background, laneSystem, levelManager, audioManager)

        // SCHRITT B: InputSystem erstellen.
        // Jetzt können wir auf gameRenderer.uiViewport zugreifen!
        inputSystem = InputSystem(player, gameRenderer.uiViewport)

        // SCHRITT C: InputSystem in den Renderer zurückfüttern.
        gameRenderer.inputSystem = inputSystem

        // SCHRITT D: CollisionSystem erstellen
        collisionSystem = CollisionSystem(levelManager, player, audioManager)

        // SCHRITT E: Input aktivieren
        Gdx.input.inputProcessor = inputSystem

        Gdx.app.log("GameScreen", "All systems initialized correctly.")
    }

    override fun render(delta: Float) {
        if (!isPlaying) {
            startTimer += delta
            if (startTimer > 1.0f) { audioManager.play(); isPlaying = true }
            return
        }

        val rawTime = audioManager.position
        val syncedTime = max(0f, rawTime - Constants.AUDIO_LATENCY_OFFSET)
        val currentX = syncedTime * Constants.SCROLL_SPEED

        // Updates
        gameRenderer.camera.position.x = currentX + (gameRenderer.viewport.worldWidth * 0.3f)
        gameRenderer.camera.position.y = gameRenderer.viewport.worldHeight / 2f
        gameRenderer.camera.update()
        gameRenderer.uiCamera.update()

        player.setPositionX(currentX)
        player.update(delta)

        levelManager.updateSpawning(syncedTime, 4.0f)
        levelManager.cleanUp(currentX)
        audioManager.update(delta)

        // Logik
        collisionSystem.checkTiming(syncedTime, inputSystem.isActionTriggered)

        // Render
        gameRenderer.render(syncedTime)

        // Cleanup Input
        inputSystem.updateAndReset()
    }

    override fun resize(width: Int, height: Int) {
        // Erst Viewports im Renderer updaten
        gameRenderer.resize(width, height)
        // Dann Input System updaten (braucht die neue Bildschirmgröße für Buttons)
        inputSystem.resize(width, height)
    }

    override fun hide() {
        Gdx.input.inputProcessor = null
        audioManager.stop()
    }

    override fun dispose() {
        batch.dispose()
        shapeRenderer.dispose()
        audioManager.dispose()
        background.dispose()
        player.texture.dispose()
    }

    override fun pause() {}
    override fun resume() {}
}
