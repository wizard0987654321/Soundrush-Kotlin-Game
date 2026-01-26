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


class LevelSelectionScreen(private val game: Main) : Screen, GestureDetector.GestureListener {

    private val font = BitmapFont()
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
        font.region.texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        font.data.setScale(3f)
    }

    override fun show() {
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
                            game.setScreen(FadeTransitionScreen(game, this@LevelSelectionScreen, LevelOptionsScreen(game, level.id)))
                        } else {
                            Gdx.app.log("LevelSelection", "Level ${level.name} ist gesperrt! Benötigt ${LevelProgressRepository.getMedalsNeeded(level.id)} Medallien.")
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
        font.data.setScale(3f)
        font.color = Color.WHITE
        font.draw(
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

    private fun drawTopRight(text: String, x: Float, y: Float, w: Float, h: Float, pad: Float) {
        glyph.setText(font, text)
        font.draw(game.batch, glyph, x + w - pad - glyph.width, y + h - pad)
    }

    private fun drawTopLeft(text: String, x: Float, y: Float, w: Float, h: Float, pad: Float) {
        glyph.setText(font, text)
        font.draw(game.batch, glyph, x + pad, y + h - pad)
    }

    private fun drawBottomLeft(text: String, x: Float, y: Float, pad: Float, baseline: Float) {
        glyph.setText(font, text)
        font.draw(game.batch, glyph, x + pad, y + pad + baseline)
    }

    private fun renderCardText(level: de.thm.soundrush.data.Level, x: Float, y: Float, w: Float, h: Float) {
        val pad = 60f

        // Difficulty oben rechts
        font.data.setScale(4f)
        font.color = getDifficultyColor(level.difficulty)
        drawTopRight(level.difficulty, x, y, w, h, pad)

        // Medallien oben links - MIT TEXT!
        val medals = LevelProgressRepository.getMedals(level.id)
        if (medals > 0) {
            font.data.setScale(3.5f)
            val medalText = when (medals) {
                4 -> "PLATIN"
                3 -> "GOLD"
                2 -> "SILBER"
                1 -> "BRONZE"
                else -> ""
            }
            font.color = getMedalColor(medals)
            drawTopLeft(medalText, x, y, w, h, pad)
        }

        // Titel unten links
        font.data.setScale(4f)
        font.color = Color.WHITE
        drawBottomLeft(level.name, x, y, pad, baseline = 180f)

        // Lock-Status wenn nicht freigeschaltet
        if (!LevelProgressRepository.isUnlocked(level.id)) {
            font.data.setScale(3f)
            font.color = Color.RED
            val needed = LevelProgressRepository.getMedalsNeeded(level.id)
            val totalMedals = LevelProgressRepository.getTotalMedals()
            drawBottomLeft("LOCKED: $totalMedals/$needed Medallien", x, y, pad, baseline = 130f)
        } else {
            // Highscore anzeigen
            font.data.setScale(3f)
            font.color = Color.CYAN
            val hs = LevelProgressRepository.getHighscore(level.id)
            drawBottomLeft(if (hs > 0) "Highscore: $hs" else "Highscore: ---", x, y, pad, baseline = 130f)
        }

        // Accuracy
        font.data.setScale(3f)
        val acc = LevelProgressRepository.getAccuracy(level.id)
        font.color = if (acc > 0) getAccuracyColor(acc) else Color.GRAY
        drawBottomLeft(if (acc > 0) "Accuracy: ${String.format("%.1f%%", acc)}" else "Accuracy: ---", x, y, pad, baseline = 80f)

        // Rank
        font.data.setScale(3f)
        val r = LevelProgressRepository.getRank(level.id)
        font.color = if (r != "-") getRankColor(r) else Color.GRAY
        drawBottomLeft("Rank: $r", x, y, pad, baseline = 30f)

        font.color = Color.WHITE
    }

    private fun getMedalColor(medals: Int): Color = when (medals) {
        4 -> Color(0.7f, 0.9f, 1f, 1f)  // Hellblau (Platin)
        3 -> Color.GOLD
        2 -> Color(0.75f, 0.75f, 0.75f, 1f)  // Silber
        1 -> Color(0.8f, 0.5f, 0.2f, 1f)  // Bronze
        else -> Color.GRAY
    }

    private fun getAccuracyColor(acc: Float): Color = when {
        acc >= 95f -> Color.GOLD
        acc >= 85f -> Color.GREEN
        acc >= 75f -> Color.YELLOW
        acc >= 65f -> Color.ORANGE
        else -> Color.RED
    }

    private fun getDifficultyColor(diff: String): Color = when (diff) {
        "Easy" -> Color.GREEN
        "Medium" -> Color.YELLOW
        "Hard" -> Color.ORANGE
        "Expert" -> Color.RED
        else -> Color.WHITE
    }

    private fun getRankColor(rank: String): Color = when (rank) {
        "S+", "S" -> Color.GOLD
        "A" -> Color(0.75f, 0.75f, 0.75f, 1f)
        "B" -> Color(0.8f, 0.5f, 0.2f, 1f)
        "C" -> Color.ORANGE
        "D" -> Color.RED
        else -> Color.GRAY
    }

    override fun fling(velocityX: Float, velocityY: Float, button: Int): Boolean {
        isSwiping = true
        if (velocityX < -1000 && currentLevelIndex < levels.size - 1) currentLevelIndex++
        if (velocityX > 1000 && currentLevelIndex > 0) currentLevelIndex--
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
        font.dispose()
    }
}
