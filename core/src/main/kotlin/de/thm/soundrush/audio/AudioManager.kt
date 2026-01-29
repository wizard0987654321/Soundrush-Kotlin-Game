package de.thm.soundrush.audio

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.audio.Music
import com.badlogic.gdx.utils.JsonReader

/**
 * AudioManager for Spotlight-only levels.
 *
 * All instrument tracks are loaded from the level folder and started together.
 * The spotlight instrument is gated by player performance (isMelodyActive).
 */
class AudioManager {
    private val instrumentTracks = mutableMapOf<String, Music>()
    private var backgroundMusic: Music? = null
    private val spotlightSegments = mutableListOf<SpotlightSegment>()
    private var currentSpotlightInstrument: String = ""

    private var backgroundStem = "background"
    private val spotlightCandidates = mutableSetOf<String>()

    private var spotlightVolume = 0.9f  // Can be customized per-level
    private var backgroundVolume = 0.2f  // Can be customized per-level
    private val mutedVolume = 0.0f

    private var isPlaying = false
    private var fadeInTimer = 0f
    private var savedPosition = 0f

    var isMelodyActive = false


    val position: Float
        get() {
            val master = getMasterTrack()
            return if (master != null && master.isPlaying) master.position else savedPosition
        }

    data class SpotlightSegment(
        val start: Float,
        val end: Float,
        val instrument: String
    )

    /**
     * Load audio for a level.
     *
     * @param levelFolder Path to the level folder (e.g., "levels/level_2")
     */
    fun loadLevel(levelFolder: String, spotlightVol: Float = 0.9f, backgroundVol: Float = 0.2f) {
        // Stop and dispose all old tracks BEFORE clearing
        for ((_, music) in instrumentTracks) {
            music.stop()
            music.dispose()
        }
        instrumentTracks.clear()

        spotlightSegments.clear()
        spotlightCandidates.clear()

        backgroundMusic?.stop()
        backgroundMusic?.dispose()
        backgroundMusic = null

        // Reset playback state
        isPlaying = false
        savedPosition = 0f

        // Set per-level volume settings
        this.spotlightVolume = spotlightVol
        this.backgroundVolume = backgroundVol

        val timelinePath = "$levelFolder/spotlight_timeline.json"
        val timelineFile = Gdx.files.internal(timelinePath)
        if (timelineFile.exists()) {
            parseSpotlightTimeline(timelineFile)
        } else {
            Gdx.app.error("AudioManager", "Missing spotlight_timeline.json in $levelFolder")
        }

        if (backgroundStem.isNotBlank()) {
            val bgPath = "$levelFolder/$backgroundStem.ogg"
            val bgFile = Gdx.files.internal(bgPath)
            if (bgFile.exists()) {
                try {
                    backgroundMusic = Gdx.audio.newMusic(bgFile)
                    backgroundMusic?.isLooping = false
                    backgroundMusic?.volume = 0f
                    Gdx.app.log("AudioManager", "Loaded background stem: $backgroundStem")
                } catch (ex: Exception) {
                    Gdx.app.error("AudioManager", "Failed to load background stem: $bgPath", ex)
                }
            } else {
                Gdx.app.error("AudioManager", "Missing background stem: $bgPath")
            }
        }

        val instrumentsToLoad = if (spotlightCandidates.isNotEmpty()) {
            spotlightCandidates
        } else {
            spotlightSegments.map { it.instrument }.toSet()
        }

        for (instrument in instrumentsToLoad) {
            val trackPath = "$levelFolder/$instrument.ogg"
            val trackFile = Gdx.files.internal(trackPath)
            if (trackFile.exists()) {
                try {
                    val music = Gdx.audio.newMusic(trackFile)
                    music.isLooping = false
                    music.volume = 0f
                    instrumentTracks[instrument] = music
                    Gdx.app.log("AudioManager", "Loaded instrument: $instrument")
                } catch (ex: Exception) {
                    Gdx.app.error("AudioManager", "Failed to load instrument: $trackPath", ex)
                }
            } else {
                Gdx.app.error("AudioManager", "Missing audio file: $trackPath")
            }
        }

        if (spotlightSegments.isNotEmpty()) {
            currentSpotlightInstrument = spotlightSegments[0].instrument
        } else {
            currentSpotlightInstrument = ""
        }

        // Pre-buffer all tracks to avoid frame spike on first play()
        prebufferTracks()
    }

    /**
     * Pre-start and immediately pause all tracks to initialize OpenAL buffers
     * and streaming threads. The actual play() call later just resumes cheaply.
     */
    private fun prebufferTracks() {
        backgroundMusic?.apply {
            volume = 0f
            play()
            pause()
        }
        for ((_, music) in instrumentTracks) {
            music.volume = 0f
            music.play()
            music.pause()
        }
    }

