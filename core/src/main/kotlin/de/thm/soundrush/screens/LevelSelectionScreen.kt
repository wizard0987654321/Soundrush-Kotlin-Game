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
import com.badlogic.gdx.utils.viewport.FitViewport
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
    val bounds: Rectangle
)

class LevelSelectionScreen(private val game: Main) : Screen {
    private val batch = SpriteBatch()
    private val shapeRenderer = ShapeRenderer()
    private val font = BitmapFont()

    // Viewport für echte Responsivität
    private val camera = OrthographicCamera()
    private val viewport: Viewport

    // Virtuelle Auflösung (höher für bessere Qualität)
    private val VIRTUAL_WIDTH = 1920f
    private val VIRTUAL_HEIGHT = 1080f

    private val levels = mutableListOf<Level>()
    private var backButton: Rectangle

    // Farben
    private val cyanColor = Color(0f, 0.9f, 0.95f, 1f)
    private val darkBgColor = Color(0f, 0f, 0f, 1f)
    private val borderColor = Color(0f, 0.85f, 0.9f, 1f)

    init {
        camera.setToOrtho(false, VIRTUAL_WIDTH, VIRTUAL_HEIGHT)
        viewport = FitViewport(VIRTUAL_WIDTH, VIRTUAL_HEIGHT, camera)

        font.data.setScale(3f)

        backButton = Rectangle(50f, VIRTUAL_HEIGHT - 130f, 220f, 90f)

        val cardWidth = 420f
        val cardHeight = 270f
        val spacingX = 90f
        val spacingY = 75f

        val totalGridWidth = cardWidth * 2 + spacingX
        val totalGridHeight = cardHeight * 2 + spacingY
        val startX = (VIRTUAL_WIDTH - totalGridWidth) / 2
        val startY = (VIRTUAL_HEIGHT - totalGridHeight) / 2 - 30f

        // NUR LEVEL 1 IST UNLOCKED, REST IST GESPERRT!
        levels.add(Level(1, "Neon City", "Easy", 0, true,
            Rectangle(startX, startY + cardHeight + spacingY, cardWidth, cardHeight)))
        levels.add(Level(2, "Crystal Canyon", "Medium", 0, false,  // <- false = gesperrt
            Rectangle(startX + cardWidth + spacingX, startY + cardHeight + spacingY, cardWidth, cardHeight)))
        levels.add(Level(3, "Cyber Mountains", "Hard", 0, false,  // <- false = gesperrt
            Rectangle(startX, startY, cardWidth, cardHeight)))
        levels.add(Level(4, "Dark Void", "Expert", 0, false,  // <- false = gesperrt
            Rectangle(startX + cardWidth + spacingX, startY, cardWidth, cardHeight)))
    }

    override fun show() {}

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun render(delta: Float) {
        // Screen clearen
        Gdx.gl.glClearColor(0.25f, 0.15f, 0.4f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        // Viewport und Kamera anwenden
        viewport.apply()
        camera.update()
        batch.projectionMatrix = camera.combined
        shapeRenderer.projectionMatrix = camera.combined

        // Touch Input
        if (Gdx.input.justTouched()) {
            val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
            viewport.unproject(touchPos)

            // Back Button Check
            if (backButton.contains(touchPos.x, touchPos.y)) {
                println("Zurück zum Hauptmenü!")
                game.setScreen(MainMenuScreen(game))
                return
            }

            // Level Selection Check
            for (level in levels) {
                if (level.bounds.contains(touchPos.x, touchPos.y) && level.unlocked) {
                    println("Level ${level.id}: ${level.name} starten!")
                    // Hier zum GameScreen wechseln
                    game.setScreen(GameScreen())
                }
            }
        }

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        val borderWidth = 9f

        // Level Cards zeichnen
        for (level in levels) {
            drawButtonWithBorder(level.bounds.x, level.bounds.y,
                level.bounds.width, level.bounds.height, 38f, borderWidth)

            // Lock Overlay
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

        // Text zeichnen
        batch.begin()

        // Titel mit Schatten
        font.data.setScale(6f)
        font.color = Color.BLACK
        val titleText = "LEVEL AUSWAHL"
        val titleLayout = font.draw(batch, titleText, 0f, 0f)
        val titleX = VIRTUAL_WIDTH / 2 - titleLayout.width / 2
        val titleY = VIRTUAL_HEIGHT - 45f

        // Schatten
        val shadowSize = 5
        for (offsetX in -shadowSize..shadowSize) {
            for (offsetY in -shadowSize..shadowSize) {
                if (offsetX != 0 || offsetY != 0) {
                    font.draw(batch, titleText, titleX + offsetX, titleY + offsetY)
                }
            }
        }

        // Haupttext
        font.color = cyanColor
        font.draw(batch, titleText, titleX, titleY)

        // Back Button Text
        font.data.setScale(2.2f)
        font.color = cyanColor
        font.draw(batch, "< BACK", backButton.x + 22f, backButton.y + 60f)

        // Level Infos
        for (level in levels) {
            val centerX = level.bounds.x + level.bounds.width / 2
            val topY = level.bounds.y + level.bounds.height

            if (level.unlocked) {
                // Level Nummer
                font.data.setScale(7.5f)
                font.color = cyanColor
                val levelNum = level.id.toString()
                val numLayout = font.draw(batch, levelNum, 0f, 0f)
                font.draw(batch, levelNum,
                    centerX - numLayout.width / 2,
                    topY - 38f)

                // Level Name
                font.data.setScale(2.7f)
                font.color = cyanColor
                val nameLayout = font.draw(batch, level.name, 0f, 0f)
                font.draw(batch, level.name,
                    centerX - nameLayout.width / 2,
                    topY - 128f)

                // Difficulty
                font.data.setScale(1.8f)
                when (level.difficulty) {
                    "Easy" -> font.color = Color.GREEN
                    "Medium" -> font.color = Color.YELLOW
                    "Hard" -> font.color = Color.ORANGE
                    "Expert" -> font.color = Color.RED
                }
                val diffLayout = font.draw(batch, level.difficulty, 0f, 0f)
                font.draw(batch, level.difficulty,
                    centerX - diffLayout.width / 2,
                    topY - 180f)

                // Stars
                if (level.stars > 0) {
                    font.color = Color.YELLOW
                    font.data.setScale(2.7f)
                    var starText = ""
                    for (i in 0 until level.stars) {
                        starText += "* "
                    }
                    val starLayout = font.draw(batch, starText, 0f, 0f)
                    font.draw(batch, starText,
                        centerX - starLayout.width / 2,
                        level.bounds.y + 45f)
                }
            } else {
                // Lock Text
                font.color = Color.GRAY
                font.data.setScale(3.8f)
                val lockText = "LOCKED"
                val lockLayout = font.draw(batch, lockText, 0f, 0f)
                font.draw(batch, lockText,
                    centerX - lockLayout.width / 2,
                    level.bounds.y + level.bounds.height / 2 + 15f)
            }
        }

        batch.end()
    }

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
