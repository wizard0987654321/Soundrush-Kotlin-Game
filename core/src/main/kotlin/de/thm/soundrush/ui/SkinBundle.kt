package de.thm.soundrush.ui

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.scenes.scene2d.ui.Skin

data class SkinBundle(
    val skin: Skin,
    val ownedTextures: List<Texture>
)
