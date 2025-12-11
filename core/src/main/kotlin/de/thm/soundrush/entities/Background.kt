package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import kotlin.math.abs

class Background(
    // 1. Hintergrund-Ebene
    private val back1: Texture,
    private val back2: Texture,

    // 2. Mittlere Ebene
    private val mid1: Texture,
    private val mid2: Texture,

    // 3. Vordere Ebene
    private val front1: Texture,
    private val front2: Texture,

    private val worldHeight: Float,

    // Vertikale Offsets für jede Ebene (Standard: 0)
    private val backOffsetY: Float = 0f,
    private val midOffsetY: Float = 0.05f,
    private val frontOffsetY: Float = 0f
) {
    private data class ParallaxLayer(
        val texture1: Texture,
        val texture2: Texture,
        val speedFactor: Float,
        val offsetY: Float
    )

    private val layers: List<ParallaxLayer> = listOf(
        ParallaxLayer(back1, back2, 0.95f, backOffsetY),  // Himmel - fast still
        ParallaxLayer(mid1, mid2, 0.75f, midOffsetY),     // Berge - langsam
        ParallaxLayer(front1, front2, 0.3f, frontOffsetY) // Wolken/Drohnen - schnell
    )

    fun render(batch: SpriteBatch, cameraX: Float, viewportWidth: Float, viewportHeight: Float) {
        layers.forEach { layer ->
            val parallaxOffset = cameraX * (1f - layer.speedFactor)
            val effectiveCameraX = cameraX - parallaxOffset
            val startX = effectiveCameraX - viewportWidth / 2

            val tileWidth = viewportWidth

            val firstTileIndex = Math.floor((startX / tileWidth).toDouble()).toInt()

            var drawX = firstTileIndex * tileWidth + parallaxOffset
            var currentTileIndex = firstTileIndex

            val endX = cameraX + viewportWidth / 2 + tileWidth

            while (drawX < endX) {
                val useTexture1 = abs(currentTileIndex) % 2 == 0
                val currentTexture = if (useTexture1) layer.texture1 else layer.texture2

                // Y-Position mit Offset
                batch.draw(currentTexture, drawX, layer.offsetY, tileWidth, viewportHeight)

                drawX += tileWidth
                currentTileIndex++
            }
        }
    }

    fun dispose() {
        val texturesToDispose = setOf(back1, back2, mid1, mid2, front1, front2)
        for (tex in texturesToDispose) {
            tex.dispose()
        }
    }
}
