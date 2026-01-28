package de.thm.soundrush.gameplay.state

import com.badlogic.gdx.graphics.Color
import de.thm.soundrush.util.I18n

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
        val key = "combo.milestone.$milestone"
        currentText = if (I18n.has(key)) {
            I18n.t(key)
        } else {
            I18n.t("combo.milestone.default", milestone)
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
