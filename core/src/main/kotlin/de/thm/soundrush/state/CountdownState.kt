package de.thm.soundrush.gameplay.state

import de.thm.soundrush.util.Constants

class CountdownState {
    private var timeRemaining = Constants.COUNTDOWN_DURATION
    private var isActive = true

    val isFinished: Boolean
        get() = !isActive

    val displayNumber: Int
        get() = kotlin.math.ceil(timeRemaining).toInt()

    fun update(delta: Float) {
        if (!isActive) return
        timeRemaining -= delta
        if (timeRemaining <= 0f) isActive = false
    }

    fun reset() {
        timeRemaining = Constants.COUNTDOWN_DURATION
        isActive = true
    }
}
