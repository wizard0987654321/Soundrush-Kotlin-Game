package de.thm.soundrush.ui

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.NinePatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Slider
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.Drawable
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable
import de.thm.soundrush.data.Difficulty

object SkinFactory {

    /**
     * Erstellt eine Pixmap mit abgerundeten Ecken.
     * size: Die Größe der Basis-Textur (z.B. 64px)
     * radius: Wie rund die Ecken sein sollen
     * color: Die Farbe
     * filled: Ob gefüllt (für Hintergrund) oder nur Rand (für Border)
     */
    private fun createRoundedRectPixmap(size: Int, radius: Int, color: Color, filled: Boolean): Pixmap {
        val pixmap = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pixmap.setColor(color)

        if (filled) {
            // Gefülltes abgerundetes Rechteck zeichnen
            pixmap.fillCircle(radius, radius, radius)
            pixmap.fillCircle(size - radius - 1, radius, radius)
            pixmap.fillCircle(radius, size - radius - 1, radius)
            pixmap.fillCircle(size - radius - 1, size - radius - 1, radius)
            pixmap.fillRectangle(radius, 0, size - 2 * radius, size)
            pixmap.fillRectangle(0, radius, size, size - 2 * radius)
        } else {
            // Nur den Rahmen zeichnen (etwas komplexer in Pixmap, wir tricksen hier:
            // Wir machen es einfach gefüllt in Weiß und nutzen es als Maske für NinePatch Einfärbung)
            // Für einen schönen Rand nutzen wir später NinePatchDrawable mit Farbe.
            // Daher geben wir hier einfach ein gefülltes weißes Shape zurück.
            pixmap.setColor(Color.WHITE)
            pixmap.fillCircle(radius, radius, radius)
            pixmap.fillCircle(size - radius - 1, radius, radius)
            pixmap.fillCircle(radius, size - radius - 1, radius)
            pixmap.fillCircle(size - radius - 1, size - radius - 1, radius)
            pixmap.fillRectangle(radius, 0, size - 2 * radius, size)
            pixmap.fillRectangle(0, radius, size, size - 2 * radius)
        }
        return pixmap
    }

    /**
     * Erzeugt ein NinePatchDrawable. Das erlaubt uns, das abgerundete Rechteck
     * beliebig groß zu ziehen, ohne dass die Ecken verzerren.
     */
    private fun createRoundedDrawable(owned: MutableList<Texture>, radius: Int, color: Color): NinePatchDrawable {
        val size = radius * 3 // Genug Platz für Ecken und Mitte
        val pixmap = createRoundedRectPixmap(size, radius, color, true)
        val texture = Texture(pixmap)
        pixmap.dispose()
        owned.add(texture)

        // Erstelle 9-Patch:
        // Links, Rechts, Oben, Unten definieren den dehnbaren Bereich (die Mitte)
        // Die Ecken (radius) bleiben statisch.
        val patch = NinePatch(texture, radius, radius, radius, radius)
        return NinePatchDrawable(patch)
    }

    private fun colorTex(r: Float, g: Float, b: Float, a: Float): Texture {
        val pm = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pm.setColor(r, g, b, a)
        pm.fill()
        val tex = Texture(pm)
        pm.dispose()
        return tex
    }

    private fun tex(owned: MutableList<Texture>, r: Float, g: Float, b: Float, a: Float): TextureRegionDrawable {
        val t = colorTex(r, g, b, a)
        owned.add(t)
        return TextureRegionDrawable(TextureRegion(t))
    }

    private fun solidTex(
        owned: MutableList<Texture>,
        width: Int,
        height: Int,
        color: Color
    ): TextureRegionDrawable {
        val pm = Pixmap(width, height, Pixmap.Format.RGBA8888)
        pm.setColor(color)
        pm.fill()
        val t = Texture(pm)
        pm.dispose()
        owned.add(t)
        return TextureRegionDrawable(TextureRegion(t))
    }

