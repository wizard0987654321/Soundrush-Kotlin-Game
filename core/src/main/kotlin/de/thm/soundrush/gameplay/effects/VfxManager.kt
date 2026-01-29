package de.thm.soundrush.gameplay.effects

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.gameplay.entities.Explosion
import de.thm.soundrush.gameplay.entities.MuzzleFlash
import de.thm.soundrush.gameplay.entities.Projectile
import de.thm.soundrush.util.Constants
import de.thm.soundrush.gameplay.entities.Note
import de.thm.soundrush.gameplay.systems.LaneLayout

class VfxManager(private val laneLayout: LaneLayout) {

    private val projectiles = mutableListOf<Projectile>()
    private val explosions = mutableListOf<Explosion>()
    private val muzzleFlashes = mutableListOf<MuzzleFlash>()

    fun shoot(lane: Int, gunX: Float, gunY: Float, targetNote: Note) {
        // 1. Muzzle Flash at the gun tip
        muzzleFlashes.add(MuzzleFlash(gunX, gunY, lane))

        // 2. Projectile aimed at the specific note's center
        projectiles.add(
            Projectile(
                lane = lane,
                startX = gunX,
                startY = gunY,
                targetX = Constants.HIT_ZONE_X, // The hit zone X
                targetCenterY = targetNote.laneCenterY, // The specific lane's Y
                laneHeight = laneLayout.laneHeight
            )
        )
    }

    fun explode(x: Float, y: Float, lane: Int, hitQuality: String) {
        val color = when (hitQuality) {
            "PERFECT" -> Color.YELLOW
            "GOOD" -> Color.GREEN
            "OKAY" -> Color.ORANGE
            else -> if (lane == 1) Color.CYAN else Color.MAGENTA
        }
        explosions.add(Explosion(x, y, color, hitQuality))
    }

    fun update(delta: Float) {
        // Update Projektile
        projectiles.forEach { it.update(delta) }
        var i = projectiles.size - 1
        while (i >= 0) {
            if (projectiles[i].isFinished) {
                projectiles.removeAt(i)
            }
            i--
        }

        // Update Explosionen
        explosions.forEach { it.update(delta) }
        i = explosions.size - 1
        while (i >= 0) {
            if (explosions[i].isFinished) {
                explosions.removeAt(i)
            }
            i--
        }

        // Update Muzzle Flashes
        muzzleFlashes.forEach { it.update(delta) }
        i = muzzleFlashes.size - 1
        while (i >= 0) {
            if (muzzleFlashes[i].isFinished) {
                muzzleFlashes.removeAt(i)
            }
            i--
        }
    }

    fun render(shapeRenderer: ShapeRenderer) {
        // Muzzle Flashes zuerst (hinter allem)
        muzzleFlashes.forEach { it.render(shapeRenderer) }

        // Projektile
        projectiles.forEach { it.render(shapeRenderer) }

        // Explosionen zuletzt (über allem)
        explosions.forEach { it.render(shapeRenderer) }
    }

    fun clear() {
        projectiles.clear()
        explosions.clear()
        muzzleFlashes.clear()
    }

    fun warmup() {
        val dummyNote = Note(
            id = -1,
            targetTime = 0f,
            duration = 0.1f,
            laneIndex = 0,
            laneLayout = laneLayout,
            speedMultiplier = 1.0f
        )
        shoot(0, Constants.HIT_ZONE_X - 2f, dummyNote.laneCenterY, dummyNote)
        explode(Constants.HIT_ZONE_X, dummyNote.laneCenterY, 0, "PERFECT")
        update(1f)
        clear()
    }
}
