package de.thm.soundrush.ui.overlays

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ScreenViewport
import de.thm.soundrush.app.Main

class SettingsOverlay(
    private val game: Main,
    private val onClose: () -> Unit
) : InputAdapter() {

    private val shapeRenderer = ShapeRenderer()
    private val batch = SpriteBatch()
    private val font = BitmapFont()
    private val camera = OrthographicCamera()
    private val viewport = ScreenViewport(camera)

    private val musicBtnBounds = Rectangle()
    private val sfxBtnBounds = Rectangle()
    private val closeBtnBounds = Rectangle()

    private val buttonSize = 200f

    private val texSoundOn: Texture get() = game.assets.btnUnmute
    private val texSoundOff: Texture get() = game.assets.btnMute

    // --- CLOSE BUTTON TEXTURES ---
    private val texClose: Texture get() = game.assets.getButton("closed")
    private val texClosePressed: Texture get() = game.assets.getButton("closed_pressed")

    init {
        font.data.setScale(3f)
        font.region.texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
    }

    fun show() {
        Gdx.input.inputProcessor = this
    }

    fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)

        val centerX = width / 2f
        val centerY = height / 2f
        val spacing = 300f

        // Left Button: Music
        musicBtnBounds.set(centerX - spacing / 2 - buttonSize, centerY - 50f, buttonSize, buttonSize)

        // Right Button: SFX
        sfxBtnBounds.set(centerX + spacing / 2, centerY - 50f, buttonSize, buttonSize)

        // --- CLOSE BUTTON: USE ORIGINAL SIZE (NO SCALING) ---
        val closeW = texClose.width.toFloat()
        val closeH = texClose.height.toFloat()

        // Positioned 250px below center
        closeBtnBounds.set(centerX - closeW / 2, centerY - 250f, closeW, closeH)
    }

    fun render() {
        viewport.apply()

        // 1. Dark Background
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        shapeRenderer.projectionMatrix = camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.color = Color(0f, 0f, 0f, 0.85f)
        shapeRenderer.rect(0f, 0f, viewport.worldWidth, viewport.worldHeight)
        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        // 2. Icons
        batch.projectionMatrix = camera.combined
        batch.begin()

        val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
        viewport.unproject(touchPos)
        val isTouching = Gdx.input.isTouched

        // --- MUSIC ---
        val isMusicOn = (game.assets.menuMusic?.volume ?: 0f) > 0f
        val musicTex = if(isMusicOn) texSoundOn else texSoundOff
        batch.draw(musicTex, musicBtnBounds.x, musicBtnBounds.y, musicBtnBounds.width, musicBtnBounds.height)

        font.color = Color.WHITE
        font.draw(batch, "Music", musicBtnBounds.x + buttonSize/2, musicBtnBounds.y + buttonSize + 60f, 0f, Align.center, false)
        font.draw(batch, if(isMusicOn) "ON" else "OFF", musicBtnBounds.x + buttonSize/2, musicBtnBounds.y - 20f, 0f, Align.center, false)

        // --- SFX ---
        val isSfxOn = game.assets.soundsEnabled
        val sfxTex = if(isSfxOn) texSoundOn else texSoundOff
        batch.draw(sfxTex, sfxBtnBounds.x, sfxBtnBounds.y, sfxBtnBounds.width, sfxBtnBounds.height)

        font.draw(batch, "SFX", sfxBtnBounds.x + buttonSize/2, sfxBtnBounds.y + buttonSize + 60f, 0f, Align.center, false)
        font.draw(batch, if(isSfxOn) "ON" else "OFF", sfxBtnBounds.x + buttonSize/2, sfxBtnBounds.y - 20f, 0f, Align.center, false)

        // --- CLOSE BUTTON (1:1 DRAW) ---
        val isCloseHovered = closeBtnBounds.contains(touchPos.x, touchPos.y)
        val closeTexToDraw = if (isTouching && isCloseHovered) texClosePressed else texClose

        // Draw using bounds defined by original texture size
        batch.draw(closeTexToDraw, closeBtnBounds.x, closeBtnBounds.y, closeBtnBounds.width, closeBtnBounds.height)

        batch.end()
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
        viewport.unproject(touchPos)

        if (closeBtnBounds.contains(touchPos.x, touchPos.y)) {
            game.assets.playClick()
            onClose()
            return true
        }

        if (musicBtnBounds.contains(touchPos.x, touchPos.y)) {
            game.assets.playClick()
            toggleMusic()
            return true
        }

        if (sfxBtnBounds.contains(touchPos.x, touchPos.y)) {
            toggleSFX()
            return true
        }

        return true
    }

    private fun toggleMusic() {
        val music = game.assets.menuMusic
        if ((music?.volume ?: 0f) > 0f) {
            music?.volume = 0f
        } else {
            music?.volume = 1f
            if (music?.isPlaying == false) music.play()
        }
    }

    private fun toggleSFX() {
        val newState = !game.assets.soundsEnabled
        game.assets.soundsEnabled = newState

        if(newState) game.assets.playClick()
    }

    fun dispose() {
        shapeRenderer.dispose()
        batch.dispose()
        font.dispose()
    }
}
