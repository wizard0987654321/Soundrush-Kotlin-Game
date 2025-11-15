package de.thm.soundrush

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.FitViewport
import com.badlogic.gdx.utils.viewport.ExtendViewport

class Main : ApplicationAdapter() {
    private lateinit var viewport: ExtendViewport // LateInit für gute Speicherverwaltung verwenden
    private lateinit var camera: OrthographicCamera // Kamera für 2D Spiele,
    private lateinit var spriteBatch: SpriteBatch
    private lateinit var backgroundTexture: Texture
    private var backgroundX1 = 0f
    private var backgroundX2 = 0f
    private var scrollSpeed = 3f

    companion object{
        private const val TAG = "SoundRush"
        private const val WORLD_WIDTH = 16f //
        private const val WORLD_HEIGHT = 9f //

    }

    override fun create() {
        camera = OrthographicCamera() // Init Kamera
        viewport = ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT, camera) // ViewPort mit Schwarzen Rendern --> Gewählt damit keine Vorteile auf größeren Screens
        spriteBatch = SpriteBatch()
        Gdx.app.log(TAG, "Viewport created: ${WORLD_WIDTH}x${WORLD_HEIGHT}")
        backgroundTexture = Texture("images/backgrounds/neon_background.png");

        backgroundX1 = 0f
        backgroundX2 = WORLD_WIDTH

    }
    override fun render(){
        input();
        logic();
        draw();
    }
    override fun resize(width: Int, height: Int){
        viewport.update(width,height,true) // Update Screen... True Centered die Kamera
    }
    fun input() {

    }
    fun logic() {
    var delta = Gdx.graphics.deltaTime // Zeit seit letztem Frame (Wichtig für unterschiedliche FPS)
        backgroundX1 -= scrollSpeed * delta
        backgroundX2 -= scrollSpeed * delta

        if (backgroundX1 <= -WORLD_WIDTH){
            backgroundX1 = backgroundX2 + WORLD_WIDTH
        }
        if (backgroundX2 <= -WORLD_WIDTH){
            backgroundX2 = backgroundX1 + WORLD_WIDTH
        }

    }
    fun draw() {
        ScreenUtils.clear(Color.GREEN); // Best Practice Screen clearen
        viewport.apply()
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined); // Nötig damit Images am Richtigen Platz spawnen
        spriteBatch.begin();
        spriteBatch.draw(backgroundTexture, backgroundX1, 0f, WORLD_WIDTH, WORLD_HEIGHT);
        spriteBatch.draw(backgroundTexture, backgroundX2, 0f, WORLD_WIDTH, WORLD_HEIGHT);
        spriteBatch.end();
    }



}
