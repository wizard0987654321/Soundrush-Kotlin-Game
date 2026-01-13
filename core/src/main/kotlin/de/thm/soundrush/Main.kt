package de.thm.soundrush

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import de.thm.soundrush.managers.AssetManager
import de.thm.soundrush.screens.SplashScreen

class Main : Game() {

    lateinit var batch: SpriteBatch
    lateinit var assets: AssetManager

    // Splash separat - wird VOR allem anderen geladen
    lateinit var splashTexture: Texture

    override fun create() {
        batch = SpriteBatch()

        // 1. Splash SOFORT laden (schnell, nur 1 Bild)
        splashTexture = Texture(Gdx.files.internal("images/backgrounds/splash_background.jpeg"))

        // 2. AssetManager erstellen (lädt noch nichts)
        assets = AssetManager()

        // 3. SplashScreen zeigen
        setScreenAndDispose(SplashScreen(this))
    }

    fun setScreenAndDispose(screen: Screen) {
        this.screen?.dispose()
        super.setScreen(screen)
    }

    override fun dispose() {
        batch.dispose()
        splashTexture.dispose()
        if (assets.isLoaded) {
            assets.dispose()
        }
        super.dispose()
    }
}
