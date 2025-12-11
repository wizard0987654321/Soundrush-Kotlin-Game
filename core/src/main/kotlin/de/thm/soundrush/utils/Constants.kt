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
    const val AUDIO_LATENCY_OFFSET = 0.20f

    // Toleranzfenster: Wie viele Sekunden darf man daneben liegen?
    // 0.13s = 130ms (Standard für "Gut")
    const val HIT_WINDOW_TIME = 0.13f

    // --- UI & STEUERUNG (ScreenViewport - Pixel) ---
    // Diese Werte gelten für die UI-Kamera (1 Einheit = 1 Pixel)
    const val BUTTON_RADIUS = 110f
    const val BUTTON_PADDING_X = 150f      // Abstand vom Rand links/rechts
    const val BUTTON_BOTTOM_MARGIN = 150f  // Abstand vom Rand unten
    const val BUTTON_SPACING_Y = 260f      // Abstand zwischen Up und Down Button


    // --- TIMING FENSTER (Grading) ---
    // Perfect: Fast exakt auf dem Beat (Gold)
    const val WINDOW_PERFECT = 0.10f

    // Vorher 0.15f -> Jetzt 0.20f
    // Das heißt: Du kannst ziemlich ungenau sein und kriegst trotzdem GRÜN.
    const val WINDOW_GOOD = 0.20f

    // Vorher 0.25f -> Jetzt 0.30f
    // Das heißt: Solange die Note irgendwie noch auf dem Bildschirm ist, zählt es als OKAY (kein Miss).
    const val WINDOW_OKAY = 0.30f


}
