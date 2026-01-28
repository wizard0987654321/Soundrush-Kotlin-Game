package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.*
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import de.thm.soundrush.app.Main
import de.thm.soundrush.data.Difficulty
import de.thm.soundrush.data.GameOptions
import de.thm.soundrush.data.LevelCatalog
import de.thm.soundrush.ui.SkinFactory
import de.thm.soundrush.util.I18n

class LevelOptionsScreen(
    private val game: Main,
    private val levelId: Int
) : Screen {

    private val viewport = ExtendViewport(1920f, 1080f)
    private lateinit var stage: Stage


    private val level = LevelCatalog.getLevelById(levelId)
    private var selectedDifficulty = Difficulty.EASY
    private val backgroundTexture = game.assets.levelCardTextures[levelId]
    private lateinit var skin: Skin
    private var ownedTextures: List<Texture> = emptyList()
    private var i18nVersion: Int = -1
    override fun show() {
        stage = Stage(viewport, game.batch)
        Gdx.input.inputProcessor = stage

        val fontTitle = game.assets.getFont("fonts/Orbitron-Bold.ttf", 14).apply { data.setScale(5f) }
        val fontBody = game.assets.getFont("fonts/Orbitron-Regular.ttf", 14).apply { data.setScale(3f) }

        val bundle = SkinFactory.createUiSkin(
            fontTitle = fontTitle,
            fontBody = fontBody,
            backUp = game.assets.getButton("back"),
            backDown = game.assets.getButton("back_pressed"),
            playUp = game.assets.getButton("play"),
            playDown = game.assets.getButton("play_pressed")
        )

        skin = bundle.skin
        ownedTextures = bundle.ownedTextures

        buildUi()
    }

    override fun render(delta: Float) {
        if (i18nVersion != I18n.getVersion()) {
            buildUi()
        }
        viewport.apply()

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        // --- BACKGROUND ---
        game.batch.projectionMatrix = viewport.camera.combined
        game.batch.begin()
        backgroundTexture?.let { tex ->
            // leicht abdunkeln für bessere Lesbarkeit
            game.batch.setColor(0.3f, 0.3f, 0.3f, 1f)
            game.batch.draw(
                tex,
                0f,
                0f,
                viewport.worldWidth,
                viewport.worldHeight
            )
            game.batch.setColor(1f, 1f, 1f, 1f)
        }
        game.batch.end()

        // --- UI ---
        stage.act(delta)
        stage.draw()
    }

    private fun buildUi() {
        i18nVersion = I18n.getVersion()
        stage.clear()

        val root = Table().apply {
            setFillParent(true)

            center()
        }
        root.pad(60f)
        root.defaults().pad(18f)
        stage.addActor(root)

        val levelName = Label(I18n.t(level.nameKey), skin, "title").apply { setAlignment(Align.center) }
        val diffTitle = Label(I18n.t("level.options.difficulty"), skin).apply { setAlignment(Align.center) }

        val desc = Label(I18n.t(selectedDifficulty.descriptionKey), skin).apply {
            setAlignment(Align.center)
            setWrap(true)
        }

        val diffRow = Table().apply {
            defaults().width(300f).height(100f).pad(16f)
        }

        val group = ButtonGroup<TextButton>().apply {
            setMinCheckCount(1)
            setMaxCheckCount(1)
        }

        Difficulty.entries.forEach { diff ->
            val btn = TextButton(I18n.t(diff.displayNameKey), skin, "diff_${diff.name}").apply {
                isChecked = diff == selectedDifficulty
                addListener(object : ClickListener() {
                    override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) {
                        game.assets.playClick()
                        selectedDifficulty = diff
                        desc.setText(I18n.t(diff.descriptionKey))
                    }
                })
            }
            group.add(btn)
            diffRow.add(btn)
        }

        val playBtn = ImageButton(skin, "playBtn").apply {
            addListener(object : ClickListener() {
                override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) {
                    game.assets.playClick()
                    game.assets.menuMusic?.stop()
                    val options = GameOptions(levelId, selectedDifficulty)
                    game.setScreen(FadeTransitionScreen(game, this@LevelOptionsScreen, GameScreen(game, options)))
                }
            })
        }

        val backBtn = ImageButton(skin, "backBtn").apply {
            setSize(150f, 140f)
            setPosition(50f, viewport.worldHeight - 50f - 140f)
            addListener(object : ClickListener() {
                override fun clicked(event: com.badlogic.gdx.scenes.scene2d.InputEvent?, x: Float, y: Float) {
                    game.assets.playClick()
                    game.setScreen(FadeTransitionScreen(game, this@LevelOptionsScreen, LevelSelectionScreen(game)))
                }
            })
        }
        stage.addActor(backBtn)

        root.add(levelName).padTop(8f).row()
        root.add(diffTitle).padTop(18f).row()
        root.add(diffRow).row()
        root.add(desc).width(1100f).padTop(10f).row()
        root.add(playBtn).size(280f).padTop(22f).row()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun hide() {
        if (Gdx.input.inputProcessor === stage) Gdx.input.inputProcessor = null
    }

    override fun dispose() {
        stage.dispose()
        skin.dispose()
    }

    override fun pause() {}
    override fun resume() {}
}
