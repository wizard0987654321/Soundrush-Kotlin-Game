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

        scoreManager.removeScore(25)  // Penalty for shooting too early

        lastHitText = "TOO EARLY"
        lastHitTime = currentTime
        audioManager.isMelodyActive = false

        screenShake.shake()
    }

    private fun hit(note: NotePlatform, result: HitResult, currentTime: Float, points: Int, text: String) {
        note.hitResult = result
        note.hitTime = currentTime

        markChordNotes(note, currentTime, result)

        // ScoreManager handles scoring and combo multiplication
        scoreManager.addScore(points, text)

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

    private fun markChordNotes(anchor: NotePlatform, currentTime: Float, result: HitResult) {
        val chordWindow = 0.03f
        // Create copy to avoid ConcurrentModificationException
        val notesToMark = levelManager.activeNotes.toList()
        for (note in notesToMark) {
            if (note === anchor) continue
            if (note.isFinished) continue
            if (note.laneIndex != anchor.laneIndex) continue
            if (abs(note.targetTime - anchor.targetTime) > chordWindow) continue

            note.hitResult = result
            note.hitTime = currentTime
        }
    }

    fun checkMisses(currentTime: Float) {
        // Create copy to avoid ConcurrentModificationException
        val notesToCheck = levelManager.activeNotes.toList()
        for (note in notesToCheck) {
            if (note.isFinished) continue

            if (currentTime > note.targetTime + Constants.WINDOW_OKAY) {
                note.hitResult = HitResult.MISSED
                note.hitTime = currentTime

                // ScoreManager handhabt Miss
                scoreManager.removeScore(25)

                lastHitText = "MISS"
                lastHitTime = currentTime
                audioManager.isMelodyActive = false

                // Screen Shake
                screenShake.shake()
            }
        }
    }
}
