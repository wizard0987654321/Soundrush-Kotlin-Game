package de.thm.soundrush.data

enum class ArrowDirection { UP, DOWN, NONE }

data class ObstacleData(
    val id: Int,
    val time: Float,
    val duration: Float,
    val lane: Int,
    val arrow: ArrowDirection,
    val isVirus: Boolean = false
)
