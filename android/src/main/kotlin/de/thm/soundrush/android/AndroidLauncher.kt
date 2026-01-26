package de.thm.soundrush.android

import android.os.Build // WICHTIG: Für den Versions-Check
import android.os.Bundle
import android.graphics.Rect // WICHTIG: Um die Bereiche zu definieren

import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import de.thm.soundrush.app.Main

class AndroidLauncher : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- DEINE BESTEHENDE LOGIK ---
        val config = AndroidApplicationConfiguration().apply {
            useImmersiveMode = true

            // --- AUDIO FIX (Android spezifisch) ---
            maxSimultaneousSounds = 32

            // --- PERFORMANCE ---
            useCompass = false
            useAccelerometer = false
        }

        initialize(Main(), config)

        // --- DAS FEHLT: GESTEN-SCHUTZ (Android 10+ / API 29) ---
        // Dies verhindert, dass schnelles Tippen/Wischen am Rand das Spiel minimiert.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                // Wir greifen auf die View des Fensters zu
                val decorView = window.decorView

                // Wir warten, bis das Layout fertig berechnet ist (.post)
                decorView.post {
                    // Wir definieren Bereiche (Rechtecke), die vom System ignoriert werden sollen.
                    // 200 Pixel Breite an den Rändern reicht meistens aus.
                    val exclusionRects = listOf(
                        Rect(0, 0, 200, decorView.height), // Linker Rand (geschützt)
                        Rect(decorView.width - 200, 0, decorView.width, decorView.height) // Rechter Rand (geschützt)
                    )

                    // Dem System mitteilen: "Hier keine Zurück-Geste auslösen!"
                    decorView.systemGestureExclusionRects = exclusionRects
                }
            } catch (e: Exception) {
                // Falls auf manchen Geräten was schiefgeht, Spiel nicht abstürzen lassen
                e.printStackTrace()
            }
        }
    }
}
