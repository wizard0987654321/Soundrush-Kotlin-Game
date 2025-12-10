package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.input.GestureDetector
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import de.thm.soundrush.Main

// Datenklasse für ein Level
data class Level(
    val id: Int,
    val name: String,
    val difficulty: String,
    val stars: Int,
    val unlocked: Boolean,
    val bounds: Rectangle,
    val levelDataPath: String,
    val musicBackPath: String,
    val musicLeadPath: String,
    val cardBackgroundPath: String
)

class LevelSelectionScreen(private val game: Main) : Screen, GestureDetector.GestureListener {

    private val batch = SpriteBatch()
    private val font = BitmapFont()

    private val camera = OrthographicCamera()
    private val viewport: ExtendViewport

    private val MIN_WORLD_WIDTH = 1920f
    private val MIN_WORLD_HEIGHT = 1080f

    private val levels = mutableListOf<Level>()
    private val levelTextures = mutableMapOf<Int, Texture>()

    private val backButton = Rectangle(50f, 950f, 220f, 90f) // Position oben links

    // --- KARUSSELL EINSTELLUNGEN ---
    private val cardWidth = 1000f
    private val cardHeight = 560f
    private val cardSpacing = 50f
    private val itemWidth = cardWidth + cardSpacing

    // Status-Variablen
    private var currentLevelIndex = 0
    private var scrollX = 0f
    private var targetScrollX = 0f

    // Farben
    private val cyanColor = Color(0f, 0.9f, 0.95f, 1f)

    init {
        viewport = ExtendViewport(MIN_WORLD_WIDTH, MIN_WORLD_HEIGHT, camera)
        font.data.setScale(3f)

        // 1. Level-Daten initialisieren
        levels.add(Level(1, "Neon City", "Easy", 0, true, Rectangle(),
            "music/levels/level_data.json", "music/levels/tetris_background.ogg", "music/levels/tetris_melody.ogg",
            "images/backgrounds/test_neon_background.png"))

        levels.add(Level(2, "Crystal Canyon", "Medium", 0, true, Rectangle(),
            "music/levels/level_data.json", "music/levels/tetris_background.ogg", "music/levels/tetris_melody.ogg",
            "images/backgrounds/test_forest_background.png"))

        levels.add(Level(3, "Cyber Mountains", "Hard", 0, false, Rectangle(),
            "music/levels/level_data.json", "music/levels/tetris_background.ogg", "music/levels/tetris_melody.ogg",
            "images/backgrounds/mountains1.1.png"))

        levels.add(Level(4, "Dark Void", "Expert", 0, false, Rectangle(),
            "music/levels/level_data.json", "music/levels/tetris_background.ogg", "music/levels/tetris_melody.ogg",
            "images/backgrounds/mountains1.2.png"))

        // 2. Bilder laden
        for (level in levels) {
            try {
                levelTextures[level.id] = Texture(Gdx.files.internal(level.cardBackgroundPath))
            } catch (e: Exception) {
                Gdx.app.error("LevelSelect", "Bild fehlt: ${level.cardBackgroundPath}")
                levelTextures[level.id] = Texture(Gdx.files.internal("images/backgrounds/mainmenu_background.png"))
            }
        }
    }

