package de.thm.soundrush

import com.badlogic.gdx.Game
import de.thm.soundrush.screens.GameScreen

class Main : Game() {

    override fun create() {
        setScreen(GameScreen())
    }

}
