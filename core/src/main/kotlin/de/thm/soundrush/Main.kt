package de.thm.soundrush

import com.badlogic.gdx.Game
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.audio.Music
import de.thm.soundrush.screens.SplashScreen

class Main : Game() {
    lateinit var batch: SpriteBatch
    var menuMusic: Music? = null

    override fun create() {
        batch = SpriteBatch()

        setScreen(SplashScreen(this))
    }

    override fun dispose() {
        batch.dispose()
        menuMusic?.dispose()
        super.dispose()
    }
}