    private fun parseSpotlightTimeline(timelineFile: com.badlogic.gdx.files.FileHandle) {
        val json = JsonReader().parse(timelineFile)
        val segmentsJson = json.get("segments")
        for (i in 0 until segmentsJson.size) {
            val seg = segmentsJson.get(i)
            spotlightSegments.add(
                SpotlightSegment(
                    start = seg.getFloat("start"),
                    end = seg.getFloat("end"),
                    instrument = seg.getString("instrument")
                )
            )
        }

        val candidatesJson = json.get("spotlightCandidates")
        if (candidatesJson != null) {
            for (i in 0 until candidatesJson.size) {
                spotlightCandidates.add(candidatesJson.getString(i))
            }
        }

        val bgStem = json.getString("backgroundStem", "")
        if (bgStem.isNotBlank()) {
            backgroundStem = bgStem
        }
    }

    fun play() {
        if (instrumentTracks.isEmpty() && backgroundMusic == null) return

        // Start all tracks together at volume 0, then fade in
        backgroundMusic?.apply {
            volume = 0f
            play()
        }
        for ((_, music) in instrumentTracks) {
            music.volume = 0f
            music.play()
        }

        isPlaying = true
        fadeInTimer = 0.5f  // Fade in over 0.5 seconds
    }

    fun pause() {
        val master = getMasterTrack() ?: return

        if (master.isPlaying || isPlaying) {
            savedPosition = master.position
        }

        backgroundMusic?.pause()
        for ((_, music) in instrumentTracks) {
            music.pause()
        }
        isPlaying = false
    }

    fun resume() {
        if (instrumentTracks.isEmpty() && backgroundMusic == null) return
        val resumePos = savedPosition.coerceAtLeast(0f)

        // Hard-resync all tracks to the saved position to avoid drift between stems
        backgroundMusic?.apply {
            stop()
            position = resumePos
            volume = 0f
            play()
        }
        for ((_, music) in instrumentTracks) {
            music.stop()
            music.position = resumePos
            music.volume = 0f
            music.play()
        }

        isPlaying = true
        fadeInTimer = 0.15f
    }

    fun update(delta: Float) {
        val master = getMasterTrack()
        if (!isPlaying || master == null || !master.isPlaying) return

        // Fade-in after initial play()
        if (fadeInTimer > 0f) {
            fadeInTimer -= delta
            val fadeProgress = 1f - (fadeInTimer / 0.5f).coerceIn(0f, 1f)

            backgroundMusic?.volume = fadeProgress * backgroundVolume
            for ((instrument, music) in instrumentTracks) {
                val isSpotlight = instrument == currentSpotlightInstrument
                val targetVol = if (isSpotlight) {
                    if (isMelodyActive) spotlightVolume else mutedVolume
                } else {
                    backgroundVolume
                }
                music.volume = fadeProgress * targetVol
            }
            return
        }

        updateSpotlight(delta)
        // No track syncing - tracks started together stay in sync naturally
    }

    private fun updateSpotlight(delta: Float) {
        val master = getMasterTrack() ?: return
        val currentTime = master.position

        val currentSegment = spotlightSegments.find {
            currentTime >= it.start && currentTime < it.end
        }

        if (currentSegment != null && currentSegment.instrument != currentSpotlightInstrument) {
            currentSpotlightInstrument = currentSegment.instrument
            Gdx.app.log("AudioManager", "Spotlight switch to: $currentSpotlightInstrument")
        }

        backgroundMusic?.volume = backgroundVolume
        for ((instrument, music) in instrumentTracks) {
            val isSpotlight = instrument == currentSpotlightInstrument
            val targetVolume = if (isSpotlight) {
                if (isMelodyActive) spotlightVolume else mutedVolume
            } else {
                backgroundVolume
            }

            val currentVolume = music.volume
            val fadeSpeed = if (targetVolume > currentVolume) 6f else 3f
            val newVolume = currentVolume + (targetVolume - currentVolume) * fadeSpeed * delta
            music.volume = newVolume.coerceIn(mutedVolume, spotlightVolume)
        }
    }

    fun stop() {
        backgroundMusic?.stop()
        for ((_, music) in instrumentTracks) {
            music.stop()
        }
        isPlaying = false
        isMelodyActive = false
        savedPosition = 0f
    }

    fun isSongFinished(): Boolean {
        val master = getMasterTrack()
        return isPlaying && master != null && !master.isPlaying
    }

    fun getCurrentInstrument(): String {
        return currentSpotlightInstrument
    }

    fun dispose() {
        backgroundMusic?.dispose()
        for ((_, music) in instrumentTracks) {
            music.dispose()
        }
        instrumentTracks.clear()
        spotlightSegments.clear()
    }

    private fun getMasterTrack(): Music? {
        return backgroundMusic ?: instrumentTracks.values.firstOrNull()
    }
}
