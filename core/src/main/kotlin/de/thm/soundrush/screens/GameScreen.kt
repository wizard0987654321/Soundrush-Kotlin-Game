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

    private val shapeRenderer = ShapeRenderer()

    private val laneSystem = LaneSystem(Constants.WORLD_HEIGHT, 5)
    private val audioManager = AudioManager()
    private val levelManager = LevelManager(laneSystem)

    private lateinit var player: Player
    private lateinit var background: Background

    private lateinit var inputSystem: InputSystem
    private lateinit var collisionSystem: CollisionSystem
    private lateinit var gameRenderer: GameRenderer

    // Pause System
    private var isPaused = false
    private lateinit var pauseOverlay: PauseOverlay

    private var isPlaying = false
    private var startTimer = 0f

    private var isGameFinished = false
    private var endTimer = 0f

    private var renderTime: Float = 0f

    override fun show() {
        // --- STOP MENU MUSIC HERE ---
        // This ensures the menu music stops exactly when the game starts.
        game.menuMusic?.stop()
        // -----------------------------

        val levelData = LevelConfiguration.getLevelById(levelId)
        Gdx.app.log("GameScreen", "Starte Level: ${levelData.name}")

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

        levelManager.loadLevel(levelData.levelDataPath)
        audioManager.load(levelData.musicBackPath, levelData.musicLeadPath)

        gameRenderer = GameRenderer(game.batch, shapeRenderer, player, background, levelManager)
        inputSystem = InputSystem(player)
        inputSystem.setUiViewport(gameRenderer.uiViewport)
        gameRenderer.inputSystem = inputSystem
        collisionSystem = CollisionSystem(levelManager, player, audioManager, inputSystem)
        Gdx.input.inputProcessor = inputSystem

        // Pause Overlay erstellen
        pauseOverlay = PauseOverlay(
            onResume = { resumeGame() },
            onExit = { exitToLevelSelect() }
        )

        Gdx.app.log("GameScreen", "All systems initialized & linked.")
    }

    override fun render(delta: Float) {

        // Check if pause was pressed
        if (inputSystem.isPausePressed) {
            inputSystem.resetPausePressed()
            pauseGame()
        }

        if (!isPaused) {
            updateLogic(delta)
        }

        if (isGameFinished && endTimer > 2.0f) {
            return
        }

        // Always render the game (even when paused)
        if (::gameRenderer.isInitialized) {
            gameRenderer.render(renderTime)
        }

        // Render Pause Overlay on top
        if (isPaused) {
            pauseOverlay.render()
        }

        inputSystem.clearTap()
    }

    private fun pauseGame() {
        isPaused = true
        audioManager.pause()
        pauseOverlay.show()
    }

    private fun resumeGame() {
        isPaused = false
        audioManager.resume()
        Gdx.input.inputProcessor = inputSystem
    }

    private fun exitToLevelSelect() {
        dispose()
        // When going back, LevelSelectionScreen will restart the menu music automatically
        game.setScreen(LevelSelectionScreen(game))
    }

    private fun updateLogic(delta: Float) {
        val songPosition = if (isPlaying) audioManager.position else 0f
        val adjustedTime = max(0f, songPosition - Constants.AUDIO_LATENCY_OFFSET)
        renderTime = adjustedTime
        val currentX = adjustedTime * Constants.SCROLL_SPEED

        gameRenderer.camera.position.x = currentX + (gameRenderer.viewport.worldWidth * 0.3f)
        gameRenderer.camera.position.y = gameRenderer.viewport.worldHeight / 2f
        gameRenderer.camera.update()
        gameRenderer.uiCamera.update()

        player.setPositionX(currentX + Constants.PLAYER_VISUAL_OFFSET_X)
        player.update(delta)

        if (!isPlaying) {
            startTimer += delta
            if (startTimer > 1.0f) {
                audioManager.start()
                isPlaying = true
            }
            return
        }

        if (audioManager.isSongFinished() || isGameFinished) {
            isGameFinished = true
            endTimer += delta

            if (endTimer > 2.0f) {
                dispose()
                // Return to main menu on game finish (logic from your code)
                game.setScreen(MainMenuScreen(game))
                return
            }
        }
        if (::inputSystem.isInitialized) {
            inputSystem.currentInputTime = adjustedTime
        }
        levelManager.updateSpawning(adjustedTime, 4.0f)
        levelManager.cleanUp(currentX)
        audioManager.update(delta)
        collisionSystem.checkTiming(adjustedTime)
    }

    override fun resize(width: Int, height: Int) {
        if (::gameRenderer.isInitialized) gameRenderer.resize(width, height)
        if (::inputSystem.isInitialized) inputSystem.resize(width, height)
        if (::pauseOverlay.isInitialized) pauseOverlay.resize(width, height)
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
        if (::pauseOverlay.isInitialized) pauseOverlay.dispose()
    }

    override fun pause() {
        pauseGame()
    }

    override fun resume() {}
}
