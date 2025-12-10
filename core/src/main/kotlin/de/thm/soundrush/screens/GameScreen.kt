package de.thm.soundrush.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Circle
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ExtendViewport
import com.badlogic.gdx.utils.viewport.ScreenViewport
import de.thm.soundrush.entities.*
import de.thm.soundrush.systems.AudioManager
import de.thm.soundrush.systems.LevelManager
import de.thm.soundrush.systems.LaneSystem
import de.thm.soundrush.utils.Constants
import kotlin.math.abs
import kotlin.math.max

class GameScreen(val levelPath: String, val audioBackPath: String, val audioLeadPath: String, val levelId: Int) : Screen {

    // --- 1. GRAFIK & KAMERA (SPIELWELT) ---
    private val camera = OrthographicCamera()
    private val viewport = ExtendViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera)
    private val batch = SpriteBatch()
    private val shapeRenderer = ShapeRenderer()

    // --- 2. GRAFIK & KAMERA (UI) ---
    private val uiCamera = OrthographicCamera()
    private val uiViewport = ScreenViewport(uiCamera)

    // UI Elemente (Hitboxen)
    private val actionButtonCircle = Circle() // Rechts (Trigger)
    private val upButtonCircle = Circle()     // Links Oben (Move Up)
    private val downButtonCircle = Circle()   // Links Unten (Move Down)

    // UI Einstellungen
    private val buttonRadius = 110f
    private val buttonPaddingX = 120f
    private val buttonPaddingY = 180f // Abstand der linken Buttons zur Mitte

    // --- 3. LOGIK & SYSTEMS ---
    private val laneSystem = LaneSystem(Constants.WORLD_HEIGHT, 5)
    private val audioManager = AudioManager()
    private val levelManager = LevelManager(laneSystem)

    private lateinit var player: Player
    private lateinit var background: Background

    private var isPlaying = false
    private var startTimer = 0f

    // Status für Input
    private var actionTriggeredThisFrame = false

    // Visuelles Feedback für Buttons (Leuchten beim Drücken)
    private var isActionPressedVis = false
    private var isUpPressedVis = false
    private var isDownPressedVis = false

    // LATENZ & TIMING KONFIGURATION
    // 0.15f = 150ms Korrektur. Erhöhen, wenn Spieler optisch zu weit vorne ist.
    private val AUDIO_LATENCY_OFFSET = 0.15f

    // HIT OFFSET: Wo ist die "Nase" des Spielers? (Pixel)
    private val HIT_BOX_OFFSET = 40f
    // HIT WINDOW: Wie viel Toleranz beim Treffen? (Pixel)
    private val HIT_WINDOW = 130f

    override fun show() {
        // --- INPUT SETUP ---
        val multiplexer = InputMultiplexer()

        // Wir brauchen nur noch den InputAdapter für Buttons.
        // KEIN GestureDetector mehr (Swipe ist weg).
        val uiInputProcessor = object : InputAdapter() {

            override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                // Koordinaten in UI-Welt umrechnen (0,0 ist unten links)
                val touchPos = Vector3(screenX.toFloat(), screenY.toFloat(), 0f)
                uiViewport.unproject(touchPos)

                // 1. RECHTS: ACTION BUTTON
                if (actionButtonCircle.contains(touchPos.x, touchPos.y)) {
                    actionTriggeredThisFrame = true
                    isActionPressedVis = true
                    return true
                }

                // 2. LINKS OBEN: MOVE UP
                if (upButtonCircle.contains(touchPos.x, touchPos.y)) {
                    player.moveUp()
                    isUpPressedVis = true
                    return true
                }

                // 3. LINKS UNTEN: MOVE DOWN
                if (downButtonCircle.contains(touchPos.x, touchPos.y)) {
                    player.moveDown()
                    isDownPressedVis = true
                    return true
                }

                return false
            }

            override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
                // Visuelles Feedback zurücksetzen (für alle, einfachheitshalber)
                // Wir wissen nicht welcher Pointer losgelassen wurde, also resetten wir Visuals beim nächsten Frame logic
                // oder wir machen es simpel:
                isActionPressedVis = false
                isUpPressedVis = false
                isDownPressedVis = false
                return super.touchUp(screenX, screenY, pointer, button)
            }

            // PC Steuerung (Fallback)
            override fun keyDown(keycode: Int): Boolean {
                when(keycode) {
                    com.badlogic.gdx.Input.Keys.SPACE -> {
                        actionTriggeredThisFrame = true
                        isActionPressedVis = true
                    }
                    com.badlogic.gdx.Input.Keys.UP, com.badlogic.gdx.Input.Keys.W -> {
                        player.moveUp()
                        isUpPressedVis = true
                    }
                    com.badlogic.gdx.Input.Keys.DOWN, com.badlogic.gdx.Input.Keys.S -> {
                        player.moveDown()
                        isDownPressedVis = true
                    }
                }
                return true
            }

            override fun keyUp(keycode: Int): Boolean {
                when(keycode) {
                    com.badlogic.gdx.Input.Keys.SPACE -> isActionPressedVis = false
                    com.badlogic.gdx.Input.Keys.UP, com.badlogic.gdx.Input.Keys.W -> isUpPressedVis = false
                    com.badlogic.gdx.Input.Keys.DOWN, com.badlogic.gdx.Input.Keys.S -> isDownPressedVis = false
                }
                return true
            }
        }

        multiplexer.addProcessor(uiInputProcessor)
        Gdx.input.inputProcessor = multiplexer

        // --- OBJEKTE LADEN ---
        player = Player(Texture("sprites/testimage.png"), laneSystem)

        // Hintergrund Platzhalter
        val landscape = Texture("images/backgrounds/test_forest_background.png")
        background = Background(landscape, landscape, landscape, landscape, landscape, landscape, Constants.WORLD_HEIGHT)

        levelManager.loadLevel(levelPath)
        audioManager.load(audioBackPath, audioLeadPath)
    }

    override fun render(delta: Float) {
        updateLogic(delta)
        draw()

        // Trigger für Action gilt nur EINEN Frame
        actionTriggeredThisFrame = false
    }

    private fun updateLogic(delta: Float) {
        if (!isPlaying) {
            startTimer += delta
            if (startTimer > 1.0f) {
                audioManager.play()
                isPlaying = true
            }
            return
        }

        // --- AUDIO SYNC LOGIK ---
        val rawTime = audioManager.position
        val syncedTime = max(0f, rawTime - AUDIO_LATENCY_OFFSET)

        val currentX = syncedTime * Constants.SCROLL_SPEED

        // Kamera & Player Update
        camera.position.x = currentX + (viewport.worldWidth * 0.3f)
        camera.position.y = viewport.worldHeight / 2f
        camera.update()

        player.setPositionX(currentX)

        // Spawning & Cleanup
        levelManager.updateSpawning(syncedTime, 4.0f)
        levelManager.cleanUp(currentX)

        player.update(delta)

        // Kollisionen
        //checkCollisions(player.x)
        checkTiming(syncedTime)
        audioManager.update(delta)

        uiCamera.update()
    }
    private val HIT_WINDOW_TIME = 0.13f

    // AUDIO OFFSET in Sekunden
