package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.Main
import de.thm.soundrush.entities.Background
import de.thm.soundrush.entities.Player
import de.thm.soundrush.systems.*
import de.thm.soundrush.utils.Constants
import kotlin.math.max
import de.thm.soundrush.data.LevelConfiguration

class GameScreen(
    private val game: Main,
    val levelId: Int
) : Screen {

    // --- TOOLS ---
    // ENTFERNT: private val batch = SpriteBatch()
    private val shapeRenderer = ShapeRenderer()

    // --- LOGIC SYSTEMS (Stateless / Data) ---
    private val laneSystem = LaneSystem(Constants.WORLD_HEIGHT, 5)
    private val audioManager = AudioManager()
    private val levelManager = LevelManager(laneSystem)

    // --- ENTITIES (Lateinit, werden in show() erstellt) ---
    private lateinit var player: Player
    private lateinit var background: Background

    // --- GAME SYSTEMS (Lateinit) ---
    private lateinit var inputSystem: InputSystem
    private lateinit var collisionSystem: CollisionSystem
    private lateinit var gameRenderer: GameRenderer

    // --- GAME STATE ---
    private var isPlaying = false
    private var startTimer = 0f

    // Song Ende Logik
    private var isGameFinished = false
    private var endTimer = 0f

    // Zeit-Synchronisation für den Renderer
    private var renderTime: Float = 0f

    override fun show() {
        val levelData = LevelConfiguration.getLevelById(levelId)
        Gdx.app.log("GameScreen", "Starte Level: ${levelData.name}")

        // 1. Entities initialisieren
        player = Player(Texture("sprites/testimage.png"), laneSystem)

        val texBack1 = Texture(Gdx.files.internal(levelData.backLayer1Path))
        val texBack2 = Texture(Gdx.files.internal(levelData.backLayer2Path))

        val texMid1 = Texture(Gdx.files.internal(levelData.middleLayer1Path))
        val texMid2 = Texture(Gdx.files.internal(levelData.middleLayer2Path))

        val texFront1 = Texture(Gdx.files.internal(levelData.frontLayer1Path))
        val texFront2 = Texture(Gdx.files.internal(levelData.frontLayer2Path))

        background = Background(
            back1 = texBack1,
            back2 = texBack2,
            mid1 = texMid1,
            mid2 = texMid2,
            front1 = texFront1,
            front2 = texFront2,
            worldHeight = Constants.WORLD_HEIGHT
        )

        // 2. Manager laden
        levelManager.loadLevel(levelData.levelDataPath)
        audioManager.load(levelData.musicBackPath, levelData.musicLeadPath)

        // 3. SYSTEM INITIALISIERUNG
        gameRenderer = GameRenderer(game.batch, shapeRenderer, player, background, laneSystem, levelManager, audioManager)  // ← game.batch
        inputSystem = InputSystem(player, gameRenderer.uiViewport)
        gameRenderer.inputSystem = inputSystem
        collisionSystem = CollisionSystem(levelManager, player, audioManager)
        Gdx.input.inputProcessor = inputSystem

        Gdx.app.log("GameScreen", "All systems initialized & linked.")
    }

    override fun render(delta: Float) {
        updateLogic(delta)

        if (isGameFinished && endTimer > 2.0f) {
            return
        }

        if (::gameRenderer.isInitialized) {
            gameRenderer.render(renderTime)
        }

        if (::inputSystem.isInitialized) {
            inputSystem.updateAndReset()
        }
    }

    private fun updateLogic(delta: Float) {
        // --- ZEIT & POSITION IMMER BERECHNEN (auch während Countdown) ---
        val rawTime = if (isPlaying) audioManager.position else 0f
        val syncedTime = max(0f, rawTime - Constants.AUDIO_LATENCY_OFFSET)
        renderTime = syncedTime
        val currentX = syncedTime * Constants.SCROLL_SPEED

        // Kamera & Player Position IMMER setzen
        gameRenderer.camera.position.x = currentX + (gameRenderer.viewport.worldWidth * 0.3f)
        gameRenderer.camera.position.y = gameRenderer.viewport.worldHeight / 2f
        gameRenderer.camera.update()
        gameRenderer.uiCamera.update()

        player.setPositionX(currentX)
        player.update(delta)

        // --- START VERZÖGERUNG ---
        if (!isPlaying) {
            startTimer += delta
            if (startTimer > 1.0f) {
                audioManager.play()
                isPlaying = true
            }
            return  // Keine weitere Logik während Countdown
        }

        // --- SONG ENDE CHECK ---
        if (audioManager.isSongFinished() || isGameFinished) {
            isGameFinished = true
            endTimer += delta

            if (endTimer > 2.0f) {
                dispose()
                game.setScreen(MainMenuScreen(game))
                return
            }
        }

        // --- SYSTEM UPDATES ---
        levelManager.updateSpawning(syncedTime, 4.0f)
        levelManager.cleanUp(currentX)
        audioManager.update(delta)
        collisionSystem.checkTiming(syncedTime)
    }

    override fun resize(width: Int, height: Int) {
        if (::gameRenderer.isInitialized) gameRenderer.resize(width, height)
        if (::inputSystem.isInitialized) inputSystem.resize(width, height)
    }

    override fun hide() {
        Gdx.input.inputProcessor = null
        audioManager.stop()
    }

    override fun dispose() {

        shapeRenderer.dispose()
        audioManager.dispose()
        background.dispose()
        player.texture.dispose()
    }

    override fun pause() {}
    override fun resume() {}
}
