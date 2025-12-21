package de.thm.soundrush.systems

import de.thm.soundrush.entities.HitResult
import de.thm.soundrush.entities.Player
import de.thm.soundrush.utils.Constants
import kotlin.math.abs

class CollisionSystem(
    private val levelManager: LevelManager,
    private val player: Player,
    private val audioManager: AudioManager
) {

    fun checkTiming(currentTime: Float) {
        var isMusicActiveThisFrame = false

        for (platform in levelManager.activePlatforms) {
            if (platform.isFinished) {
                if (platform.hitResult != HitResult.MISSED) isMusicActiveThisFrame = true
                continue
            }

            val timeDiff = platform.targetTime - currentTime // +: kommt noch, -: vorbei
            val absDiff = abs(timeDiff)

            if (platform.isVirus) {
                // If the player is in the same lane and the virus is "passing" the player
                if (platform.laneIndex == player.getCurrentLaneIndex() && absDiff <= Constants.WINDOW_OKAY) {
                    // PLAYER TOUCHED THE VIRUS
                    platform.hitResult = HitResult.MISSED // Mark as missed/penalty
                    // You could trigger player.reduceHealth() here
                }
                continue // Skip the rest of the scoring logic for viruses
            }

            // 1. GENERELLES FENSTER (Fangen möglich?)
            if (absDiff <= Constants.WINDOW_OKAY) {

                if (platform.laneIndex == player.getCurrentLaneIndex()) {

                    // --- DIE NEUE LOGIK ---

                    // Wir warten, bis die Note nah genug für ein potentielles "Perfect" ist
                    // ODER bis sie uns gerade passiert (timeDiff < 0).
                    if (timeDiff <= Constants.WINDOW_PERFECT) {

                        // Wie lange ist der letzte Lane-Wechsel her?
                        val timeSinceSwitch = abs(player.lastLaneChangeTime - currentTime)
                        // Oder präziser: Wie gut passte der Switch zur Note?
                        val switchAccuracy = abs(player.lastLaneChangeTime - platform.targetTime)

                        // ENTSCHEIDUNG:
                        // PERFECT = Note ist nah UND Switch war präzise zur Note (Skill)
                        // GOOD    = Note ist nah, aber Switch ist schon länger her (Camping)

                        // Wir erlauben eine kleine Toleranz für den Switch (z.B. 0.15s)
                        val isFreshSwitch = switchAccuracy <= 0.15f

                        if (isFreshSwitch) {
                            platform.hitResult = HitResult.PERFECT
                        } else {
                            // Wer campt, kriegt maximal GOOD (Grün)
                            // Wer noch ungenauer war, kriegt OKAY (Gelb)
                            if (absDiff <= Constants.WINDOW_GOOD) {
                                platform.hitResult = HitResult.GOOD
                            } else {
                                platform.hitResult = HitResult.OKAY
                            }
                        }

                        isMusicActiveThisFrame = true
                    }
                }
            }

            // Miss Check
            else if (timeDiff < -Constants.WINDOW_OKAY) {
                platform.hitResult = HitResult.MISSED
            }
        }
        audioManager.isMelodyActive = isMusicActiveThisFrame
    }
}
