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
    private val inputSystem: InputSystem,
    private val scoreManager: ScoreManager
) {

    fun checkTiming(currentTime: Float) {
        var isMusicActiveThisFrame = false

        for (platform in levelManager.activePlatforms) {
            if (platform.isFinished) {
                if (platform.hitResult != HitResult.MISSED) isMusicActiveThisFrame = true
                continue
            }

            val timeDiff = platform.targetTime - currentTime
            val absDiff = abs(timeDiff)

            // WICHTIG: Merke altes Result!
            val oldResult = platform.hitResult

            if (platform.isVirus) {
                val playerLane = player.getCurrentLaneIndex()
                val virusLane = platform.laneIndex
                val isWithinXWindow = absDiff <= Constants.WINDOW_OKAY
                val laneDiff = abs(playerLane - virusLane)
                val didTap = inputSystem.wasTappedThisFrame

                if (isWithinXWindow) {
                    if (laneDiff == 0) {
                        Gdx.app.log("VIRUS_LOG", "CRASH! You walked into the virus.")
                        platform.hitResult = HitResult.MISSED
                    }
                    else if (laneDiff == 1 && didTap) {
                        Gdx.app.log("VIRUS_LOG", "CLEANSED! Sound blast successful.")
                        platform.hitResult = HitResult.GOOD
                    }
                }

                // NUR wenn Result sich geändert hat!
                if (oldResult == HitResult.NONE && platform.hitResult != HitResult.NONE) {
                    when (platform.hitResult) {
                        HitResult.GOOD -> scoreManager.addScore(75, "GOOD")
                        HitResult.MISSED -> scoreManager.removeScore(50)
                        else -> {}
                    }
                }

                continue
            }

            if (absDiff <= Constants.WINDOW_OKAY) {

                if (platform.laneIndex == player.getCurrentLaneIndex()) {

                    if (timeDiff <= Constants.WINDOW_PERFECT) {

                        val switchAccuracy = abs(player.lastLaneChangeTime - platform.targetTime)
                        val isFreshSwitch = switchAccuracy <= 0.15f

                        if (isFreshSwitch) {
                            platform.hitResult = HitResult.PERFECT
                        } else {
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
            else if (timeDiff < -Constants.WINDOW_OKAY) {
                platform.hitResult = HitResult.MISSED
            }

            // NUR wenn Result sich geändert hat!
            if (oldResult == HitResult.NONE && platform.hitResult != HitResult.NONE) {
                when (platform.hitResult) {
                    HitResult.PERFECT -> scoreManager.addScore(100, "PERFECT")
                    HitResult.GOOD -> scoreManager.addScore(75, "GOOD")
                    HitResult.OKAY -> {
                        scoreManager.addScore(25, "OKAY")
                    }
                    HitResult.MISSED -> scoreManager.removeScore(50)
                    HitResult.NONE -> {}
                }
            }
        }
        audioManager.isMelodyActive = isMusicActiveThisFrame
    }
}
