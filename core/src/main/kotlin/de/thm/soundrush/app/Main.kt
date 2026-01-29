package de.thm.soundrush.app

import com.badlogic.gdx.Game
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import de.thm.soundrush.assets.AssetManager
import de.thm.soundrush.screens.SplashScreen
import de.thm.soundrush.util.I18n

class Main : Game() {

    lateinit var batch: SpriteBatch
    lateinit var assets: AssetManager

    lateinit var splashTexture: Texture



    override fun create() {
        batch = SpriteBatch()
        // 1. Splash SOFORT laden (schnell, nur 1 Bild)
        splashTexture = Texture(Gdx.files.internal("images/backgrounds/splash_background.jpeg"))

        // 2. AssetManager erstellen (lädt noch nichts)
        assets = AssetManager()

        I18n.load(PreferencesManager.getPreferredLocale())

        // 3. SplashScreen zeigen
        setScreenAndDispose(SplashScreen(this))
    }

    fun setScreenAndDispose(newScreen: Screen) {
        val old = this.screen
        super.setScreen(newScreen)
        old?.dispose()
    }

    // Switch screen without calling show() again (used by FadeTransitionScreen)
    fun setScreenNoShow(newScreen: Screen) {
        val old = this.screen
        if (old === newScreen) return
        old?.hide()
        this.screen = newScreen
        newScreen.resize(Gdx.graphics.width, Gdx.graphics.height)
    }

    fun setScreenAndDisposeNoShow(newScreen: Screen) {
        val old = this.screen
        setScreenNoShow(newScreen)
        old?.dispose()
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
