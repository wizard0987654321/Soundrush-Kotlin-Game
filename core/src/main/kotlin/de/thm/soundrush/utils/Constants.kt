package de.thm.soundrush.utils

object Constants {
    // --- WELT & PHYSIK (ExtendViewport - World Units) ---
    // Diese Einheiten sind abstrakt (Meter), nicht Pixel!
    const val WORLD_WIDTH = 16f
    const val WORLD_HEIGHT = 9f
    const val SCROLL_SPEED = 5.0f

    // --- TIMING & AUDIO (Sekunden) ---
    // Globaler Offset: Schiebt die Zeit für Visuals/Logik zurück, um Audio-Verzögerung auszugleichen.
    // Android hat oft 100-200ms Verzögerung.
    // Zu weit vorne (Spieler trifft vor Ton)? -> Wert ERHÖHEN (z.B. 0.20f)
    // Zu weit hinten (Ton kommt vor Spieler)? -> Wert VERRINGERN (z.B. 0.05f)
    const val AUDIO_LATENCY_OFFSET = 0.0f
    const val PLAYER_VISUAL_OFFSET_X = 0.0f

    const val HIT_WINDOW_TIME = 0.13f


    const val WINDOW_PERFECT = 0.06f // Sehr streng (Gold)
    const val WINDOW_GOOD = 0.15f    // Normal (Grün)
    const val WINDOW_OKAY = 0.25f    // Großzügig (Gelb)


}
