package de.thm.soundrush.ui

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.utils.Disposable

/**
 * Ein Wrapper, der den Skin und die extra erzeugten Texturen hält,
 * damit wir sie später sauber aufräumen (disposen) können.
 */
data class SkinBundle(
    val skin: Skin,
    val ownedTextures: List<Texture>
) : Disposable {


    override fun dispose() {
        skin.dispose()
        ownedTextures.forEach { it.dispose() }
    }
}
