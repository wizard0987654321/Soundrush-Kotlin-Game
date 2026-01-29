package de.thm.soundrush.gameplay.entities

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.Animation
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.badlogic.gdx.utils.Array
import de.thm.soundrush.gameplay.systems.LaneLayout
import de.thm.soundrush.util.Constants
import kotlin.math.roundToInt
import kotlin.math.sin

class Player(
    private val textureCyan: Texture,
    private val textureMagenta: Texture,
    private val backsideTexture: Texture,
    private val laneLayout: LaneLayout
) {
    // player body size
    val width = laneLayout.laneHeight * 0.9f
    val height = Constants.WORLD_HEIGHT * 0.4f

    // player base position
    val x = Constants.PLAYER_X
    val y: Float = (Constants.WORLD_HEIGHT / 2f) - (height / 2f)

    var currentLane: Int = 1
    private var recoilOffset = 0f
    private val recoverySpeed = 4f
    private val baseX = Constants.PLAYER_X

    private val backsideAnimation: Animation<TextureRegion>
    private var stateTime = 0f

    init {
        // jetpack sprite sheet cutting (offset, frame size, count)
        val manualOffsetX = 2
        val frameWidth = 64
        val frameHeight = 35
        val frameCount = 27

        val exactStride = backsideTexture.width.toFloat() / frameCount.toFloat()

        backsideTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)

        val frames = Array<TextureRegion>()

        for (i in 0 until frameCount) {
            var frameX = (i * exactStride).roundToInt() + manualOffsetX
            val frameY = 0

            if (frameX < 0) frameX = 0
            if (frameX + frameWidth > backsideTexture.width) {
                frameX = backsideTexture.width - frameWidth
            }

            frames.add(TextureRegion(backsideTexture, frameX, frameY, frameWidth, frameHeight))
        }

        if (frames.size == 0) {
            frames.add(TextureRegion(backsideTexture, 0, 0, backsideTexture.width, backsideTexture.height))
        }

        // animation speed
        val frameDuration = 0.08f
        backsideAnimation = Animation(frameDuration, frames, Animation.PlayMode.LOOP)
    }

    fun update(delta: Float) {
        stateTime += delta

        if (recoilOffset > 0) {
            recoilOffset -= recoverySpeed * delta
            if (recoilOffset < 0) recoilOffset = 0f
        }
    }

    fun triggerRecoil() { recoilOffset = 0.5f }

    fun warmup(batch: SpriteBatch) {
        batch.setColor(1f, 1f, 1f, 0f)
        batch.draw(textureCyan, -1000f, -1000f)
        batch.draw(textureMagenta, -1000f, -1000f)
        batch.setColor(1f, 1f, 1f, 1f)
    }

    fun render(batch: SpriteBatch) {
        val anchorX = baseX - recoilOffset

        // floating effect (speed * 3f, amplitude * 0.17f)
        val floatOffset = sin(stateTime * 3f) * 0.17f

        val jetpackDrawX = anchorX

        // jetpack size (relative to player width/height)
        val jWidth = width * 0.5f
        val jHeight = height * 0.45f

        if (backsideAnimation.keyFrames.isNotEmpty()) {
            val currentFrame = backsideAnimation.getKeyFrame(stateTime, true)

            // jetpack position (relative to player position)
            val jetpackY = y + (height * 0.55f)
            val jetpackOffsetX = width * 0.11f

            batch.draw(
                currentFrame,
                (jetpackDrawX - width / 2f) + jetpackOffsetX,
                jetpackY,
                jWidth,
                jHeight
            )
        }

        val bodyDrawX = anchorX + floatOffset

        val activeOverlay = if (currentLane == 1) textureCyan else textureMagenta
        batch.draw(activeOverlay, bodyDrawX - width / 2f, y, width, height)
    }

    fun getGunPosition(lane: Int): Pair<Float, Float> {
        val floatOffset = sin(stateTime * 3f) * 0.17f

        // gun/projectile start position (x offset)
        val gunX = (baseX - recoilOffset + floatOffset) + width * 0.4f

        val laneData = laneLayout.getLane(lane)
        return Pair(gunX, laneData.centerY)
    }

    fun dispose() {
        // Textures are owned by AssetManager
    }
}
