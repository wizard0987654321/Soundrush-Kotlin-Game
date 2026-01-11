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
import de.thm.soundrush.Main
import de.thm.soundrush.data.LevelConfiguration

class LevelSelectionScreen(private val game: Main) : Screen, GestureDetector.GestureListener {

    private val font = BitmapFont()
    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(1920f, 1080f, camera)

    private val levels = LevelConfiguration.levels

    // Texturen aus AssetManager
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
    private val cardAlpha = 0.6f

    // Swipe Detection
    private var isSwiping = false
    private var touchStartX = 0f
    private var touchStartY = 0f
    private val SWIPE_THRESHOLD = 30f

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
                    game.setScreen(MainMenuScreen(game))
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
                        if (level.unlocked) {
                            game.assets.menuMusic?.stop()
                            game.setScreen(GameScreen(game, level.id))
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
        renderDynamicBackground()

        viewport.apply()
        camera.update()
        game.batch.projectionMatrix = camera.combined

        targetScrollX = currentLevelIndex * itemWidth
        scrollX = MathUtils.lerp(scrollX, targetScrollX, 8f * delta)

        val centerX = camera.position.x
        val centerY = camera.position.y

        game.batch.begin()

        // Level Cards
        for (i in levels.indices) {
            val level = levels[i]
            val texture = levelTextures[level.id] ?: continue

            val relativePos = (centerX - (i * itemWidth - scrollX + centerX)) / itemWidth
            val distanceFromCenter = MathUtils.clamp(Math.abs(relativePos), 0f, 1f)
            val scale = MathUtils.lerp(activeScale, inactiveScale, distanceFromCenter)

            val drawW = cardWidth * scale
            val drawH = cardHeight * scale
            val x = centerX - (drawW / 2) + (i * itemWidth) - scrollX
            val y = centerY - (drawH / 2)

            level.bounds.set(x, y, cardWidth, cardHeight)

            game.batch.setColor(if (level.unlocked) Color.WHITE else Color.DARK_GRAY)
            game.batch.draw(texture, x, y, cardWidth, cardHeight)
            game.batch.setColor(Color.WHITE)

            // Card Text
            renderCardText(level, x, y)
        }

        // Title
        val titleTargetWidth = 800f
        val aspectRatio = titleTexture.height.toFloat() / titleTexture.width.toFloat()
        val titleTargetHeight = titleTargetWidth * aspectRatio
        val titleX = centerX - (titleTargetWidth / 2)
        val titleY = centerY + cardHeight / 2 + 50f

        game.batch.draw(titleTexture, titleX, titleY, titleTargetWidth, titleTargetHeight)

        // Page Indicator
        font.data.setScale(3f)
        font.color = Color.WHITE
        font.draw(game.batch, "${currentLevelIndex + 1} / ${levels.size}",
            centerX, centerY - cardHeight / 2 - 60f, 0f, Align.center, false)

        // Back Button
        val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
        viewport.unproject(touchPos)
        val isBackPressed = Gdx.input.isTouched && backButton.contains(touchPos.x, touchPos.y)
        val currentBackTex = if (isBackPressed) backPressedTexture else backTexture

        game.batch.draw(currentBackTex, backButton.x, backButton.y, backButton.width, backButton.height)

        game.batch.end()
    }

    private fun renderCardText(level: de.thm.soundrush.data.Level, x: Float, y: Float) {
        val textY = y + 40f
        val highscore = level.getHighscore()
        val rank = level.getRank()

        // Difficulty
        font.data.setScale(3.5f)
        font.color = getDifficultyColor(level.difficulty)
        font.draw(game.batch, level.difficulty, x + cardWidth - 30f, y + cardHeight - 30f, 0f, Align.right, false)

        // Name
        font.color = Color.WHITE
        font.draw(game.batch, level.name, x + 30f, textY + 60f)

        // Highscore
        font.data.setScale(2.5f)
        font.color = Color.CYAN
        font.draw(game.batch, if (highscore > 0) "Highscore: $highscore" else "Highscore: ---",
            x + 30f, textY - 40f)

        // Rank
        font.data.setScale(3f)
        font.color = if (rank != "-") getRankColor(rank) else Color.GRAY
        font.draw(game.batch, "Rank: $rank", x + 30f, textY - 100f)
    }

    private fun renderDynamicBackground() {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        game.batch.begin()
        levelTextures[levels[currentLevelIndex].id]?.let { tex ->
            game.batch.setColor(0.4f, 0.4f, 0.4f, 0.5f)
            game.batch.draw(tex, 0f, 0f, viewport.worldWidth, viewport.worldHeight)
            game.batch.setColor(Color.WHITE)
        }
        game.batch.end()
    }

    private fun getDifficultyColor(diff: String): Color = when (diff) {
        "Easy" -> Color.GREEN
        "Medium" -> Color.YELLOW
        "Hard" -> Color.ORANGE
        "Expert" -> Color.RED
        else -> Color.WHITE
    }

    private fun getRankColor(rank: String): Color = when (rank) {
        "S" -> Color.GOLD
        "A" -> Color(0.75f, 0.75f, 0.75f, 1f)
        "B" -> Color(0.8f, 0.5f, 0.2f, 1f)
        "C" -> Color.ORANGE
        "D" -> Color.RED
        else -> Color.GRAY
    }

    // GestureListener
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

    // NUR font disposen - Texturen gehören AssetManager!
    override fun dispose() {
        font.dispose()
    }
}
