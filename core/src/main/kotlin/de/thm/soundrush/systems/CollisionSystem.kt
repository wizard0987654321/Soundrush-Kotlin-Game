package de.thm.soundrush.systems

import de.thm.soundrush.entities.HitQuality
import de.thm.soundrush.entities.Player
import de.thm.soundrush.utils.Constants
import kotlin.math.abs

class CollisionSystem(
    private val levelManager: LevelManager,
    private val player: Player,
    private val audioManager: AudioManager
) {

    // Parameter 'isActionTriggered' entfernt, da wir nur Auto-Collect machen
    fun checkTiming(currentTime: Float) {
        var isMusicActiveThisFrame = false

        for (platform in levelManager.activePlatforms) {

            // Wenn schon erledigt -> Nur prüfen ob Musik laufen soll
            if (platform.isFinished) {
                // Musik läuft weiter, solange es kein MISS war
                if (platform.hitQuality != HitQuality.MISS) {
                    isMusicActiveThisFrame = true
                }
                continue
            }

            val timeDiff = platform.targetTime - currentTime
            val absDiff = abs(timeDiff)

            // --- AUTO-COLLECT LOGIK ---

            // 1. Sind wir im Zeitfenster? (Nutze das größte Fenster)
            if (absDiff <= Constants.WINDOW_OKAY) {

                // 2. Ist der Spieler auf der Lane?
                if (player.getCurrentLaneIndex() == platform.laneIndex) {

                    // JA! AUTOMATISCH EINSAMMELN (Kein Klick nötig)

                    // Bewertung vergeben (optional, für Highscore später)
                    if (absDiff <= Constants.WINDOW_PERFECT) {
                        platform.hitQuality = HitQuality.PERFECT
                    } else if (absDiff <= Constants.WINDOW_GOOD) {
                        platform.hitQuality = HitQuality.GOOD
                    } else {
                        platform.hitQuality = HitQuality.OKAY
                    }

                    // Musik aktivieren!
                    isMusicActiveThisFrame = true

                    // TODO: Sound "Collect" abspielen
                }
            }

            // --- MISS LOGIK ---
            // Wenn Note vorbei ist
            else if (timeDiff < -Constants.WINDOW_OKAY) {
                platform.hitQuality = HitQuality.MISS
                // Musik bleibt aus (isMusicActiveThisFrame bleibt false)
            }
        }

        audioManager.isMelodyActive = isMusicActiveThisFrame
    }
}
