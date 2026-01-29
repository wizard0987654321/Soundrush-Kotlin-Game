package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.input.GestureDetector
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import de.thm.soundrush.app.Main
import de.thm.soundrush.data.LevelCatalog
import de.thm.soundrush.data.LevelProgressRepository
import de.thm.soundrush.ui.SkinBundle
import de.thm.soundrush.ui.SkinFactory
import de.thm.soundrush.util.I18n

class LevelSelectionScreen(private val game: Main) : Screen, GestureDetector.GestureListener {
    companion object {
        var lastSelectedLevelId: Int? = null
    }

    private val fontRegular: BitmapFont
    private val fontBold: BitmapFont
    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(1920f, 1080f, camera)

    private val levels = LevelCatalog.levels

    private val levelTextures get() = game.assets.levelCardTextures
    private val titleTexture: Texture get() = game.assets.levelSelectTitleTexture
    private val backTexture: Texture get() = game.assets.getButton("back")
    private val backPressedTexture: Texture get() = game.assets.getButton("back_pressed")

    // Medaillen-Texturen
    private var bronzeMedalTexture: Texture? = null
    private var silverMedalTexture: Texture? = null
    private var goldMedalTexture: Texture? = null
    private var diamondMedalTexture: Texture? = null

    // UI Ressourcen (Skin)
    private lateinit var skinBundle: SkinBundle
    private lateinit var skin: Skin

    // Drawables
    private lateinit var overlayDrawable: Drawable
    private lateinit var borderDrawable: Drawable
    private lateinit var barBg: Drawable
    private lateinit var barFillScore: Drawable
    private lateinit var barFillAcc: Drawable
    private lateinit var whitePixel: Drawable

    private val backButton = Rectangle(50f, 900f, 150f, 140f)

    private val cardWidth = 1000f
    private val cardHeight = 560f
    private val cardSpacing = 50f
    private val itemWidth = cardWidth + cardSpacing

    private var currentLevelIndex = 0
    private var scrollX = 0f
    private var targetScrollX = 0f

    private val activeScale = 1.15f
    private val inactiveScale = 0.85f

    private var isSwiping = false
    private var touchStartX = 0f
    private var touchStartY = 0f
    private val SWIPE_THRESHOLD = 30f

    private val glyph = com.badlogic.gdx.graphics.g2d.GlyphLayout()

    init {
        fontRegular = game.assets.getFont("fonts/Orbitron-Regular.ttf", 14)
        fontBold = game.assets.getFont("fonts/Orbitron-Bold.ttf", 14)
    }

    override fun show() {
        skinBundle = SkinFactory.createLevelCardSkin()
        skin = skinBundle.skin

        overlayDrawable = skin.getDrawable("card_overlay")
        borderDrawable = skin.getDrawable("card_border")
        barBg = skin.getDrawable("bar_bg")
        barFillScore = skin.getDrawable("bar_fill_score")
        barFillAcc = skin.getDrawable("bar_fill_acc")
        whitePixel = skin.getDrawable("pixel")

        loadMedalTextures()
        applySavedSelection()

        game.assets.menuMusic?.let {
            if (!it.isPlaying) it.play()
        }

        setupInput()
    }

    private fun loadMedalTextures() {
        try {
            bronzeMedalTexture = Texture(Gdx.files.internal("images/medals/medalBronze.png"))
            silverMedalTexture = Texture(Gdx.files.internal("images/medals/medalSilver.png"))
            goldMedalTexture = Texture(Gdx.files.internal("images/medals/medalGold.png"))

            // Versuche Diamant zu laden
            try {
                diamondMedalTexture = Texture(Gdx.files.internal("images/medals/medalDiamond.png"))
            } catch (e: Exception) {
                Gdx.app.log("LevelSelectionScreen", "Diamond medal not found, using gold as fallback")
                diamondMedalTexture = goldMedalTexture
            }

            Gdx.app.log("LevelSelectionScreen", "Medal textures loaded - Bronze: ${bronzeMedalTexture != null}, Silver: ${silverMedalTexture != null}, Gold: ${goldMedalTexture != null}, Diamond: ${diamondMedalTexture != null}")
        } catch (e: Exception) {
            Gdx.app.error("LevelSelectionScreen", "Failed to load medal textures: ${e.message}", e)
        }
    }

