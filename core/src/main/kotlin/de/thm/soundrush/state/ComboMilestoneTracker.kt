package de.thm.soundrush.gameplay.state

import com.badlogic.gdx.graphics.Color

class ComboMilestoneTracker {
    private val milestones = listOf(10, 25, 50, 100, 150, 200, 300, 500)
    private var lastCombo = 0

    var currentText: String = ""
        private set
    var currentColor: Color = Color.WHITE
        private set
    var timeLeft: Float = 0f
        private set

    val isActive: Boolean
        get() = timeLeft > 0f

    fun check(combo: Int) {
        if (combo <= lastCombo) {
            lastCombo = combo
            return
        }

        for (milestone in milestones) {
            if (combo >= milestone && lastCombo < milestone) {
                trigger(milestone)
                break
            }
        }
        lastCombo = combo
    }

    private fun trigger(milestone: Int) {
        currentText = when (milestone) {
            10 -> "NICE! 10x"
            25 -> "GREAT! 25x"
            50 -> "AMAZING! 50x"
            100 -> "INCREDIBLE! 100x"
            150 -> "UNSTOPPABLE! 150x"
            200 -> "GODLIKE! 200x"
            300 -> "LEGENDARY! 300x"
            500 -> "IMPOSSIBLE! 500x"
            else -> "${milestone}x COMBO!"
        }

        currentColor = when {
            milestone >= 200 -> Color.GOLD
            milestone >= 100 -> Color.MAGENTA
            else -> Color.YELLOW
        }

        timeLeft = 1.5f
    }

    fun update(delta: Float) {
        if (timeLeft > 0f) timeLeft -= delta
    }

    fun reset() {
        lastCombo = 0
        timeLeft = 0f
        currentText = ""
    }
}
