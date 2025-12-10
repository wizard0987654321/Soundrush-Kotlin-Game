package de.thm.soundrush.systems

import de.thm.soundrush.entities.Player
import de.thm.soundrush.utils.Constants
import kotlin.math.abs

class CollisionSystem(
    private val levelManager: LevelManager,
    private val player: Player,
    private val audioManager: AudioManager
) {

    fun checkTiming(currentTime: Float, isActionTriggered: Boolean) {
        var isMusicActiveThisFrame = false
        var inputUsedThisFrame = false

        for (platform in levelManager.activePlatforms) {
            if (platform.hasBeenPlayed) {
                isMusicActiveThisFrame = true
                continue
            }
            if (platform.isMissed) continue

            val timeDiff = platform.targetTime - currentTime

            // TREFFER
            if (abs(timeDiff) <= Constants.HIT_WINDOW_TIME) {
                if (player.getCurrentLaneIndex() == platform.laneIndex) {
                    if (isActionTriggered && !inputUsedThisFrame) {
                        platform.hasBeenPlayed = true
                        isMusicActiveThisFrame = true
                        inputUsedThisFrame = true
                        // TODO: Sound "Hit"
                    }
                }
            }
            // MISS (Zu spät)
            else if (timeDiff < -Constants.HIT_WINDOW_TIME) {
                platform.isMissed = true
                // TODO: Sound "Miss"
            }
        }
        audioManager.isMelodyActive = isMusicActiveThisFrame
    }
}
