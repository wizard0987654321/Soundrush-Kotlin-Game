package de.thm.soundrush.systems

import de.thm.soundrush.entities.HitResult
import de.thm.soundrush.entities.Player
import de.thm.soundrush.utils.Constants
import kotlin.math.abs
import com.badlogic.gdx.Gdx

class CollisionSystem(
    private val levelManager: LevelManager,
    private val player: Player,
    private val audioManager: AudioManager,
    private val inputSystem: InputSystem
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
                val playerLane = player.getCurrentLaneIndex()
                val virusLane = platform.laneIndex
                val isWithinXWindow = absDiff <= Constants.WINDOW_OKAY
                val laneDiff = abs(playerLane - virusLane)
                val didTap = inputSystem.wasTappedThisFrame

                if (isWithinXWindow) {
                    if (laneDiff == 0) {
                        // CASE 1: Direct Collision (Same Lane) -> Always BAD
                        Gdx.app.log("VIRUS_LOG", "CRASH! You walked into the virus.")
                        platform.hitResult = HitResult.MISSED
                    }
                    else if (laneDiff == 1 && didTap) {
                        // CASE 2: Neighbor Lane + Tap -> GOOD
                        Gdx.app.log("VIRUS_LOG", "CLEANSED! Sound blast successful.")
                        platform.hitResult = HitResult.GOOD
                    }
                    // If laneDiff is 1 but NO tap, we do nothing (Result stays NONE),
                    // allowing the loop to check again next frame while the virus is still in range.
                }

                // Optional: If the virus passes the player completely without being cleansed or hit
                if (timeDiff < -Constants.WINDOW_OKAY && platform.hitResult == HitResult.NONE) {
                    // The virus passed safely in a neighbor lane or far away
                    // We can mark it as MISSED or just let it finish so it stops checking
                    // platform.hitResult = HitResult.MISSED
                }

                continue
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
