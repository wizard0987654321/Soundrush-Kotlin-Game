package de.thm.soundrush.managers

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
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

    var isLoaded = false
        private set

    fun loadAll() {
        loadTextures()
        loadLevelCards()
        loadButtons()
        loadAudio()
        isLoaded = true
    }

    private fun loadTextures() {
        // Splash Background
        try {
            splashBackgroundTexture = Texture(Gdx.files.internal("images/backgrounds/splash_background.jpeg"))
        } catch (e: Exception) {
            Gdx.app.error("AssetManager", "Splash background missing")
            // Fallback: Einfarbige Textur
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
            "leaderboard", "leaderboard_pressed"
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
        return Texture(result)
    }

    fun dispose() {
        levelCardTextures.values.forEach { it.dispose() }
        buttonTextures.values.forEach { it.dispose() }
        if (::titleTexture.isInitialized) titleTexture.dispose()
        if (::levelSelectTitleTexture.isInitialized) levelSelectTitleTexture.dispose()
        if (::splashBackgroundTexture.isInitialized) splashBackgroundTexture.dispose()
        menuMusic?.dispose()
    }
}