    private fun setupInput() {
        val multiplexer = InputMultiplexer()
        multiplexer.addProcessor(GestureDetector(this))
        multiplexer.addProcessor(object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                touchStartX = screenX.toFloat()
                touchStartY = screenY.toFloat()
                isSwiping = false

                val touchPos = getTouchWorldPos(screenX, screenY)
                if (backButton.contains(touchPos.x, touchPos.y)) {
                    game.assets.playClick()
                    lastSelectedLevelId = levels[currentLevelIndex].id
                    game.setScreen(FadeTransitionScreen(game, this@LevelSelectionScreen, MainMenuScreen(game)))
                    return true
                }
                return false
            }

            override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
                val deltaX = Math.abs(screenX - touchStartX)
                val deltaY = Math.abs(screenY - touchStartY)
                if (deltaX > SWIPE_THRESHOLD || deltaY > SWIPE_THRESHOLD) isSwiping = true
                return false
            }

            override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                if (!isSwiping) {
                    val touchPos = getTouchWorldPos(screenX, screenY)
                    val centerX = camera.position.x
                    val centerY = camera.position.y
                    val currentCardBounds = Rectangle(centerX - cardWidth / 2, centerY - cardHeight / 2, cardWidth, cardHeight)

                    if (currentCardBounds.contains(touchPos.x, touchPos.y)) {
                        val level = levels[currentLevelIndex]
                        if (LevelProgressRepository.isUnlocked(level.id)) {
                            game.assets.playClick()
                            lastSelectedLevelId = level.id
                            game.setScreen(FadeTransitionScreen(game, this@LevelSelectionScreen, LevelOptionsScreen(game, level.id)))
                        } else {
                            Gdx.app.log("LevelSelection", "Level Locked!")
                        }
                        return true
                    }
                }
                isSwiping = false
                return false
            }
        })
        Gdx.input.inputProcessor = multiplexer
    }

    private fun getTouchWorldPos(x: Int = Gdx.input.x, y: Int = Gdx.input.y): Vector3 {
        val v = Vector3(x.toFloat(), y.toFloat(), 0f)
        viewport.unproject(v)
        return v
    }

    override fun hide() {
        Gdx.input.inputProcessor = null
    }

    override fun render(delta: Float) {
        update(delta)
        beginFrame()
        renderBackground()
        renderUi()
        endFrame()
    }

    private fun update(delta: Float) {
        viewport.apply()
        camera.update()
        game.batch.projectionMatrix = camera.combined
        targetScrollX = currentLevelIndex * itemWidth
        scrollX = MathUtils.lerp(scrollX, targetScrollX, 8f * delta)
    }

    private fun applySavedSelection() {
        val savedId = lastSelectedLevelId ?: return
        val idx = levels.indexOfFirst { it.id == savedId }
        if (idx >= 0) {
            currentLevelIndex = idx
            scrollX = currentLevelIndex * itemWidth
            targetScrollX = scrollX
        }
    }

    private fun beginFrame() {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
    }

    private fun renderBackground() {
        game.batch.begin()
        levelTextures[levels[currentLevelIndex].id]?.let { tex ->
            game.batch.setColor(0.3f, 0.3f, 0.3f, 0.4f)
            game.batch.draw(tex, 0f, 0f, viewport.worldWidth, viewport.worldHeight)
            game.batch.setColor(Color.WHITE)
        }
        game.batch.end()
    }

    private fun renderUi() {
        val centerX = camera.position.x
        val centerY = camera.position.y

        game.batch.begin()
        renderCards(centerX, centerY)
        renderTitle(centerX, centerY)
        renderPager(centerX, centerY)
        renderBackButton()
        game.batch.end()
    }

    private fun renderCards(centerX: Float, centerY: Float) {
        for (i in levels.indices) {
            val level = levels[i]
            val texture = levelTextures[level.id] ?: continue

            val distanceFromCenter = calcDistanceFromCenter(i, centerX)
            val scale = MathUtils.lerp(activeScale, inactiveScale, distanceFromCenter)

            val drawW = cardWidth * scale
            val drawH = cardHeight * scale
            val x = centerX - (drawW / 2) + (i * itemWidth) - scrollX
            val y = centerY - (drawH / 2)

            level.bounds.set(x, y, drawW, drawH)

            renderLevelCard(level, texture, x, y, drawW, drawH, LevelProgressRepository.isUnlocked(level.id))
        }
    }

    private fun renderLevelCard(
        level: de.thm.soundrush.data.Level,
        bgTex: Texture,
        x: Float, y: Float, w: Float, h: Float,
        unlocked: Boolean
    ) {
        val batch = game.batch
        val diffColor = getDifficultyColor(level.difficultyKey)
        val borderThickness = 6f

        // 1) Rahmen
        batch.setColor(diffColor)
        borderDrawable.draw(batch, x, y, w, h)

        // 2) Bild (Inset)
        val innerX = x + borderThickness
        val innerY = y + borderThickness
        val innerW = w - borderThickness * 2
        val innerH = h - borderThickness * 2

        batch.setColor(if (unlocked) Color.WHITE else Color.DARK_GRAY)
        batch.draw(bgTex, innerX, innerY, innerW, innerH)
        batch.setColor(Color.WHITE)

        // 3) Overlay NUR wenn locked
        if (!unlocked) {
            batch.setColor(0f, 0f, 0f, 0.7f)
            overlayDrawable.draw(batch, x, y, w, h)
            batch.setColor(Color.WHITE)
        }

        // --- Layout-Bereiche ---
        val leftAreaW = w * 0.28f
        val padding = 30f

        // --- Links: Medaille als Bild ---
        val medals = LevelProgressRepository.getMedals(level.id)
        val medalTexture = when (medals) {
            4 -> diamondMedalTexture
            3 -> goldMedalTexture
            2 -> silverMedalTexture
            1 -> bronzeMedalTexture
            else -> null
        }

        if (medalTexture != null) {
            val medalSize = 125f
            val medalX = x + (leftAreaW - medalSize) / 2.4f
            val medalY = y + (h - medalSize) / 1.15f
            batch.setColor(Color.WHITE)
            batch.draw(medalTexture, medalX, medalY, medalSize, medalSize)
        } else {
            // Keine Medaille
            fontBold.data.setScale(4f)
            fontBold.color = Color.GRAY
            glyph.setText(fontBold, "-")
            fontBold.draw(batch, glyph, x + (leftAreaW - glyph.width) / 2f, y + (h + glyph.height) / 2f)
        }

        // --- Header: Title mittig + Difficulty rechts ---
        fontBold.data.setScale(3.5f)
        fontBold.color = Color.GOLD
        val titleText = I18n.t(level.nameKey)
        glyph.setText(fontBold, titleText)

        val titleY = y + h - padding - 20f
        val titleX = x + (w - glyph.width) / 2f
        fontBold.draw(batch, glyph, titleX, titleY)

        fontBold.data.setScale(2.2f)
        fontBold.color = diffColor
        val diffText = I18n.t(level.difficultyKey).uppercase()
        glyph.setText(fontBold, diffText)
        fontBold.draw(batch, glyph, x + w - padding - glyph.width - 10f, titleY)

        // --- Bottom Right: HIGHSCORE oben, ACCURACY darunter ---
        val rightAreaX = x + leftAreaW
        val rightPad = padding
        val baseX = rightAreaX + rightPad

        val bottom = y + 70f
        val lineGap = 42f

        val highScore = LevelProgressRepository.getHighscore(level.id)
        val accuracy = LevelProgressRepository.getAccuracy(level.id)

        // Highscore
        fontBold.data.setScale(2.6f)
        fontBold.color = Color.WHITE
        val hsText = "HIGHSCORE: ${formatScore(highScore)}"
        glyph.setText(fontBold, hsText)
        val hsY = bottom + lineGap
        fontBold.draw(batch, glyph, baseX, hsY)

        // Accuracy
        fontRegular.data.setScale(2.0f)
        fontRegular.color = Color.WHITE
        val accText = "ACCURACY: ${String.format("%.1f%%", accuracy)}"
        glyph.setText(fontRegular, accText)
        val accY = bottom
        fontRegular.draw(batch, glyph, baseX, accY)

        // Lock Text (zentriert)
        if (!unlocked) {
            fontBold.data.setScale(4f)
            fontBold.color = Color.RED
            glyph.setText(fontBold, "LOCKED")
            fontBold.draw(batch, glyph, x + (w - glyph.width) / 2f, y + (h + glyph.height) / 2f)
        }

        // Reset
        fontBold.color = Color.WHITE
        fontRegular.color = Color.WHITE
    }

    private fun formatScore(v: Int): String {
        return when {
            v >= 1_000_000 -> String.format("%.2fM", v / 1_000_000f)
            v >= 1_000 -> String.format("%.1fk", v / 1_000f)
            else -> v.toString()
        }
    }

    private fun calcDistanceFromCenter(i: Int, centerX: Float): Float {
        val rel = (centerX - (i * itemWidth - scrollX + centerX)) / itemWidth
        return MathUtils.clamp(Math.abs(rel), 0f, 1f)
    }

    private fun renderTitle(centerX: Float, centerY: Float) {
        val titleTargetWidth = 800f
        val aspect = titleTexture.height.toFloat() / titleTexture.width.toFloat()
        val titleTargetHeight = titleTargetWidth * aspect
        val paddingTop = 60f
        val titleX = camera.position.x - titleTargetWidth / 2
        val titleY = viewport.worldHeight - titleTargetHeight - paddingTop

        game.batch.draw(titleTexture, titleX, titleY, titleTargetWidth, titleTargetHeight)
    }

    private fun renderPager(centerX: Float, centerY: Float) {
        fontRegular.data.setScale(3f)
        fontRegular.color = Color.CYAN
        fontRegular.draw(
            game.batch,
            "${currentLevelIndex + 1} / ${levels.size}",
            centerX,
            centerY - cardHeight / 2 - 80f,
            0f,
            Align.center,
            false
        )
    }

    private fun renderBackButton() {
        val touchPos = getTouchWorldPos()
        val isBackPressed = Gdx.input.isTouched && backButton.contains(touchPos.x, touchPos.y)
        val tex = if (isBackPressed) backPressedTexture else backTexture
        game.batch.draw(tex, backButton.x, backButton.y, backButton.width, backButton.height)
    }

    private fun endFrame() {
        game.batch.setColor(Color.WHITE)
    }

    private fun getDifficultyColor(diffKey: String): Color = when (diffKey.lowercase()) {
        "level.difficulty.easy" -> Color.GREEN
        "level.difficulty.medium" -> Color.YELLOW
        "level.difficulty.hard" -> Color(1f, 0.5f, 0f, 1f)
        "level.difficulty.expert" -> Color.RED
        else -> Color.WHITE
    }

    // Input Handling
    override fun fling(velocityX: Float, velocityY: Float, button: Int): Boolean {
        isSwiping = true
        if (velocityX < -1000 && currentLevelIndex < levels.size - 1) {
            currentLevelIndex++
            lastSelectedLevelId = levels[currentLevelIndex].id
        }
        if (velocityX > 1000 && currentLevelIndex > 0) {
            currentLevelIndex--
            lastSelectedLevelId = levels[currentLevelIndex].id
        }
        return true
    }

    // Unused Gestures
    override fun touchDown(x: Float, y: Float, pointer: Int, button: Int) = false
    override fun tap(x: Float, y: Float, count: Int, button: Int) = false
    override fun longPress(x: Float, y: Float) = false
    override fun pan(x: Float, y: Float, deltaX: Float, deltaY: Float) = false
    override fun panStop(x: Float, y: Float, pointer: Int, button: Int) = false
    override fun zoom(initialDistance: Float, distance: Float) = false
    override fun pinch(p1: Vector2?, p2: Vector2?, p3: Vector2?, p4: Vector2?) = false
    override fun pinchStop() {}

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}
    override fun dispose() {
        if (this::skinBundle.isInitialized) {
            skinBundle.dispose()
        }

        bronzeMedalTexture?.dispose()
        silverMedalTexture?.dispose()
        goldMedalTexture?.dispose()
        if (diamondMedalTexture != null && diamondMedalTexture != goldMedalTexture) {
            diamondMedalTexture?.dispose()
        }
    }
}
