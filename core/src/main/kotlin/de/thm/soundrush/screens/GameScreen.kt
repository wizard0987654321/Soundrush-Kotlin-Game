package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.JsonReader
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.badlogic.gdx.math.MathUtils
import de.thm.soundrush.entities.*
import de.thm.soundrush.systems.LaneSystem
import de.thm.soundrush.utils.Constants

class GameScreen : Screen {

    // --- Grafik & Kamera ---
    private lateinit var viewport: ExtendViewport
    private lateinit var camera: OrthographicCamera
    private lateinit var batch: SpriteBatch
    private lateinit var shapeRenderer: ShapeRenderer

    // --- Spiel-Objekte ---
    private lateinit var background: Background
    private lateinit var player: Player
    private lateinit var laneSystem: LaneSystem
    private lateinit var font: BitmapFont
    // --- Audio System ---
    private lateinit var backingMusic: Music
    private lateinit var melodyMusic: Music

    // --- Level Daten ---
    private var allObstacles: List<ObstacleData> = emptyList()
    private var activePlatforms: MutableList<NotePlatform> = mutableListOf()
    private var nextObstacleIndex = 0

    // --- Status ---
    private var songTime = 0f
    private var isPlaying = true
    private var isMelodyActive = false
    private val spawnAheadTime = 4.0f
    private var lastDebugLog = 0f
    // --- Fixes (Start-Delay & Ploppen) ---
    private var startTimer = 0f
    private var musicHasStarted = false
    private val START_DELAY = 1.0f

    private var isWaitingForStart = true
    private var assetsLoaded = false
    override fun show() {
        // 1. Setup
        camera = OrthographicCamera()
        viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)
        batch = SpriteBatch()
        shapeRenderer = ShapeRenderer()
        laneSystem = LaneSystem(Constants.WORLD_HEIGHT, 5)
        isMelodyActive = true
        // 2. Assets & Background
        player = Player(Texture("sprites/testimage.png"), laneSystem)

        val landscape = Texture("images/backgrounds/sharedLandscape.png")
        val clouds = Texture("images/backgrounds/cloudsAndDrones1.1.png")
        val mountains = Texture("images/backgrounds/mountains1.1.png")

        background = Background(landscape, clouds, mountains, Constants.WORLD_HEIGHT)

        // 3. Level Laden
        allObstacles = loadObstacleData("music/levels/level_data.json")
        backingMusic = Gdx.audio.newMusic(Gdx.files.internal("music/levels/tetris_background.mp3"))
        melodyMusic = Gdx.audio.newMusic(Gdx.files.internal("music/levels/tetris_melody.mp3"))

        // 4. Audio Vorbereiten
        backingMusic.volume = 0.1f
        melodyMusic.volume = 0.0f

        // Reset
        startTimer = 0f
        musicHasStarted = false
        isWaitingForStart = true

        font = BitmapFont()
        font.data.setScale(2f)
        font.color = Color.WHITE

        // Assets sind geladen
        assetsLoaded = true

