package de.thm.soundrush

import com.badlogic.gdx.Game
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import de.thm.soundrush.screens.MainMenuScreen

class Main : Game() {
    lateinit var batch: SpriteBatch

    override fun create() {
        batch = SpriteBatch()
        // Starte direkt mit Main Menu
        setScreen(MainMenuScreen(this))
    }

    override fun dispose() {
        batch.dispose()
    }
}
