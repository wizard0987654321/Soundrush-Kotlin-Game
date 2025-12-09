package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.badlogic.gdx.utils.viewport.Viewport
import de.thm.soundrush.Main
import kotlin.math.cos
import kotlin.math.sin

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
)

class LevelSelectionScreen(private val game: Main) : Screen {
    private val batch = SpriteBatch()
    private val shapeRenderer = ShapeRenderer()
    private val font = BitmapFont()

    private val camera = OrthographicCamera()
    private val viewport: ExtendViewport // Typ explizit als ExtendViewport

    // Mindestauflösung
    private val MIN_WORLD_WIDTH = 1920f
    private val MIN_WORLD_HEIGHT = 1080f

    private val levels = mutableListOf<Level>()
    private val backButton = Rectangle(0f, 0f, 220f, 90f)

    // Layout
    private val cardWidth = 420f
    private val cardHeight = 270f
    private val spacingX = 90f
    private val spacingY = 75f

    // Farben
    private val cyanColor = Color(0f, 0.9f, 0.95f, 1f)
    private val darkBgColor = Color(0f, 0f, 0f, 1f)
    private val borderColor = Color(0f, 0.85f, 0.9f, 1f)

    init {
        // ExtendViewport garantiert, dass wir mind. 1920x1080 sehen, aber evtl. mehr!
        viewport = ExtendViewport(MIN_WORLD_WIDTH, MIN_WORLD_HEIGHT, camera)
        font.data.setScale(3f)

        // Dummy-Werte für Bounds, werden in render() korrekt gesetzt
        levels.add(Level(1, "Neon City", "Easy", 0, true, Rectangle(0f, 0f, cardWidth, cardHeight), "music/levels/level_data.json",           // Path for Level 1 JSON
            "music/levels/tetris_background.ogg",     // Path for Level 1 Back
            "music/levels/tetris_melody.ogg"))
        levels.add(Level(2, "Crystal Canyon", "Medium", 0, true, Rectangle(0f, 0f, cardWidth, cardHeight), "music/levels/level_data.json",           // Path for Level 1 JSON
            "music/levels/tetris_background.ogg",     // Path for Level 1 Back
            "music/levels/tetris_melody.ogg"))
        levels.add(Level(3, "Cyber Mountains", "Hard", 0, false, Rectangle(0f, 0f, cardWidth, cardHeight), "music/levels/level_data.json",           // Path for Level 1 JSON
            "music/levels/tetris_background.ogg",     // Path for Level 1 Back
            "music/levels/tetris_melody.ogg"),)
        levels.add(Level(4, "Dark Void", "Expert", 0, false, Rectangle(0f, 0f, cardWidth, cardHeight), "music/levels/level_data.json",           // Path for Level 1 JSON
            "music/levels/tetris_background.ogg",     // Path for Level 1 Back
            "music/levels/tetris_melody.ogg"))
    }

    override fun show() {}

