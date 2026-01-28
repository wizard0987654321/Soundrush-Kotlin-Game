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
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import de.thm.soundrush.app.Main
import de.thm.soundrush.data.LevelCatalog
import de.thm.soundrush.data.LevelProgressRepository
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
        applySavedSelection()
        game.assets.menuMusic?.let {
            if (!it.isPlaying) it.play()
        }

        val multiplexer = InputMultiplexer()
        multiplexer.addProcessor(GestureDetector(this))

        multiplexer.addProcessor(object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                touchStartX = screenX.toFloat()
                touchStartY = screenY.toFloat()
                isSwiping = false

                val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
                viewport.unproject(touchPos)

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

                if (deltaX > SWIPE_THRESHOLD || deltaY > SWIPE_THRESHOLD) {
                    isSwiping = true
                }
                return false
            }

            override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                if (!isSwiping) {
                    val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
                    viewport.unproject(touchPos)

                    val centerX = camera.position.x
                    val centerY = camera.position.y
                    val currentCardBounds = Rectangle(
                        centerX - cardWidth / 2,
                        centerY - cardHeight / 2,
                        cardWidth,
                        cardHeight
                    )

                    if (currentCardBounds.contains(touchPos.x, touchPos.y)) {
                        val level = levels[currentLevelIndex]
                        if (LevelProgressRepository.isUnlocked(level.id)) {
                            game.assets.playClick()
                            lastSelectedLevelId = level.id
                            game.setScreen(FadeTransitionScreen(game, this@LevelSelectionScreen, LevelOptionsScreen(game, level.id)))
                        } else {
                            Gdx.app.log("LevelSelection", "Level ${I18n.t(level.nameKey)} ist gesperrt!")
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
        applyCamera()
        updateScroll(delta)
    }

    private fun applyCamera() {
        viewport.apply()
        camera.update()
        game.batch.projectionMatrix = camera.combined
    }

    private fun updateScroll(delta: Float) {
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
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
    }

    private fun renderBackground() {
        game.batch.begin()
        levelTextures[levels[currentLevelIndex].id]?.let { tex ->
            game.batch.setColor(0.4f, 0.4f, 0.4f, 0.5f)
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

            game.batch.setColor(if (LevelProgressRepository.isUnlocked(level.id)) Color.WHITE else Color.DARK_GRAY)
            game.batch.draw(texture, x, y, drawW, drawH)
            game.batch.setColor(Color.WHITE)

            renderCardText(level, x, y, drawW, drawH)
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
        fontRegular.color = Color.WHITE
        fontRegular.draw(
            game.batch,
            "${currentLevelIndex + 1} / ${levels.size}",
            centerX,
            centerY - cardHeight / 2 - 60f,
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

    private fun getTouchWorldPos(): Vector3 {
        val v = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
        viewport.unproject(v)
        return v
    }

    private fun endFrame() {
        game.batch.setColor(Color.WHITE)
    }

    private fun drawTopRight(font: BitmapFont, text: String, x: Float, y: Float, w: Float, h: Float, pad: Float) {
        glyph.setText(font, text)
        font.draw(game.batch, glyph, x + w - pad - glyph.width, y + h - pad)
    }

    private fun drawTopLeft(font: BitmapFont, text: String, x: Float, y: Float, w: Float, h: Float, pad: Float) {
        glyph.setText(font, text)
        font.draw(game.batch, glyph, x + pad, y + h - pad)
    }

    private fun drawBottomLeft(font: BitmapFont, text: String, x: Float, y: Float, pad: Float, baseline: Float) {
        glyph.setText(font, text)
        font.draw(game.batch, glyph, x + pad, y + pad + baseline)
    }

    private fun renderCardText(level: de.thm.soundrush.data.Level, x: Float, y: Float, w: Float, h: Float) {
        val pad = 60f

        // 1. DIFFICULTY (Oben Rechts)
        fontBold.data.setScale(3.5f)
        fontBold.color = getDifficultyColor(level.difficultyKey)
        drawTopRight(fontBold, I18n.t(level.difficultyKey).uppercase(), x, y, w, h, pad)

        // 2. MEDAILLE (Oben Links)
        val medals = LevelProgressRepository.getMedals(level.id)
        if (medals > 0) {
            fontBold.data.setScale(3.5f)
            fontBold.color = getMedalColor(medals)
            drawTopLeft(fontBold, getLevelMedalName(medals), x, y, w, h, pad)
        }

        // --- 3. LEVEL NAME (GOLD & GROSS) ---
        fontBold.data.setScale(5.5f)
        fontBold.color = Color.GOLD
        // Baseline auf 250 angehoben, um massig Platz nach unten zu schaffen
        drawBottomLeft(fontBold, I18n.t(level.nameKey), x, y, pad, baseline = 250f)

        // --- STATS BLOCK (Farbschema: Soft-Blue / Cyan) ---
        // Skala etwas kleiner (2.8f statt 3f), damit es edler wirkt
        fontRegular.data.setScale(2.8f)

        // 4. LOCK-STATUS oder HIGHSCORE
        if (!LevelProgressRepository.isUnlocked(level.id)) {
            fontRegular.color = Color.FIREBRICK
            val threshold = LevelProgressRepository.getRequiredThreshold(level.id)
            val total = LevelProgressRepository.getTotalMedals()
            drawBottomLeft(fontRegular, I18n.t("level.locked", total, threshold), x, y, pad, baseline = 180f)
        } else {
            fontRegular.color = Color.WHITE
            val hs = LevelProgressRepository.getHighscore(level.id)
            val hsText = if (hs > 0) hs.toString() else "---"
            drawBottomLeft(fontRegular, I18n.t("level.highscore", hsText), x, y, pad, baseline = 180f)
        }

        // 5. ACCURACY (In sanftem Cyan/Hellblau)
        val acc = LevelProgressRepository.getAccuracy(level.id)
        fontRegular.color = Color(0.4f, 0.8f, 1f, 1f) // Schoenes Soft-Cyan
        drawBottomLeft(fontRegular, I18n.t("level.accuracy", String.format("%.1f%%", acc)), x, y, pad, baseline = 120f)

        // 6. RANK (In einem etwas tieferen Blau)
        val r = LevelProgressRepository.getRank(level.id)
        fontRegular.color = Color(0.3f, 0.6f, 0.9f, 1f) // Steel Blue
        drawBottomLeft(fontRegular, I18n.t("level.rank", r), x, y, pad, baseline = 60f)

        // Reset
        fontRegular.color = Color.WHITE
        fontBold.color = Color.WHITE
    }
    private fun getLevelMedalName(medals: Int): String = when (medals) {
        4 -> I18n.t("medal.platin")
        3 -> I18n.t("medal.gold")
        2 -> I18n.t("medal.silver")
        1 -> I18n.t("medal.bronze")
        else -> ""
    }

    private fun getMedalColor(medals: Int): Color = when (medals) {
        4 -> Color(0.7f, 0.9f, 1f, 1f)
        3 -> Color.GOLD
        2 -> Color(0.75f, 0.75f, 0.75f, 1f)
        1 -> Color(0.8f, 0.5f, 0.2f, 1f)
        else -> Color.GRAY
    }

    private fun getDifficultyColor(diffKey: String): Color = when (diffKey.lowercase()) {
        "level.difficulty.easy" -> Color.GREEN
        "level.difficulty.medium" -> Color.YELLOW
        "level.difficulty.hard" -> Color.ORANGE
        "level.difficulty.expert" -> Color.RED
        else -> Color.WHITE
    }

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
    }
}
