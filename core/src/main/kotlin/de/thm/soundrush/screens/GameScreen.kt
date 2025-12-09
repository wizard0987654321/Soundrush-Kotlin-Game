package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.input.GestureDetector
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ExtendViewport
import de.thm.soundrush.entities.*
import de.thm.soundrush.systems.AudioManager
import de.thm.soundrush.systems.LevelManager
import de.thm.soundrush.systems.LaneSystem
import de.thm.soundrush.utils.Constants
import kotlin.math.abs

class GameScreen(val levelPath: String, val audioBackPath: String, val audioLeadPath: String, val levelId: Int) : Screen {

    // --- Grafik & Kamera ---
    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val shapeRenderer = ShapeRenderer()

    // --- Systems & Managers ---
    private val laneSystem = LaneSystem(Constants.WORLD_HEIGHT, 5)
    private val audioManager = AudioManager()
    private val levelManager = LevelManager(laneSystem)

    // --- Spiel-Objekte ---
    private lateinit var player: Player
    private lateinit var background: Background

    // --- State ---
    private var isPlaying = false
    private var startTimer = 0f

    override fun show() {
        // 1. INPUT SETUP (Best Practice: Event Driven)
        // Wir nutzen einen GestureDetector für Wischen und Tippen
        val inputProcessor = object : com.badlogic.gdx.InputAdapter() {

            // Reagiert auf Wischgesten (Swipes)
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                val screenWidth = Gdx.graphics.width

                // Bildschirm in der Mitte vertikal teilen
                if (screenX < screenWidth / 2) {
                    // Linke Seite getippt -> Nach UNTEN (oder Links)
                    player.moveDown()
                } else {
                    // Rechte Seite getippt -> Nach OBEN (oder Rechts)
                    player.moveUp()
                }
                return true
            }

            // Reagiert auf normales Tippen (Tap)
            override fun keyDown(keycode: Int): Boolean {
                when (keycode) {
                    com.badlogic.gdx.Input.Keys.UP, com.badlogic.gdx.Input.Keys.W -> {
                        player.moveUp()
                        return true
                    }
                    com.badlogic.gdx.Input.Keys.DOWN, com.badlogic.gdx.Input.Keys.S -> {
                        player.moveDown()
                        return true
                    }
                }
                return false
            }
        }

        // Setzen des Processors. Überschreibt den alten vom MenuScreen.
        Gdx.input.inputProcessor = inputProcessor



        // 2. Objekte initialisieren
        player = Player(Texture("sprites/testimage.png"), laneSystem)

        val landscape: Texture
        val clouds1: Texture
        val mountains1: Texture
        val clouds2: Texture
        val mountains2: Texture

        // Hintergrund Auswahl Logik
        if (levelId == 1) {
            landscape = Texture("images/backgrounds/sharedLandscape.png")
            clouds1 = Texture("images/backgrounds/cloudsAndDrones1.1.png")
            mountains1 = Texture("images/backgrounds/mountains1.1.png")
            clouds2 = Texture("images/backgrounds/cloudsAndDrones1.2.png")
            mountains2 = Texture("images/backgrounds/mountains1.2.png")
        } else {
            // Default Fallbacks
            landscape = Texture("images/backgrounds/test_forest_background.png")
            clouds1 = Texture("images/backgrounds/cloudsAndDrones1.1.png")
            mountains1 = Texture("images/backgrounds/mountains1.1.png")
            clouds2 = Texture("images/backgrounds/cloudsAndDrones1.2.png")
            mountains2 = Texture("images/backgrounds/mountains1.2.png")
        }

        background = Background(landscape, clouds1, mountains1, landscape, clouds2, mountains2, Constants.WORLD_HEIGHT)

        // 3. Manager laden
        levelManager.loadLevel(levelPath)
        audioManager.load(audioBackPath, audioLeadPath)

        Gdx.app.log("GameScreen", "Ready. InputProcessor set.")
    }

    override fun render(delta: Float) {
        updateLogic(delta)
        draw()
    }

    private fun updateLogic(delta: Float) {
        // Start Verzögerung
        if (!isPlaying) {
            startTimer += delta
            if (startTimer > 1.0f) {
                audioManager.play()
                isPlaying = true
            }
            return
        }

        // --- Core Loop ---
        val songTime = audioManager.position
        val currentX = songTime * Constants.SCROLL_SPEED

        // Kamera & Player bewegen
        camera.position.x = currentX + (viewport.worldWidth * 0.3f)
        camera.position.y = viewport.worldHeight / 2f
        camera.update()

        player.setPositionX(currentX)

        // Manager Updates
        levelManager.updateSpawning(songTime, 4.0f)
        levelManager.cleanUp(currentX)

        // HIER WAR FRÜHER handleInput() - jetzt macht das der InputProcessor automatisch!

        player.update(delta)

        // Kollisionen prüfen
        checkCollisions(player.x)

        // Audio Update
        audioManager.update(delta)
    }

    private fun checkCollisions(playerX: Float) {
        val playerStart = playerX
        val playerEnd = playerX + player.width
        val playerLane = player.getCurrentLaneIndex()

        var isMusicActiveThisFrame = false

        for (platform in levelManager.activePlatforms) {
            if (platform.isMissed) continue

            val noteStart = platform.startX
            val noteEnd = platform.startX + platform.width
            val overlapsX = playerStart < noteEnd && playerEnd > noteStart

            if (overlapsX) {
                if (playerLane == platform.laneIndex) {
                    platform.hasBeenPlayed = true
                    isMusicActiveThisFrame = true
                }
            }
            else if (noteEnd < playerStart) {
                if (!platform.hasBeenPlayed) {
                    platform.isMissed = true
                    isMusicActiveThisFrame = false
                }
            }
        }
        audioManager.isMelodyActive = isMusicActiveThisFrame
    }

    private fun draw() {
        ScreenUtils.clear(Color.BLACK)
        viewport.apply()

        batch.projectionMatrix = camera.combined
        shapeRenderer.projectionMatrix = camera.combined

        // 1. Background
        batch.begin()
        background.render(batch, camera.position.x, viewport.worldWidth, viewport.worldHeight)
        batch.end()

        // 2. Lanes & Obstacles
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        val startDrawX = camera.position.x - (viewport.worldWidth / 2)
        laneSystem.render(shapeRenderer, viewport.worldWidth, startDrawX)

        for (platform in levelManager.activePlatforms) {
            if (platform.startX > startDrawX - 5 && platform.startX < startDrawX + viewport.worldWidth + 5) {
                platform.render(shapeRenderer)
            }
        }
        shapeRenderer.end()

        // 3. Player
        batch.begin()
        player.render(batch)
        batch.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}

    override fun hide() {
        // WICHTIG: Input aufräumen, wenn wir den Screen verlassen!
        Gdx.input.inputProcessor = null
        audioManager.stop() // Sicherstellen, dass Musik stoppt, wenn man rausgeht
    }

    override fun dispose() {
        batch.dispose()
        shapeRenderer.dispose()
        audioManager.dispose()
        background.dispose()
        player.texture.dispose()
    }
}