// Schiebt das Fenster, falls Audio global verzögert ist.
    private val INPUT_OFFSET = 0.0f
    private fun checkTiming(currentTime: Float) {
        var isMusicActiveThisFrame = false
        var inputUsedThisFrame = false

        // Wir addieren einen kleinen Offset zur Input-Zeit, falls nötig (Audio Lag)
        // Aber meistens reicht 'currentTime' aus updateLogic.
        val checkTime = currentTime

        for (platform in levelManager.activePlatforms) {

            // 1. Wenn Note schon erledigt -> Ignorieren (aber Musik-Status checken)
            if (platform.hasBeenPlayed) {
                isMusicActiveThisFrame = true
                continue
            }
            if (platform.isMissed) continue

            // 2. ZEIT-DIFFERENZ BERECHNEN
            // Negativ = Note ist in der Vergangenheit (verpasst)
            // Positiv = Note ist in der Zukunft (kommt noch)
            // Nahe 0 = JETZT
            val timeDiff = platform.targetTime - checkTime

            // 3. TREFFER CHECK (Ist die Differenz klein genug?)
            if (abs(timeDiff) <= HIT_WINDOW_TIME) {
                // Zeit passt! Passt auch die Lane?
                if (player.getCurrentLaneIndex() == platform.laneIndex) {

                    // Wurde gedrückt?
                    if (actionTriggeredThisFrame && !inputUsedThisFrame) {
                        platform.hasBeenPlayed = true
                        isMusicActiveThisFrame = true
                        inputUsedThisFrame = true // Klick verbraucht

                        // Optional: Bewertung
                        // if (abs(timeDiff) < 0.05f) -> PERFECT
                        // else -> GOOD
                    }
                }
            }

            // 4. MISS CHECK (Zeitbasiert)
            // Wenn timeDiff kleiner ist als -Fenster (z.B. -0.15s), ist die Note vorbei.
            else if (timeDiff < -HIT_WINDOW_TIME) {
                platform.isMissed = true
                // Sound: Miss
            }
        }

        audioManager.isMelodyActive = isMusicActiveThisFrame
    }
    private fun checkCollisions(playerX: Float) {
        // "Sweet Spot" Berechnung
        val perfectHitX = playerX + player.width + HIT_BOX_OFFSET
        val playerLane = player.getCurrentLaneIndex()
        var isMusicActiveThisFrame = false

        // NEU: Variable um sicherzustellen, dass ein Klick nur EINE Note trifft
        var inputUsedThisFrame = false

        // WICHTIG: Wir sortieren die Liste nicht, aber wir gehen davon aus,
        // dass der Loop alle prüft. Der, der am nächsten ist, sollte eigentlich gewinnen.
        // Für den Anfang reicht es, den ERSTEN Treffer zu werten und dann den Input zu sperren.

        for (platform in levelManager.activePlatforms) {
            // Ignorieren, wenn schon fertig
            if (platform.hasBeenPlayed || platform.isMissed) {
                if (platform.hasBeenPlayed) isMusicActiveThisFrame = true
                continue
            }

            // Distanz zur Note berechnen
            val distanceToNote = platform.startX - perfectHitX
            val isInHitWindow = abs(distanceToNote) < HIT_WINDOW

            // 1. TREFFER PRÜFUNG
            if (isInHitWindow) {
                if (playerLane == platform.laneIndex) {
                    // NUR WENN BUTTON GEDRÜCKT UND NOCH NICHT VERBRAUCHT
                    if (actionTriggeredThisFrame && !inputUsedThisFrame) {

                        platform.hasBeenPlayed = true
                        isMusicActiveThisFrame = true

                        // FIX: Wir "verbrauchen" den Klick.
                        // Keine weitere Note kann in diesem Frame durch denselben Klick aktiviert werden.
                        inputUsedThisFrame = true

                        // Hier: Soundeffekt "Hit" abspielen
                    }
                }
            }
            // 2. MISS PRÜFUNG (Note ist vorbei)
            else if (distanceToNote < -HIT_WINDOW) {
                platform.isMissed = true
                // Hier: Soundeffekt "Miss" abspielen
            }
        }
        audioManager.isMelodyActive = isMusicActiveThisFrame
    }

    private fun draw() {
        ScreenUtils.clear(Color.BLACK)

        // --- 1. SPIELWELT ---
        viewport.apply()
        batch.projectionMatrix = camera.combined
        shapeRenderer.projectionMatrix = camera.combined

        // Background (Feedback Farbe)
        batch.begin()
        if (audioManager.isMelodyActive) batch.setColor(1f, 1f, 1f, 1f)
        else batch.setColor(0.4f, 0.4f, 0.5f, 1f)

        background.render(batch, camera.position.x, viewport.worldWidth, viewport.worldHeight)

        batch.setColor(Color.WHITE)
        player.render(batch)
        batch.end()

        // Noten / Lanes
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)
        laneSystem.render(shapeRenderer, viewport.worldWidth, camera.position.x - viewport.worldWidth/2)
        for (platform in levelManager.activePlatforms) {
            // Culling (Nur zeichnen was im Bild ist)
            if (platform.startX > camera.position.x - viewport.worldWidth &&
                platform.startX < camera.position.x + viewport.worldWidth) {
                platform.render(shapeRenderer)
            }
        }
        shapeRenderer.end()

        // --- 2. UI (BUTTONS) ---
        uiViewport.apply()

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        shapeRenderer.projectionMatrix = uiCamera.combined
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled)

        // A) RECHTER BUTTON (TRIGGER)
        drawButton(shapeRenderer, actionButtonCircle, isActionPressedVis, Color.CYAN)
        // Symbol im rechten Button (einfacher Kreis oder Punkt)
        shapeRenderer.color = Color.WHITE
        shapeRenderer.circle(actionButtonCircle.x, actionButtonCircle.y, buttonRadius * 0.3f)


        // B) LINKER BUTTON OBEN (UP)
        drawButton(shapeRenderer, upButtonCircle, isUpPressedVis, Color.ORANGE)
        // Pfeil nach Oben zeichnen (Dreieck)
        drawArrow(shapeRenderer, upButtonCircle.x, upButtonCircle.y, buttonRadius * 0.5f, true)


        // C) LINKER BUTTON UNTEN (DOWN)
        drawButton(shapeRenderer, downButtonCircle, isDownPressedVis, Color.ORANGE)
        // Pfeil nach Unten zeichnen (Dreieck)
        drawArrow(shapeRenderer, downButtonCircle.x, downButtonCircle.y, buttonRadius * 0.5f, false)

        shapeRenderer.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)
    }

    // Hilfsfunktion zum Zeichnen der Buttons
    private fun drawButton(sr: ShapeRenderer, circle: Circle, isPressed: Boolean, baseColor: Color) {
        if (isPressed) {
            sr.color = Color(baseColor.r, baseColor.g, baseColor.b, 0.8f)
            sr.circle(circle.x, circle.y, circle.radius * 0.9f)
        } else {
            sr.color = Color(baseColor.r, baseColor.g, baseColor.b, 0.4f)
            sr.circle(circle.x, circle.y, circle.radius)
            // Ring
            sr.color = Color.WHITE
            // (Ring Code hier weggelassen für simplicity, filled circle reicht erstmal)
        }
    }

    // Hilfsfunktion für Pfeile
    private fun drawArrow(sr: ShapeRenderer, x: Float, y: Float, size: Float, pointingUp: Boolean) {
        sr.color = Color.WHITE
        val flip = if (pointingUp) 1 else -1

        // Koordinaten für Dreieck
        val p1x = x
        val p1y = y + (size * flip) // Spitze

        val p2x = x - size
        val p2y = y - (size * flip * 0.5f) // Links

        val p3x = x + size
        val p3y = y - (size * flip * 0.5f) // Rechts

        sr.triangle(p1x, p1y, p2x, p2y, p3x, p3y)
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        uiViewport.update(width, height, true)

        // --- BUTTON POSITIONIERUNG ---

        // 1. Action Button (Rechts Unten) - Bleibt gleich
        actionButtonCircle.set(
            width - buttonPaddingX,
            buttonPaddingX, // Abstand vom Boden
            buttonRadius
        )

        // 2. Linke Buttons (Jetzt weiter UNTEN verankert)

        // Abstand vom unteren Bildschirmrand für den untersten Button
        val bottomMargin = 120f
        // Abstand zwischen den beiden Pfeil-Buttons
        val buttonSpacing = 260f

        // Down Button (Links Unten) - Basis Position
        downButtonCircle.set(
            buttonPaddingX,
            bottomMargin,
            buttonRadius
        )

        // Up Button (Links "Mitte/Oben") - Über dem Down Button
        upButtonCircle.set(
            buttonPaddingX,
            bottomMargin + buttonSpacing,
            buttonRadius
        )
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() { Gdx.input.inputProcessor = null; audioManager.stop() }
    override fun dispose() {
        batch.dispose(); shapeRenderer.dispose();
        audioManager.dispose(); background.dispose(); player.texture.dispose()
    }
}
