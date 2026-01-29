package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import de.thm.soundrush.app.Main
import de.thm.soundrush.gameplay.systems.ScoreManager
import de.thm.soundrush.ui.SkinFactory
import de.thm.soundrush.util.Constants
import de.thm.soundrush.util.I18n

class ResultScreen(
    private val game: Main,
    private val scoreManager: ScoreManager,
    private val levelId: Int,
    private val levelName: String,
    private val saveHighscore: Boolean = true
) : ScreenAdapter() {

    private val viewport = ExtendViewport(1920f, 1080f)
    private var stage: Stage? = null

    private var skin: com.badlogic.gdx.scenes.scene2d.ui.Skin? = null
    private var ownedTextures: List<Texture> = emptyList()
    private var i18nVersion: Int = -1

    private val backgroundTexture: Texture? get() = game.assets.levelCardTextures[levelId]

    // Medaillen-Texturen
    private var bronzeMedalTexture: Texture? = null
    private var silverMedalTexture: Texture? = null
    private var goldMedalTexture: Texture? = null
    private var diamondMedalTexture: Texture? = null

    init {
        if (saveHighscore) {
            scoreManager.saveHighscore(levelId)
        }
    }

    companion object {
        fun withTestData(game: Main): ResultScreen {
            val scoreManager = ScoreManager()
            seedDebugScores(scoreManager)
            return ResultScreen(
                game = game,
                scoreManager = scoreManager,
                levelId = 1,
                levelName = I18n.t("debug.level_name"),
                saveHighscore = false
            )
        }

        private fun seedDebugScores(scoreManager: ScoreManager) {
            repeat(140) { scoreManager.addScore(300, "PERFECT") }
            repeat(35) { scoreManager.addScore(200, "GOOD") }
            repeat(15) { scoreManager.addScore(100, "OKAY") }
            repeat(10) { scoreManager.removeScore(0) }
        }
    }

    override fun show() {
        stage = Stage(viewport, game.batch)
        Gdx.input.inputProcessor = stage
        loadMedalTextures()
        ensureSkin()

        buildUI()
    }

    private fun loadMedalTextures() {
        try {
            bronzeMedalTexture = Texture(Gdx.files.internal("images/medals/medalBronze.png"))
            silverMedalTexture = Texture(Gdx.files.internal("images/medals/medalSilver.png"))
            goldMedalTexture = Texture(Gdx.files.internal("images/medals/medalGold.png"))

            // Versuche Diamant zu laden, falls nicht vorhanden nutze Gold als Fallback
            try {
                diamondMedalTexture = Texture(Gdx.files.internal("images/medals/medalDiamond.png"))
            } catch (e: Exception) {
                Gdx.app.log("ResultScreen", "Diamond medal not found, using gold as fallback")
                diamondMedalTexture = goldMedalTexture // Fallback auf Gold
            }

            Gdx.app.log("ResultScreen", "Medal textures loaded - Bronze: ${bronzeMedalTexture != null}, Silver: ${silverMedalTexture != null}, Gold: ${goldMedalTexture != null}, Diamond: ${diamondMedalTexture != null}")
        } catch (e: Exception) {
            Gdx.app.error("ResultScreen", "Failed to load medal textures: ${e.message}", e)
        }
    }

    private fun buildUI() {
        ensureSkin()

        val currentSkin = skin
        val currentStage = stage

        // Defensive check - skin and stage must be initialized
        if (currentSkin == null || currentStage == null) {
            Gdx.app.error("ResultScreen", "Skin or Stage is null! skin=$skin, stage=$stage")
            return
        }

        i18nVersion = I18n.getVersion()
        val root = Table().apply {
            setFillParent(true)
            pad(70f)
            defaults().space(18f)
        }
        currentStage.addActor(root)

        val container = Table().apply {
            background = currentSkin.getDrawable("panel")
            pad(55f)
        }

        // Header
        val title = Label(I18n.t("result.title"), currentSkin, "title").apply { setAlignment(Align.center) }
        val sub = Label(levelName, currentSkin, "small").apply { setAlignment(Align.center) }
        container.add(title).growX().row()
        container.add(sub).growX().padTop(8f).padBottom(26f).row()

        // Middle (Medal / Stats)
        val mid = Table().apply { defaults().space(14f) }

        val medalWidget = createMedalWidget(currentSkin)
        val medalSub = Label(I18n.t("result.medal_earned"), currentSkin, "small").apply { setAlignment(Align.center) }

        val left = Table().apply {
            add(medalWidget).row()
            add(medalSub).padTop(10f)
        }

        val stats = Table().apply { defaults().pad(10f) }
        addStatRow(stats, I18n.t("result.score"), "${scoreManager.currentScore}", Color.WHITE, currentSkin)
        addStatRow(stats, I18n.t("result.accuracy"), String.format("%.1f%%", scoreManager.accuracy), getAccuracyColor(), currentSkin)
        if (Constants.SHOW_COMBO) {
            addStatRow(stats, I18n.t("result.max_combo"), "${scoreManager.maxCombo}x", Color.YELLOW, currentSkin)
        }
        addStatRow(stats, I18n.t("result.performance"), scoreManager.getRank(), getRankColor(), currentSkin)

        mid.add(left).width(420f)
        mid.add(stats).expandX().fillX()

        container.add(mid).growX().padBottom(26f).row()

        // Hit details
        val details = Table().apply { defaults().pad(18f).width(190f) }
        details.add(createHitDetail(I18n.t("result.hit.perfect"), scoreManager.perfectHits, Color.YELLOW, currentSkin))
        details.add(createHitDetail(I18n.t("result.hit.good"), scoreManager.goodHits, Color.GREEN, currentSkin))
        details.add(createHitDetail(I18n.t("result.hit.okay"), scoreManager.okayHits, Color.ORANGE, currentSkin))
        details.add(createHitDetail(I18n.t("result.hit.miss"), scoreManager.missedNotes, Color.RED, currentSkin))
        container.add(details).growX().padBottom(30f).row()

        // Buttons
        val buttons = Table().apply { defaults().space(24f) }

        val retryBtn = TextButton(I18n.t("result.retry"), currentSkin, "primary").apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.assets.playClick()
                    game.setScreen(FadeTransitionScreen(game, this@ResultScreen, LevelOptionsScreen(game, levelId)))
                }
            })
        }

        val menuBtn = TextButton(I18n.t("result.menu"), currentSkin, "danger").apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.assets.playClick()
                    game.setScreen(FadeTransitionScreen(game, this@ResultScreen, LevelSelectionScreen(game)))
                }
            })
        }

        buttons.add(retryBtn).width(320f).height(90f)
        buttons.add(menuBtn).width(320f).height(90f)

        container.add(buttons).padTop(8f)

        root.add(container).width(1100f)

        container.color.a = 0f
        container.addAction(Actions.fadeIn(0.28f))
    }

    private fun createMedalWidget(currentSkin: com.badlogic.gdx.scenes.scene2d.ui.Skin): Table {
        val medalTable = Table()
        val medals = scoreManager.getMedals()

        Gdx.app.log("ResultScreen", "Creating medal widget - medals: $medals, accuracy: ${scoreManager.accuracy}%")

        val medalTexture = when (medals) {
            4 -> diamondMedalTexture
            3 -> goldMedalTexture
            2 -> silverMedalTexture
            1 -> bronzeMedalTexture
            else -> null
        }

        if (medalTexture != null) {
            val medalImage = Image(medalTexture)
            medalTable.add(medalImage).size(250f, 250f).center()
            Gdx.app.log("ResultScreen", "Medal image created successfully")
        } else {
            val noMedalLabel = Label("-", currentSkin).apply {
                setFontScale(8f)
                color = Color.GRAY
                setAlignment(Align.center)
            }
            medalTable.add(noMedalLabel).size(250f, 250f)
            Gdx.app.log("ResultScreen", "No medal - showing placeholder")
        }

        return medalTable
    }

    private fun ensureSkin() {
        if (skin != null) return

        try {
            val fontTitle = game.assets.getFont("fonts/Orbitron-Bold.ttf", 14, "result-title").apply { data.setScale(4f) }
            val fontBody = game.assets.getFont("fonts/Orbitron-Regular.ttf", 14, "result-body").apply { data.setScale(2.5f) }
            val fontSmall = game.assets.getFont("fonts/Orbitron-Regular.ttf", 14, "result-small").apply { data.setScale(1.8f) }
            val fontButton = game.assets.getFont("fonts/Orbitron-Bold.ttf", 14, "result-btn").apply { data.setScale(2.6f) }

            val bundle = SkinFactory.createResultSkin(
                fontTitle = fontTitle,
                fontBody = fontBody,
                fontSmall = fontSmall,
                fontButton = fontButton
            )
            skin = bundle.skin
            ownedTextures = bundle.ownedTextures
        } catch (e: Exception) {
            Gdx.app.error("ResultScreen", "Failed to create skin: ${e.message}", e)
        }
    }

    private fun addStatRow(table: Table, label: String, value: String, valueColor: Color, useSkin: com.badlogic.gdx.scenes.scene2d.ui.Skin) {
        val labelL = Label(label, useSkin, "small")
        val valueL = Label(value, useSkin).apply { color = valueColor }

        table.add(labelL).expandX().left()
        table.add(valueL).right().row()
    }

    private fun createHitDetail(name: String, count: Int, color: Color, useSkin: com.badlogic.gdx.scenes.scene2d.ui.Skin): Table {
        val t = Table()

        val countLabel = Label(count.toString(), useSkin).apply {
            this.color = color
            setFontScale(2.2f)
            setAlignment(Align.center)
        }

        val nameLabel = Label(name, useSkin, "small").apply {
            setAlignment(Align.center)
        }

        t.add(countLabel).row()
        t.add(nameLabel).padTop(6f)
        return t
    }

    private fun getRankColor(): Color = when (scoreManager.getRank()) {
        "S+", "S" -> Color.GOLD
        "A+", "A" -> Color.GREEN
        "B" -> Color.CYAN
        "C" -> Color.YELLOW
        "D" -> Color.ORANGE
        else -> Color.RED
    }

    private fun getAccuracyColor(): Color = when {
        scoreManager.accuracy >= 95f -> Color.GOLD
        scoreManager.accuracy >= 85f -> Color.GREEN
        scoreManager.accuracy >= 70f -> Color.YELLOW
        scoreManager.accuracy >= 50f -> Color.ORANGE
        else -> Color.RED
    }

    private fun getMedalColor(medals: Int): Color = when (medals) {
        4 -> Color(0.7f, 0.9f, 1f, 1f) // Diamant - Hellblau
        3 -> Color.GOLD
        2 -> Color(0.75f, 0.75f, 0.75f, 1f) // Silber
        1 -> Color(0.8f, 0.5f, 0.2f, 1f) // Bronze
        else -> Color.RED
    }

    override fun render(delta: Float) {
        if (i18nVersion != I18n.getVersion()) {
            stage?.clear()
            buildUI()
        }
        viewport.apply()

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        // Background (Map / Level Preview)
        game.batch.projectionMatrix = viewport.camera.combined
        game.batch.begin()
        backgroundTexture?.let { tex ->
            game.batch.setColor(0.25f, 0.25f, 0.25f, 1f)
            game.batch.draw(tex, 0f, 0f, viewport.worldWidth, viewport.worldHeight)
            game.batch.setColor(1f, 1f, 1f, 1f)
        }
        game.batch.end()

        stage?.act(delta)
        stage?.draw()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
    }

    override fun hide() {
        if (Gdx.input.inputProcessor === stage) Gdx.input.inputProcessor = null
    }

    override fun dispose() {
        stage?.dispose()
        ownedTextures.forEach { it.dispose() }
        skin?.dispose()

        // Dispose medal textures
        bronzeMedalTexture?.dispose()
        silverMedalTexture?.dispose()
        goldMedalTexture?.dispose()
        if (diamondMedalTexture != null && diamondMedalTexture != goldMedalTexture) {
            diamondMedalTexture?.dispose()
        }
    }
}
