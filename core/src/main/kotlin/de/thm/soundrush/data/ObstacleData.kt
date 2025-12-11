package de.thm.soundrush.data

data class ObstacleData(
    val id: Int,
    val time: Float,
    val duration: Float,
    val lane: Int,
    val note: Int,
    val velocity: Int
)