    override fun resize(width: Int, height: Int) {
        // true = Kamera wird zentriert
        viewport.update(width, height, true)
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.25f, 0.15f, 0.4f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        viewport.apply()
        camera.update()
        batch.projectionMatrix = camera.combined
        shapeRenderer.projectionMatrix = camera.combined

        // --- DYNAMISCHE POSITIONIERUNG (Anchoring) ---

        // 1. Wichtige Referenzpunkte holen
        val camX = camera.position.x
        val camY = camera.position.y

        // Die TATSÄCHLICHE sichtbare Größe der Welt (kann größer sein als 1920x1080!)
        val worldWidth = viewport.worldWidth
        val worldHeight = viewport.worldHeight

        // Ränder berechnen
        val leftEdge = camX - worldWidth / 2
        val topEdge = camY + worldHeight / 2

        // --- A. Grid Positionierung (ZENTRIERT) ---
        // Das Grid soll immer in der Mitte des Bildschirms sein
        val totalGridWidth = cardWidth * 2 + spacingX
        val totalGridHeight = cardHeight * 2 + spacingY

        val gridStartX = camX - totalGridWidth / 2
        val gridStartY = camY - totalGridHeight / 2 - 30f

        levels[0].bounds.setPosition(gridStartX, gridStartY + cardHeight + spacingY) // Oben Links
        levels[1].bounds.setPosition(gridStartX + cardWidth + spacingX, gridStartY + cardHeight + spacingY) // Oben Rechts
        levels[2].bounds.setPosition(gridStartX, gridStartY) // Unten Links
        levels[3].bounds.setPosition(gridStartX + cardWidth + spacingX, gridStartY) // Unten Rechts

        // --- B. Back Button Positionierung (LINKS OBEN ANCHOR) ---
        // Der Button soll immer am linken Rand kleben, egal wie breit das Handy ist
        backButton.setPosition(leftEdge + 50f, topEdge - 130f)

        // --- C. Titel Positionierung (OBEN MITTE ANCHOR) ---
        // Titel soll immer am oberen Rand kleben
        val titleText = "LEVEL AUSWAHL"
        // Wir setzen die Y-Pos hier für später
        val titleY = topEdge - 45f


        // --- INPUT ---
        if (Gdx.input.justTouched()) {
            val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
            viewport.unproject(touchPos)

            if (backButton.contains(touchPos.x, touchPos.y)) {
                game.setScreen(MainMenuScreen(game))
                return
            }

            for (level in levels) {
                if (level.bounds.contains(touchPos.x, touchPos.y) && level.unlocked) {
                    // Starte das Spiel mit den Parametern für dieses Level
                    // Hier kannst du später per "when(level.id)" verschiedene Songs laden
                    game.setScreen(GameScreen(
                        level.levelDataPath,
                        level.musicBackPath,
                        level.musicLeadPath,
                        level.id
                    ))
                    return
                }
            }
        }

        // --- RENDERING ---
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        val borderWidth = 9f

        // Cards zeichnen
        for (level in levels) {
            drawButtonWithBorder(level.bounds.x, level.bounds.y,
                level.bounds.width, level.bounds.height, 38f, borderWidth)

            if (!level.unlocked) {
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
                shapeRenderer.color = Color(0f, 0f, 0f, 0.7f)
                drawRoundedRectFilled(level.bounds.x, level.bounds.y,
                    level.bounds.width, level.bounds.height, 38f)
                shapeRenderer.end()
            }
        }

        // Back Button
        drawButtonWithBorder(backButton.x, backButton.y,
            backButton.width, backButton.height, 22f, borderWidth)

        // Text
        batch.begin()

        // Titel
        font.data.setScale(6f)
        font.color = Color.BLACK
        val titleLayout = font.draw(batch, titleText, 0f, 0f)
        // Titel X ist immer mittig zur Kamera
        val titleX = camX - titleLayout.width / 2

        // Schatten
        for (offsetX in -5..5 step 5) { // Kleiner Loop-Fix
            if(offsetX == 0) continue
            font.draw(batch, titleText, titleX + offsetX, titleY - 5f)
        }

        font.color = cyanColor
        font.draw(batch, titleText, titleX, titleY)

        // Back Button Text
        font.data.setScale(2.2f)
        font.color = cyanColor
        font.draw(batch, "< BACK", backButton.x + 22f, backButton.y + 60f)

        // Level Infos (Relativ zu den Karten, das passt also automatisch)
        for (level in levels) {
            val centerX = level.bounds.x + level.bounds.width / 2
            val topY = level.bounds.y + level.bounds.height

            if (level.unlocked) {
                // Number
                font.data.setScale(7.5f)
                font.color = cyanColor
                val levelNum = level.id.toString()
                val numLayout = font.draw(batch, levelNum, 0f, 0f)
                font.draw(batch, levelNum, centerX - numLayout.width / 2, topY - 38f)

                // Name
                font.data.setScale(2.7f)
                val nameLayout = font.draw(batch, level.name, 0f, 0f)
                font.draw(batch, level.name, centerX - nameLayout.width / 2, topY - 128f)

                // Difficulty
                font.data.setScale(1.8f)
                font.color = when (level.difficulty) {
                    "Easy" -> Color.GREEN
                    "Medium" -> Color.YELLOW
                    "Hard" -> Color.ORANGE
                    else -> Color.RED
                }
                val diffLayout = font.draw(batch, level.difficulty, 0f, 0f)
                font.draw(batch, level.difficulty, centerX - diffLayout.width / 2, topY - 180f)
            } else {
                font.color = Color.GRAY
                font.data.setScale(3.8f)
                val lockText = "LOCKED"
                val lockLayout = font.draw(batch, lockText, 0f, 0f)
                font.draw(batch, lockText, centerX - lockLayout.width / 2, level.bounds.y + level.bounds.height / 2 + 15f)
            }
        }
        batch.end()
    }

    // ... (Deine Draw-Funktionen bleiben gleich, kopiere sie hier hin) ...
    private fun drawButtonWithBorder(x: Float, y: Float, width: Float, height: Float, cornerRadius: Float, borderWidth: Float) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = borderColor
        drawRoundedRectFilled(x - borderWidth, y - borderWidth,
            width + borderWidth * 2, height + borderWidth * 2, cornerRadius + borderWidth)
        shapeRenderer.color = darkBgColor
        drawRoundedRectFilled(x, y, width, height, cornerRadius)
        shapeRenderer.end()
    }

    private fun drawRoundedRectFilled(x: Float, y: Float, width: Float, height: Float, radius: Float) {
        val segments = 32
        shapeRenderer.rect(x + radius, y, width - 2 * radius, height)
        shapeRenderer.rect(x, y + radius, width, height - 2 * radius)
        drawCircleSegment(x + radius, y + height - radius, radius, 90f, 180f, segments)
        drawCircleSegment(x + width - radius, y + height - radius, radius, 0f, 90f, segments)
        drawCircleSegment(x + width - radius, y + radius, radius, 270f, 360f, segments)
        drawCircleSegment(x + radius, y + radius, radius, 180f, 270f, segments)
    }

    private fun drawCircleSegment(centerX: Float, centerY: Float, radius: Float, startAngle: Float, endAngle: Float, segments: Int) {
        for (i in 0 until segments) {
            val angle1 = Math.toRadians((startAngle + (endAngle - startAngle) * i / segments).toDouble()).toFloat()
            val angle2 = Math.toRadians((startAngle + (endAngle - startAngle) * (i + 1) / segments).toDouble()).toFloat()
            shapeRenderer.triangle(
                centerX, centerY,
                centerX + cos(angle1) * radius, centerY + sin(angle1) * radius,
                centerX + cos(angle2) * radius, centerY + sin(angle2) * radius
            )
        }
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
    override fun dispose() {
        batch.dispose()
        shapeRenderer.dispose()
        font.dispose()
    }
}
