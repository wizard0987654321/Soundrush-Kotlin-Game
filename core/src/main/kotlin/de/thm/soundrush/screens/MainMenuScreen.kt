package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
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

class MainMenuScreen(private val game: Main) : Screen {
    private val batch = SpriteBatch()
    private val shapeRenderer = ShapeRenderer()
    private val font = BitmapFont()

    // NEU: Hintergrund-Texture
    private lateinit var backgroundTexture: Texture

    private val camera = OrthographicCamera()
    private val viewport: Viewport

    // Mindestauflösung
    private val MIN_WORLD_WIDTH = 1920f
    private val MIN_WORLD_HEIGHT = 1080f

    // Button Rectangles
    private val playButton = Rectangle(0f, 0f, 300f, 300f)
    private val statsButton = Rectangle(0f, 0f, 195f, 195f)
    private val settingsButton = Rectangle(0f, 0f, 195f, 195f)

    // Farben
    private val cyanColor = Color(0f, 0.9f, 0.95f, 1f)
    private val darkBgColor = Color(0f, 0f, 0f, 1f)
    private val borderColor = Color(0f, 0.85f, 0.9f, 1f)

    init {
        viewport = ExtendViewport(MIN_WORLD_WIDTH, MIN_WORLD_HEIGHT, camera)
        font.data.setScale(3f)

        // NEU: Lade Hintergrund-Bild
        backgroundTexture = Texture(Gdx.files.internal("images/backgrounds/mainmenu_background.png"))
    }

    override fun show() {}

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.15f, 0.1f, 0.3f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        viewport.apply()
        camera.update()

        batch.projectionMatrix = camera.combined
        shapeRenderer.projectionMatrix = camera.combined

        // NEU: Hintergrund zeichnen (FILL-Skalierung mit ExtendViewport)
        batch.begin()
        val worldWidth = viewport.worldWidth
        val worldHeight = viewport.worldHeight
        val x = camera.position.x - worldWidth / 2
        val y = camera.position.y - worldHeight / 2

        // Zeichne Hintergrund über die gesamte sichtbare Welt
        batch.draw(backgroundTexture, x, y, worldWidth, worldHeight)
        batch.end()

        // --- DYNAMISCHE POSITIONIERUNG ---
        val centerX = camera.position.x
        val centerY = camera.position.y - 75f

        // Buttons updaten
        playButton.setPosition(centerX - playButton.width / 2, centerY - 150)
        statsButton.setPosition(centerX - 450, centerY - 98)
        settingsButton.setPosition(centerX + 255, centerY - 98)

        // --- INPUT ---
        if (Gdx.input.justTouched()) {
            val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
            viewport.unproject(touchPos)

            when {
                playButton.contains(touchPos.x, touchPos.y) -> {
                    game.setScreen(LevelSelectionScreen(game))
                }
                statsButton.contains(touchPos.x, touchPos.y) -> {
                    println("Stats Button gedrückt!")
                }
                settingsButton.contains(touchPos.x, touchPos.y) -> {
                    println("Settings Button gedrückt!")
                }
            }
        }

        // --- RENDERING ---
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        val borderWidth = 9f

        // Buttons zeichnen
        drawButtonWithBorder(playButton.x, playButton.y, playButton.width, playButton.height, 52f, borderWidth)
        drawPlayIcon(playButton.x + playButton.width / 2, playButton.y + playButton.height / 2, 90f)

        drawButtonWithBorder(statsButton.x, statsButton.y, statsButton.width, statsButton.height, 45f, borderWidth)
        drawBarChartIcon(statsButton.x + statsButton.width / 2, statsButton.y + statsButton.height / 2, 60f)

        drawButtonWithBorder(settingsButton.x, settingsButton.y, settingsButton.width, settingsButton.height, 45f, borderWidth)
        drawSettingsIcon(settingsButton.x + settingsButton.width / 2, settingsButton.y + settingsButton.height / 2, 52f)

        // Text zeichnen
        batch.begin()

        font.data.setScale(7.5f)
        val titleText = "SOUNDRUSH"

        // Textbreite berechnen um ihn zu zentrieren
        val layout = com.badlogic.gdx.graphics.g2d.GlyphLayout(font, titleText)
        val titleX = camera.position.x - layout.width / 2
        val titleY = camera.position.y + (MIN_WORLD_HEIGHT / 2) - 150f

        // Schatten
        font.color = Color.BLACK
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

    private fun drawPlayIcon(centerX: Float, centerY: Float, size: Float) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = cyanColor
        val offsetX = size * 0.1f
        val x1 = centerX - size / 2.5f + offsetX
        val y1 = centerY - size / 2
        val x2 = centerX - size / 2.5f + offsetX
        val y2 = centerY + size / 2
        val x3 = centerX + size / 2 + offsetX
        val y3 = centerY
        shapeRenderer.triangle(x1, y1, x2, y2, x3, y3)
        shapeRenderer.end()
    }

    private fun drawBarChartIcon(centerX: Float, centerY: Float, size: Float) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = cyanColor
        val barWidth = size / 4f
        val spacing = size / 6f
        val baseY = centerY - size / 2
        shapeRenderer.rect(centerX - barWidth - spacing, baseY, barWidth, size * 0.4f)
        shapeRenderer.rect(centerX - barWidth / 2, baseY, barWidth, size)
        shapeRenderer.rect(centerX + spacing, baseY, barWidth, size * 0.7f)
        shapeRenderer.end()
    }

    private fun drawSettingsIcon(centerX: Float, centerY: Float, size: Float) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = cyanColor
        val teeth = 8
        val outerRadius = size
        val innerRadius = size * 0.65f
        val centerHoleRadius = size * 0.35f
        for (i in 0 until teeth) {
            val angle1 = (i * 360f / teeth - 360f / teeth * 0.15f) * Math.PI.toFloat() / 180f
            val angle2 = (i * 360f / teeth + 360f / teeth * 0.15f) * Math.PI.toFloat() / 180f
            shapeRenderer.triangle(
                centerX + cos(angle1) * innerRadius, centerY + sin(angle1) * innerRadius,
                centerX + cos(angle1) * outerRadius, centerY + sin(angle1) * outerRadius,
                centerX + cos(angle2) * outerRadius, centerY + sin(angle2) * outerRadius
            )
            shapeRenderer.triangle(
                centerX + cos(angle1) * innerRadius, centerY + sin(angle1) * innerRadius,
                centerX + cos(angle2) * outerRadius, centerY + sin(angle2) * outerRadius,
                centerX + cos(angle2) * innerRadius, centerY + sin(angle2) * innerRadius
            )
        }
        shapeRenderer.circle(centerX, centerY, innerRadius, 32)
        shapeRenderer.end()
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = darkBgColor
        shapeRenderer.circle(centerX, centerY, centerHoleRadius, 24)
        shapeRenderer.end()
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
    override fun dispose() {
        batch.dispose()
        shapeRenderer.dispose()
        font.dispose()
        backgroundTexture.dispose() // NEU: Texture dispose
    }
}
