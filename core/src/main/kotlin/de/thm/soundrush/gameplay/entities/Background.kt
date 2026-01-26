package de.thm.soundrush.gameplay.entities

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils

class Background(
    private val back1: Texture,
    private val back2: Texture,
    private val mid1: Texture,
    private val mid2: Texture,
    private val front1: Texture,
    private val front2: Texture,
    private val worldHeight: Float
) {
    private data class ParallaxLayer(
        val texture1: Texture,
        val texture2: Texture,
        val scrollSpeed: Float,  // Welt-Einheiten pro Sekunde
        val offsetY: Float = 0f
    )

    private val layers: List<ParallaxLayer> = listOf(
        ParallaxLayer(back1, back2, 0.5f),    // Hintergrund - sehr langsam
        ParallaxLayer(mid1, mid2, 1.5f),      // Mitte - mittel
        ParallaxLayer(front1, front2, 3.0f)   // Vordergrund - schnell
    )

    private var totalTime: Float = 0f

    fun render(batch: SpriteBatch, cameraX: Float, viewportWidth: Float, viewportHeight: Float) {
        layers.forEach { layer ->
            // Scroll-Offset basierend auf Zeit
            val scrollOffset = totalTime * layer.scrollSpeed

            val tileWidth = viewportWidth

            // Berechne Start-Position (looped)
            val firstVisibleTileIndex = MathUtils.floor(scrollOffset / tileWidth)

            val localOffset = scrollOffset % tileWidth

            // Zeichne genug Tiles um den Screen zu füllen
            for (i in -1..2) {
                val absoluteTileIndex = firstVisibleTileIndex + i
                val useTexture1 = Math.floorMod(absoluteTileIndex, 2) == 0
                val texture = if (useTexture1) layer.texture1 else layer.texture2

                // Die X-Position berechnet sich nun relativ zum i-Index
                val drawX = (i * tileWidth) - localOffset

                batch.draw(texture, drawX, layer.offsetY, tileWidth, viewportHeight)
            }
        }
    }

    fun update(delta: Float) {
        totalTime += delta
    }

    fun dispose() {
        back1.dispose()
        back2.dispose()
        mid1.dispose()
        mid2.dispose()
        front1.dispose()
        front2.dispose()
    }
}
