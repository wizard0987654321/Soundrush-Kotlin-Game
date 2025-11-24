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
    private data class ParallaxLayer(
        val texture: Texture,
        val scrollSpeed: Float,
        var x1: Float = 0f,
        var x2: Float = 0f
    )

    private val layersFirstPic: List<ParallaxLayer>
    private val layersSecondPic: List<ParallaxLayer>
    private var isInitialized = false

    init {
        // textur1 is the slowest, texture3 fastest.
        layersFirstPic = listOf(
            ParallaxLayer(texture1, Constants.SCROLL_SPEED * 0.5f),
            ParallaxLayer(texture2, Constants.SCROLL_SPEED * 0.75f),
            ParallaxLayer(texture3, Constants.SCROLL_SPEED * 1.0f)
        )
        layersSecondPic = listOf(
            ParallaxLayer(texture4, Constants.SCROLL_SPEED * 0.5f),
            ParallaxLayer(texture5, Constants.SCROLL_SPEED * 0.75f),
            ParallaxLayer(texture6, Constants.SCROLL_SPEED * 1.0f)
        )
    }

    fun initialize(viewportWidth: Float) {
        if (!isInitialized) {
            layersFirstPic.forEach { layer ->
                layer.x1 = 0f
                layer.x2 = viewportWidth
            }
            layersSecondPic.forEach { layer ->
                layer.x1 = 0f
                layer.x2 = viewportWidth
            }
            isInitialized = true
        }
    }

    fun update(delta: Float, viewportWidth: Float) {
        layersFirstPic.forEach { layer ->
            layer.x1 -= layer.scrollSpeed * delta
            layer.x2 -= layer.scrollSpeed * delta

            if (layer.x1 <= -viewportWidth) {
                layer.x1 = layer.x2 + viewportWidth
            }
            if (layer.x2 <= -viewportWidth) {
                layer.x2 = layer.x1 + viewportWidth
            }
        }

        layersSecondPic.forEach { layer ->
            layer.x1 -= layer.scrollSpeed * delta
            layer.x2 -= layer.scrollSpeed * delta

            if (layer.x1 <= -viewportWidth) {
                layer.x1 = layer.x2 + viewportWidth
            }
            if (layer.x2 <= -viewportWidth) {
                layer.x2 = layer.x1 + viewportWidth
            }
        }
    }

    fun render(batch: SpriteBatch, viewportWidth: Float, worldHeight: Float) {
        layersFirstPic.forEach { layer ->
            batch.draw(layer.texture, layer.x1, 0f, viewportWidth, worldHeight)
        }
        layersSecondPic.forEach { layer ->
            batch.draw(layer.texture, layer.x2, 0f, viewportWidth, worldHeight)
        }
    }

    fun dispose() {
        layersFirstPic.forEach { it.texture.dispose() }
        layersSecondPic.forEach { it.texture.dispose() }
    }
}
