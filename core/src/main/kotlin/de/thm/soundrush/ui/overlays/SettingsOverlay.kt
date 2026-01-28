package de.thm.soundrush.ui.overlays

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.*
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.viewport.Viewport
import de.thm.soundrush.app.Main
import de.thm.soundrush.app.PreferencesManager
import de.thm.soundrush.ui.SkinFactory
import de.thm.soundrush.util.I18n
import kotlin.math.min
import kotlin.math.roundToInt

class SettingsOverlay(
    private val game: Main,
    private val viewport: Viewport,
    private val onClose: () -> Unit
) : Group() {

    private var skin: Skin? = null
    private var ownedTextures: List<Texture> = emptyList()

    private lateinit var panel: Table

    private lateinit var masterSlider: Slider
    private lateinit var musicSlider: Slider
    private lateinit var sfxSlider: Slider

    private lateinit var masterValue: Label
    private lateinit var musicValue: Label
    private lateinit var sfxValue: Label

    private lateinit var adminBtn: TextButton

    private lateinit var langSystem: TextButton
    private lateinit var langDe: TextButton
    private lateinit var langEn: TextButton

    fun showOn(stage: Stage) {
        if (skin == null) initSkin()

        // Check if skin was created successfully
        if (skin == null) {
            Gdx.app.error("SettingsOverlay", "Failed to initialize skin, cannot show settings")
            onClose()
            return
        }

        setSize(viewport.worldWidth, viewport.worldHeight)
        setPosition(0f, 0f)

        buildUI()
        stage.addActor(this)
        toFront()

        syncFromPrefs()

        stage.keyboardFocus = this
        stage.scrollFocus = this
    }

    private fun initSkin() {
        try {
            val fontTitle = game.assets.getFont("fonts/Orbitron-Bold.ttf", 14, "settings-title").apply { data.setScale(4f) }
            val fontLabel = game.assets.getFont("fonts/Orbitron-Regular.ttf", 14, "settings-label").apply { data.setScale(2.3f) }
            val fontValue = game.assets.getFont("fonts/Orbitron-Regular.ttf", 14, "settings-value").apply { data.setScale(2.0f) }

            val bundle = SkinFactory.createSettingsSkin(
                fontTitle = fontTitle,
                fontLabel = fontLabel,
                fontValue = fontValue,
                closeUp = game.assets.getButton("closed"),
                closeDown = game.assets.getButton("closed_pressed")
            )

            skin = bundle.skin
            ownedTextures = bundle.ownedTextures
        } catch (e: Exception) {
            Gdx.app.error("SettingsOverlay", "Failed to create skin: ${e.message}", e)
        }
    }

    private fun buildUI() {
        clearChildren()

        val currentSkin = skin ?: return

        val root = Table().apply { setFillParent(true) }
        addActor(root)

        // Dim background
        val dim = Image(currentSkin.getDrawable("overlayDim")).apply { setFillParent(true) }
        root.addActor(dim)

        // Center container
        val container = Table().apply { setFillParent(true); center() }
        root.addActor(container)

        val panelW = min(viewport.worldWidth * 0.72f, 980f)
        val panelH = min(viewport.worldHeight * 0.68f, 760f)

        panel = Table().apply {
            background = currentSkin.getDrawable("overlayPanel")
            pad(40f)
            defaults().space(14f)
        }
        container.add(panel).width(panelW).height(panelH)

        // Header + Close
        val header = Table()
        val title = Label(I18n.t("settings.title"), currentSkin, "title").apply { setAlignment(Align.left) }
        val closeBtn = ImageButton(currentSkin, "closeBtn").apply {
            addListener(object : ClickListener() {
                override fun clicked(event: InputEvent?, x: Float, y: Float) {
                    game.assets.playClick()
                    close()
                }
            })
        }
        header.add(title).expandX().left()
        header.add(closeBtn).right().size(150f)
        panel.add(header).growX().row()
        panel.add().height(12f).row()

        // Sliders
        masterSlider = Slider(0f, 1f, 0.01f, false, currentSkin, "slider_master")
        musicSlider = Slider(0f, 1f, 0.01f, false, currentSkin, "slider_music")
        sfxSlider = Slider(0f, 1f, 0.01f, false, currentSkin, "slider_sfx")

        masterValue = Label("", currentSkin, "value")
        musicValue = Label("", currentSkin, "value")
        sfxValue = Label("", currentSkin, "value")

        panel.add(sliderRow(I18n.t("settings.master"), masterSlider, masterValue, currentSkin)).growX().row()
        panel.add(sliderRow(I18n.t("settings.music"), musicSlider, musicValue, currentSkin)).growX().row()
        panel.add(sliderRow(I18n.t("settings.sfx"), sfxSlider, sfxValue, currentSkin)).growX().row()

        panel.add().height(8f).row()

        // Admin toggle
        adminBtn = TextButton("", currentSkin, "toggle")
        panel.add(toggleRow(I18n.t("settings.admin"), adminBtn, currentSkin)).growX().row()

        panel.add().height(6f).row()

        // Language
        panel.add(Label(I18n.t("settings.language"), currentSkin, "label")).left().row()

        val langRow = Table().apply { defaults().height(64f).padRight(12f) }
        langSystem = TextButton(I18n.t("settings.language_system"), currentSkin, "toggle")
        langDe = TextButton(I18n.t("settings.language_de"), currentSkin, "toggle")
        langEn = TextButton(I18n.t("settings.language_en"), currentSkin, "toggle")

        val langGroup = ButtonGroup<TextButton>().apply {
            setMinCheckCount(1)
            setMaxCheckCount(1)
            setUncheckLast(true)
            add(langSystem); add(langDe); add(langEn)
        }

        langRow.add(langSystem).width(250f)
        langRow.add(langDe).width(250f)
        langRow.add(langEn).width(250f)
        panel.add(langRow).left().row()

        // Listeners
        masterSlider.addListener(volumeListener { v ->
            PreferencesManager.masterVolume = v
            applyVolumes()
            updateValueLabels()
        })
        musicSlider.addListener(volumeListener { v ->
            PreferencesManager.musicVolume = v
            applyVolumes()
            updateValueLabels()
        })
        sfxSlider.addListener(volumeListener { v ->
            PreferencesManager.sfxVolume = v
            game.assets.soundsEnabled = v > 0.01f
            updateValueLabels()
        })

        adminBtn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) {
                game.assets.playClick()
                PreferencesManager.adminMode = adminBtn.isChecked
                syncAdminLabel()
            }
        })

        fun setLanguage(code: String) {
            if (PreferencesManager.languageCode == code) return
            PreferencesManager.languageCode = code
            I18n.load(PreferencesManager.getPreferredLocale())
            rebuildTexts()
        }

        langSystem.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) { game.assets.playClick(); setLanguage("system") }
        })
        langDe.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) { game.assets.playClick(); setLanguage("de") }
        })
        langEn.addListener(object : ClickListener() {
            override fun clicked(event: InputEvent?, x: Float, y: Float) { game.assets.playClick(); setLanguage("en") }
        })
    }

    private fun rebuildTexts() {
        buildUI()
        syncFromPrefs()
    }

    private fun sliderRow(labelText: String, slider: Slider, value: Label, useSkin: Skin): Table {
        val row = Table()
        row.add(Label(labelText, useSkin, "label")).left().width(260f)
        row.add(slider).expandX().fillX().height(18f).padLeft(14f).padRight(14f)
        row.add(value).right().width(110f)
        return row
    }

    private fun toggleRow(labelText: String, toggle: TextButton, useSkin: Skin): Table {
        val row = Table()
        row.add(Label(labelText, useSkin, "label")).left().expandX()
        row.add(toggle).right().width(260f).height(64f)
        return row
    }

    private fun volumeListener(onChange: (Float) -> Unit): ChangeListener {
        return object : ChangeListener() {
            override fun changed(event: ChangeEvent?, actor: com.badlogic.gdx.scenes.scene2d.Actor?) {
                onChange((actor as Slider).value)
            }
        }
    }

    private fun syncFromPrefs() {
        masterSlider.value = PreferencesManager.masterVolume
        musicSlider.value = PreferencesManager.musicVolume
        sfxSlider.value = PreferencesManager.sfxVolume

        adminBtn.isChecked = PreferencesManager.adminMode
        syncAdminLabel()

        val code = PreferencesManager.languageCode.lowercase()
        when (code) {
            "de" -> langDe.isChecked = true
            "en" -> langEn.isChecked = true
            else -> langSystem.isChecked = true
        }

        updateValueLabels()
    }

    private fun syncAdminLabel() {
        adminBtn.setText(
            if (adminBtn.isChecked) I18n.t("settings.admin_on")
            else I18n.t("settings.admin_off")
        )
    }

    private fun updateValueLabels() {
        masterValue.setText("${(masterSlider.value * 100).roundToInt()}%")
        musicValue.setText("${(musicSlider.value * 100).roundToInt()}%")
        sfxValue.setText("${(sfxSlider.value * 100).roundToInt()}%")
    }

    private fun applyVolumes() {
        val master = PreferencesManager.masterVolume
        val music = PreferencesManager.musicVolume
        game.assets.menuMusic?.volume = master * music
    }

    fun close() {
        remove()
        onClose()
    }

    fun resize(width: Int, height: Int) {
        setSize(viewport.worldWidth, viewport.worldHeight)
        if (hasParent()) rebuildTexts()
    }

    fun dispose() {
        ownedTextures.forEach { it.dispose() }
        skin?.dispose()
    }
}
