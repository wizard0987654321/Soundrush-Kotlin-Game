package de.thm.soundrush.gameplay.render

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
import de.thm.soundrush.audio.AudioManager
import de.thm.soundrush.gameplay.effects.VfxManager
import de.thm.soundrush.gameplay.effects.ScreenShake
import de.thm.soundrush.gameplay.entities.Background
import de.thm.soundrush.gameplay.entities.Note
import de.thm.soundrush.gameplay.entities.Player
import de.thm.soundrush.gameplay.state.CountdownState
import de.thm.soundrush.gameplay.systems.CollisionSystem
import de.thm.soundrush.ui.overlays.CountdownOverlay
import de.thm.soundrush.ui.overlays.ComboMilestoneOverlay

import de.thm.soundrush.gameplay.systems.InputSystem
import de.thm.soundrush.gameplay.systems.LaneLayout
import de.thm.soundrush.gameplay.systems.LevelController
import de.thm.soundrush.gameplay.systems.ScoreManager
import de.thm.soundrush.gameplay.render.NoteRenderer
import de.thm.soundrush.util.Constants
import de.thm.soundrush.util.I18n
import de.thm.soundrush.app.PreferencesManager
import kotlin.math.roundToInt
import kotlin.math.sin

class GameplayRenderer(
    private val batch: SpriteBatch,
    private val shapeRenderer: ShapeRenderer,
    private val player: Player,
    private val background: Background,
    private val levelController: LevelController,
    private val laneLayout: LaneLayout,
    private val collisionSystem: CollisionSystem,
    private val vfxManager: VfxManager,
    private val inputSystem: InputSystem,
    private val screenShake: ScreenShake,
    private val countdownOverlay: CountdownOverlay,
    private val countdownState: CountdownState,
    private val scoreManager: ScoreManager,
    private val comboMilestoneOverlay: ComboMilestoneOverlay,
    private val audioManager: AudioManager,
    private val noteTexture: Texture,
    private val fontRegular: BitmapFont,
    private val fontBold: BitmapFont
) {
    val camera = OrthographicCamera()
    val viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)

    val uiCamera = OrthographicCamera()
    val uiViewport = ScreenViewport(uiCamera)

    private val baseCameraX: Float
    private val baseCameraY: Float

    private var lastSpotlightInstrument = ""
    private var spotlightBannerTime = -100f
    private var lastLaneHint: Int? = null
    private var laneSwitchBannerTime = -100f

    private var cachedScore = Int.MIN_VALUE
    private var cachedScoreText = "SCORE: 0"
    private var cachedAccTenth = Int.MIN_VALUE
    private var cachedAccText = "ACC: 100.0%"
    private var cachedSpotlightInstrument = ""
    private var cachedSpotlightText = ""
    private var cachedLanguageCode = ""
    private var cachedCombo = -1
    private var cachedComboText = ""
    private var nextUpcomingNote: Note? = null

    init {
        camera.position.set(Constants.WORLD_WIDTH / 2f, Constants.WORLD_HEIGHT / 2f, 0f)
        baseCameraX = camera.position.x
        baseCameraY = camera.position.y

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

        nextUpcomingNote = getNextUpcomingNote()

        batch.begin()
        background.render(batch, 0f, viewport.worldWidth, viewport.worldHeight)
        player.render(batch)

        // Render the Note Sprites
        for (note in levelController.activeNotes) {
            NoteRenderer.renderSprite(note, batch, noteTexture, currentTime, note === nextUpcomingNote)
        }
        batch.end()

        // === 2. SHAPES (Outlines & Effects) ===
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = camera.combined

        // Render Hit Zone Marker (vertical line)


        shapeRenderer.begin(ShapeRenderer.ShapeType.Line)
        renderHitZone()



        // Draw the approach ring (the shrinking circle) on top of the sprite
        for (note in levelController.activeNotes) {
            NoteRenderer.renderApproachRing(note, shapeRenderer, currentTime)
        }
        shapeRenderer.end()

        // Effects (particles etc)
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        vfxManager.render(shapeRenderer)
        shapeRenderer.end()

        Gdx.gl.glDisable(GL20.GL_BLEND)

        // === 3. UI ===
        renderUI(currentTime)

        // === 4. OVERLAYS (Milestone & Countdown) ===
        uiViewport.apply()
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        if (Constants.SHOW_COMBO) {
            comboMilestoneOverlay.render(shapeRenderer, batch, fontBold, uiViewport.worldWidth, uiViewport.worldHeight)
        }

        if (!countdownState.isFinished) {
            countdownOverlay.render(batch, shapeRenderer, uiViewport)
        }

        Gdx.gl.glDisable(GL20.GL_BLEND)
    }

    private fun renderHitZoneMarker(currentTime: Float) {
        // Bright white vertical line
        shapeRenderer.setColor(1f, 1f, 1f, 0.8f)
        shapeRenderer.rect(
            Constants.HIT_ZONE_X - 0.075f,  // Center the line
            0f,
            0.15f,  // Thickness
            Constants.WORLD_HEIGHT
        )

        // Pulsing cyan glow
        val pulse = 1f + (sin(currentTime * 5f) * 0.2f).toFloat()
        shapeRenderer.setColor(0.5f, 1f, 1f, 0.3f * pulse)
        shapeRenderer.rect(
            Constants.HIT_ZONE_X - (0.3f * pulse / 2f),  // Center the glow
            0f,
            0.3f * pulse,  // Thickness with pulse
            Constants.WORLD_HEIGHT
        )
    }

    private fun renderHitZone() {
        for (i in 0 until Constants.LANES) {
            val lane = laneLayout.getLane(i)
            val color = if (i == 1) Color.CYAN else Color.MAGENTA

            shapeRenderer.setColor(color.r, color.g, color.b, 0.3f)
            drawCircleOutline(Constants.HIT_ZONE_X, lane.centerY, Constants.noteSize, thickness = 7f)

            shapeRenderer.setColor(color.r, color.g, color.b, 0.5f)
            val radius = Constants.noteSize / 5f
            val gap = radius * 0.35f
            val crossHalf = (radius - gap).coerceAtLeast(0f)
            val crossThickness = radius * 0.12f
            // Crosshair "+" with gap to outer ring
            shapeRenderer.rectLine(
                Constants.HIT_ZONE_X - crossHalf,
                lane.centerY,
                Constants.HIT_ZONE_X + crossHalf,
                lane.centerY,
                crossThickness
            )
            shapeRenderer.rectLine(
                Constants.HIT_ZONE_X,
                lane.centerY - crossHalf,
                Constants.HIT_ZONE_X,
                lane.centerY + crossHalf,
                crossThickness
            )
        }
    }

    private fun drawCircleOutline(cx: Float, cy: Float, noteSize: Float, segments: Int = 48, thickness: Float = 6f) {
        val radius = noteSize / 5f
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
        val accColor = when {
            scoreManager.accuracy >= 95f -> Color.CYAN
            scoreManager.accuracy >= 85f -> Color.GREEN
            scoreManager.accuracy >= 70f -> Color.YELLOW
            else -> Color.ORANGE
        }

        // --- UI BACKGROUNDS ---
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = uiCamera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)

        // Header
        shapeRenderer.setColor(0f, 0f, 0f, 0.6f)
        shapeRenderer.rect(0f, height - headerHeight, width, headerHeight)

        if (Constants.SHOW_ACCURACY_BAR) {
            val lineThickness = 6f
            val lineY = height - headerHeight - lineThickness

            shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 0.8f)
            shapeRenderer.rect(0f, lineY, width, lineThickness)

            val accPercent = (scoreManager.accuracy / 100f).coerceIn(0f, 1f)
            shapeRenderer.setColor(accColor)
            shapeRenderer.rect(0f, lineY, width * accPercent, lineThickness)
        }

        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        // --- UI TEXT ---
        batch.projectionMatrix = uiCamera.combined
        batch.begin()

        val textY = height - 45f

        val currentLanguageCode = PreferencesManager.languageCode
        if (currentLanguageCode != cachedLanguageCode) {
            cachedLanguageCode = currentLanguageCode
            cachedScore = Int.MIN_VALUE
            cachedAccTenth = Int.MIN_VALUE
            cachedSpotlightInstrument = ""
        }

        // Score
        fontRegular.data.setScale(3.0f)
        fontRegular.setColor(Color.WHITE)
        if (scoreManager.currentScore != cachedScore) {
            cachedScore = scoreManager.currentScore
            cachedScoreText = I18n.t("hud.score", cachedScore)
        }
        fontRegular.draw(batch, cachedScoreText, 40f, textY)

        // Accuracy
        fontRegular.data.setScale(2.5f)
        fontRegular.setColor(accColor)
        val accTenth = (scoreManager.accuracy * 10f).roundToInt()
        if (accTenth != cachedAccTenth) {
            cachedAccTenth = accTenth
            val whole = accTenth / 10
            val frac = kotlin.math.abs(accTenth % 10)
            cachedAccText = I18n.t("hud.acc", "$whole.$frac%")
        }
        fontRegular.draw(batch, cachedAccText, 600f, textY)

        // Spotlight label in header
        val spotlightInstrument = audioManager.getCurrentInstrument()
        if (spotlightInstrument != cachedSpotlightInstrument) {
            cachedSpotlightInstrument = spotlightInstrument
            cachedSpotlightText = if (spotlightInstrument.isNotBlank()) {
                I18n.t("hud.spotlight", I18n.instrument(spotlightInstrument).uppercase())
            } else {
                ""
            }
        }
        if (cachedSpotlightText.isNotBlank()) {
            fontRegular.data.setScale(2.3f)
            fontRegular.setColor(Color.CYAN)
            fontRegular.draw(batch, cachedSpotlightText, width - 520f, textY)
        }

        // Combo
        if (Constants.SHOW_COMBO && scoreManager.combo > 1) {
            val pulse = 1f + (sin(currentTime * 10f) * 0.1f).toFloat()
            fontBold.data.setScale(4f * pulse)
            fontBold.setColor(Color.GOLD)

            if (scoreManager.combo != cachedCombo) {
                cachedCombo = scoreManager.combo
                cachedComboText = "${cachedCombo}x"
            }
            val textWidth = cachedComboText.length * 40f
            fontBold.draw(batch, cachedComboText, (width / 2f) - textWidth, height / 2f + 100f)
        }

        // Hit Judgement Text
        if (Constants.SHOW_HIT_TEXT) {
            val timeSinceHit = currentTime - collisionSystem.lastHitTime
            if (timeSinceHit < 0.5f) {
                val alpha = 1f - (timeSinceHit / 0.5f)
                val yOffset = timeSinceHit * 100f
                val scale = 1f + (1f - alpha) * 0.5f

                fontBold.data.setScale(3f * scale)
                when (collisionSystem.lastHitText) {
                    "PERFECT" -> fontBold.setColor(0f, 1f, 1f, alpha)
                    "GOOD" -> fontBold.setColor(0f, 1f, 0f, alpha)
                    "OKAY" -> fontBold.setColor(1f, 0.8f, 0f, alpha)
                    "MISS" -> fontBold.setColor(1f, 0f, 0f, alpha)
                    else -> fontBold.setColor(1f, 1f, 1f, alpha)
                }

                val hitText = when (collisionSystem.lastHitText) {
                    "PERFECT" -> I18n.t("hit.perfect")
                    "GOOD" -> I18n.t("hit.good")
                    "OKAY" -> I18n.t("hit.okay")
                    "MISS" -> I18n.t("hit.miss")
                    else -> collisionSystem.lastHitText
                }
                val hitWidth = hitText.length * 30f
                fontBold.draw(batch, hitText, (width / 2f) - hitWidth, (height / 2f) + yOffset)
            }
        }

        // Spotlight switch banner (disabled to avoid start lag)
        if (Constants.SHOW_SPOTLIGHT_BANNER) {
            val nowInstrument = audioManager.getCurrentInstrument()
            if (nowInstrument.isNotBlank() && nowInstrument != lastSpotlightInstrument) {
                lastSpotlightInstrument = nowInstrument
                spotlightBannerTime = currentTime
            }

            val spotlightElapsed = currentTime - spotlightBannerTime
            if (spotlightElapsed in 0f..1.0f) {
                val alpha = 1f - (spotlightElapsed / 1.0f)
                fontBold.data.setScale(3f)
                fontBold.setColor(1f, 1f, 1f, alpha)
                val bannerText = I18n.instrument(nowInstrument).uppercase()
                val textWidth = bannerText.length * 40f
                fontBold.draw(batch, bannerText, (width / 2f) - textWidth, (height / 2f) + 220f)
            }
        }

        // Lane switch banner based on upcoming notes
        val nextLane = getNextLaneHint(currentTime, nextUpcomingNote)
        if (nextLane != null && lastLaneHint != null && nextLane != lastLaneHint) {
            laneSwitchBannerTime = currentTime
        }
        if (nextLane != null) {
            lastLaneHint = nextLane
        }

        val laneElapsed = currentTime - laneSwitchBannerTime
        if (laneElapsed in 0f..0.8f && nextLane != null) {
            val alpha = 1f - (laneElapsed / 0.8f)
            fontBold.data.setScale(3f)
            fontBold.setColor(1f, 0.9f, 0.2f, alpha)
            val laneText = if (nextLane == 1) I18n.t("hud.switch_top") else I18n.t("hud.switch_bottom")
            val textWidth = laneText.length * 35f
            fontBold.draw(batch, laneText, (width / 2f) - textWidth, (height / 2f) + 170f)
        }

        batch.setColor(Color.WHITE)  // Reset color
        batch.end()
    }

    private fun getNextUpcomingNote(): Note? {
        var best: Note? = null
        var bestTime = Float.MAX_VALUE
        for (note in levelController.activeNotes) {
            if (note.isFinished) continue
            val t = note.targetTime
            if (t < bestTime) {
                bestTime = t
                best = note
            }
        }
        return best
    }

    private fun getNextLaneHint(currentTime: Float, nextNote: Note?): Int? {
        val note = nextNote ?: return null
        val timeDiff = note.targetTime - currentTime
        return if (timeDiff in 0f..1.5f) note.laneIndex else null
    }

    fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        uiViewport.update(width, height, true)
    }

    fun warmup() {
        camera.update()
        uiCamera.update()

        batch.projectionMatrix = uiCamera.combined
        batch.begin()
        fontBold.setColor(Color.WHITE)
        fontRegular.setColor(Color.WHITE)
        fontBold.data.setScale(1f)
        fontRegular.data.setScale(1f)
        val dummyText = "PERFECT GOOD OKAY MISS TOO EARLY SCORE ACC % 0123456789 x"
        fontBold.draw(batch, dummyText, -200f, -200f)
        fontRegular.draw(batch, dummyText, -200f, -240f)
        batch.draw(noteTexture, -200f, -260f)
        // Warmup localized strings with formatting to avoid first-hit stutter
        I18n.t("hud.score", 0)
        I18n.t("hud.acc", "100.0%")
        I18n.t("hit.perfect")
        I18n.t("hit.good")
        I18n.t("hit.okay")
        I18n.t("hit.miss")
        player.warmup(batch)
        batch.end()

        shapeRenderer.projectionMatrix = camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        shapeRenderer.setColor(Color.CYAN)
        shapeRenderer.rect(-10f, -10f, 1f, 1f)
        shapeRenderer.setColor(Color.MAGENTA)
        shapeRenderer.rect(-12f, -10f, 1f, 1f)
        shapeRenderer.setColor(Color.GOLD)
        shapeRenderer.rect(-14f, -10f, 1f, 1f)
        shapeRenderer.end()

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line)
        shapeRenderer.rectLine(-12f, -12f, -10f, -10f, 1f)
        shapeRenderer.circle(-10f, -10f, 1f)
        shapeRenderer.end()
    }

    fun dispose() {
        // Texture is owned by AssetManager
    }
}
