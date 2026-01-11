package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.math.Circle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.viewport.Viewport

class InputSystem : InputAdapter() {

    var tappedLane: Int = -1
        private set

    // Pause Button
    val pauseButton = Circle()
    var isPausePressed = false
        private set

    private var uiViewport: Viewport? = null

    init {
        Gdx.input.inputProcessor = this
    }

    fun setUiViewport(viewport: Viewport) {
        uiViewport = viewport
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        // Prüfe Pause Button zuerst
        uiViewport?.let { viewport ->
            val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
            viewport.unproject(touchPos)

            if (pauseButton.contains(touchPos.x, touchPos.y)) {
                isPausePressed = true
                return true
            }
        }

        // Lane Input
        val screenHeight = Gdx.graphics.height
        tappedLane = if (screenY < screenHeight / 2) 1 else 0
        return true
    }

    override fun keyDown(keycode: Int): Boolean {
        when (keycode) {
            Input.Keys.W, Input.Keys.UP, Input.Keys.I -> tappedLane = 1
            Input.Keys.S, Input.Keys.DOWN, Input.Keys.K, Input.Keys.SPACE -> tappedLane = 0
            Input.Keys.ESCAPE, Input.Keys.P -> isPausePressed = true
        }
        return true
    }

    fun resetTap() {
        tappedLane = -1
    }

    fun resetPausePressed() {
        isPausePressed = false
    }

    fun resize(width: Int, height: Int) {
        val buttonRadius = 40f
        val padding = 60f
        pauseButton.set(width - padding, height - padding, buttonRadius)
    }
}
