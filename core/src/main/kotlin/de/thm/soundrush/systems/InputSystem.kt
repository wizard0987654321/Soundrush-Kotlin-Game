package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.math.Circle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.viewport.Viewport
import de.thm.soundrush.entities.Player
import de.thm.soundrush.utils.Constants

class InputSystem(
    private val player: Player,
    private val uiViewport: Viewport
) : InputAdapter() {

    // Hitboxen für Buttons
    val colorSwitchButton = Circle()
    val upButton = Circle()
    val downButton = Circle()

    // Status (Für Logik und Renderer)
    var isColorSwitchPressed = false
    var isUpPressed = false
    var isDownPressed = false

    init {
        Gdx.input.inputProcessor = this
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
        uiViewport.unproject(touchPos)


        if (colorSwitchButton.contains(touchPos.x, touchPos.y)) {
            player.switchColor()
            isColorSwitchPressed = true
            return true
        }
        if (upButton.contains(touchPos.x, touchPos.y)) {
            player.moveUp()
            isUpPressed = true
            return true
        }
        if (downButton.contains(touchPos.x, touchPos.y)) {
            player.moveDown()
            isDownPressed = true
            return true
        }
        return false
    }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        // Reset Visuals
        isColorSwitchPressed = false
        isUpPressed = false
        isDownPressed = false
        return false
    }

    // PC Support
    override fun keyDown(keycode: Int): Boolean {
        when (keycode) {
            Input.Keys.SPACE -> {
                player.switchColor()
                isColorSwitchPressed = true
            }
            Input.Keys.W, Input.Keys.UP -> {
                player.moveUp()
                isUpPressed = true
            }
            Input.Keys.S, Input.Keys.DOWN -> {
                player.moveDown()
                isDownPressed = true
            }
        }
        return true
    }

    override fun keyUp(keycode: Int): Boolean {
        when (keycode) {
            Input.Keys.SPACE -> isColorSwitchPressed = false
            Input.Keys.W, Input.Keys.UP -> isUpPressed = false
            Input.Keys.S, Input.Keys.DOWN -> isDownPressed = false
        }
        return true
    }


    fun resize(width: Int, height: Int) {
        colorSwitchButton.set(width - Constants.BUTTON_PADDING_X, Constants.BUTTON_PADDING_X, Constants.BUTTON_RADIUS)
        downButton.set(Constants.BUTTON_PADDING_X, Constants.BUTTON_BOTTOM_MARGIN, Constants.BUTTON_RADIUS)
        upButton.set(Constants.BUTTON_PADDING_X, Constants.BUTTON_BOTTOM_MARGIN + Constants.BUTTON_SPACING_Y, Constants.BUTTON_RADIUS)
    }
}
