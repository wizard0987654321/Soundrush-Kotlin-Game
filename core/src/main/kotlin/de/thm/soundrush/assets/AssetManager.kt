package de.thm.soundrush.assets

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.audio.Sound
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import de.thm.soundrush.app.PreferencesManager
import de.thm.soundrush.data.LevelCatalog

class AssetManager {

    val levelCardTextures = mutableMapOf<Int, Texture>()
    val buttonTextures = mutableMapOf<String, Texture>()
    private val gameTextures = mutableMapOf<String, Texture>()
    private val fontCache = mutableMapOf<String, BitmapFont>()

    lateinit var titleTexture: Texture
    lateinit var levelSelectTitleTexture: Texture
    lateinit var splashBackgroundTexture: Texture

    var menuMusic: Music? = null

    private var shootSound: Sound? = null
    private var hitSound: Sound? = null
    private var clickSound: Sound? = null

    var soundsEnabled = true
    private var volume = 1.0f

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
        loadGameTextures()
        loadAudio()
        loadSounds()
        isLoaded = true
    }

    private fun loadTextures() {
        // Splash
        try {
            splashBackgroundTexture = Texture(Gdx.files.internal("images/backgrounds/splash_background.jpeg"))
        } catch (e: Exception) {
            val pix = Pixmap(1, 1, Pixmap.Format.RGBA8888)
            pix.setColor(Color.BLACK); pix.fill()
            splashBackgroundTexture = Texture(pix)
            pix.dispose()
        }

        // Title
        try {
            titleTexture = Texture(Gdx.files.internal("images/title.png"))
        } catch (e: Exception) {
            titleTexture = splashBackgroundTexture
        }

        // Level Select Title
        try {
            levelSelectTitleTexture = Texture(Gdx.files.internal("images/LevelAuswahl.png"))
        } catch (e: Exception) {
            levelSelectTitleTexture = titleTexture
        }

        // Mute Buttons
        try {
            btnUnmute = Texture(Gdx.files.internal("images/buttons/btn_unmute.png"))
            btnUnmutePressed = Texture(Gdx.files.internal("images/buttons/btn_unmute_pressed.png"))
            btnMute = Texture(Gdx.files.internal("images/buttons/btn_mute.png"))
            btnMutePressed = Texture(Gdx.files.internal("images/buttons/btn_mute_pressed.png"))
        } catch (e: Exception) {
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
        for (level in LevelCatalog.levels) {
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
        // --- ADDED "closed" and "closed_pressed" HERE ---
        val buttonNames = listOf(
            "play", "play_pressed",
            "back", "back_pressed",
            "settings", "settings_pressed",
            "leaderboard", "leaderboard_pressed",
            "pause", "pause_pressed",
            "closed", "closed_pressed",
            "resume", "menu"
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
            menuMusic?.volume = PreferencesManager.masterVolume * PreferencesManager.musicVolume
        } catch (e: Exception) {
            // Ignore
        }
    }

    private fun loadGameTextures() {
        val paths = mutableSetOf<String>()

        // Player + notes
        paths.add("images/player/characterModified.png")
        paths.add("images/player/characterModified2.png")
        paths.add("images/player/frameSheet.png")
        paths.add("images/notes/noteCircle3.png")

        // Level backgrounds
        for (level in LevelCatalog.levels) {
            paths.add(level.backLayer1Path)
            paths.add(level.backLayer2Path)
            paths.add(level.middleLayer1Path)
            paths.add(level.middleLayer2Path)
            paths.add(level.frontLayer1Path)
            paths.add(level.frontLayer2Path)
        }

        for (path in paths) {
            if (gameTextures.containsKey(path)) continue
            try {
                gameTextures[path] = Texture(Gdx.files.internal(path))
            } catch (e: Exception) {
                val pix = Pixmap(1, 1, Pixmap.Format.RGBA8888)
                pix.setColor(Color.WHITE)
                pix.fill()
                gameTextures[path] = Texture(pix)
                pix.dispose()
                Gdx.app.error("AssetManager", "Missing game texture: $path")
            }
        }
    }

    private fun loadSounds() {
        try {
            shootSound = Gdx.audio.newSound(Gdx.files.internal("sounds/shoot.mp3"))
            hitSound = Gdx.audio.newSound(Gdx.files.internal("sounds/hit.mp3"))
            clickSound = Gdx.audio.newSound(Gdx.files.internal("sounds/click.mp3"))
        } catch (e: Exception) {
            Gdx.app.error("AssetManager", "Error loading sounds: ${e.message}")
        }

        // Restore SFX enabled state from saved settings
        soundsEnabled = PreferencesManager.sfxVolume > 0.01f
    }

    fun playShoot() {}
    fun playHit() {}
    fun playClick() {
        if (soundsEnabled) {
            val vol = PreferencesManager.sfxVolume * PreferencesManager.masterVolume * 0.2f
            clickSound?.play(vol)
        }
    }

    fun setSoundVolume(newVolume: Float) {
        volume = newVolume.coerceIn(0f, 1f)
    }

    fun getButton(name: String): Texture {
        return buttonTextures[name] ?: buttonTextures["play"] ?: titleTexture
    }

    fun getTexture(path: String): Texture {
        return gameTextures[path] ?: Texture(Gdx.files.internal(path)).also { gameTextures[path] = it }
    }

    fun getFont(path: String, size: Int, key: String = ""): BitmapFont {
        val cacheKey = if (key.isBlank()) "$path@$size" else "$path@$size#$key"
        return fontCache.getOrPut(cacheKey) { createFont(path, size) }
    }

    private fun createFont(path: String, size: Int): BitmapFont {
        val file = Gdx.files.internal(path)
        if (!file.exists()) {
            return BitmapFont()
        }
        val generator = FreeTypeFontGenerator(file)
        val parameter = FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            this.size = size
            minFilter = Texture.TextureFilter.Linear
            magFilter = Texture.TextureFilter.Linear
            color = Color.WHITE
            characters = FreeTypeFontGenerator.DEFAULT_CHARS + "ÄÖÜäöüß"
        }
        val font = generator.generateFont(parameter)
        generator.dispose()
        return font
    }

    private fun createRoundedTexture(source: Texture, radius: Int): Texture {
        if (!source.textureData.isPrepared) source.textureData.prepare()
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
        gameTextures.values.forEach { it.dispose() }
        fontCache.values.forEach { it.dispose() }
        if (::titleTexture.isInitialized) titleTexture.dispose()
        if (::levelSelectTitleTexture.isInitialized) levelSelectTitleTexture.dispose()
        if (::splashBackgroundTexture.isInitialized) splashBackgroundTexture.dispose()
        menuMusic?.dispose()
        shootSound?.dispose()
        hitSound?.dispose()
        clickSound?.dispose()
        if (::btnUnmute.isInitialized) btnUnmute.dispose()
        if (::btnUnmutePressed.isInitialized) btnUnmutePressed.dispose()
        if (::btnMute.isInitialized) btnMute.dispose()
        if (::btnMutePressed.isInitialized) btnMutePressed.dispose()
    }
}
