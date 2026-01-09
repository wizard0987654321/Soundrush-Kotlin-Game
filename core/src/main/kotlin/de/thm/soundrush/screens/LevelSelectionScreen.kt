package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Pixmap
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
    private val viewport: ExtendViewport

    private val MIN_WORLD_WIDTH = 1920f
    private val MIN_WORLD_HEIGHT = 1080f

    private val levels = LevelConfiguration.levels
    private val levelTextures = mutableMapOf<Int, Texture>()

    private lateinit var titleTexture: Texture

    private lateinit var backTexture: Texture
    private lateinit var backPressedTexture: Texture

    private val backButton = Rectangle(50f, 900f, 150f, 140f)

    private val cardWidth = 1000f
    private val cardHeight = 560f
    private val cardSpacing = 50f
    private val itemWidth = cardWidth + cardSpacing

    private var currentLevelIndex = 0
    private var scrollX = 0f
    private var targetScrollX = 0f

    init {
        viewport = ExtendViewport(MIN_WORLD_WIDTH, MIN_WORLD_HEIGHT, camera)

        font.region.texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        // Default scale fallback
        font.data.setScale(3f)

        try {
            titleTexture = Texture(Gdx.files.internal("images/LevelAuswahl.png"))
        } catch (e: Exception) {
            Gdx.app.error("LevelSelection", "Title image not found!", e)
            titleTexture = Texture(Gdx.files.internal("images/title.png"))
        }

        try {
            backTexture = Texture(Gdx.files.internal("images/buttons/btn_back.png"))
            backPressedTexture = Texture(Gdx.files.internal("images/buttons/btn_back_pressed.png"))
        } catch (e: Exception) {
            Gdx.app.error("LevelSelection", "Back button images not found!", e)
            backTexture = Texture(Gdx.files.internal("images/buttons/btn_play.png"))
            backPressedTexture = backTexture
        }

        // --- NEW: Load textures and make them ROUND ---
        for (level in levels) {
            try {
                // 1. Load the original square image
                val originalTexture = Texture(Gdx.files.internal(level.cardBackgroundPath))

                // 2. Cut the corners (Radius: 60px)
                val roundedTexture = createRoundedTexture(originalTexture, 60)

                // 3. Save the rounded one and dispose the square one to save memory
                levelTextures[level.id] = roundedTexture
                originalTexture.dispose()

            } catch (e: Exception) {
                Gdx.app.error("LevelSelect", "Image missing: ${level.cardBackgroundPath}")
                levelTextures[level.id] = Texture(Gdx.files.internal("images/backgrounds/test_forest_background.png"))
            }
        }
        // ----------------------------------------------
    }

    override fun show() {
        if (game.menuMusic?.isPlaying == false) {
            game.menuMusic?.play()
        }

        val multiplexer = InputMultiplexer()
        multiplexer.addProcessor(GestureDetector(this))

        multiplexer.addProcessor(object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
                viewport.unproject(touchPos)

                if (backButton.contains(touchPos.x, touchPos.y)) {
                    game.setScreen(MainMenuScreen(game))
                    return true
                }

                val centerX = camera.position.x
                val centerY = camera.position.y
                val currentCardBounds = Rectangle(centerX - cardWidth/2, centerY - cardHeight/2, cardWidth, cardHeight)

                if (currentCardBounds.contains(touchPos.x, touchPos.y)) {
                    val level = levels[currentLevelIndex]
                    if (level.unlocked) {
                        game.menuMusic?.stop()
                        game.setScreen(GameScreen(game, level.id))
                    }
                    return true
                }
                return false
            }
        })
        Gdx.input.inputProcessor = multiplexer
    }

    override fun hide() {
        Gdx.input.inputProcessor = null
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.1f, 0.05f, 0.2f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        viewport.apply()
        camera.update()
        game.batch.projectionMatrix = camera.combined

        targetScrollX = currentLevelIndex * itemWidth
        scrollX = MathUtils.lerp(scrollX, targetScrollX, 10f * delta)

        val centerX = camera.position.x
        val centerY = camera.position.y

        game.batch.begin()

        for (i in levels.indices) {
            val level = levels[i]
            val texture = levelTextures[level.id]!!

            val x = centerX - (cardWidth / 2) + (i * itemWidth) - scrollX
            val y = centerY - (cardHeight / 2)

            level.bounds.set(x, y, cardWidth, cardHeight)

            if (level.unlocked) {
                game.batch.setColor(1f, 1f, 1f, 1f)
            } else {
                game.batch.setColor(0.3f, 0.3f, 0.3f, 1f)
            }
            // Draw the texture (it is already rounded now!)
            game.batch.draw(texture, x, y, cardWidth, cardHeight)

            game.batch.setColor(1f, 1f, 1f, 1f)
            val textY = y + 40f

            // NEU: Highscore & Rank dynamisch laden
            val highscore = level.getHighscore()
            val rank = level.getRank()

// Difficulty
            font.data.setScale(3.5f)
            font.color = getDifficultyColor(level.difficulty)
            font.draw(game.batch, level.difficulty, x + cardWidth - 30f, y + cardHeight - 30f, 0f, Align.right, false)

// Level Name
            font.data.setScale(3.5f)
            font.color = Color.WHITE
            font.draw(game.batch, level.name, x + 30f, textY + 60f)

// Highscore anzeigen
            font.data.setScale(2.5f)
            font.color = Color.CYAN
            if (highscore > 0) {
                font.draw(game.batch, "Highscore: $highscore", x + 30f, textY - 40f)
            } else {
                font.draw(game.batch, "Highscore: ---", x + 30f, textY - 40f)
            }
            font.data.setScale(3f)
            font.color = getRankColor(rank)
            if (rank != "-") {
                font.draw(game.batch, "Rank: $rank", x + 30f, textY - 100f)
            } else {
                font.color = Color.GRAY
                font.draw(game.batch, "Rank: -", x + 30f, textY - 100f)
            }
        }

        val titleTargetWidth = 800f
        val aspectRatio = titleTexture.height.toFloat() / titleTexture.width.toFloat()
        val titleTargetHeight = titleTargetWidth * aspectRatio

        val titleX = centerX - (titleTargetWidth / 2)
        val titleY = centerY + cardHeight/2 + 50f

        game.batch.draw(titleTexture, titleX, titleY, titleTargetWidth, titleTargetHeight)

        font.data.setScale(3f)
        font.color = Color.WHITE
        font.draw(game.batch, "${currentLevelIndex + 1} / ${levels.size}", centerX, centerY - cardHeight/2 - 60f, 0f, Align.center, false)

        val touchPos = Vector3(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f)
        viewport.unproject(touchPos)
        val isTouching = Gdx.input.isTouched
        val isBackHovered = backButton.contains(touchPos.x, touchPos.y)

        val currentBackTexture = if (isTouching && isBackHovered) backPressedTexture else backTexture

        game.batch.draw(currentBackTexture, backButton.x, backButton.y, backButton.width, backButton.height)

        game.batch.end()
    }

    override fun fling(velocityX: Float, velocityY: Float, button: Int): Boolean {
        if (velocityX < -1000) {
            if (currentLevelIndex < levels.size - 1) currentLevelIndex++
        } else if (velocityX > 1000) {
            if (currentLevelIndex > 0) currentLevelIndex--
        }
        return true
    }

    override fun touchDown(x: Float, y: Float, pointer: Int, button: Int): Boolean = false
    override fun tap(x: Float, y: Float, count: Int, button: Int): Boolean = false
    override fun longPress(x: Float, y: Float): Boolean = false
    override fun pan(x: Float, y: Float, deltaX: Float, deltaY: Float): Boolean = false
    override fun panStop(x: Float, y: Float, pointer: Int, button: Int): Boolean = false
    override fun zoom(initialDistance: Float, distance: Float): Boolean = false
    override fun pinch(initialPointer1: Vector2?, initialPointer2: Vector2?, pointer1: Vector2?, pointer2: Vector2?): Boolean = false
    override fun pinchStop() {}

    private fun getDifficultyColor(diff: String): Color {
        return when (diff) {
            "Easy" -> Color.GREEN
            "Medium" -> Color.YELLOW
            "Hard" -> Color.ORANGE
            "Expert" -> Color.RED
            else -> Color.WHITE
        }
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}

    private fun getRankColor(rank: String): Color {
        return when (rank) {
            "S" -> Color(1f, 0.84f, 0f, 1f)  // Gold
            "A" -> Color(0.75f, 0.75f, 0.75f, 1f)  // Silber
            "B" -> Color(0.8f, 0.5f, 0.2f, 1f)  // Bronze
            "C" -> Color.ORANGE
            "D" -> Color.RED
            else -> Color.GRAY
        }
    }

    override fun dispose() {
        font.dispose()
        titleTexture.dispose()
        backTexture.dispose()
        backPressedTexture.dispose()
        for (tex in levelTextures.values) {
            tex.dispose()
        }
    }

    // --- HELPER FUNCTION TO MAKE IMAGES ROUND ---
    private fun createRoundedTexture(source: Texture, radius: Int): Texture {
        if (!source.textureData.isPrepared) {
            source.textureData.prepare()
        }
        val sourcePixmap = source.textureData.consumePixmap()
        val w = sourcePixmap.width
        val h = sourcePixmap.height

        // 1. Create a mask (White shape on transparent background)
        val mask = Pixmap(w, h, Pixmap.Format.RGBA8888)
        mask.setColor(Color.WHITE)
        // Draw circles at corners
        mask.fillCircle(radius, radius, radius)
        mask.fillCircle(w - radius, radius, radius)
        mask.fillCircle(radius, h - radius, radius)
        mask.fillCircle(w - radius, h - radius, radius)
        // Draw connecting rectangles
        mask.fillRectangle(radius, 0, w - 2 * radius, h)
        mask.fillRectangle(0, radius, w, h - 2 * radius)

        // 2. Apply mask to source
        // We create a NEW pixmap for the result
        val result = Pixmap(w, h, Pixmap.Format.RGBA8888)

        // Loop through every pixel (this is a bit slow but okay for loading screens)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val maskVal = mask.getPixel(x, y)
                if ((maskVal and 0x000000ff) != 0) { // If mask is not transparent
                    result.drawPixel(x, y, sourcePixmap.getPixel(x, y))
                }
            }
        }

        // 3. Clean up
        mask.dispose()
        // Note: We do NOT dispose sourcePixmap here because it belongs to source textureData

        return Texture(result)
    }
}
