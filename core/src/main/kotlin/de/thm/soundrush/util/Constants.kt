package de.thm.soundrush.util

object Constants {
    const val ADMIN_UNLOCK_ALL_LEVELS = true
    const val DEBUG_LOGS = false
    const val DEBUG_START_RESULT_SCREEN = false
    const val SHOW_SPOTLIGHT_BANNER = false
    const val SHOW_HIT_TEXT = true
    const val SHOW_ACCURACY_BAR = true
    const val SHOW_COMBO = true

    const val WORLD_WIDTH = 16f
    const val WORLD_HEIGHT = 9f

    const val SCROLL_SPEED = 8.0f
    const val AUDIO_LATENCY_OFFSET = 0.0f

    // Timing Windows
    const val WINDOW_PERFECT = 0.05f
    const val WINDOW_GOOD = 0.10f
    const val WINDOW_OKAY = 0.18f

    // Lanes
    const val LANES = 2

    const val noteSize = (WORLD_HEIGHT / LANES ) * 0.5f
    // Note Approach
    const val SPAWN_AHEAD_TIME = 3.0f

    // Positionen
    const val PLAYER_X = 0.8f
    const val HIT_ZONE_X = 6.0f

    // Projektil
    const val PROJECTILE_SPEED = 35.0f

    // Screen Shake
    const val SHAKE_DURATION = 0.15f
    const val SHAKE_INTENSITY = 0.15f

    // Countdown
    const val COUNTDOWN_DURATION = 3.0f
}
