package de.thm.soundrush.entities

data class ObstacleData(
    val time: Float,      // Wann spawnen (in Sekunden)
    val lane: Int,        // Welche Lane (0-4)
    val note: Int,        // MIDI-Note (optional, für später)
    val velocity: Int     // Lautstärke (optional, für später)
)
