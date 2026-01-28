package de.thm.soundrush.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import de.thm.soundrush.data.Difficulty
import de.thm.soundrush.util.TextureUtils

object SkinFactory {
    private fun colorTex(r: Float, g: Float, b: Float, a: Float): Texture {
        val pm = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pm.setColor(r, g, b, a)
        pm.fill()
        val tex = Texture(pm)
        pm.dispose()
        return tex
    }
    fun createUiSkin(
        fontTitle: BitmapFont,
        fontBody: BitmapFont,
        backUp: Texture,
        backDown: Texture,
        playUp: Texture,
        playDown: Texture
    ): SkinBundle {
        val owned = mutableListOf<Texture>()
        val skin = Skin()

        fun tex(r: Float, g: Float, b: Float, a: Float): TextureRegionDrawable =
            TextureRegionDrawable(TextureRegion(colorTex(r, g, b, a).also(owned::add)))

        // Labels
        skin.add("default", Label.LabelStyle(fontBody, Color.WHITE))
        skin.add("title", Label.LabelStyle(fontTitle, Color.WHITE))

        // green/red (falls du sie noch brauchst)
        skin.add("green", TextButton.TextButtonStyle().apply {
            font = fontBody
            up = tex(0.10f, 0.40f, 0.10f, 1f)
            over = tex(0.15f, 0.50f, 0.15f, 1f)
            down = tex(0.08f, 0.30f, 0.08f, 1f)
            fontColor = Color.WHITE
        })

        skin.add("red", TextButton.TextButtonStyle().apply {
            font = fontBody
            up = tex(0.40f, 0.10f, 0.10f, 1f)
            over = tex(0.50f, 0.15f, 0.15f, 1f)
            down = tex(0.30f, 0.08f, 0.08f, 1f)
            fontColor = Color.WHITE
        })

        // Difficulty styles
        fun makeDiffStyle(c: Color): TextButton.TextButtonStyle {
            val up = tex(c.r * 0.55f, c.g * 0.55f, c.b * 0.55f, 0.85f)
            val over = tex(c.r * 0.70f, c.g * 0.70f, c.b * 0.70f, 0.95f)
            val down = tex(c.r * 0.45f, c.g * 0.45f, c.b * 0.45f, 1f)
            val checked = tex(c.r, c.g, c.b, 1f)
            val checkedOver = tex(c.r * 1.05f, c.g * 1.05f, c.b * 1.05f, 1f)

            return TextButton.TextButtonStyle().apply {
                font = fontBody
                fontColor = Color.WHITE
                this.up = up
                this.over = over
                this.down = down
                this.checked = checked
                this.checkedOver = checkedOver
            }
        }

        Difficulty.entries.forEach { diff ->
            skin.add("diff_${diff.name}", makeDiffStyle(diff.color))
        }

        // ImageButtons
        fun addImageButtonStyle(name: String, up: Texture, down: Texture) {
            val upDrawable = TextureRegionDrawable(TextureRegion(up))
            val downDrawable = TextureRegionDrawable(TextureRegion(down))
            skin.add(name, ImageButton.ImageButtonStyle().apply {
                imageUp = upDrawable
                imageDown = downDrawable
            })
        }

        addImageButtonStyle("backBtn", backUp, backDown)
        addImageButtonStyle("playBtn", playUp, playDown)

        return SkinBundle(skin, owned)
    }
    fun createResultSkin(
        fontTitle: BitmapFont,
        fontBody: BitmapFont,
        fontSmall: BitmapFont,
        fontButton: BitmapFont
    ): SkinBundle {
        val owned = mutableListOf<Texture>()
        val skin = Skin()

        fun tex(r: Float, g: Float, b: Float, a: Float): TextureRegionDrawable =
            TextureRegionDrawable(TextureRegion(colorTex(r, g, b, a).also(owned::add)))

        // Panel background - must specify Drawable::class.java for getDrawable() to find it
        skin.add("panel", tex(0f, 0f, 0f, 0.78f), Drawable::class.java)

        // Labels
        skin.add("default", Label.LabelStyle(fontBody, Color.WHITE))
        skin.add("title", Label.LabelStyle(fontTitle, Color.WHITE))
        skin.add("small", Label.LabelStyle(fontSmall, Color(0.85f, 0.85f, 0.9f, 1f)))

        // Buttons
        skin.add("primary", TextButton.TextButtonStyle().apply {
            font = fontButton
            up = tex(0.10f, 0.40f, 0.10f, 1f)
            over = tex(0.15f, 0.55f, 0.15f, 1f)
            down = tex(0.08f, 0.32f, 0.08f, 1f)
            fontColor = Color.WHITE
        })

        skin.add("danger", TextButton.TextButtonStyle().apply {
            font = fontButton
            up = tex(0.40f, 0.10f, 0.10f, 1f)
            over = tex(0.55f, 0.15f, 0.15f, 1f)
            down = tex(0.32f, 0.08f, 0.08f, 1f)
            fontColor = Color.WHITE
        })

        return SkinBundle(skin, owned)
    }

}

data class SkinBundle(
    val skin: Skin,
    val ownedTextures: List<Texture>
)
