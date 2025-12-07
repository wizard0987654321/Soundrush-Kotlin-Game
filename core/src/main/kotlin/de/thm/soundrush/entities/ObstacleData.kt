package de.thm.soundrush.entities

data class ObstacleData(
    val id: Int,
    val time: Float,
    val duration: Float,
    val lane: Int,
    val note: Int,
    val velocity: Int
)
