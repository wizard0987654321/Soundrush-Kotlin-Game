package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.math.Circle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.viewport.Viewport
import de.thm.soundrush.entities.Player

class InputSystem(
    private val player: Player
) : InputAdapter() {

    private val touchStart = Vector2()
    private var isTouching = false
    private var hasSwipedThisTouch = false

    var wasTappedThisFrame = false
        private set

    private val SWIPE_THRESHOLD = 80f

    // Diese Variable wird im GameScreen.updateLogic() jeden Frame aktualisiert
    var currentInputTime: Float = 0f

    // Pause Button
    val pauseButton = Circle()
    var isPausePressed = false
        private set

    // UI Viewport für Button-Erkennung
    private var uiViewport: Viewport? = null

    init {
        Gdx.input.inputProcessor = this
    }

    fun setUiViewport(viewport: Viewport) {
        uiViewport = viewport
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        // 1. Prüfe Pause Button (UI Klick)
        uiViewport?.let { viewport ->
            val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
            viewport.unproject(touchPos)

            if (pauseButton.contains(touchPos.x, touchPos.y)) {
                isPausePressed = true
                return true
            }
        }

        // 2. Swipe-Logik Start
        touchStart.set(screenX.toFloat(), screenY.toFloat())
        isTouching = true
        hasSwipedThisTouch = false
        // Reset tap status at the start of a new touch
        wasTappedThisFrame = false
        return true
    }

    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
        if (!isTouching || hasSwipedThisTouch) return false

        // LibGDX Screen-Koordinaten: Y=0 ist oben (meistens), oder unten je nach Config.
        // Bei Standard InputProcessor ist y=0 oben.
        // Wenn man nach Oben wischt, wird Y kleiner.
        // deltaY = Start (Groß) - Aktuell (Klein) = Positiv
        val deltaY = touchStart.y - screenY

        if (deltaY > SWIPE_THRESHOLD) {
            // WICHTIG: Zeit übergeben!
            player.moveUp(currentInputTime)
            hasSwipedThisTouch = true
            return true
        }
        else if (deltaY < -SWIPE_THRESHOLD) {
            // WICHTIG: Zeit übergeben!
            player.moveDown(currentInputTime)
            hasSwipedThisTouch = true
            return true
        }

        return false
    }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        // 2. LOGIC: If we never swiped, it must be a tap!
        if (isTouching && !hasSwipedThisTouch) {
            wasTappedThisFrame = true

            // for debugging
            player.tap()
        }

        isTouching = false
        hasSwipedThisTouch = false
        return true
    }

    override fun keyDown(keycode: Int): Boolean {
        when (keycode) {
            // WICHTIG: Auch bei Tastatur die Zeit übergeben!
            Input.Keys.W, Input.Keys.UP -> player.moveUp(currentInputTime)
            Input.Keys.S, Input.Keys.DOWN -> player.moveDown(currentInputTime)

            Input.Keys.ESCAPE -> isPausePressed = true
        }
        return true
    }

    fun clearTap() {
        if (wasTappedThisFrame) {
            Gdx.app.log("TAP_TRACKER", "3. Tap was TRUE and is now being Cleared")
        }

        wasTappedThisFrame = false
    }

    fun resetPausePressed() {
        isPausePressed = false
    }

    fun resize(width: Int, height: Int) {
        // Pause Button oben rechts positionieren
        val buttonRadius = 40f
        val padding = 60f
        pauseButton.set(width - padding, height - padding, buttonRadius)
    }
}