    // --- INPUT SETUP JETZT IN SHOW() ---
    override fun show() {
        val multiplexer = InputMultiplexer()

        // 1. Swipe Gesten (für das Karussell)
        multiplexer.addProcessor(GestureDetector(this))

        // 2. Klicks (für Buttons und Auswahl)
        multiplexer.addProcessor(object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
                viewport.unproject(touchPos)

                // Zurück-Button
                if (backButton.contains(touchPos.x, touchPos.y)) {
                    game.setScreen(MainMenuScreen(game)) // Gehe zurück (MainMenuScreen muss existieren)
                    return true
                }

                // Level auswählen (Mitte)
                val centerX = camera.position.x
                val centerY = camera.position.y
                val currentCardBounds = Rectangle(centerX - cardWidth/2, centerY - cardHeight/2, cardWidth, cardHeight)

                if (currentCardBounds.contains(touchPos.x, touchPos.y)) {
                    val level = levels[currentLevelIndex]
                    if (level.unlocked) {
                        // Spiel starten -> HIER WAR DER FEHLER
                        // Wir müssen 'game' jetzt als ersten Parameter übergeben!
                        game.setScreen(GameScreen(
                            game, // <--- DAS WURDE HINZUGEFÜGT
                            level.levelDataPath,
                            level.musicBackPath,
                            level.musicLeadPath,
                            level.id
                        ))
                    }
                    return true
                }
                return false
            }
        })
        Gdx.input.inputProcessor = multiplexer
    }

    // --- INPUT CLEANUP IN HIDE() ---
    override fun hide() {
        Gdx.input.inputProcessor = null
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.1f, 0.05f, 0.2f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        viewport.apply()
        camera.update()
        batch.projectionMatrix = camera.combined

        // --- SCROLL LOGIK ---
        targetScrollX = currentLevelIndex * itemWidth
        scrollX = MathUtils.lerp(scrollX, targetScrollX, 10f * delta)

        val centerX = camera.position.x
        val centerY = camera.position.y

        batch.begin()

        // --- KARTEN ZEICHNEN ---
        for (i in levels.indices) {
            val level = levels[i]
            val texture = levelTextures[level.id]!!

            val x = centerX - (cardWidth / 2) + (i * itemWidth) - scrollX
            val y = centerY - (cardHeight / 2)

            level.bounds.set(x, y, cardWidth, cardHeight)

            if (level.unlocked) {
                batch.setColor(1f, 1f, 1f, 1f)
            } else {
                batch.setColor(0.3f, 0.3f, 0.3f, 1f)
            }
            batch.draw(texture, x, y, cardWidth, cardHeight)

            batch.setColor(1f, 1f, 1f, 1f)
            val textY = y + 40f

            font.data.setScale(2f)
            font.color = getDifficultyColor(level.difficulty)
            font.draw(batch, level.difficulty, x + cardWidth - 20f, y + cardHeight - 20f, 0f, Align.right, false)

            font.data.setScale(3.5f)
            font.color = Color.WHITE
            font.draw(batch, level.name, x + 30f, textY + 60f)

            font.data.setScale(2f)
            font.color = Color.YELLOW
            font.draw(batch, "Stars: ${level.stars}/3", x + 30f, textY)
        }

        // --- UI OVERLAY ---
        font.data.setScale(4f)
        font.color = cyanColor
        val titleY = centerY + cardHeight/2 + 100f
        font.draw(batch, "LEVEL AUSWAHL", centerX, titleY, 0f, Align.center, false)

        font.data.setScale(3f)
        font.color = Color.WHITE
        font.draw(batch, "${currentLevelIndex + 1} / ${levels.size}", centerX, centerY - cardHeight/2 - 60f, 0f, Align.center, false)

        font.data.setScale(2.5f)
        font.color = cyanColor
        font.draw(batch, "< BACK", backButton.x, backButton.y + backButton.height/2 + 10f)

        batch.end()
    }

    // --- GESTEN IMPLEMENTIERUNG ---
    override fun fling(velocityX: Float, velocityY: Float, button: Int): Boolean {
        if (velocityX < -1000) {
            if (currentLevelIndex < levels.size - 1) currentLevelIndex++
        } else if (velocityX > 1000) {
            if (currentLevelIndex > 0) currentLevelIndex--
        }
        return true
    }

    // Leere Implementierungen
    override fun touchDown(x: Float, y: Float, pointer: Int, button: Int): Boolean = false
    override fun tap(x: Float, y: Float, count: Int, button: Int): Boolean = false
    override fun longPress(x: Float, y: Float): Boolean = false
    override fun pan(x: Float, y: Float, deltaX: Float, deltaY: Float): Boolean = false
    override fun panStop(x: Float, y: Float, pointer: Int, button: Int): Boolean = false
    override fun zoom(initialDistance: Float, distance: Float): Boolean = false
    override fun pinch(initialPointer1: Vector2?, initialPointer2: Vector2?, pointer1: Vector2?, pointer2: Vector2?): Boolean = false
    override fun pinchStop() {}

    private fun getDifficultyColor(diff: String): Color {
        return when (diff) {
            "Easy" -> Color.GREEN
            "Medium" -> Color.YELLOW
            "Hard" -> Color.ORANGE
            "Expert" -> Color.RED
            else -> Color.WHITE
        }
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}

    override fun dispose() {
        batch.dispose()
        font.dispose()
        for (tex in levelTextures.values) {
            tex.dispose()
        }
    }
}
