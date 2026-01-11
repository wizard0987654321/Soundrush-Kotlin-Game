package de.thm.soundrush.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import de.thm.soundrush.utils.TextureUtils

/**
 * Erstellt wiederverwendbare UI Skins
 */
object SkinFactory {

    fun createResultScreenSkin(): Skin {
        val skin = Skin()

        // Fonts
        val fontTitle = BitmapFont().apply { data.setScale(4f) }
        val fontRank = BitmapFont().apply { data.setScale(14f) }
        val fontStats = BitmapFont().apply { data.setScale(2.5f) }
        val fontButton = BitmapFont().apply { data.setScale(2.5f) }
        val fontSmall = BitmapFont().apply { data.setScale(1.8f) }

        // Label Styles
        skin.add("default", Label.LabelStyle(fontStats, Color.WHITE))
        skin.add("title", Label.LabelStyle(fontTitle, Color.WHITE))
        skin.add("small", Label.LabelStyle(fontSmall, Color.GRAY))

        // Button Style - Green
        val greenUp = TextureRegionDrawable(TextureUtils.createColorTexture(0.1f, 0.4f, 0.1f, 1f))
        val greenOver = TextureRegionDrawable(TextureUtils.createColorTexture(0.15f, 0.5f, 0.15f, 1f))
        val greenDown = TextureRegionDrawable(TextureUtils.createColorTexture(0.08f, 0.3f, 0.08f, 1f))

        val greenBtnStyle = TextButton.TextButtonStyle().apply {
            font = fontButton
            up = greenUp
            over = greenOver
            down = greenDown
            fontColor = Color.WHITE
            overFontColor = Color.GREEN
        }
        skin.add("green", greenBtnStyle)

        // Button Style - Red
        val redUp = TextureRegionDrawable(TextureUtils.createColorTexture(0.4f, 0.1f, 0.1f, 1f))
        val redOver = TextureRegionDrawable(TextureUtils.createColorTexture(0.5f, 0.15f, 0.15f, 1f))
        val redDown = TextureRegionDrawable(TextureUtils.createColorTexture(0.3f, 0.08f, 0.08f, 1f))

        val redBtnStyle = TextButton.TextButtonStyle().apply {
            font = fontButton
            up = redUp
            over = redOver
            down = redDown
            fontColor = Color.WHITE
            overFontColor = Color.RED
        }
        skin.add("red", redBtnStyle)

        return skin
    }
}
