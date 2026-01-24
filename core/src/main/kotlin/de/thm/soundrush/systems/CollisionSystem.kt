package de.thm.soundrush.systems

import de.thm.soundrush.entities.HitResult
import de.thm.soundrush.entities.NotePlatform
import de.thm.soundrush.entities.Player
import de.thm.soundrush.utils.Constants
import de.thm.soundrush.managers.AssetManager
import kotlin.math.abs

class CollisionSystem(
    private val levelManager: LevelManager,
    private val audioManager: AudioManager,
    private val effectManager: EffectManager,
    private val player: Player,
    private val screenShake: ScreenShake,
    private val scoreManager: ScoreManager,
    private val assets: AssetManager

) {
    var lastHitText: String = ""
        private set
    var lastHitTime: Float = 0f
        private set

    fun shoot(lane: Int, currentTime: Float) {
        assets.playShoot()

        player.currentLane = lane

        val note = levelManager.getNextUnhitNote(lane)

        val gunTipX = player.x + 2.4f
        val gunTipY = if (lane == 1) player.y + 3f else player.y + 1.4f

        if (note == null) {
            // Keine Note auf dieser Lane - Freischuss erlaubt
            return
        }

        effectManager.shoot(lane, gunTipX, gunTipY, note)

        val timeDiff = abs(note.targetTime - currentTime)
        when {
            timeDiff <= Constants.WINDOW_PERFECT -> {
                hit(note, HitResult.PERFECT, currentTime, 300, "PERFECT")
            }
            timeDiff <= Constants.WINDOW_GOOD -> {
                hit(note, HitResult.GOOD, currentTime, 200, "GOOD")
            }
            timeDiff <= Constants.WINDOW_OKAY -> {
                hit(note, HitResult.OKAY, currentTime, 100, "OKAY")
            }
            else -> {
                // Zu früh geschossen! Note als Miss markieren
                earlyMiss(note, currentTime)
            }
        }
    }

    private fun earlyMiss(note: NotePlatform, currentTime: Float) {
        note.hitResult = HitResult.MISSED
        note.hitTime = currentTime

        scoreManager.removeScore(0)  // Combo bricht

        lastHitText = "TOO EARLY"
        lastHitTime = currentTime
        audioManager.isMelodyActive = false

        screenShake.shake()
    }

    private fun hit(note: NotePlatform, result: HitResult, currentTime: Float, points: Int, text: String) {
        note.hitResult = result
        note.hitTime = currentTime


        // ScoreManager handhabt alles
        scoreManager.addScore(points * (scoreManager.combo + 1), text)

        lastHitText = text
        lastHitTime = currentTime
        audioManager.isMelodyActive = true

        effectManager.explode(
            Constants.HIT_ZONE_X,
            note.laneCenterY,
            note.laneIndex,
            text
        )
    }

    fun checkMisses(currentTime: Float) {
        for (note in levelManager.activeNotes) {
            if (note.isFinished) continue

            if (currentTime > note.targetTime + Constants.WINDOW_OKAY) {
                note.hitResult = HitResult.MISSED
                note.hitTime = currentTime

                // ScoreManager handhabt Miss
                scoreManager.removeScore(0)

                lastHitText = "MISS"
                lastHitTime = currentTime
                audioManager.isMelodyActive = false

                // Screen Shake
                screenShake.shake()
            }
        }
    }
}
