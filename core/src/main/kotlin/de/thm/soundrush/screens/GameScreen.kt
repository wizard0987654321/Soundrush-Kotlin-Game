package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import de.thm.soundrush.app.Main
import de.thm.soundrush.audio.AudioManager
import de.thm.soundrush.data.GameOptions
import de.thm.soundrush.data.LevelCatalog
import de.thm.soundrush.gameplay.effects.VfxManager
import de.thm.soundrush.gameplay.effects.ScreenShake
import de.thm.soundrush.gameplay.entities.Background
import de.thm.soundrush.gameplay.entities.Note
import de.thm.soundrush.gameplay.entities.Player
import de.thm.soundrush.gameplay.render.GameplayRenderer
import de.thm.soundrush.gameplay.state.CountdownState
import de.thm.soundrush.gameplay.systems.CollisionSystem
import de.thm.soundrush.ui.overlays.CountdownOverlay
import de.thm.soundrush.gameplay.state.ComboMilestoneTracker
import de.thm.soundrush.ui.overlays.ComboMilestoneOverlay
import de.thm.soundrush.gameplay.systems.InputSystem
import de.thm.soundrush.gameplay.systems.LaneLayout
import de.thm.soundrush.gameplay.systems.LevelController
import de.thm.soundrush.gameplay.systems.ScoreManager
import de.thm.soundrush.ui.overlays.PauseOverlay
import de.thm.soundrush.util.Constants
import de.thm.soundrush.util.I18n
import kotlin.math.max
import kotlin.math.min

