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

    private val btnPause: Texture get() = game.assets.getButton("pause")
    private val btnPausePressed: Texture get() = game.assets.getButton("pause_pressed")
    private val pauseButtonBounds = Rectangle()
    private val pauseButtonSize = 140f

    private var isPlaying = false
    private var currentTime = 0f
    private var isGameFinished = false
    private var endTimer = 0f
    private lateinit var levelName: String
    private val touchPoint = Vector3()


    override fun show() {
        val levelData = initLevel()
        initGameplayState()
        initEntities(levelData)
        initSystems(levelData)
        initRenderer()
        initUi()
        initInput()
    }

    private fun initLevel(): de.thm.soundrush.data.Level {
        val levelData = LevelConfiguration.getLevelById(levelId)
        levelName = levelData.name
        Gdx.app.log("GameScreen", "Starting Level: $levelName")
        return levelData
    }
    private fun initGameplayState() {
        scoreManager.reset()
        comboMilestone.reset()
        isPaused = false
        isPlaying = false
        isGameFinished = false
        endTimer = 0f
        currentTime = 0f
    }
    private fun initEntities(levelData: de.thm.soundrush.data.Level) {
        val texCyan = Texture(Gdx.files.internal("images/player/characterModified.png"))
        val texMagenta = Texture(Gdx.files.internal("images/player/characterModified2.png"))

        // Load the long strip (Make sure it's in assets!)
        val texBackside = Texture(Gdx.files.internal("images/player/frameSheet.png"))

        // Pass it to the player
        player = Player(texCyan, texMagenta, texBackside, laneSystem)


        val texBack1 = Texture(Gdx.files.internal(levelData.backLayer1Path))
        val texBack2 = Texture(Gdx.files.internal(levelData.backLayer2Path))
        val texMid1 = Texture(Gdx.files.internal(levelData.middleLayer1Path))
        val texMid2 = Texture(Gdx.files.internal(levelData.middleLayer2Path))
        val texFront1 = Texture(Gdx.files.internal(levelData.frontLayer1Path))
        val texFront2 = Texture(Gdx.files.internal(levelData.frontLayer2Path))

        background = Background(texBack1, texBack2, texMid1, texMid2, texFront1, texFront2, Constants.WORLD_HEIGHT)
    }
    private fun loadPlayerTexture(): Texture {
        val p1 = Gdx.files.internal("images/player/characterModified.png")
        val p2 = Gdx.files.internal("images/player/characterModified2.png")
        return Texture(if (p1.exists()) p1 else p2)
    }
    private fun initSystems(levelData: de.thm.soundrush.data.Level) {
        levelManager.loadLevel(levelData.levelDataPath)
        audioManager.load(levelData.musicBackPath, levelData.musicLeadPath)

        inputSystem = InputSystem()

        collisionSystem = CollisionSystem(
            levelManager, audioManager, effectManager,
            player, screenShake, scoreManager, game.assets
        )

        pauseOverlay = PauseOverlay(
            game,
            onResume = { resumeGame() },
            onExit = { exitToLevelSelect() }
        )
    }

    private fun initRenderer() {
        gameRenderer = GameRenderer(
            game.batch, shapeRenderer, player, background,
            levelManager, laneSystem, collisionSystem, effectManager,
            inputSystem, screenShake, countdown, scoreManager, comboMilestone
        )
    }

    private fun initUi() {
        inputSystem.setUiViewport(gameRenderer.uiViewport)
        updatePauseButtonBounds()
    }

    private fun initInput() {
        Gdx.input.inputProcessor = inputSystem
    }

    private fun updatePauseButtonBounds() {
        val padding = 30f
        pauseButtonBounds.set(
            gameRenderer.uiViewport.worldWidth - pauseButtonSize - padding,
            gameRenderer.uiViewport.worldHeight - pauseButtonSize - padding,
            pauseButtonSize,
            pauseButtonSize
        )
    }

    override fun render(delta: Float) {
        handleInput()
        update(delta)
        renderFrame(delta)
    }
    private fun handleInput() {
        if (isPaused) return

        if (Gdx.input.justTouched()) {
            gameRenderer.uiViewport.unproject(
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

        gameRenderer.render(currentTime, delta)
        renderPauseButton()

        if (isPaused) pauseOverlay.render()
    }

    private fun renderPauseButton() {
        if (isPaused) return

        val batch = game.batch
        val uiCam = gameRenderer.uiCamera

        val oldMatrix = batch.projectionMatrix.cpy()
        batch.projectionMatrix = uiCam.combined

        batch.begin()
        batch.setColor(Color.WHITE)

        val tex = if (Gdx.input.isTouched()) {
            gameRenderer.uiViewport.unproject(
                touchPoint.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
            )
            if (pauseButtonBounds.contains(touchPoint.x, touchPoint.y)) btnPausePressed else btnPause
        } else btnPause

        batch.draw(tex, pauseButtonBounds.x, pauseButtonBounds.y, pauseButtonBounds.width, pauseButtonBounds.height)
        batch.end()

        batch.projectionMatrix = oldMatrix
    }


    private fun updateLogic(delta: Float) {
        background.update(delta)
        comboMilestone.update(delta)

        player.update(delta)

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
        game.setScreenAndDispose(ResultScreen(game, scoreManager, levelId, levelName))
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
        game.setScreenAndDispose(LevelSelectionScreen(game))
    }

    override fun resize(width: Int, height: Int) {
        gameRenderer.resize(width, height)
        inputSystem.resize(width, height)
        pauseOverlay.resize(width, height)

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
        player.dispose()
        gameRenderer.dispose()
        pauseOverlay.dispose()
        countdown.dispose()
        effectManager.clear()


    }

    override fun pause() {
        if (!isPaused && isPlaying) {
            pauseGame()
        }
    }

    override fun resume() {}
}
