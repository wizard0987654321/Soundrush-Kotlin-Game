package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import de.thm.soundrush.utils.Constants

class Background(
    texture1: Texture,
    texture2: Texture,
    texture3: Texture,
    texture4: Texture,
    texture5: Texture,
    texture6: Texture,
    private val worldHeight: Float
) {
    // This class now holds TWO textures to form one continuous scrolling layer.
    private data class ParallaxLayer(
        val texture1: Texture,
        val texture2: Texture,
        val scrollSpeed: Float,
        var x1: Float = 0f,
        var x2: Float = 0f
    )

    private val layers: List<ParallaxLayer>
    private var isInitialized = false

    init {
        // We now have 3 layers, each composed of two textures.
        layers = listOf(
            // Slowest layer (background)
            ParallaxLayer(texture1, texture4, Constants.SCROLL_SPEED * 0.2f),
            // Medium speed layer
            ParallaxLayer(texture2, texture5, Constants.SCROLL_SPEED * 0.4f),
            // Fastest layer (foreground)
            ParallaxLayer(texture3, texture6, Constants.SCROLL_SPEED * 0.8f)
        )
    }

    fun initialize(viewportWidth: Float) {
        if (!isInitialized) {
            layers.forEach { layer ->
                // Position the two textures side-by-side
                layer.x1 = 0f
                layer.x2 = viewportWidth
            }
            isInitialized = true
        }
    }

    fun update(delta: Float, viewportWidth: Float) {
        layers.forEach { layer ->
            // Move both textures for the layer at the same speed
            layer.x1 -= layer.scrollSpeed * delta
            layer.x2 -= layer.scrollSpeed * delta

            // When one texture scrolls off-screen, reposition it to the end of the other one.
            if (layer.x1 <= -viewportWidth) {
                layer.x1 = layer.x2 + viewportWidth
            }
            if (layer.x2 <= -viewportWidth) {
                layer.x2 = layer.x1 + viewportWidth
            }
        }
    }

    fun render(batch: SpriteBatch, viewportWidth: Float, worldHeight: Float) {
        layers.forEach { layer ->
            // Draw the first texture of the layer at its position.
            batch.draw(layer.texture1, layer.x1, 0f, viewportWidth, worldHeight)
            // Draw the second texture of the layer at its position.
            batch.draw(layer.texture2, layer.x2, 0f, viewportWidth, worldHeight)
        }
    }

    fun dispose() {
        // Make sure to dispose of all textures.
        layers.forEach {
            it.texture1.dispose()
            it.texture2.dispose()
        }
    }
}
