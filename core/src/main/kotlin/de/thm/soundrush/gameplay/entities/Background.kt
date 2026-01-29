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
    private var externalTime: Float? = null  // If set, use this instead of internal totalTime

    fun render(batch: SpriteBatch, cameraX: Float, viewportWidth: Float, viewportHeight: Float) {
        val scrollTime = externalTime ?: totalTime
        layers.forEach { layer ->
            // Scroll-Offset basierend auf Zeit
            val scrollOffset = scrollTime * layer.scrollSpeed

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
        // Only update internal time if not using external time
        if (externalTime == null) {
            totalTime += delta
        }
    }

    /**
     * Set external time source for synchronized scrolling.
     * When set, background scroll is synced with game time instead of accumulating delta.
     */
    fun setTime(time: Float) {
        externalTime = time
    }

    fun dispose() {
        // Textures are owned by AssetManager
    }
}
