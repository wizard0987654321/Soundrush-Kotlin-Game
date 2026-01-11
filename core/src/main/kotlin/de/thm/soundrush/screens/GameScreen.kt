package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import de.thm.soundrush.Main
import de.thm.soundrush.data.LevelConfiguration
import de.thm.soundrush.entities.Background
import de.thm.soundrush.entities.Player
import de.thm.soundrush.systems.*
import de.thm.soundrush.utils.Constants
import kotlin.math.max

class GameScreen(
    private val game: Main,
    private val levelId: Int
) : Screen {

    private val shapeRenderer = ShapeRenderer()

    private val laneSystem = LaneSystem(Constants.WORLD_HEIGHT)
    private val audioManager = AudioManager()
    private val levelManager = LevelManager(laneSystem)
    private val effectManager = EffectManager(laneSystem)
    private val screenShake = ScreenShake()
    private val countdown = Countdown()
    private val scoreManager = ScoreManager()
    private val comboMilestone = ComboMilestone()

    private lateinit var player: Player
    private lateinit var background: Background
    private lateinit var inputSystem: InputSystem
    private lateinit var collisionSystem: CollisionSystem
    private lateinit var gameRenderer: GameRenderer

    private var isPaused = false
    private lateinit var pauseOverlay: PauseOverlay

    // --- PAUSE BUTTON ASSETS ---
    private lateinit var btnPause: Texture
    private lateinit var btnPausePressed: Texture
    private val pauseButtonBounds = Rectangle()
    private val pauseButtonSize = 140f
    // ---------------------------

    private var isPlaying = false
    private var currentTime = 0f
    private var isGameFinished = false
    private var endTimer = 0f
    private lateinit var levelName: String
    private val touchPoint = Vector3()

    override fun show() {

        val levelData = LevelConfiguration.getLevelById(levelId)
        levelName = levelData.name
        Gdx.app.log("GameScreen", "Starting Level: $levelName")

        scoreManager.reset()
        comboMilestone.reset()

        // --- PAUSE BUTTONS ---
        try {
            btnPause = Texture(Gdx.files.internal("images/buttons/btn_pause.png"))
            btnPausePressed = Texture(Gdx.files.internal("images/buttons/btn_pause_pressed.png"))
        } catch (e: Exception) {
            Gdx.app.error("GameScreen", "Pause buttons not found!", e)
            btnPause = Texture(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888)
            btnPausePressed = btnPause
        }

        // --- LOAD PLAYER (Fixed) ---
        // Removed the try-catch fallback. If "player_1.png" is missing, the game will now
        // crash with an error telling you exactly where it is looking, instead of showing the old char.
        if (Gdx.files.internal("player/player_1.png").exists()) {
            player = Player(Texture(Gdx.files.internal("player/player_1.png")), laneSystem)
        } else {
            // Try alternate path if folder structure is different (common issue)
            // Check if it is inside "images/player/" instead
            if (Gdx.files.internal("images/player/player_1.png").exists()) {
                player = Player(Texture(Gdx.files.internal("images/player/player_1.png")), laneSystem)
            } else {
                throw RuntimeException("Could not find 'player_1.png'! Please check if the file is in 'assets/player/' or 'assets/images/player/'.")
            }
        }

        val texBack1 = Texture(Gdx.files.internal(levelData.backLayer1Path))
        val texBack2 = Texture(Gdx.files.internal(levelData.backLayer2Path))
        val texMid1 = Texture(Gdx.files.internal(levelData.middleLayer1Path))
        val texMid2 = Texture(Gdx.files.internal(levelData.middleLayer2Path))
        val texFront1 = Texture(Gdx.files.internal(levelData.frontLayer1Path))
        val texFront2 = Texture(Gdx.files.internal(levelData.frontLayer2Path))

        background = Background(
            texBack1, texBack2, texMid1, texMid2, texFront1, texFront2, Constants.WORLD_HEIGHT
        )

        levelManager.loadLevel(levelData.levelDataPath)
        audioManager.load(levelData.musicBackPath, levelData.musicLeadPath)

        inputSystem = InputSystem()
        collisionSystem = CollisionSystem(
            levelManager, audioManager, effectManager,
            player, screenShake, scoreManager
        )

        gameRenderer = GameRenderer(
            game.batch, shapeRenderer, player, background,
            levelManager, laneSystem, collisionSystem, effectManager,
            inputSystem, screenShake, countdown, scoreManager, comboMilestone
        )

        inputSystem.setUiViewport(gameRenderer.uiViewport)

        pauseOverlay = PauseOverlay(
            onResume = { resumeGame() },
            onExit = { exitToLevelSelect() }
        )

        Gdx.input.inputProcessor = inputSystem
    }

    override fun render(delta: Float) {
        // 1. INSTANT TOUCH CHECK (No Delay)
        if (::gameRenderer.isInitialized && !isPaused) {
            if (Gdx.input.justTouched()) {
                gameRenderer.uiViewport.unproject(touchPoint.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f))
                if (pauseButtonBounds.contains(touchPoint.x, touchPoint.y)) {
                    pauseGame()
                    return
                }
            }
        }

        if (inputSystem.isPausePressed) {
            inputSystem.resetPausePressed()
            if (!isPaused) pauseGame()
        }

        if (!isPaused) {
            updateLogic(delta)
        }

        if (isGameFinished && endTimer > 2.0f) return

        // Render Game
        gameRenderer.render(currentTime, delta)

        // 2. RENDER PAUSE BUTTON (UI Layer)
        if (::gameRenderer.isInitialized && !isPaused) {
            val batch = game.batch
            val uiCam = gameRenderer.uiCamera

            val oldMatrix = batch.projectionMatrix.cpy()
            batch.projectionMatrix = uiCam.combined
            batch.begin()

            // IMPORTANT: Set Color to WHITE so it doesn't look gray/pressed
            batch.setColor(Color.WHITE)

            var textureToDraw = btnPause

            // Only show pressed texture if touching AND hovering
            if (Gdx.input.isTouched()) {
                gameRenderer.uiViewport.unproject(touchPoint.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f))
                if (pauseButtonBounds.contains(touchPoint.x, touchPoint.y)) {
                    textureToDraw = btnPausePressed
                }
            }

            batch.draw(textureToDraw, pauseButtonBounds.x, pauseButtonBounds.y, pauseButtonBounds.width, pauseButtonBounds.height)
            batch.end()

            batch.projectionMatrix = oldMatrix
        }

        if (isPaused) {
            pauseOverlay.render()
        }
    }

    private fun updateLogic(delta: Float) {
        background.update(delta)
        comboMilestone.update(delta)

        if (!countdown.isFinished) {
            countdown.update(delta)
            return
        }

        if (!isPlaying) {
            audioManager.play()
            isPlaying = true
        }

        val songPosition = audioManager.position
        currentTime = max(0f, songPosition - Constants.AUDIO_LATENCY_OFFSET)

        if (inputSystem.tappedLane >= 0) {
            collisionSystem.shoot(inputSystem.tappedLane, currentTime)
            inputSystem.resetTap()
            comboMilestone.checkMilestone(scoreManager.combo)
        }

        collisionSystem.checkMisses(currentTime)

        levelManager.updateSpawning(currentTime)
        levelManager.cleanUp(currentTime)
        effectManager.update(delta)
        audioManager.update(delta)

        if (audioManager.isSongFinished() || isGameFinished) {
            isGameFinished = true
            endTimer += delta
            if (endTimer > 1.5f) {
                showResultScreen()
            }
        }
    }

    private fun showResultScreen() {
        dispose()
        game.setScreen(ResultScreen(game, scoreManager, levelId, levelName))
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

    override fun resize(width: Int, height: Int) {
        gameRenderer.resize(width, height)
        inputSystem.resize(width, height)
        pauseOverlay.resize(width, height)

        // Update Button Position
        val padding = 30f
        if (::gameRenderer.isInitialized) {
            pauseButtonBounds.set(
                gameRenderer.uiViewport.worldWidth - pauseButtonSize - padding,
                gameRenderer.uiViewport.worldHeight - pauseButtonSize - padding,
                pauseButtonSize,
                pauseButtonSize
            )
        }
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
        gameRenderer.dispose()
        pauseOverlay.dispose()
        countdown.dispose()
        effectManager.clear()

        if (::btnPause.isInitialized) btnPause.dispose()
        if (::btnPausePressed.isInitialized) btnPausePressed.dispose()
    }

    override fun pause() {
        if (!isPaused && isPlaying) {
            pauseGame()
        }
    }

    override fun resume() {}
}
