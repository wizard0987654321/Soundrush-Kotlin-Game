package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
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
    private val scoreManager = ScoreManager()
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

    // --- PAUSE BUTTON ASSETS ---
    private lateinit var btnPause: Texture
    private lateinit var btnPausePressed: Texture
    private val pauseButtonBounds = Rectangle()
    private val pauseButtonSize = 140f
    // ---------------------------

    private var isPlaying = false
    private var startTimer = 0f
    private var isGameFinished = false
    private var endTimer = 0f
    private var renderTime: Float = 0f

    // Used for touch calculation
    private val touchPoint = Vector3()

    override fun show() {
        game.menuMusic?.stop()

        // --- LOAD BUTTONS ---
        try {
            // IF THE BUTTON LOOKS PRESSED BY DEFAULT, SWAP THESE TWO FILE PATHS!
            btnPause = Texture(Gdx.files.internal("images/buttons/btn_pause.png"))
            btnPausePressed = Texture(Gdx.files.internal("images/buttons/btn_pause_pressed.png"))
        } catch (e: Exception) {
            Gdx.app.error("GameScreen", "Pause buttons not found!", e)
            btnPause = Texture(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888)
            btnPausePressed = btnPause
        }

        val levelData = LevelConfiguration.getLevelById(levelId)
        player = Player(Texture("sprites/testimage.png"), laneSystem)

        // Load backgrounds
        val texBack1 = Texture(Gdx.files.internal(levelData.backLayer1Path))
        val texBack2 = Texture(Gdx.files.internal(levelData.backLayer2Path))
        val texMid1 = Texture(Gdx.files.internal(levelData.middleLayer1Path))
        val texMid2 = Texture(Gdx.files.internal(levelData.middleLayer2Path))
        val texFront1 = Texture(Gdx.files.internal(levelData.frontLayer1Path))
        val texFront2 = Texture(Gdx.files.internal(levelData.frontLayer2Path))

        background = Background(texBack1, texBack2, texMid1, texMid2, texFront1, texFront2, Constants.WORLD_HEIGHT)

        levelManager.loadLevel(levelData.levelDataPath)
        audioManager.load(levelData.musicBackPath, levelData.musicLeadPath)

        gameRenderer = GameRenderer(game.batch, shapeRenderer, player, background, levelManager)
        inputSystem = InputSystem(player)
        inputSystem.setUiViewport(gameRenderer.uiViewport)
        gameRenderer.inputSystem = inputSystem
        collisionSystem = CollisionSystem(levelManager, player, audioManager, inputSystem, scoreManager)

        Gdx.input.inputProcessor = inputSystem

        pauseOverlay = PauseOverlay(
            onResume = { resumeGame() },
            onExit = { exitToLevelSelect() }
        )
    }

    override fun render(delta: Float) {
        // --- 1. INSTANT INPUT CHECK ---
        if (::gameRenderer.isInitialized && !isPaused) {
            if (Gdx.input.justTouched()) {
                gameRenderer.uiViewport.unproject(touchPoint.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f))

                if (pauseButtonBounds.contains(touchPoint.x, touchPoint.y)) {
                    pauseGame()
                    return
                }
            }
        }

        // --- 2. GAME LOGIC ---
        if (inputSystem.isPausePressed) {
            inputSystem.resetPausePressed()
            pauseGame()
        }

        if (!isPaused) {
            updateLogic(delta)
        }

        if (isGameFinished && endTimer > 2.0f) return

        // --- 3. RENDER GAME ---
        if (::gameRenderer.isInitialized) {
            gameRenderer.render(renderTime, scoreManager)

        }

        // --- 4. RENDER PAUSE BUTTON (On Top) ---
        if (::gameRenderer.isInitialized && !isPaused) {
            val batch = game.batch
            val uiCam = gameRenderer.uiCamera

            // Switch to UI Camera
            val oldMatrix = batch.projectionMatrix.cpy()
            batch.projectionMatrix = uiCam.combined

            batch.begin()
            // IMPORTANT: Reset color to WHITE to prevent tinting (which looks like pressed)
            batch.setColor(Color.WHITE)

            // Logic: Default to Normal Button
            var textureToDraw = btnPause

            // Only switch to Pressed if Touching AND Hovering
            if (Gdx.input.isTouched()) {
                gameRenderer.uiViewport.unproject(touchPoint.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f))
                if (pauseButtonBounds.contains(touchPoint.x, touchPoint.y)) {
                    textureToDraw = btnPausePressed
                }
            }

            batch.draw(textureToDraw, pauseButtonBounds.x, pauseButtonBounds.y, pauseButtonBounds.width, pauseButtonBounds.height)

            batch.end()

            // Restore matrix
            batch.projectionMatrix = oldMatrix
        }

        // --- 5. RENDER OVERLAY ---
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
                scoreManager.saveHighscore(levelId)  // NEU: Score speichern

                Gdx.app.log("GameEnd", "Final Score: ${scoreManager.currentScore} | Rank: ${scoreManager.getRank()}")

                dispose()
                game.setScreen(LevelSelectionScreen(game))  // Zu Level Selection statt Main Menu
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
        if (::gameRenderer.isInitialized) {
            gameRenderer.resize(width, height)

            // --- UPDATE BUTTON POSITION ---
            val padding = 30f
            // Ensure button is top-right
            pauseButtonBounds.set(
                gameRenderer.uiViewport.worldWidth - pauseButtonSize - padding,
                gameRenderer.uiViewport.worldHeight - pauseButtonSize - padding,
                pauseButtonSize,
                pauseButtonSize
            )
        }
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

        // Clean up our textures
        if (::btnPause.isInitialized) btnPause.dispose()
        if (::btnPausePressed.isInitialized) btnPausePressed.dispose()
    }

    override fun pause() {
        pauseGame()
    }

    override fun resume() {}
}
