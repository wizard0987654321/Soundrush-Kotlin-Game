package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch

class Background(
    private val texture1: Texture,
    private val texture2: Texture,
    private val worldHeight: Float
) {
    private var textureWidth = 0f

    fun render(batch: SpriteBatch, cameraX: Float, viewportWidth: Float, viewportHeight: Float) {
        // Texturbreite = Viewport-Breite für nahtloses Tiling
        textureWidth = viewportWidth

        // Berechne, welcher "Slot" der Kamera am nächsten ist
        val startX = cameraX - viewportWidth / 2

        // Finde die erste Textur-Position links vom sichtbaren Bereich
        val firstTileX = (Math.floor((startX / textureWidth).toDouble()) * textureWidth).toFloat()

        // Zeichne genug Texturen, um den Viewport zu füllen (+ 1 für Sicherheit)
        var drawX = firstTileX
        var useFirst = ((firstTileX / textureWidth).toInt() % 2) == 0

        while (drawX < startX + viewportWidth + textureWidth) {
            val tex = if (useFirst) texture1 else texture2
            batch.draw(tex, drawX, 0f, textureWidth, viewportHeight)
            drawX += textureWidth
            useFirst = !useFirst
        }
    }

    // update() wird nicht mehr benötigt - der Hintergrund folgt einfach der Kamera

    fun dispose() {
        texture1.dispose()
        texture2.dispose()
    }
}
