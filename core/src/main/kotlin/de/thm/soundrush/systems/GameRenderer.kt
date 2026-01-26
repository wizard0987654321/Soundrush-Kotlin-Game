package de.thm.soundrush.systems

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.badlogic.gdx.utils.viewport.ScreenViewport
import de.thm.soundrush.entities.Background
import de.thm.soundrush.entities.Player
import de.thm.soundrush.utils.Constants
import kotlin.math.sin

class GameRenderer(
    private val batch: SpriteBatch,
    private val shapeRenderer: ShapeRenderer,
    private val player: Player,
    private val background: Background,
    private val levelManager: LevelManager,
    private val laneSystem: LaneSystem,
    private val collisionSystem: CollisionSystem,
    private val effectManager: EffectManager,
    private val inputSystem: InputSystem,
    private val screenShake: ScreenShake,
    private val countdown: Countdown,
    private val scoreManager: ScoreManager,
    private val comboMilestone: ComboMilestone
) {
    val camera = OrthographicCamera()
    val viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)

    val uiCamera = OrthographicCamera()
    val uiViewport = ScreenViewport(uiCamera)

    private val font = BitmapFont()
    private val hitFont = BitmapFont()
    private val comboFont = BitmapFont()
    private val accuracyFont = BitmapFont()
    private val milestoneFont = BitmapFont()

    private val baseCameraX: Float
    private val baseCameraY: Float

    // --- TEXTURE LOADED INTERNALLY ---
    private val noteTexture = Texture(Gdx.files.internal("images/notes/noteCircle3.png"))

    init {
        camera.position.set(Constants.WORLD_WIDTH / 2f, Constants.WORLD_HEIGHT / 2f, 0f)
        baseCameraX = camera.position.x
        baseCameraY = camera.position.y

        // Font scaling
        font.data.setScale(2f)
        hitFont.data.setScale(3f)
        comboFont.data.setScale(4f)
        accuracyFont.data.setScale(1.5f)
        milestoneFont.data.setScale(2f)

        // Texture settings
        noteTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
    }

    fun render(currentTime: Float, delta: Float) {
        ScreenUtils.clear(0.05f, 0.05f, 0.1f, 1f)

        camera.position.set(baseCameraX, baseCameraY, 0f)
        screenShake.update(delta, camera)
        camera.update()

        // === 1. SPRITES (World) ===
        viewport.apply()
        batch.projectionMatrix = camera.combined
        batch.enableBlending()

        batch.begin()
        background.render(batch, 0f, viewport.worldWidth, viewport.worldHeight)
        player.render(batch)

        // Render the Note Sprites
        for (note in levelManager.activeNotes) {
            note.renderSprite(batch, noteTexture, currentTime)
        }
        batch.end()

        // === 2. SHAPES (Outlines & Effects) ===
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = camera.combined

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line)
        renderHitZone()

        // Draw the approach ring (the shrinking circle) on top of the sprite
        for (note in levelManager.activeNotes) {
            note.renderApproachRing(shapeRenderer, currentTime)
        }
        shapeRenderer.end()

        // Effects (particles etc)
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        effectManager.render(shapeRenderer)
        shapeRenderer.end()

        Gdx.gl.glDisable(GL20.GL_BLEND)

        // === 3. UI ===
        renderUI(currentTime)

        // === 4. OVERLAYS (Milestone & Countdown) ===
        uiViewport.apply()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        comboMilestone.render(shapeRenderer, batch, milestoneFont, uiViewport.worldWidth, uiViewport.worldHeight)

        if (!countdown.isFinished) {
            countdown.render(batch, shapeRenderer, uiViewport)
        }

        Gdx.gl.glDisable(GL20.GL_BLEND)
    }

    private fun renderHitZone() {
        for (i in 0 until Constants.LANES) {
            val lane = laneSystem.getLane(i)
            val color = if (i == 1) Color.CYAN else Color.MAGENTA

            shapeRenderer.color = Color(color.r, color.g, color.b, 0.3f)
            drawCircleOutline(Constants.HIT_ZONE_X, lane.centerY, Constants.noteSize, thickness = 12f)

            shapeRenderer.color = Color(color.r, color.g, color.b, 0.5f)
            shapeRenderer.circle(Constants.HIT_ZONE_X, lane.centerY, 0.1f)
        }
    }

    private fun drawCircleOutline(cx: Float, cy: Float, noteSize: Float, segments: Int = 48, thickness: Float = 6f) {
        val radius = noteSize / 1.8f
        val step = 0.02f

        // center the thickness around the actual radius
        val startRadius = radius - ((thickness - 1) * step / 2)

        for (i in 0 until thickness.toInt()) {
            val currentRadius = startRadius + (i * step)
            // radius never goes negative
            if (currentRadius > 0) {
                shapeRenderer.circle(cx, cy, currentRadius, segments)
            }
        }
    }

    private fun renderUI(currentTime: Float) {
        uiViewport.apply()
        val width = uiViewport.worldWidth
        val height = uiViewport.worldHeight
        val headerHeight = 120f

        // --- UI BACKGROUNDS ---
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = uiCamera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)

        // Header
        shapeRenderer.color = Color(0f, 0f, 0f, 0.6f)
        shapeRenderer.rect(0f, height - headerHeight, width, headerHeight)

        // Accuracy Line
        val lineThickness = 6f
        val lineY = height - headerHeight - lineThickness

        shapeRenderer.color = Color(0.2f, 0.2f, 0.2f, 0.8f)
        shapeRenderer.rect(0f, lineY, width, lineThickness)

        val accPercent = (scoreManager.accuracy / 100f).coerceIn(0f, 1f)
        val accColor = when {
            scoreManager.accuracy >= 95f -> Color.CYAN
            scoreManager.accuracy >= 85f -> Color.GREEN
            scoreManager.accuracy >= 70f -> Color.YELLOW
            else -> Color.ORANGE
        }

        shapeRenderer.color = accColor
        shapeRenderer.rect(0f, lineY, width * accPercent, lineThickness)

        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        // --- UI TEXT ---
        batch.projectionMatrix = uiCamera.combined
        batch.begin()

        val textY = height - 45f

        // Score
        font.data.setScale(3.0f)
        font.color = Color.WHITE
        font.draw(batch, "SCORE: ${scoreManager.currentScore}", 40f, textY)

        // Accuracy
        accuracyFont.data.setScale(2.5f)
        accuracyFont.color = accColor
        val accText = String.format("ACC: %.1f%%", scoreManager.accuracy)
        accuracyFont.draw(batch, accText, 600f, textY)

        // Combo
        if (scoreManager.combo > 1) {
            val pulse = 1f + (sin(currentTime * 10f) * 0.1f).toFloat()
            comboFont.data.setScale(4f * pulse)
            comboFont.color = Color.GOLD

            val text = "${scoreManager.combo}x"
            val textWidth = text.length * 40f
            comboFont.draw(batch, text, (width / 2f) - textWidth, height / 2f + 100f)
        }

        // Hit Judgement Text
        val timeSinceHit = currentTime - collisionSystem.lastHitTime
        if (timeSinceHit < 0.5f) {
            val alpha = 1f - (timeSinceHit / 0.5f)
            val yOffset = timeSinceHit * 100f
            val scale = 1f + (1f - alpha) * 0.5f

            hitFont.data.setScale(3f * scale)
            hitFont.color = when (collisionSystem.lastHitText) {
                "PERFECT" -> Color(0f, 1f, 1f, alpha)
                "GOOD" -> Color(0f, 1f, 0f, alpha)
                "OKAY" -> Color(1f, 0.8f, 0f, alpha)
                "MISS" -> Color(1f, 0f, 0f, alpha)
                else -> Color(1f, 1f, 1f, alpha)
            }

            val hitText = collisionSystem.lastHitText
            val hitWidth = hitText.length * 30f
            hitFont.draw(batch, hitText, (width / 2f) - hitWidth, (height / 2f) + yOffset)
        }

        batch.end()
    }

    fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        uiViewport.update(width, height, true)
    }

    fun dispose() {
        font.dispose()
        hitFont.dispose()
        comboFont.dispose()
        accuracyFont.dispose()
        milestoneFont.dispose()
        noteTexture.dispose() // Clean up the internally loaded texture
    }
}