    private fun circleTex(owned: MutableList<Texture>, diameter: Int, color: Color): TextureRegionDrawable {
        val pm = Pixmap(diameter, diameter, Pixmap.Format.RGBA8888)
        pm.setColor(0f, 0f, 0f, 0f)
        pm.fill()
        pm.setColor(color)
        pm.fillCircle(diameter / 2, diameter / 2, diameter / 2)
        val t = Texture(pm)
        pm.dispose()
        owned.add(t)
        return TextureRegionDrawable(TextureRegion(t))
    }

    fun createLevelCardSkin(): SkinBundle {
        val owned = mutableListOf<Texture>()
        val skin = Skin()

        // 1. Pixel (für einfache Linien)
        skin.add("pixel", tex(owned, 1f, 1f, 1f, 1f), Drawable::class.java)

        // 2. Rounded Overlay (Dunkles Schwarz, aber transparenter: 0.3f statt 0.8f)
        // Wir nutzen hier ein NinePatchDrawable, damit die Ecken rund sind
        val overlayColor = Color(0f, 0f, 0f, 0.45f) // Viel heller als vorher!
        val roundedOverlay = createRoundedDrawable(owned, 20, overlayColor) // Radius 20
        skin.add("card_overlay", roundedOverlay, Drawable::class.java)

        // 3. Rounded Border (Weiß, wird später eingefärbt)
        // Radius etwas kleiner als Overlay, oder gleich
        val roundedBorder = createRoundedDrawable(owned, 20, Color.WHITE)
        skin.add("card_border", roundedBorder, Drawable::class.java)

        // 4. Balken
        skin.add("bar_bg", tex(owned, 0.1f, 0.1f, 0.1f, 0.6f), Drawable::class.java)
        skin.add("bar_fill_score", tex(owned, 1f, 0.84f, 0f, 1f), Drawable::class.java)
        skin.add("bar_fill_acc", tex(owned, 0f, 0.8f, 1f, 1f), Drawable::class.java)

        return SkinBundle(skin, owned)
    }

    // ... (Restliche Methoden createUiSkin, createResultSkin, createSettingsSkin bleiben unverändert)
    // Damit der Code nicht zu lang wird, hier nur der Verweis:
    // Kopiere den Rest aus deiner vorherigen Datei hierhin.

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

        skin.add("default", Label.LabelStyle(fontBody, Color.WHITE))
        skin.add("title", Label.LabelStyle(fontTitle, Color.WHITE))

        fun makeDiffStyle(c: Color): TextButton.TextButtonStyle {
            val up = tex(owned, c.r * 0.55f, c.g * 0.55f, c.b * 0.55f, 0.85f)
            val over = tex(owned, c.r * 0.70f, c.g * 0.70f, c.b * 0.70f, 0.95f)
            val down = tex(owned, c.r * 0.45f, c.g * 0.45f, c.b * 0.45f, 1f)
            val checked = tex(owned, c.r, c.g, c.b, 1f)
            val checkedOver = tex(owned, c.r * 1.05f, c.g * 1.05f, c.b * 1.05f, 1f)

            // FIX: Kein .apply {}, um Namenskonflikte zu vermeiden
            val style = TextButton.TextButtonStyle()
            style.font = fontBody
            style.fontColor = Color.WHITE
            style.up = up
            style.over = over
            style.down = down
            style.checked = checked
            style.checkedOver = checkedOver

            return style
        }

        Difficulty.entries.forEach { diff ->
            skin.add("diff_${diff.name}", makeDiffStyle(diff.color))
        }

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

        skin.add("panel", tex(owned, 0f, 0f, 0f, 0.78f), Drawable::class.java)

        skin.add("default", Label.LabelStyle(fontBody, Color.WHITE))
        skin.add("title", Label.LabelStyle(fontTitle, Color.WHITE))
        skin.add("small", Label.LabelStyle(fontSmall, Color(0.85f, 0.85f, 0.9f, 1f)))

