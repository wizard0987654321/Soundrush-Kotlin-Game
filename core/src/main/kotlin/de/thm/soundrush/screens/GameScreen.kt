package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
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

    // --- Fixes (Start-Delay & Ploppen) ---
    private var startTimer = 0f
    private var musicHasStarted = false
    private val START_DELAY = 1.0f

    override fun show() {
        // 1. Setup
        camera = OrthographicCamera()
        viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)
        batch = SpriteBatch()
        shapeRenderer = ShapeRenderer()
        laneSystem = LaneSystem(Constants.WORLD_HEIGHT, 5)

        // 2. Assets & Background (HIER IST DER CODE VOM TEAM INTEGRIERT!)
        player = Player(Texture("sprites/testimage.png"), laneSystem)

        val landscape = Texture("images/backgrounds/sharedLandscape.png")
        val clouds1 = Texture("images/backgrounds/cloudsAndDrones1.1.png")
        val mountains1 = Texture("images/backgrounds/mountains1.1.png")
        val clouds2 = Texture("images/backgrounds/cloudsAndDrones1.2.png")
        val mountains2 = Texture("images/backgrounds/mountains1.2.png")


        background = Background(landscape, clouds1, mountains1, landscape, clouds2, mountains2, Constants.WORLD_HEIGHT)

        // 3. Level Laden
        allObstacles = loadObstacleData("music/levels/level_data.json")
        backingMusic = Gdx.audio.newMusic(Gdx.files.internal("music/levels/tetris_background.mp3"))
        melodyMusic = Gdx.audio.newMusic(Gdx.files.internal("music/levels/tetris_melody.mp3"))

        // 4. Audio Vorbereiten
        backingMusic.volume = 0.5f
        melodyMusic.volume = 0.0f

        // Reset
        startTimer = 0f
        musicHasStarted = false

        Gdx.app.log("GameScreen", "Ready. Waiting for Start...")
    }

    override fun render(delta: Float) {
        if (isPlaying) {
            updateGameLogic(delta)
        }
        renderGraphics()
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

        // Background (TEAM CODE LOGIK)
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
    }

    private fun updateMelodyVolume(delta: Float) {
        if (songTime < 0.5f) {
            melodyMusic.volume = 0.0f
            return
        }

        var targetVolume = if (isMelodyActive) 0.8f else 0.01f

        if (songTime < 1.0f && !isMelodyActive) {
            targetVolume = 0.0f
        }

        val fadeSpeed = if (targetVolume > melodyMusic.volume) 3.0f else 4.0f
        val safeDelta = Math.min(delta, 0.05f)

        melodyMusic.volume = MathUtils.lerp(melodyMusic.volume, targetVolume, fadeSpeed * safeDelta)
    }

    private fun spawnObstacles(currentX: Float) {
        val spawnUntilTime = songTime + spawnAheadTime

        while (nextObstacleIndex < allObstacles.size &&
            allObstacles[nextObstacleIndex].time <= spawnUntilTime) {

            val data = allObstacles[nextObstacleIndex]
            val obstacleX = data.time * Constants.SCROLL_SPEED

            val platform = NotePlatform(
                startX = obstacleX,
                laneIndex = data.lane,
                width = 1.0f,
                midiNote = data.note,
                velocity = data.velocity,
                laneSystem = laneSystem
            )

            activePlatforms.add(platform)
            nextObstacleIndex++
        }

        val removeThreshold = currentX - 15f
        activePlatforms.removeAll { it.startX < removeThreshold }
    }

    private fun checkCollisions(playerX: Float) {
        val hitTolerance = 0.6f

        for (platform in activePlatforms) {
            if (platform.hasBeenPlayed || platform.isMissed) continue

            if (playerX >= platform.startX - hitTolerance && playerX <= platform.startX + hitTolerance) {
                if (player.getCurrentLaneIndex() == platform.laneIndex) {
                    platform.hasBeenPlayed = true
                    isMelodyActive = true
                }
            }

            if (playerX > platform.startX + hitTolerance) {
                platform.isMissed = true
                isMelodyActive = false
            }
        }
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
                time = item.getFloat("time"),
                lane = item.getInt("lane"),
                note = item.getInt("note"),
                velocity = item.getInt("velocity")
            ))
        }
        return obstacles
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
    }
}
