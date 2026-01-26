package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.actions.Actions
import com.badlogic.gdx.scenes.scene2d.ui.*
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.ExtendViewport
import de.thm.soundrush.app.Main
import de.thm.soundrush.gameplay.systems.ScoreManager

class ResultScreen(
    private val game: Main,
    private val scoreManager: ScoreManager,
    private val levelId: Int,
    private val levelName: String
) : ScreenAdapter() {

    private val stage = Stage(ExtendViewport(1920f, 1080f))
    private val skin = Skin()

    private val textures = mutableListOf<Texture>()
    private val fonts = mutableListOf<BitmapFont>()

    private lateinit var panelBg: TextureRegionDrawable
    private lateinit var greenUp: TextureRegionDrawable
    private lateinit var greenOver: TextureRegionDrawable
    private lateinit var greenDown: TextureRegionDrawable
    private lateinit var redUp: TextureRegionDrawable
    private lateinit var redOver: TextureRegionDrawable
    private lateinit var redDown: TextureRegionDrawable

    private lateinit var fontStats: BitmapFont
    private lateinit var fontSmall: BitmapFont
    private lateinit var fontButton: BitmapFont

    init {
        createAssets()
        buildUI()
        scoreManager.saveHighscore(levelId)
    }

    override fun show() {
        Gdx.input.inputProcessor = stage
    }

    private fun createColorTexture(r: Float, g: Float, b: Float, a: Float): Texture {
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(r, g, b, a)
        pixmap.fill()
        val texture = Texture(pixmap)
        pixmap.dispose()
        textures.add(texture)
        return texture
    }

    private fun createAssets() {
        val fontTitle = BitmapFont().apply { data.setScale(4f) }
        val fontRank = BitmapFont().apply { data.setScale(14f) }
        fontStats = BitmapFont().apply { data.setScale(2.5f) }
        fontButton = BitmapFont().apply { data.setScale(2.5f) }
        fontSmall = BitmapFont().apply { data.setScale(1.8f) }

        fonts.addAll(listOf(fontTitle, fontRank, fontStats, fontButton, fontSmall))

        panelBg = TextureRegionDrawable(TextureRegion(createColorTexture(0f, 0f, 0f, 0.85f)))

        greenUp = TextureRegionDrawable(TextureRegion(createColorTexture(0.1f, 0.4f, 0.1f, 1f)))
        greenOver = TextureRegionDrawable(TextureRegion(createColorTexture(0.15f, 0.5f, 0.15f, 1f)))
        greenDown = TextureRegionDrawable(TextureRegion(createColorTexture(0.08f, 0.3f, 0.08f, 1f)))

        redUp = TextureRegionDrawable(TextureRegion(createColorTexture(0.4f, 0.1f, 0.1f, 1f)))
        redOver = TextureRegionDrawable(TextureRegion(createColorTexture(0.5f, 0.15f, 0.15f, 1f)))
        redDown = TextureRegionDrawable(TextureRegion(createColorTexture(0.3f, 0.08f, 0.08f, 1f)))

        skin.add("default", Label.LabelStyle(fontStats, Color.WHITE))
        skin.add("title", Label.LabelStyle(fontTitle, Color.WHITE))
        skin.add("rank", Label.LabelStyle(fontRank, getRankColor()))
        skin.add("small", Label.LabelStyle(fontSmall, Color.GRAY))
    }

    private fun buildUI() {
        val root = Table()
        root.setFillParent(true)
        stage.addActor(root)

        val container = Table()
        container.background = panelBg
        container.pad(50f)

        // HEADER
        val titleLabel = Label("LEVEL COMPLETE!", skin, "title")
        val levelLabel = Label(levelName, skin, "small")

        container.add(titleLabel).expandX().align(Align.center).row()
        container.add(levelLabel).expandX().align(Align.center).padTop(10f).padBottom(40f).row()

        // RANG + STATS + MEDALLIEN
        val middleTable = Table()

        // Rang (links)
        val rankLabel = Label(scoreManager.getRank(), skin, "rank")
        rankLabel.color = getRankColor()
        rankLabel.setAlignment(Align.center)

        val rankSubtext = Label("RANK", skin, "small")
        rankSubtext.setAlignment(Align.center)

        // Medallien unter dem Rank - MIT TEXT!
        val medals = scoreManager.getMedals()
        val medalText = when (medals) {
            4 -> "PLATIN"
            3 -> "GOLD"
            2 -> "SILBER"
            1 -> "BRONZE"
            else -> "KEINE"
        }
        val medalLabel = Label(medalText, skin)
        medalLabel.setFontScale(2f)
        medalLabel.color = getMedalColor(medals)
        medalLabel.setAlignment(Align.center)

        val rankTable = Table()
        rankTable.add(rankLabel).row()
        rankTable.add(rankSubtext).padTop(10f).row()
        rankTable.add(medalLabel).padTop(20f)

        // Stats (rechts)
        val statsTable = Table()
        statsTable.defaults().pad(8f)

        addStatRow(statsTable, "SCORE", "${scoreManager.currentScore}", Color.WHITE)
        addStatRow(statsTable, "ACCURACY", String.format("%.1f%%", scoreManager.accuracy), getAccuracyColor())
        addStatRow(statsTable, "MAX COMBO", "${scoreManager.maxCombo}x", Color.YELLOW)
        addStatRow(statsTable, "MEDALS", "$medals / 4", getMedalColor(medals))

        middleTable.add(rankTable).width(300f).padRight(60f)
        middleTable.add(statsTable).expandX().fillX()

        container.add(middleTable).expandX().fillX().padBottom(50f).row()

        // HIT DETAILS
        val detailsTable = Table()
        detailsTable.defaults().pad(15f).width(180f)

        detailsTable.add(createHitDetail("PERFECT", scoreManager.perfectHits, Color.YELLOW))
        detailsTable.add(createHitDetail("GOOD", scoreManager.goodHits, Color.GREEN))
        detailsTable.add(createHitDetail("OKAY", scoreManager.okayHits, Color.ORANGE))
        detailsTable.add(createHitDetail("MISS", scoreManager.missedNotes, Color.RED))

        container.add(detailsTable).expandX().padBottom(50f).row()

        // BUTTONS
        val buttonTable = Table()

        val greenBtnStyle = TextButton.TextButtonStyle()
        greenBtnStyle.font = fontButton
        greenBtnStyle.up = greenUp
        greenBtnStyle.over = greenOver
        greenBtnStyle.down = greenDown
        greenBtnStyle.fontColor = Color.WHITE
        greenBtnStyle.overFontColor = Color.GREEN

        val redBtnStyle = TextButton.TextButtonStyle()
        redBtnStyle.font = fontButton
        redBtnStyle.up = redUp
        redBtnStyle.over = redOver
        redBtnStyle.down = redDown
        redBtnStyle.fontColor = Color.WHITE
        redBtnStyle.overFontColor = Color.RED

        val retryBtn = TextButton("RETRY", greenBtnStyle)
        val menuBtn = TextButton("MENU", redBtnStyle)

        retryBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.assets.playClick()
                game.setScreen(FadeTransitionScreen(game, this@ResultScreen, LevelOptionsScreen(game, levelId)))
            }
        })

        menuBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.assets.playClick()
                game.setScreen(FadeTransitionScreen(game, this@ResultScreen, LevelSelectionScreen(game)))
            }
        })

        buttonTable.add(retryBtn).width(280f).height(80f).padRight(30f)
        buttonTable.add(menuBtn).width(280f).height(80f)

        container.add(buttonTable)

        root.add(container).width(1000f)

        container.color.a = 0f
        container.addAction(Actions.fadeIn(0.3f))
    }

    private fun addStatRow(table: Table, label: String, value: String, valueColor: Color) {
        val labelL = Label(label, skin, "small")
        val valueL = Label(value, skin)
        valueL.color = valueColor

        table.add(labelL).expandX().align(Align.left)
        table.add(valueL).align(Align.right).row()
    }

    private fun createHitDetail(name: String, count: Int, color: Color): Table {
        val t = Table()

        val countLabel = Label(count.toString(), skin)
        countLabel.color = color
        countLabel.setFontScale(2f)
        countLabel.setAlignment(Align.center)

        val nameLabel = Label(name, skin, "small")
        nameLabel.setAlignment(Align.center)

        t.add(countLabel).row()
        t.add(nameLabel).padTop(5f)

        return t
    }

    private fun getRankColor(): Color {
        return when (scoreManager.getRank()) {
            "S+", "S" -> Color.GOLD
            "A" -> Color.GREEN
            "B" -> Color.CYAN
            "C" -> Color.YELLOW
            "D" -> Color.ORANGE
            else -> Color.RED
        }
    }

    private fun getAccuracyColor(): Color {
        return when {
            scoreManager.accuracy >= 95f -> Color.GOLD
            scoreManager.accuracy >= 85f -> Color.GREEN
            scoreManager.accuracy >= 70f -> Color.YELLOW
            scoreManager.accuracy >= 50f -> Color.ORANGE
            else -> Color.RED
        }
    }

    private fun getMedalColor(medals: Int): Color {
        return when (medals) {
            4 -> Color(0.7f, 0.9f, 1f, 1f)  // Platin
            3 -> Color.GOLD
            2 -> Color(0.75f, 0.75f, 0.75f, 1f)  // Silber
            1 -> Color(0.8f, 0.5f, 0.2f, 1f)  // Bronze
            else -> Color.RED
        }
    }

    override fun render(delta: Float) {
        Gdx.gl.glClearColor(0.02f, 0.02f, 0.08f, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)

        stage.act(delta)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        stage.dispose()
        textures.forEach { it.dispose() }
        fonts.forEach { it.dispose() }
        skin.dispose()
    }
}