        skin.add("primary", TextButton.TextButtonStyle().apply {
            font = fontButton
            up = tex(owned, 0.10f, 0.40f, 0.10f, 1f)
            over = tex(owned, 0.15f, 0.55f, 0.15f, 1f)
            down = tex(owned, 0.08f, 0.32f, 0.08f, 1f)
            fontColor = Color.WHITE
        })

        skin.add("danger", TextButton.TextButtonStyle().apply {
            font = fontButton
            up = tex(owned, 0.40f, 0.10f, 0.10f, 1f)
            over = tex(owned, 0.55f, 0.15f, 0.15f, 1f)
            down = tex(owned, 0.32f, 0.08f, 0.08f, 1f)
            fontColor = Color.WHITE
        })

        return SkinBundle(skin, owned)
    }

    fun createSettingsSkin(
        fontTitle: BitmapFont,
        fontLabel: BitmapFont,
        fontValue: BitmapFont,
        closeUp: Texture,
        closeDown: Texture
    ): SkinBundle {
        val owned = mutableListOf<Texture>()
        val skin = Skin()

        skin.add("overlayDim", tex(owned, 0f, 0f, 0f, 0.88f), Drawable::class.java)
        skin.add("overlayPanel", tex(owned, 0.08f, 0.08f, 0.15f, 0.96f), Drawable::class.java)

        skin.add("title", Label.LabelStyle(fontTitle, Color.WHITE))
        skin.add("label", Label.LabelStyle(fontLabel, Color(0.92f, 0.92f, 0.97f, 1f)))
        skin.add("value", Label.LabelStyle(fontValue, Color.WHITE))

        fun toggleStyle(accent: Color): TextButton.TextButtonStyle {
            val up = tex(owned, 0.12f, 0.12f, 0.18f, 0.90f)
            val over = tex(owned, 0.16f, 0.16f, 0.24f, 0.95f)
            val down = tex(owned, 0.10f, 0.10f, 0.16f, 1f)

            val checked = tex(owned, accent.r * 0.15f, accent.g * 0.45f, accent.b * 0.55f, 0.95f)
            val checkedOver = tex(owned, accent.r * 0.20f, accent.g * 0.55f, accent.b * 0.65f, 1f)

            // FIX: Manuelle Zuweisung
            val style = TextButton.TextButtonStyle()
            style.font = fontLabel
            style.fontColor = Color.WHITE
            style.up = up
            style.over = over
            style.down = down
            style.checked = checked
            style.checkedOver = checkedOver

            return style
        }
        skin.add("toggle", toggleStyle(Color.CYAN))

        fun sliderStyle(color: Color): Slider.SliderStyle {
            val trackHeight = 18
            val track = solidTex(owned, 64, trackHeight, Color(0.20f, 0.20f, 0.25f, 1f))
            val fill = solidTex(owned, 64, trackHeight, Color(color.r, color.g, color.b, 0.85f))
            val knob = circleTex(owned, 32, Color(color.r, color.g, color.b, 1f))

            return Slider.SliderStyle().apply {
                background = track
                knobBefore = fill
                this.knob = knob
            }
        }

        skin.add("slider_master", sliderStyle(Color(0.4f, 0.9f, 1f, 1f)))
        skin.add("slider_music", sliderStyle(Color(0.6f, 0.4f, 1f, 1f)))
        skin.add("slider_sfx", sliderStyle(Color(1f, 0.6f, 0.2f, 1f)))

        val upDrawable = TextureRegionDrawable(TextureRegion(closeUp))
        val downDrawable = TextureRegionDrawable(TextureRegion(closeDown))
        skin.add("closeBtn", ImageButton.ImageButtonStyle().apply {
            imageUp = upDrawable
            imageDown = downDrawable
        })

        return SkinBundle(skin, owned)
    }
}
