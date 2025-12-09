package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ExtendViewport
import de.thm.soundrush.entities.*
import de.thm.soundrush.systems.AudioManager
import de.thm.soundrush.systems.LevelManager
import de.thm.soundrush.systems.LaneSystem
import de.thm.soundrush.utils.Constants

class GameScreen(val levelPath: String, val audioBackPath: String, val audioLeadPath: String, val levelId: Int) : Screen {

    // --- Grafik & Kamera ---
    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val shapeRenderer = ShapeRenderer()

    // --- Systems & Managers ---
    private val laneSystem = LaneSystem(Constants.WORLD_HEIGHT, 5)

    // Die neuen Manager instanziieren
    private val audioManager = AudioManager()
    private val levelManager = LevelManager(laneSystem)

    // --- Spiel-Objekte ---
    private lateinit var player: Player
    private lateinit var background: Background

    // --- State ---
    private var isPlaying = false
    private var startTimer = 0f

    override fun show() {
        // 1. Objekte initialisieren
        player = Player(Texture("sprites/testimage.png"), laneSystem)

        val landscape: Texture
        val clouds1: Texture
        val mountains1: Texture
        val clouds2: Texture
        val mountains2: Texture

        if (levelId == 1) {
            // LEVEL 2: Example paths for Crystal Canyon
            landscape = Texture("images/backgrounds/sharedLandscape.png")
            clouds1 = Texture("images/backgrounds/cloudsAndDrones1.1.png")
            mountains1 = Texture("images/backgrounds/mountains1.1.png")
            clouds2 = Texture("images/backgrounds/cloudsAndDrones1.2.png")
            mountains2 = Texture("images/backgrounds/mountains1.2.png")
        } else {
            // level2, default backgrounds
            landscape = Texture("images/backgrounds/test_forest_background.png")
            clouds1 = Texture("images/backgrounds/cloudsAndDrones1.1.png")
            mountains1 = Texture("images/backgrounds/mountains1.1.png")
            clouds2 = Texture("images/backgrounds/cloudsAndDrones1.2.png")
            mountains2 = Texture("images/backgrounds/mountains1.2.png")
        }


        background = Background(landscape, clouds1, mountains1, landscape, clouds2, mountains2, Constants.WORLD_HEIGHT)

        // Background Texturen (Beispielhaft, passe die Pfade an dein Projekt an)

        // 2. Manager laden
        // Der LevelManager lädt das JSON und bereitet die Listen vor
        levelManager.loadLevel(levelPath)

        // Der AudioManager lädt die Musik
        audioManager.load(audioBackPath, audioLeadPath)

        Gdx.app.log("GameScreen", "Ready. Waiting for Start...")
    }

    override fun render(delta: Float) {
        // 1. Logik Update
        updateLogic(delta)

        // 2. Zeichnen
        draw()
    }

    private fun updateLogic(delta: Float) {
        // Start Verzögerung (1 Sekunde Warmup)
        if (!isPlaying) {
            startTimer += delta
            if (startTimer > 1.0f) {
                audioManager.play()
                isPlaying = true
            }
            return
        }

        // --- Core Loop ---

        // Zeit vom Audio Manager holen (für Sync)
        val songTime = audioManager.position
        val currentX = songTime * Constants.SCROLL_SPEED

        // Kamera & Player bewegen
        camera.position.x = currentX + (viewport.worldWidth * 0.3f)
        // WICHTIG: Kamera vertikal zentrieren, damit y=0 unten ist (wegen ExtendViewport)
        camera.position.y = viewport.worldHeight / 2f
        camera.update()

        player.setPositionX(currentX)

        // Manager Updates
        // Spawnt neue Noten in levelManager.activePlatforms
        levelManager.updateSpawning(songTime, 4.0f)
        // Löscht alte Noten
        levelManager.cleanUp(currentX)

        // Input & Player
        handleInput()
        player.update(delta)

        // Kollisionen prüfen
        checkCollisions(player.x)

        // Audio Update (Fading, Sync Korrektur)
        audioManager.update(delta)
    }

    private fun checkCollisions(playerX: Float) {
        // Spieler Rechteck (X-Achse)
        val playerStart = playerX
        val playerEnd = playerX + player.width
        val playerLane = player.getCurrentLaneIndex()

        // Wir prüfen, ob wir in diesem Frame "aktiv" Musik machen (für Hold-Notes oder Treffer)
        var isMusicActiveThisFrame = false

        // ZUGRIFF AUF DEN MANAGER: Wir iterieren über die Liste im LevelManager!
        for (platform in levelManager.activePlatforms) {

            if (platform.isMissed) continue

            val noteStart = platform.startX
            val noteEnd = platform.startX + platform.width

            // AABB Kollision (Rechteck-Überlappung auf X-Achse)
            val overlapsX = playerStart < noteEnd && playerEnd > noteStart

            if (overlapsX) {
                // Zeitlich getroffen! Lane prüfen:
                if (playerLane == platform.laneIndex) {
                    // TREFFER!
                    platform.hasBeenPlayed = true
                    isMusicActiveThisFrame = true // Musik soll laufen!


                }
            }
            // MISS CHECK: Note ist komplett vorbei
            else if (noteEnd < playerStart) {
                if (!platform.hasBeenPlayed) {
                    platform.isMissed = true
                    // Wenn wir eine Note verpasst haben, schalten wir den Sound hart aus (Strafe)
                    isMusicActiveThisFrame = false
                }
            }
        }


        audioManager.isMelodyActive = isMusicActiveThisFrame
    }

    private fun handleInput() {
        if (Gdx.input.justTouched()) {
            val screenX = Gdx.input.x
            val screenWidth = Gdx.graphics.width

            if (screenX > screenWidth / 2) {
                player.moveUp()
            } else {
                player.moveDown()
            }
        }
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

        // WICHTIG: Zugriff auf die Liste im Manager zum Zeichnen
        for (platform in levelManager.activePlatforms) {
            // Culling (Performance): Nur zeichnen was im Bild ist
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
        // true = Zentrieren (Wichtig für y=0 Korrektur)
        viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}

    override fun dispose() {
        batch.dispose()
        shapeRenderer.dispose()
        audioManager.dispose()
        background.dispose() // Wirft Fehler wenn texturen geteilt werden, ggf. im AssetManager managen
        player.texture.dispose()
    }
}