        Gdx.app.log("GameScreen", "Assets loaded. Waiting for tap to start...")
    }
    override fun render(delta: Float) {

        if (isWaitingForStart) {
            // Warte auf Tap
            if (Gdx.input.justTouched() && assetsLoaded) {
                isWaitingForStart = false
                Gdx.app.log("GameScreen", "Starting game!")
            }
            renderStartScreen()
        } else {
            if (isPlaying) {
                updateGameLogic(delta)
            }
            renderGraphics()
        }
    }
    private fun renderStartScreen() {
        viewport.apply()
        ScreenUtils.clear(Color.BLACK)

        // Background anzeigen (statisch)
        batch.projectionMatrix = camera.combined
        batch.begin()
        batch.enableBlending()
        background.render(batch, camera.position.x, viewport.worldWidth, viewport.worldHeight)
        batch.end()

        // "Tap to Start" Text
        batch.projectionMatrix.setToOrtho2D(0f, 0f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        batch.begin()

        val text = "TAP TO START"
        font.data.setScale(4f)

        // Text zentrieren
        val layout = com.badlogic.gdx.graphics.g2d.GlyphLayout(font, text)
        val x = (Gdx.graphics.width - layout.width) / 2f
        val y = (Gdx.graphics.height + layout.height) / 2f

        font.draw(batch, text, x, y)

        // Kleinerer Hinweis
        font.data.setScale(2f)
        val hint = "Collect notes to hear the melody!"
        val hintLayout = com.badlogic.gdx.graphics.g2d.GlyphLayout(font, hint)
        font.draw(batch, hint, (Gdx.graphics.width - hintLayout.width) / 2f, y - 80f)

        batch.end()

        // Font-Größe zurücksetzen
        font.data.setScale(2f)
    }

    private fun updateGameLogic(delta: Float) {
        // Start Verzögerung

        if (!musicHasStarted) {
            startTimer += delta
            if (startTimer > START_DELAY) {
                backingMusic.play()
                melodyMusic.play()
                musicHasStarted = true
            } else {
                return
            }
        }

        // Zeit Sync
        if (backingMusic.isPlaying) {
            songTime = backingMusic.position
        } else {
            songTime += delta
        }

        // Drift Korrektur
        if (backingMusic.isPlaying && melodyMusic.isPlaying) {
            if (Math.abs(backingMusic.position - melodyMusic.position) > 0.05f) {
                melodyMusic.position = backingMusic.position
            }
        }

        val currentX = songTime * Constants.SCROLL_SPEED

        // Kamera & Player
        camera.position.x = currentX + (viewport.worldWidth * 0.3f)
        camera.position.y = viewport.worldHeight / 2f  // Kamera vertikal zentrieren auf Spielbereich
        camera.update()
        player.setPositionX(currentX)
        if (songTime - lastDebugLog >= 5f) {
            lastDebugLog = songTime

            val nextPending = activePlatforms.firstOrNull { !it.hasBeenPlayed && !it.isMissed }
            val nextInfo = if (nextPending != null) {
                val expTime = nextPending.startX / Constants.SCROLL_SPEED
                "ID=${nextPending.id} bei %.2fs (in %.2fs)".format(expTime, expTime - songTime)
            } else "Keine"

            Gdx.app.log("STATUS", """
            |
            |══════════════════════════════════════
            | SYNC CHECK @ %.2fs
            |══════════════════════════════════════
            | Music Position:  %.3fs
            | SongTime:        %.3fs
            | PlayerX:         %.2f
            | Expected X:      %.2f (Zeit * SCROLL_SPEED)
            | Differenz:       %.3f
            |──────────────────────────────────────
            | Nächste Note:    %s
            | Aktive Platforms: %d
            | Gespielte Notes: %d / %d
            |══════════════════════════════════════
        """.trimMargin().format(
                songTime,
                backingMusic.position,
                songTime,
                currentX,
                songTime * Constants.SCROLL_SPEED,
                currentX - (songTime * Constants.SCROLL_SPEED),
                nextInfo,
                activePlatforms.size,
                activePlatforms.count { it.hasBeenPlayed },
                allObstacles.size
            ))
        }
        // Logik
        spawnObstacles(currentX)
        handleInput()
        player.update(delta)

        checkCollisions(currentX)
        updateMelodyVolume(delta)
    }

    private fun renderGraphics() {
        viewport.apply()
        ScreenUtils.clear(Color.BLACK)

        // Background
        batch.projectionMatrix = camera.combined
        batch.begin()
        batch.enableBlending()
        background.render(batch, camera.position.x, viewport.worldWidth, viewport.worldHeight)
        batch.end()

        // Lanes & Hindernisse
        shapeRenderer.projectionMatrix = camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        val startDrawX = camera.position.x - (viewport.worldWidth / 2)
        laneSystem.render(shapeRenderer, viewport.worldWidth, startDrawX)
        for (platform in activePlatforms) {
            if (platform.startX > startDrawX - 5 && platform.startX < startDrawX + viewport.worldWidth + 5) {
                platform.render(shapeRenderer)
            }
        }
        shapeRenderer.end()

        // Player
        batch.begin()
        player.render(batch)
        batch.end()

        // === DEBUG TIMER (Screen-Space, nicht World-Space) ===
        batch.projectionMatrix.setToOrtho2D(0f, 0f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        batch.begin()
        val timeText = String.format("Zeit: %.2fs", songTime)
        font.draw(batch, timeText, Gdx.graphics.width - 200f, Gdx.graphics.height - 20f)
        batch.end()
        batch.projectionMatrix.setToOrtho2D(0f, 0f, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        batch.begin()

        val debugText = """
    Zeit: %.2fs
    PlayerX: %.2f
    CameraX: %.2f
    Nächstes Obstacle: %d / %d
    Aktive Platforms: %d
""".trimIndent().format(
            songTime,
            songTime * Constants.SCROLL_SPEED,
            camera.position.x,
            nextObstacleIndex,
            allObstacles.size,
            activePlatforms.size
        )

        font.draw(batch, debugText, Gdx.graphics.width - 350f, Gdx.graphics.height - 20f)
        batch.end()
    }

    private fun updateMelodyVolume(delta: Float) {
        if (isMelodyActive) {
            melodyMusic.volume = 0.8f  // Sofort laut
        } else {
            melodyMusic.volume = 0.0f  // Sofort stumm
        }
    }



    private var melodyActiveTimer = 0f
    private val MELODY_GRACE_PERIOD = 0.15f  // 150ms Gnadenfrist
    private var lastMelodyState = false
    private fun checkCollisions(playerX: Float) {
        val toRemove = mutableListOf<NotePlatform>()

        for (platform in activePlatforms) {
            if (platform.isMissed) continue

            val platformStart = platform.startX
            val platformEnd = platform.startX + platform.width

            val touchesPlatform = playerX >= platformStart && playerX <= platformEnd

            if (touchesPlatform && player.getCurrentLaneIndex() == platform.laneIndex) {
                // HIT - entfernen!
                toRemove.add(platform)
                isMelodyActive = true
                Gdx.app.log("MELODY", "🔊 HIT ID=${platform.id}")
            }

            // Spieler hat Platform komplett verpasst
            if (playerX > platformEnd && !platform.hasBeenPlayed) {
                platform.isMissed = true
                isMelodyActive = false
                Gdx.app.log("MELODY", "🔇 MISS ID=${platform.id}")
            }
        }

        // Getroffene Platforms entfernen
        activePlatforms.removeAll(toRemove)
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

    private fun loadObstacleData(path: String): List<ObstacleData> {
        val jsonFile = Gdx.files.internal(path)
        val jsonReader = JsonReader()
        val jsonArray = jsonReader.parse(jsonFile)
        val obstacles = mutableListOf<ObstacleData>()

        for (i in 0 until jsonArray.size) {
            val item = jsonArray.get(i)
            obstacles.add(ObstacleData(
                id = item.getInt("id"),
                time = item.getFloat("time"),
                duration = item.getFloat("duration"),  // ← NEU
                lane = item.getInt("lane"),
                note = item.getInt("note"),
                velocity = item.getInt("velocity")
            ))
        }
        return obstacles
    }
    private fun spawnObstacles(currentX: Float) {
        val spawnUntilTime = songTime + spawnAheadTime
        val visualOffset = player.width / 2f

        while (nextObstacleIndex < allObstacles.size &&
            allObstacles[nextObstacleIndex].time <= spawnUntilTime) {

            val data = allObstacles[nextObstacleIndex]
            val obstacleX = (data.time * Constants.SCROLL_SPEED) - visualOffset

            // Breite basierend auf Dauer berechnen
            val platformWidth = data.duration * Constants.SCROLL_SPEED

            val platform = NotePlatform(
                id = data.id,
                startX = obstacleX,
                laneIndex = data.lane,
                width = platformWidth,  // ← Dynamische Breite!
                midiNote = data.note,
                velocity = data.velocity,
                laneSystem = laneSystem
            )

            activePlatforms.add(platform)
            nextObstacleIndex++
        }
//Clean Up
        val removeThreshold = currentX - 15f
        activePlatforms.removeAll { it.startX < removeThreshold }
    }
    override fun resize(width: Int, height: Int) { viewport.update(width, height) }
    override fun pause() { isPlaying = false }
    override fun resume() { isPlaying = true }
    override fun hide() {}
    override fun dispose() {
        background.dispose()
        batch.dispose()
        shapeRenderer.dispose()
        player.texture.dispose()
        backingMusic.dispose()
        melodyMusic.dispose()
        font.dispose()
    }
}
