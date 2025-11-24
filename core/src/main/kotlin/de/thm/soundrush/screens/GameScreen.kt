package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ExtendViewport
import de.thm.soundrush.entities.Background
import de.thm.soundrush.systems.LaneSystem
import de.thm.soundrush.utils.Constants

class GameScreen: Screen {
    private lateinit var viewport: ExtendViewport // LateInit für gute Speicherverwaltung verwenden
    private lateinit var camera: OrthographicCamera // Kamera für 2D Spiele,
    private lateinit var batch: SpriteBatch
    private lateinit var background: Background
    private lateinit var laneSystem : LaneSystem
    private lateinit var shapeRenderer: ShapeRenderer // Für Formen
    override fun show() {
        camera = OrthographicCamera()
        viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)
        batch = SpriteBatch()
        shapeRenderer = ShapeRenderer()
        laneSystem = LaneSystem(Constants.WORLD_HEIGHT, 5,)

        // Entities erstellen

        val bgTexture1 = Texture("images/backgrounds/sharedLandscape.png")
        val bgTexture2 = Texture("images/backgrounds/mountains1.1.png")
        val bgTexture3 = Texture("images/backgrounds/cloudsAndDrones1.1.png")
        val bgTexture4 = Texture("images/backgrounds/sharedLandscape.png")
        val bgTexture5 = Texture("images/backgrounds/mountains1.2.png")
        val bgTexture6 = Texture("images/backgrounds/cloudsAndDrones1.2.png")

        background = Background(bgTexture1, bgTexture2, bgTexture3, bgTexture4, bgTexture5, bgTexture6, Constants.WORLD_HEIGHT)
        Gdx.app.log("LaneSystem", " ${laneSystem.laneHeight}")


    }

    override fun render(delta: Float) {

        ScreenUtils.clear(Color.BLACK);
        background.update(delta, viewport.worldWidth)
        viewport.apply()
        batch.setProjectionMatrix(viewport.getCamera().combined);

        batch.begin()
        background.render(batch, viewport.worldWidth, viewport.worldHeight)
        batch.end()
        // Formen Rendern
        shapeRenderer.projectionMatrix = viewport.camera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line)  // ← Wichtig!
        laneSystem.render(shapeRenderer, viewport.worldWidth)
        shapeRenderer.end()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        background.initialize(viewport.worldWidth)
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}

    override fun dispose() {
        background.dispose()

        batch.dispose()
    }
}
