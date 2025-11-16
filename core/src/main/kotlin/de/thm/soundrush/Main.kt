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
    private var isInitialized = false

    companion object{
        private const val TAG = "SoundRush"
        private const val WORLD_WIDTH = 16f // Minimum Width
        private const val WORLD_HEIGHT = 9f // Minimum Height

    }

    override fun create() {
        camera = OrthographicCamera() // Init Kamera
        viewport = ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT, camera) // ViewPort mit Schwarzen Rendern --> Gewählt damit keine Vorteile auf größeren Screens
        spriteBatch = SpriteBatch()
        Gdx.app.log(TAG, "Viewport created: ${WORLD_WIDTH}x${WORLD_HEIGHT}")
        backgroundTexture = Texture("images/backgrounds/background.png");



    }
    override fun render(){
        input();
        logic();
        draw();
    }
    override fun resize(width: Int, height: Int){
        viewport.update(width,height,true) // Update Screen... True Centered die Kamera
        backgroundX1 = 0f
        if (!isInitialized) {
            backgroundX1 = 0f
            backgroundX2 = viewport.worldWidth  // Fixt das First Frame Problem
            isInitialized = true

            Gdx.app.log(TAG, "Backgrounds initialized: BG1=$backgroundX1, BG2=$backgroundX2")
            Gdx.app.log(TAG, "Viewport: ${viewport.worldWidth} x ${viewport.worldHeight}")
        }


    }
    fun input() {

    }
    fun logic() {
    var delta = Gdx.graphics.deltaTime // Zeit seit letztem Frame (Wichtig für unterschiedliche FPS)
        backgroundX1 -= scrollSpeed * delta
        backgroundX2 -= scrollSpeed * delta

        if (backgroundX1 <= -viewport.worldWidth){
            backgroundX1 = backgroundX2 + viewport.worldWidth
        }
        if (backgroundX2 <= -viewport.worldWidth){
            backgroundX2 = backgroundX1 + viewport.worldWidth
        }


    }
    fun draw() {
        ScreenUtils.clear(Color.GREEN); // Best Practice Screen clearen
        viewport.apply()
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined); // Nötig damit Images am Richtigen Platz spawnen
        spriteBatch.begin();
        spriteBatch.draw(backgroundTexture, backgroundX1, 0f, viewport.worldWidth, WORLD_HEIGHT);
        spriteBatch.draw(backgroundTexture, backgroundX2, 0f, viewport.worldWidth, WORLD_HEIGHT);
        spriteBatch.end();
    }



}
