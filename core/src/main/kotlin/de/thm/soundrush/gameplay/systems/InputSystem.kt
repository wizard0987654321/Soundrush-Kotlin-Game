package de.thm.soundrush.gameplay.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.math.Circle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.viewport.Viewport
import de.thm.soundrush.util.Constants

class InputSystem : InputAdapter() {

    private val tappedLanes = BooleanArray(Constants.LANES)
    private val tappedLaneList = ArrayList<Int>(Constants.LANES)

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
        val lane = if (screenY < screenHeight / 2) 1 else 0
        if (lane in 0 until Constants.LANES) {
            tappedLanes[lane] = true
        }
        return true
    }

    override fun keyDown(keycode: Int): Boolean {
        when (keycode) {
            Input.Keys.W, Input.Keys.UP, Input.Keys.I -> tappedLanes[1] = true
            Input.Keys.S, Input.Keys.DOWN, Input.Keys.K, Input.Keys.SPACE -> tappedLanes[0] = true
            Input.Keys.ESCAPE, Input.Keys.P -> isPausePressed = true
        }
        return true
    }

    fun consumeTappedLanes(): List<Int> {
        tappedLaneList.clear()
        for (i in 0 until Constants.LANES) {
            if (tappedLanes[i]) tappedLaneList.add(i)
        }
        return tappedLaneList
    }

    fun resetTaps() {
        for (i in 0 until Constants.LANES) {
            tappedLanes[i] = false
        }
    }

    fun clearInputBuffer() {
        // Clear all buffered inputs (called on pause to prevent old inputs after resume)
        resetTaps()
        resetPausePressed()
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
