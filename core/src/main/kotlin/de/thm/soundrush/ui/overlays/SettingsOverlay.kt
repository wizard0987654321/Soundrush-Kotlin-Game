package de.thm.soundrush.ui.overlays

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ScreenViewport
import de.thm.soundrush.app.Main
import de.thm.soundrush.app.PreferencesManager
import kotlin.math.roundToInt

class SettingsOverlay(
    private val game: Main,
    private val onClose: () -> Unit
) : InputAdapter() {

    private val shapeRenderer = ShapeRenderer()
    private val camera = OrthographicCamera()
    private val viewport = ScreenViewport(camera)

    private val fontTitle: BitmapFont = game.assets.getFont("fonts/Orbitron-Bold.ttf", 14, "settings-title")
    private val fontLabel: BitmapFont = game.assets.getFont("fonts/Orbitron-Regular.ttf", 14, "settings-label")
    private val fontValue: BitmapFont = game.assets.getFont("fonts/Orbitron-Regular.ttf", 14, "settings-value")

    private val texClose: Texture get() = game.assets.getButton("closed")
    private val texClosePressed: Texture get() = game.assets.getButton("closed_pressed")

    // Slider data
    private data class Slider(
        val label: String,
        var value: Float,
        val color: Color,
        var trackX: Float = 0f,
        var trackY: Float = 0f,
        var trackWidth: Float = 0f,
        val trackHeight: Float = 12f
    ) {
        val knobRadius = 18f
        fun knobX() = trackX + value * trackWidth
        fun knobY() = trackY + trackHeight / 2f
        fun containsKnob(x: Float, y: Float): Boolean {
            val kx = knobX()
            val ky = knobY()
            val r = knobRadius + 15f // Extra touch area
            return (x - kx) * (x - kx) + (y - ky) * (y - ky) <= r * r
        }
        fun containsTrack(x: Float, y: Float): Boolean {
            return x >= trackX - 10f && x <= trackX + trackWidth + 10f &&
                y >= trackY - 30f && y <= trackY + trackHeight + 30f
        }
    }

    private val sliders = arrayOf(
        Slider("MASTER", PreferencesManager.masterVolume, Color(0.4f, 0.9f, 1f, 1f)),   // Cyan
        Slider("MUSIC", PreferencesManager.musicVolume, Color(0.6f, 0.4f, 1f, 1f)),      // Purple
        Slider("SFX", PreferencesManager.sfxVolume, Color(1f, 0.6f, 0.2f, 1f))           // Orange
    )

    // Admin toggle
    private val adminBounds = Rectangle()
    private var adminMode = PreferencesManager.adminMode

    // Close button
    private val closeBtnBounds = Rectangle()

    // Dragging
    private var draggingSlider: Int = -1

    fun show() {
        // Reload current values
        sliders[0].value = PreferencesManager.masterVolume
        sliders[1].value = PreferencesManager.musicVolume
        sliders[2].value = PreferencesManager.sfxVolume
        adminMode = PreferencesManager.adminMode

        Gdx.input.inputProcessor = this
    }

    fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        layoutSliders(width.toFloat(), height.toFloat())
    }

    private fun layoutSliders(width: Float, height: Float) {
        val centerX = width / 2f
        val sliderWidth = (width * 0.45f).coerceAtMost(600f)
        val sliderStartX = centerX - sliderWidth / 2f
        val startY = height * 0.62f
        val spacing = 80f

        for (i in sliders.indices) {
            sliders[i].trackX = sliderStartX
            sliders[i].trackY = startY - i * spacing
            sliders[i].trackWidth = sliderWidth
        }

        // Admin toggle below sliders
        val adminW = 280f
        val adminH = 50f
        val adminY = startY - sliders.size * spacing - 30f
        adminBounds.set(centerX - adminW / 2f, adminY, adminW, adminH)

        // Close button below admin
        val closeW = texClose.width.toFloat()
        val closeH = texClose.height.toFloat()
        closeBtnBounds.set(centerX - closeW / 2f, adminY - closeH - 40f, closeW, closeH)
    }

    fun render() {
        viewport.apply()
        val batch = game.batch
        val width = viewport.worldWidth
        val height = viewport.worldHeight

        // Dark background
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = Color(0f, 0f, 0f, 0.88f)
        shapeRenderer.rect(0f, 0f, width, height)

        // Panel background
        val panelW = (width * 0.5f)
        val panelH = (height * 0.5f)
        val panelX = width / 2f - panelW / 2f
        val panelY = height / 2f - panelH / 2f
        shapeRenderer.color = Color(0.08f, 0.08f, 0.15f, 0.95f)
        shapeRenderer.rect(panelX, panelY, panelW, panelH)

        // Panel border
        shapeRenderer.end()
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line)
        shapeRenderer.color = Color(0.3f, 0.3f, 0.5f, 0.6f)
        shapeRenderer.rect(panelX, panelY, panelW, panelH)
        shapeRenderer.end()

        // Render sliders
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        for (slider in sliders) {
            renderSliderTrack(slider)
        }

        // Admin toggle button
        renderAdminToggle()

        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        // Text + Close button
        batch.projectionMatrix = camera.combined
        batch.begin()
        batch.setColor(Color.WHITE)

        // Title
        fontTitle.data.setScale(4f)
        fontTitle.color = Color.WHITE
        fontTitle.draw(batch, "SETTINGS", width / 2f, height * 0.82f, 0f, Align.center, false)

        // Slider labels + values
        fontLabel.data.setScale(2.5f)
        fontValue.data.setScale(2.2f)
        for (slider in sliders) {
            fontLabel.color = slider.color
            fontLabel.draw(batch, slider.label, slider.trackX, slider.trackY + slider.trackHeight + 35f)

            fontValue.color = Color.WHITE
            val pct = "${(slider.value * 100).roundToInt()}%"
            fontValue.draw(batch, pct, slider.trackX + slider.trackWidth + 20f, slider.trackY + slider.trackHeight + 5f)
        }

        // Admin text
        fontLabel.data.setScale(2.3f)
        fontLabel.color = if (adminMode) Color.CYAN else Color.GRAY
        val adminText = if (adminMode) "ADMIN: ON" else "ADMIN: OFF"
        fontLabel.draw(
            batch, adminText,
            adminBounds.x + adminBounds.width / 2f,
            adminBounds.y + adminBounds.height / 2f + 12f,
            0f, Align.center, false
        )

        // Close button
        val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
        viewport.unproject(touchPos)
        val isCloseHovered = Gdx.input.isTouched && closeBtnBounds.contains(touchPos.x, touchPos.y)
        batch.draw(
            if (isCloseHovered) texClosePressed else texClose,
            closeBtnBounds.x, closeBtnBounds.y, closeBtnBounds.width, closeBtnBounds.height
        )

        batch.end()
    }

    private fun renderSliderTrack(slider: Slider) {
        // Track background (dark gray)
        shapeRenderer.color = Color(0.2f, 0.2f, 0.25f, 1f)
        shapeRenderer.rect(slider.trackX, slider.trackY, slider.trackWidth, slider.trackHeight)

        // Filled portion (colored)
        val filledWidth = slider.value * slider.trackWidth
        shapeRenderer.color = Color(slider.color.r, slider.color.g, slider.color.b, 0.8f)
        shapeRenderer.rect(slider.trackX, slider.trackY, filledWidth, slider.trackHeight)

        // Knob (circle)
        val knobX = slider.knobX()
        val knobY = slider.knobY()

        // Knob outer (white border)
        shapeRenderer.color = Color.WHITE
        shapeRenderer.circle(knobX, knobY, slider.knobRadius, 24)

        // Knob inner (colored)
        shapeRenderer.color = slider.color
        shapeRenderer.circle(knobX, knobY, slider.knobRadius - 4f, 24)
    }

    private fun renderAdminToggle() {
        // Button background
        val borderColor = if (adminMode) Color.CYAN else Color(0.3f, 0.3f, 0.3f, 1f)
        val bgColor = if (adminMode) Color(0f, 0.3f, 0.4f, 0.8f) else Color(0.12f, 0.12f, 0.18f, 0.8f)

        shapeRenderer.color = bgColor
        shapeRenderer.rect(adminBounds.x, adminBounds.y, adminBounds.width, adminBounds.height)

        shapeRenderer.end()
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line)
        shapeRenderer.color = borderColor
        shapeRenderer.rect(adminBounds.x, adminBounds.y, adminBounds.width, adminBounds.height)
        shapeRenderer.end()
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
    }

    // --- Input handling ---

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
        viewport.unproject(touchPos)

        // Close button
        if (closeBtnBounds.contains(touchPos.x, touchPos.y)) {
            game.assets.playClick()
            onClose()
            return true
        }

        // Admin toggle
        if (adminBounds.contains(touchPos.x, touchPos.y)) {
            game.assets.playClick()
            adminMode = !adminMode
            PreferencesManager.adminMode = adminMode
            return true
        }

        // Slider interaction (knob or track click)
        for (i in sliders.indices) {
            if (sliders[i].containsKnob(touchPos.x, touchPos.y) || sliders[i].containsTrack(touchPos.x, touchPos.y)) {
                draggingSlider = i
                updateSliderValue(i, touchPos.x)
                return true
            }
        }

        return true
    }

    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
        if (draggingSlider >= 0) {
            val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
            viewport.unproject(touchPos)
            updateSliderValue(draggingSlider, touchPos.x)
            return true
        }
        return false
    }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        draggingSlider = -1
        return false
    }

    private fun updateSliderValue(index: Int, touchX: Float) {
        val slider = sliders[index]
        val newValue = ((touchX - slider.trackX) / slider.trackWidth).coerceIn(0f, 1f)
        slider.value = newValue

        when (index) {
            0 -> {
                PreferencesManager.masterVolume = newValue
                applyVolumes()
            }
            1 -> {
                PreferencesManager.musicVolume = newValue
                applyVolumes()
            }
            2 -> {
                PreferencesManager.sfxVolume = newValue
                game.assets.soundsEnabled = newValue > 0.01f
            }
        }
    }

    private fun applyVolumes() {
        val master = PreferencesManager.masterVolume
        val music = PreferencesManager.musicVolume
        game.assets.menuMusic?.volume = master * music
    }

    fun dispose() {
        shapeRenderer.dispose()
    }
}
