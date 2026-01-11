package de.thm.soundrush.utils

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture

/**
 * Hilfsfunktionen für Textur-Verarbeitung
 */
object TextureUtils {

    /**
     * Erstellt eine Textur mit abgerundeten Ecken
     */
    fun createRoundedTexture(source: Texture, radius: Int): Texture {
        if (!source.textureData.isPrepared) {
            source.textureData.prepare()
        }

        val sourcePixmap = source.textureData.consumePixmap()
        val w = sourcePixmap.width
        val h = sourcePixmap.height

        val mask = Pixmap(w, h, Pixmap.Format.RGBA8888)
        mask.setColor(Color.WHITE)
        mask.fillCircle(radius, radius, radius)
        mask.fillCircle(w - radius, radius, radius)
        mask.fillCircle(radius, h - radius, radius)
        mask.fillCircle(w - radius, h - radius, radius)
        mask.fillRectangle(radius, 0, w - 2 * radius, h)
        mask.fillRectangle(0, radius, w, h - 2 * radius)

        val result = Pixmap(w, h, Pixmap.Format.RGBA8888)

        for (y in 0 until h) {
            for (x in 0 until w) {
                val maskVal = mask.getPixel(x, y)
                if ((maskVal and 0x000000ff) != 0) {
                    result.drawPixel(x, y, sourcePixmap.getPixel(x, y))
                }
            }
        }

        mask.dispose()
        return Texture(result)
    }

    /**
     * Erstellt eine einfarbige Textur
     */
    fun createColorTexture(r: Float, g: Float, b: Float, a: Float): Texture {
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(r, g, b, a)
        pixmap.fill()
        val texture = Texture(pixmap)
        pixmap.dispose()
        return texture
    }

    /**
     * Erstellt eine einfarbige Textur aus Color
     */
    fun createColorTexture(color: Color): Texture {
        return createColorTexture(color.r, color.g, color.b, color.a)
    }
}
