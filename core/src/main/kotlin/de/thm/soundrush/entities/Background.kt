package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import kotlin.math.abs

class Background(
    private val landscape1: Texture,
    private val clouds1: Texture,
    private val mountains1: Texture,
    private val landscape2: Texture,
    private val clouds2: Texture,
    private val mountains2: Texture,
    private val worldHeight: Float
) {
    private data class ParallaxLayer(
        val texture1: Texture,
        val texture2: Texture,
        val speedFactor: Float
    )

    private val layers: List<ParallaxLayer> = listOf(
        ParallaxLayer(landscape1, landscape2, 0.85f),  // 1. Hinten - Grundhintergrund
        ParallaxLayer(clouds1, clouds2, 0.2f),         // 2. Darüber - Wolken
        ParallaxLayer(mountains1, mountains2, 0.5f)    // 3. Ganz vorne - Berge
    )

    fun render(batch: SpriteBatch, cameraX: Float, viewportWidth: Float, viewportHeight: Float) {
        layers.forEach { layer ->
            val parallaxOffset = cameraX * (1f - layer.speedFactor)
            val effectiveCameraX = cameraX - parallaxOffset
            val startX = effectiveCameraX - viewportWidth / 2

            // We assume the tile width is the viewport width
            val tileWidth = viewportWidth

            // Determine which tile index we are starting at
            val firstTileIndex = Math.floor((startX / tileWidth).toDouble()).toInt()

            var drawX = firstTileIndex * tileWidth + parallaxOffset
            var currentTileIndex = firstTileIndex

            val endX = cameraX + viewportWidth / 2 + tileWidth

            while (drawX < endX) {
                //abs() - for negative coordinates correctly if camera goes left
                val useTexture1 = abs(currentTileIndex) % 2 == 0

                val currentTexture = if (useTexture1) layer.texture1 else layer.texture2

                batch.draw(currentTexture, drawX, 0f, tileWidth, viewportHeight)

                drawX += tileWidth
                currentTileIndex++
            }
        }
    }

    fun dispose() {
        landscape1.dispose()
        clouds1.dispose()
        mountains1.dispose()
        landscape2.dispose()
        clouds2.dispose()
        mountains2.dispose()
    }
}

