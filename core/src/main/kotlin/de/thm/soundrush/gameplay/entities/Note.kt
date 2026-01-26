package de.thm.soundrush.gameplay.entities

import de.thm.soundrush.gameplay.systems.LaneLayout
import de.thm.soundrush.util.Constants

enum class HitResult {
    NONE,
    PERFECT,
    GOOD,
    OKAY,
    MISSED
}

class Note(
    val id: Int,
    val targetTime: Float,
    val duration: Float,
    val laneIndex: Int,
    laneLayout: LaneLayout,
    private val speedMultiplier: Float = 1.0f
) {
    var hitResult = HitResult.NONE
    var hitTime: Float = 0f

    val isFinished: Boolean
        get() = hitResult != HitResult.NONE

    val laneY: Float = laneLayout.getLane(laneIndex).yPosition
    val laneHeight: Float = laneLayout.laneHeight
    val laneCenterY: Float = laneY + laneHeight / 2f

    fun getX(currentTime: Float): Float {
        val timeDiff = targetTime - currentTime
        return Constants.HIT_ZONE_X + (timeDiff * Constants.SCROLL_SPEED * speedMultiplier)
    }
}