class GameScreen(
    private val game: Main,
    private val options: GameOptions
) : Screen {

    private val levelId = options.levelId
    private val speedMultiplier = options.difficulty.speedMultiplier

    private val shapeRenderer = ShapeRenderer()

    private val laneLayout = LaneLayout(Constants.WORLD_HEIGHT)
    private val audioManager = AudioManager()
    private val levelController = LevelController(laneLayout, speedMultiplier)
    private val vfxManager = VfxManager(laneLayout)
    private val screenShake = ScreenShake()
    private val countdownState = CountdownState()
    private val countdownOverlay = CountdownOverlay(
        countdownState,
        game.assets.getFont("fonts/Orbitron-Bold.ttf", 14, "countdown")
    )
    private val scoreManager = ScoreManager()  // Multiplier disabled for scoring
    private val comboMilestoneTracker = ComboMilestoneTracker()
    private val comboMilestoneOverlay = ComboMilestoneOverlay(comboMilestoneTracker)

    private lateinit var player: Player
    private lateinit var background: Background
    private lateinit var inputSystem: InputSystem
    private lateinit var collisionSystem: CollisionSystem
    private lateinit var gameplayRenderer: GameplayRenderer

    private var isPaused = false
    private var gameTime = 0f  // Game time starts at 0
    private var musicStartDelay = 0f  // Per-level music start delay (loaded from Level)
    private lateinit var pauseOverlay: PauseOverlay

    private val btnPause: Texture get() = game.assets.getButton("pause")
    private val btnPausePressed: Texture get() = game.assets.getButton("pause_pressed")
    private val pauseButtonBounds = Rectangle()
    private val pauseButtonSize = 140f
    private val pauseMatrix = Matrix4()

    private var isPlaying = false
    private var currentTime = 0f
    private var isGameFinished = false
    private var isFirstFrame = true  // Skip first frame delta spike
    private var timingTransitionProgress = 0f  // For smooth timing transition (0 = gameTime-based, 1 = audio-based)
    private var endTimer = 0f
    private lateinit var levelName: String
    private val touchPoint = Vector3()
    private var lastCurrentTime = Float.NEGATIVE_INFINITY


    override fun show() {
        val levelData = initLevel()
        initGameplayState()
        initEntities(levelData)
        initSystems(levelData)
        vfxManager.warmup()
        levelController.updateSpawning(0f) // prewarm first notes to avoid initial spawn spike
        initRenderer()
        gameplayRenderer.warmup()
        warmupFirstHit()
        initUi()
        initInput()
    }

    private fun initLevel(): de.thm.soundrush.data.Level {
        val levelData = LevelCatalog.getLevelById(levelId)
        levelName = I18n.t(levelData.nameKey)
        Gdx.app.log("GameScreen", "Starting Level: $levelName")
        return levelData
    }

    private fun initGameplayState() {
        scoreManager.reset()
        comboMilestoneTracker.reset()
        isPaused = false
        isPlaying = false
        isGameFinished = false
        endTimer = 0f
        currentTime = 0f
        isFirstFrame = true
        timingTransitionProgress = 0f
    }

    private fun initEntities(levelData: de.thm.soundrush.data.Level) {
        val texCyan = game.assets.getTexture("images/player/characterModified.png")
        val texMagenta = game.assets.getTexture("images/player/characterModified2.png")
        val texBackside = game.assets.getTexture("images/player/frameSheet.png")

        player = Player(texCyan, texMagenta, texBackside, laneLayout)

        val texBack1 = game.assets.getTexture(levelData.backLayer1Path)
        val texBack2 = game.assets.getTexture(levelData.backLayer2Path)
        val texMid1 = game.assets.getTexture(levelData.middleLayer1Path)
        val texMid2 = game.assets.getTexture(levelData.middleLayer2Path)
        val texFront1 = game.assets.getTexture(levelData.frontLayer1Path)
        val texFront2 = game.assets.getTexture(levelData.frontLayer2Path)

        background = Background(texBack1, texBack2, texMid1, texMid2, texFront1, texFront2, Constants.WORLD_HEIGHT)
    }

    private fun initSystems(levelData: de.thm.soundrush.data.Level) {
        levelController.loadLevel(levelData.levelDataPath)
        val levelFolder = levelData.levelDataPath.substringBeforeLast("/")
        audioManager.loadLevel(levelFolder, levelData.spotlightVolume, levelData.backgroundVolume)

        // Load per-level music start delay
        musicStartDelay = levelData.musicStartDelay

        inputSystem = InputSystem()

        collisionSystem = CollisionSystem(
            levelController, audioManager, vfxManager,
            player, screenShake, scoreManager, game.assets
        )

        pauseOverlay = PauseOverlay(
            game,
            onResume = { resumeGame() },
            onExit = { exitToLevelSelect() }
        )
    }

    private fun initRenderer() {
        // Updated: No longer passing noteTexture, GameRenderer loads it internally
        gameplayRenderer = GameplayRenderer(
            game.batch, shapeRenderer, player, background,
            levelController, laneLayout, collisionSystem, vfxManager,
            inputSystem, screenShake, countdownOverlay, countdownState, scoreManager, comboMilestoneOverlay,
            audioManager,
            game.assets.getTexture("images/notes/noteCircle3.png"),
            game.assets.getFont("fonts/Orbitron-Regular.ttf", 14, "game-ui-regular"),
            game.assets.getFont("fonts/Orbitron-Bold.ttf", 14, "game-ui-bold")
        )
    }

    private fun initUi() {
        inputSystem.setUiViewport(gameplayRenderer.uiViewport)
        updatePauseButtonBounds()
    }

    private fun initInput() {
        Gdx.input.inputProcessor = inputSystem
    }

    private fun warmupFirstHit() {
        val dummyNote = Note(
            id = -999,
            targetTime = 0f,
            duration = 0.1f,
            laneIndex = 0,
            laneLayout = laneLayout,
            speedMultiplier = speedMultiplier
        )
        levelController.activeNotes.add(dummyNote)
        collisionSystem.shoot(dummyNote.laneIndex, dummyNote.targetTime)
        vfxManager.clear()
        levelController.activeNotes.clear()
        scoreManager.reset()
        comboMilestoneTracker.reset()
        collisionSystem.clearLastHit()
        audioManager.isMelodyActive = false
    }

    private fun updatePauseButtonBounds() {
        val padding = 30f
        pauseButtonBounds.set(
            gameplayRenderer.uiViewport.worldWidth - pauseButtonSize - padding,
            gameplayRenderer.uiViewport.worldHeight - pauseButtonSize - padding,
            pauseButtonSize,
            pauseButtonSize
        )
    }

    override fun render(delta: Float) {
        if (isGameFinished) return

        // Skip first frame to avoid delta spike from screen transition
        if (isFirstFrame) {
            isFirstFrame = false
            renderFrame(0f)  // Render once with zero delta to show initial state
            return
        }

        // Cap delta to prevent time spikes (e.g. after resume or window drag)
        val cappedDelta = min(delta, 0.033f)  // Cap at ~30fps minimum to reduce spikes

        handleInput()
        update(cappedDelta)
        renderFrame(cappedDelta)
    }
    private fun handleInput() {
        if (isPaused) return

        if (Gdx.input.justTouched()) {
            gameplayRenderer.uiViewport.unproject(
                touchPoint.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
            )
            if (pauseButtonBounds.contains(touchPoint.x, touchPoint.y)) {
                game.assets.playClick()
                pauseGame()
                return
            }
        }

        if (inputSystem.isPausePressed) {
            inputSystem.resetPausePressed()
            pauseGame()
        }
    }

    private fun update(delta: Float) {
        if (isPaused || isGameFinished) return
        updateLogic(delta)
    }

    private fun renderFrame(delta: Float) {
        if (isGameFinished) return

        gameplayRenderer.render(currentTime, delta)

        if (isPaused) {
            pauseOverlay.render(game.batch, shapeRenderer)
        } else {
            renderPauseButton()
        }
    }

    private fun renderPauseButton() {
        if (isPaused) return

        val batch = game.batch
        val uiCam = gameplayRenderer.uiCamera

        pauseMatrix.set(batch.projectionMatrix)
        batch.projectionMatrix = uiCam.combined

        batch.begin()
        batch.setColor(Color.WHITE)

        val tex = if (Gdx.input.isTouched()) {
            gameplayRenderer.uiViewport.unproject(
                touchPoint.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
            )
            if (pauseButtonBounds.contains(touchPoint.x, touchPoint.y)) btnPausePressed else btnPause
        } else btnPause

        batch.draw(tex, pauseButtonBounds.x, pauseButtonBounds.y, pauseButtonBounds.width, pauseButtonBounds.height)
        batch.end()

        batch.projectionMatrix = pauseMatrix
    }


    private fun updateLogic(delta: Float) {
        if (Constants.SHOW_COMBO) {
            comboMilestoneTracker.update(delta)
        }

        if(isGameFinished) return

        // Update countdown (but don't pause game logic)
        if (!countdownState.isFinished) {
            countdownState.update(delta)
        }

        // Game time runs from 0
        gameTime += delta

        // Start music after delay (0 = immediate, 3 = after countdown, 6 = 3s after countdown)
        if (!isPlaying && gameTime >= musicStartDelay) {
            audioManager.play()
            isPlaying = true
            timingTransitionProgress = 0f  // Start smooth transition
        }

        // Smooth transition between gameTime-based and audio-based timing
        // This prevents the "jump" when switching timing sources
        val gameTimeBasedCurrent = gameTime - musicStartDelay - Constants.AUDIO_LATENCY_OFFSET
        val audioBasedCurrent = audioManager.position - Constants.AUDIO_LATENCY_OFFSET

        currentTime = if (!isPlaying) {
            gameTimeBasedCurrent
        } else {
            // Smoothly blend from gameTime-based to audio-based over ~0.3 seconds
            timingTransitionProgress = min(1f, timingTransitionProgress + delta * 3.3f)
            val t = timingTransitionProgress
            // Smooth interpolation (ease-out)
            val smoothT = 1f - (1f - t) * (1f - t)
            gameTimeBasedCurrent * (1f - smoothT) + audioBasedCurrent * smoothT
        }

        if (isPlaying && currentTime < lastCurrentTime) {
            currentTime = lastCurrentTime
        }
        lastCurrentTime = currentTime

        background.update(delta)
        player.update(delta)

        // Allow inputs even during countdown
        val tappedLanes = inputSystem.consumeTappedLanes()
        if (tappedLanes.isNotEmpty()) {
            for (lane in tappedLanes) {
                collisionSystem.shoot(lane, currentTime)
            }
            inputSystem.resetTaps()
            if (Constants.SHOW_COMBO) {
                comboMilestoneTracker.check(scoreManager.combo)
            }
        }

        collisionSystem.checkMisses(currentTime)

        levelController.updateSpawning(currentTime)
        levelController.cleanUp(currentTime)
        vfxManager.update(delta)
        audioManager.update(delta)

        if (audioManager.isSongFinished() || currentTime > levelController.getLastNoteTime() + 1.0f) {
            showResultScreen()
        }
    }

    private fun showResultScreen() {
        if (isGameFinished) return
        isGameFinished = true // Flag sofort setzen

        audioManager.stop()

        // Sicherer Wechsel am Ende des Frames
        Gdx.app.postRunnable {
            game.setScreen(FadeTransitionScreen(game, this@GameScreen, ResultScreen(game, scoreManager, levelId, levelName)))
        }
    }

    private fun pauseGame() {
        isPaused = true
        if (isPlaying) {
            audioManager.pause()
        }
        inputSystem.clearInputBuffer()  // Clear any buffered inputs
        pauseOverlay.show()
    }

    private fun resumeGame() {
        isPaused = false
        pauseOverlay.hide()  // Reset input processor to prevent race condition
        if (isPlaying) {
            audioManager.resume()
        }
        Gdx.input.inputProcessor = inputSystem
    }

    private fun exitToLevelSelect() {
        game.setScreen(FadeTransitionScreen(game, this@GameScreen, LevelSelectionScreen(game)))
    }

    override fun resize(width: Int, height: Int) {
        gameplayRenderer.resize(width, height)
        inputSystem.resize(width, height)
        pauseOverlay.resize(width, height)

        val padding = 30f
        if (::gameplayRenderer.isInitialized) {
            pauseButtonBounds.set(
                gameplayRenderer.uiViewport.worldWidth - pauseButtonSize - padding,
                gameplayRenderer.uiViewport.worldHeight - pauseButtonSize - padding,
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
        player.dispose()
        gameplayRenderer.dispose()
        pauseOverlay.dispose()
        countdownOverlay.dispose()
        vfxManager.clear()
    }

    override fun pause() {
        if (!isPaused && isPlaying) {
            pauseGame()
        }
    }

    override fun resume() {}
}
