package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import de.thm.soundrush.app.Main
import de.thm.soundrush.data.Difficulty
import de.thm.soundrush.data.GameOptions
import de.thm.soundrush.data.LevelCatalog

class LevelOptionsScreen(
    private val game: Main,
    private val levelId: Int
) : Screen {

    private val fontRegular: BitmapFont
    private val fontBold: BitmapFont
    private val shapeRenderer = ShapeRenderer()
    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(1920f, 1080f, camera)
    private val glyph = GlyphLayout()

    private val level = LevelCatalog.getLevelById(levelId)
    private val levelTexture: Texture? get() = game.assets.levelCardTextures[levelId]

    private val backTexture: Texture get() = game.assets.getButton("back")
    private val backPressedTexture: Texture get() = game.assets.getButton("back_pressed")
    private val playTexture: Texture get() = game.assets.getButton("play")
    private val playPressedTexture: Texture get() = game.assets.getButton("play_pressed")

    private val backButton = Rectangle(50f, 900f, 150f, 140f)
    private val startButton = Rectangle()

    private val difficultyButtons = mutableListOf<Rectangle>()
    private var selectedDifficulty = Difficulty.EASY

    private val touchPoint = Vector3()

    init {
        fontRegular = game.assets.getFont("fonts/Orbitron-Regular.ttf", 18)
        fontBold = game.assets.getFont("fonts/Orbitron-Bold.ttf", 18)
        setupDifficultyButtons()
        setupStartButton()
    }

    private fun setupDifficultyButtons() {
        val buttonWidth = 300f
        val buttonHeight = 100f
        val spacing = 40f

        // Slightly shift difficulty buttons to the LEFT to make room for the big Play button
        val totalWidth = (buttonWidth * 4) + (spacing * 3)
        // Original Center: (1920 - totalWidth) / 2
        // New: Shift left by 100px
        val startX = ((1920f - totalWidth) / 2) - 100f
        val y = 350f

        Difficulty.entries.forEachIndexed { index, _ ->
            val x = startX + (index * (buttonWidth + spacing))
            difficultyButtons.add(Rectangle(x, y, buttonWidth, buttonHeight))
        }
    }

    private fun setupStartButton() {
        // --- UPDATED: BIGGER & ALIGNED ---
        val buttonSize = 240f // Increased from 200f

        // 1. Position on Right Side
        val paddingRight = 60f
        val x = 1920f - buttonSize - paddingRight

        // 2. Align Vertical Center with Difficulty Buttons
        // Diff Buttons are at Y=350, Height=100. Center = 350 + 50 = 400.
        val diffButtonCenterY = 350f + 50f
        val y = diffButtonCenterY - (buttonSize / 2f)

        startButton.set(x, y, buttonSize, buttonSize)
    }

    override fun show() {
        Gdx.input.inputProcessor = object : InputAdapter() {
            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                viewport.unproject(touchPoint.set(screenX.toFloat(), screenY.toFloat(), 0f))

                // Back button
                if (backButton.contains(touchPoint.x, touchPoint.y)) {
                    game.assets.playClick()
                    game.setScreen(FadeTransitionScreen(game, this@LevelOptionsScreen, LevelSelectionScreen(game)))
                    return true
                }

                // Difficulty buttons
                difficultyButtons.forEachIndexed { index, rect ->
                    if (rect.contains(touchPoint.x, touchPoint.y)) {
                        game.assets.playClick()
                        selectedDifficulty = Difficulty.entries[index]
                        return true
                    }
                }

                // Start button
                if (startButton.contains(touchPoint.x, touchPoint.y)) {
                    game.assets.playClick()
                    game.assets.menuMusic?.stop()
                    val options = GameOptions(levelId, selectedDifficulty)
                    game.setScreen(FadeTransitionScreen(game, this@LevelOptionsScreen, GameScreen(game, options)))
                    return true
                }

                return false
            }
        }
    }

    override fun render(delta: Float) {
        viewport.apply()
        camera.update()

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        game.batch.projectionMatrix = camera.combined
        shapeRenderer.projectionMatrix = camera.combined

        renderBackground()
        renderLevelPreview()
        renderDifficultyButtons()
        renderDescription()
        renderButtons()
    }

    private fun renderBackground() {
        game.batch.begin()
        levelTexture?.let { tex ->
            game.batch.setColor(0.3f, 0.3f, 0.3f, 0.4f)
            game.batch.draw(tex, 0f, 0f, viewport.worldWidth, viewport.worldHeight)
            game.batch.setColor(Color.WHITE)
        }
        game.batch.end()
    }

    private fun renderLevelPreview() {
        game.batch.begin()

        // Level preview card
        val previewWidth = 600f
        val previewHeight = 340f
        val previewX = (viewport.worldWidth - previewWidth) / 2
        val previewY = 650f

        levelTexture?.let { tex ->
            game.batch.draw(tex, previewX, previewY, previewWidth, previewHeight)
        }

        // Level name
        fontBold.data.setScale(5f)
        fontBold.color = Color.WHITE
        glyph.setText(fontBold, level.name)
        fontBold.draw(
            game.batch,
            level.name,
            viewport.worldWidth / 2,
            previewY - 30f,
            0f,
            Align.center,
            false
        )

        game.batch.end()
    }

    private fun renderDifficultyButtons() {
        // Draw button backgrounds
        Gdx.gl.glEnable(GL20.GL_BLEND)
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)

        Difficulty.entries.forEachIndexed { index, difficulty ->
            val rect = difficultyButtons[index]
            val isSelected = difficulty == selectedDifficulty

            // Button background color based on difficulty
            val baseColor = getDifficultyColor(difficulty)
            if (isSelected) {
                shapeRenderer.color = baseColor
            } else {
                shapeRenderer.color = Color(baseColor.r * 0.4f, baseColor.g * 0.4f, baseColor.b * 0.4f, 0.7f)
            }

            shapeRenderer.rect(rect.x, rect.y, rect.width, rect.height)
        }

        shapeRenderer.end()

        // Draw selection border
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line)
        Gdx.gl.glLineWidth(4f)
        Difficulty.entries.forEachIndexed { index, difficulty ->
            val rect = difficultyButtons[index]
            val isSelected = difficulty == selectedDifficulty

            if (isSelected) {
                shapeRenderer.color = Color.WHITE
                shapeRenderer.rect(rect.x, rect.y, rect.width, rect.height)
            }
        }
        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        // Draw button text
        game.batch.begin()
        fontRegular.data.setScale(3f)

        Difficulty.entries.forEachIndexed { index, difficulty ->
            val rect = difficultyButtons[index]
            val isSelected = difficulty == selectedDifficulty

            fontRegular.color = if (isSelected) Color.WHITE else Color.LIGHT_GRAY
            glyph.setText(fontRegular, difficulty.displayName)
            fontRegular.draw(
                game.batch,
                difficulty.displayName,
                rect.x + rect.width / 2,
                rect.y + rect.height / 2 + glyph.height / 2,
                0f,
                Align.center,
                false
            )
        }

        game.batch.end()
    }

    private fun renderDescription() {
        game.batch.begin()

        // Description text
        fontRegular.data.setScale(2.5f)
        fontRegular.color = Color.LIGHT_GRAY
        fontRegular.draw(
            game.batch,
            selectedDifficulty.description,
            viewport.worldWidth / 2,
            320f,
            0f,
            Align.center,
            false
        )

        // "SCHWIERIGKEIT" title
        fontBold.data.setScale(3f)
        fontBold.color = Color.WHITE
        fontBold.draw(
            game.batch,
            "SCHWIERIGKEIT",
            viewport.worldWidth / 2,
            500f,
            0f,
            Align.center,
            false
        )

        game.batch.end()
    }

    private fun renderButtons() {
        viewport.unproject(touchPoint.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat(), 0f))
        val isTouching = Gdx.input.isTouched

        game.batch.begin()

        // Back button
        val isBackPressed = isTouching && backButton.contains(touchPoint.x, touchPoint.y)
        val backTex = if (isBackPressed) backPressedTexture else backTexture
        game.batch.draw(backTex, backButton.x, backButton.y, backButton.width, backButton.height)

        // Start button
        val isStartPressed = isTouching && startButton.contains(touchPoint.x, touchPoint.y)
        val startTex = if (isStartPressed) playPressedTexture else playTexture
        game.batch.draw(startTex, startButton.x, startButton.y, startButton.width, startButton.height)

        game.batch.end()
    }

    private fun getDifficultyColor(difficulty: Difficulty): Color = when (difficulty) {
        Difficulty.EASY -> Color(0.2f, 0.8f, 0.2f, 1f)
        Difficulty.MEDIUM -> Color(0.9f, 0.9f, 0.2f, 1f)
        Difficulty.HARD -> Color(0.9f, 0.5f, 0.1f, 1f)
        Difficulty.EXPERT -> Color(0.9f, 0.2f, 0.2f, 1f)
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun hide() {
        Gdx.input.inputProcessor = null
    }

    override fun pause() {}
    override fun resume() {}

    override fun dispose() {
        shapeRenderer.dispose()
    }
}
