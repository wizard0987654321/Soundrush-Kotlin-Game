package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch

class Background(
    private val landscape: Texture,
    private val clouds: Texture,
    private val mountains: Texture,
    private val worldHeight: Float
) {
    private data class ParallaxLayer(
        val texture: Texture,
        val speedFactor: Float
    )

    // Reihenfolge: Hinten → Vorne
    private val layers: List<ParallaxLayer> = listOf(
        ParallaxLayer(landscape, 0.85f),  // 1. Hinten - Grundhintergrund (nicht transparent)
        ParallaxLayer(clouds, 0.2f),      // 2. Darüber - Wolken (transparent)
        ParallaxLayer(mountains, 0.5f)    // 3. Ganz vorne - Berge (transparent)
    )

    fun render(batch: SpriteBatch, cameraX: Float, viewportWidth: Float, viewportHeight: Float) {
        layers.forEach { layer ->
            val parallaxOffset = cameraX * (1f - layer.speedFactor)
            val effectiveCameraX = cameraX - parallaxOffset
            val startX = effectiveCameraX - viewportWidth / 2

            val tileWidth = viewportWidth
            val firstTileIndex = Math.floor((startX / tileWidth).toDouble()).toInt()
            var drawX = firstTileIndex * tileWidth + parallaxOffset

            // Zeichne genug Tiles um den Viewport zu füllen
            val endX = cameraX + viewportWidth / 2 + tileWidth
            while (drawX < endX) {
                batch.draw(layer.texture, drawX, 0f, tileWidth, viewportHeight)
                drawX += tileWidth
            }
        }
    }

    fun dispose() {
        landscape.dispose()
        clouds.dispose()
        mountains.dispose()
    }
}
