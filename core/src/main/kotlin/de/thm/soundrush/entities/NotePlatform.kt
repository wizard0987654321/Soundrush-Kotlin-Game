package de.thm.soundrush.entities

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import de.thm.soundrush.systems.LaneSystem
import kotlin.math.max

class NotePlatform(
    val id: Int,
    val startX: Float, // Wird hier eher als Referenz genutzt, wir nutzen Time
    val laneIndex: Int,
    val width: Float, // Basis-Breite des inneren Kreises
    val midiNote: Int,
    val velocity: Int,
    laneSystem: LaneSystem,
    val targetTime: Float
) {
    var hasBeenPlayed = false
    var isMissed = false

    // Position der Lane
    private val laneY: Float = laneSystem.getLane(laneIndex).yPosition
    private val laneHeight: Float = laneSystem.laneHeight

    // Konstante für die Animation:
    // Wie viele Sekunden vorher soll der äußere Kreis erscheinen?
    private val APPROACH_DURATION = 1.5f

    // Wir übergeben jetzt die aktuelle Musik-Zeit an render()
    fun render(shapeRenderer: ShapeRenderer, currentSongTime: Float) {

        // 1. ZENTRUM BERECHNEN
        // Die Ellipse soll mittig auf der Lane und an der X-Position sein
        // Da 'startX' die linke Kante ist, addieren wir width/2
        val centerX = startX + width / 2f
        val centerY = laneY + laneHeight / 2f

        // Die Höhe der Note (etwas kleiner als die Lane)
        val baseHeight = laneHeight * 0.7f
        val baseWidth = width

        // 2. FARBE BESTIMMEN
        if (hasBeenPlayed) {
            shapeRenderer.color = Color.LIME
        } else if (isMissed) {
            shapeRenderer.color = Color.RED
        } else {
            shapeRenderer.color = Color.CYAN
        }

        // 3. INNEREN KREIS ZEICHNEN (Das Ziel)
        // ellipse(x, y, w, h) zeichnet von der Ecke unten-links.
        // Wir müssen also vom Zentrum zurückrechnen.
        shapeRenderer.ellipse(
            centerX - baseWidth / 2f,
            centerY - baseHeight / 2f,
            baseWidth,
            baseHeight
        )

        // 4. ÄUSSEREN KREIS (APPROACH CIRCLE) ZEICHNEN
        // Nur zeichnen, wenn die Note noch nicht gespielt wurde und wir nah dran sind
        if (!hasBeenPlayed && !isMissed) {
            val timeDiff = targetTime - currentSongTime

            // Nur zeichnen, wenn wir im Zeitfenster sind (z.B. 1.5 sekunden vorher)
            // und noch nicht vorbei (timeDiff > 0)
            if (timeDiff in 0f..APPROACH_DURATION) {

                // Fortschritt berechnen:
                // Bei 1.5s -> Scale groß (z.B. 2.0x)
                // Bei 0.0s -> Scale normal (1.0x)
                val scaleFactor = 1f + (timeDiff / APPROACH_DURATION) * 1.5f // * 1.5 bestimmt Startgröße

                val animWidth = baseWidth * scaleFactor
                val animHeight = baseHeight * scaleFactor

                // Etwas transparenter machen (optional, wenn Alpha blend an ist)
                // shapeRenderer.color = Color(0f, 1f, 1f, 0.5f)

                shapeRenderer.ellipse(
                    centerX - animWidth / 2f,
                    centerY - animHeight / 2f,
                    animWidth,
                    animHeight
                )
            }
        }
    }
}
