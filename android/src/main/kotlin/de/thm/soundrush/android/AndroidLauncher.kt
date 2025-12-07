package de.thm.soundrush.android

import android.os.Bundle

import com.badlogic.gdx.backends.android.AndroidApplication
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import de.thm.soundrush.Main

class AndroidLauncher : AndroidApplication() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val config = AndroidApplicationConfiguration().apply {
            useImmersiveMode = true

            // --- AUDIO FIX (Android spezifisch) ---
            // Auf Android heißt die Variable anders:
            maxSimultaneousSounds = 32

            // HINWEIS: 'audioDeviceBufferCount' gibt es unter Android nicht in der Config.
            // Android managed den Puffer selbst. Deswegen sind unsere Code-Fixes
            // (0.01f Lautstärke und OGG-Dateien) umso wichtiger!

            // --- PERFORMANCE ---
            useCompass = false
            useAccelerometer = false
        }

        initialize(Main(), config)
    }
}
