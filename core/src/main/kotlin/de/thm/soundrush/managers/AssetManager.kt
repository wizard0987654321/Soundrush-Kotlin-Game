package de.thm.soundrush.managers

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import de.thm.soundrush.data.LevelConfiguration

class AssetManager {

    // Texturen
    val levelCardTextures = mutableMapOf<Int, Texture>()
    val buttonTextures = mutableMapOf<String, Texture>()

    // UI Texturen
    lateinit var titleTexture: Texture
    lateinit var levelSelectTitleTexture: Texture
    lateinit var splashBackgroundTexture: Texture

    // Musik
    var menuMusic: Music? = null

    // SOUNDS
    private var shootSound: Sound? = null
    private var hitSound: Sound? = null
    private var clickSound: Sound? = null

    private var soundsEnabled = true
    private var volume = 1.0f  // MAXIMUM LAUTSTÄRKE!

    lateinit var btnUnmute: Texture
    lateinit var btnUnmutePressed: Texture
    lateinit var btnMute: Texture
    lateinit var btnMutePressed: Texture



    var isLoaded = false
        private set

    fun loadAll() {
        loadTextures()
        loadLevelCards()
        loadButtons()
        loadAudio()
        loadSounds()
        isLoaded = true
    }

    private fun loadTextures() {
        // Splash Background
        try {
            splashBackgroundTexture = Texture(Gdx.files.internal("images/backgrounds/splash_background.jpeg"))
        } catch (e: Exception) {
            Gdx.app.error("AssetManager", "Splash background missing")
            val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
            pixmap.setColor(Color.BLACK)
            pixmap.fill()
            splashBackgroundTexture = Texture(pixmap)
            pixmap.dispose()
        }

        // Title
        try {
            titleTexture = Texture(Gdx.files.internal("images/title.png"))
        } catch (e: Exception) {
            Gdx.app.error("AssetManager", "Title missing")
            titleTexture = splashBackgroundTexture
        }

        // Level Select Title
        try {
            levelSelectTitleTexture = Texture(Gdx.files.internal("images/LevelAuswahl.png"))
        } catch (e: Exception) {
            levelSelectTitleTexture = titleTexture
        }
        try {
            btnUnmute = Texture(Gdx.files.internal("images/buttons/btn_unmute.png"))
            btnUnmutePressed = Texture(Gdx.files.internal("images/buttons/btn_unmute_pressed.png"))
            btnMute = Texture(Gdx.files.internal("images/buttons/btn_mute.png"))
            btnMutePressed = Texture(Gdx.files.internal("images/buttons/btn_mute_pressed.png"))
        } catch (e: Exception) {
            Gdx.app.error("AssetManager", "Mute buttons missing!", e)
            val pix = Pixmap(1, 1, Pixmap.Format.RGBA8888)
            pix.setColor(Color.WHITE); pix.fill()
            btnUnmute = Texture(pix)
            btnUnmutePressed = btnUnmute
            btnMute = btnUnmute
            btnMutePressed = btnUnmute
            pix.dispose()
        }
    }

    private fun loadLevelCards() {
        for (level in LevelConfiguration.levels) {
            try {
                val original = Texture(Gdx.files.internal(level.cardBackgroundPath))
                val rounded = createRoundedTexture(original, 60)
                levelCardTextures[level.id] = rounded
                original.dispose()
            } catch (e: Exception) {
                Gdx.app.error("AssetManager", "Missing: ${level.cardBackgroundPath}")
            }
        }
    }

    private fun loadButtons() {
        val buttonNames = listOf(
            "play", "play_pressed",
            "back", "back_pressed",
            "settings", "settings_pressed",
            "leaderboard", "leaderboard_pressed",
            "pause", "pause_pressed"
        )

        for (name in buttonNames) {
            try {
                buttonTextures[name] = Texture(Gdx.files.internal("images/buttons/btn_$name.png"))
            } catch (e: Exception) {
                Gdx.app.error("AssetManager", "Button missing: btn_$name.png")
            }
        }
    }

    private fun loadAudio() {
        try {
            menuMusic = Gdx.audio.newMusic(Gdx.files.internal("music/mainmenu_soundtrack.ogg"))
            menuMusic?.isLooping = true
            menuMusic?.volume = 0.5f
        } catch (e: Exception) {
            Gdx.app.error("AssetManager", "Menu music not found")
        }
    }

    private fun loadSounds() {
        try {
            shootSound = Gdx.audio.newSound(Gdx.files.internal("sounds/shoot.mp3"))
            hitSound = Gdx.audio.newSound(Gdx.files.internal("sounds/hit.mp3"))
            clickSound = Gdx.audio.newSound(Gdx.files.internal("sounds/click.mp3"))
            Gdx.app.log("AssetManager", "All sounds loaded successfully!")
        } catch (e: Exception) {
            Gdx.app.error("AssetManager", "Error loading sounds: ${e.message}")
        }
    }

    // SOUND-FUNKTIONEN (MAXIMALE LAUTSTÄRKE!)
    fun playShoot() {
        if (soundsEnabled) shootSound?.play(volume)  // 1.0f = Maximum!
    }

    fun playHit() {
        if (soundsEnabled) hitSound?.play(volume)  // 1.0f = Maximum!
    }

    fun playClick() {
        if (soundsEnabled) clickSound?.play(volume)  // 1.0f = Maximum! (Vorher 0.8f * volume)
    }

    fun setSoundsEnabled(enabled: Boolean) {
        soundsEnabled = enabled
    }

    fun setSoundVolume(newVolume: Float) {
        volume = newVolume.coerceIn(0f, 1f)
    }

    fun getButton(name: String): Texture {
        return buttonTextures[name] ?: buttonTextures["play"] ?: titleTexture
    }

    private fun createRoundedTexture(source: Texture, radius: Int): Texture {
        if (!source.textureData.isPrepared) {
            source.textureData.prepare()
        }

        val sourcePixmap = source.textureData.consumePixmap()
        val w = sourcePixmap.width
        val h = sourcePixmap.height

        val mask = Pixmap(w, h, Pixmap.Format.RGBA8888)
        mask.setColor(Color.WHITE)
        mask.fillCircle(radius, radius, radius)
        mask.fillCircle(w - radius, radius, radius)
        mask.fillCircle(radius, h - radius, radius)
        mask.fillCircle(w - radius, h - radius, radius)
        mask.fillRectangle(radius, 0, w - 2 * radius, h)
        mask.fillRectangle(0, radius, w, h - 2 * radius)

        val result = Pixmap(w, h, Pixmap.Format.RGBA8888)

        for (y in 0 until h) {
            for (x in 0 until w) {
                val maskVal = mask.getPixel(x, y)
                if ((maskVal and 0x000000ff) != 0) {
                    result.drawPixel(x, y, sourcePixmap.getPixel(x, y))
                }
            }
        }

        mask.dispose()
        sourcePixmap.dispose()
        val texture = Texture(result)
        result.dispose()
        return texture
    }

    fun dispose() {
        levelCardTextures.values.forEach { it.dispose() }
        buttonTextures.values.forEach { it.dispose() }
        if (::titleTexture.isInitialized) titleTexture.dispose()
        if (::levelSelectTitleTexture.isInitialized) levelSelectTitleTexture.dispose()
        if (::splashBackgroundTexture.isInitialized) splashBackgroundTexture.dispose()
        menuMusic?.dispose()

        // Sounds disposen
        shootSound?.dispose()
        hitSound?.dispose()
        clickSound?.dispose()
        if (::btnUnmute.isInitialized) btnUnmute.dispose()
        if (::btnUnmutePressed.isInitialized) btnUnmutePressed.dispose()
        if (::btnMute.isInitialized) btnMute.dispose()
        if (::btnMutePressed.isInitialized) btnMutePressed.dispose()
    }
}
