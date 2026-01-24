# AGENTS.md - AI Agent Instructions

> Instructions for AI coding assistants (Claude, Codex, Copilot, etc.)

## Project: SoundRush
A rhythm game built with **libGDX** in **Kotlin**. Players tap notes in sync with music.

## Tech Stack
- **Language**: Kotlin
- **Framework**: libGDX (game framework)
- **Build**: Gradle
- **Platforms**: Desktop (LWJGL3), Android, iOS

## Essential Commands
```bash
./gradlew lwjgl3:run      # Run game
./gradlew compileKotlin   # Check compilation
./gradlew build           # Full build
```

## Directory Structure

### Source Code: `core/src/main/kotlin/de/thm/soundrush/`
| Folder | Purpose |
|--------|---------|
| `screens/` | UI screens (menus, gameplay, results) |
| `systems/` | Game logic (input, collision, audio, scoring) |
| `entities/` | Game objects (player, notes, backgrounds) |
| `data/` | Data classes and configurations |
| `managers/` | Asset and preference management |
| `utils/` | Constants and utilities |

### Assets: `assets/`
| Folder | Contents |
|--------|----------|
| `levels/level_X/` | Level data (JSON + audio files) |
| `images/` | Sprites, backgrounds, buttons |
| `sounds/` | Sound effects |
| `music/` | Menu music |

## Architecture Overview

### Screen Flow
```
Splash → MainMenu → LevelSelection → LevelOptions → Game → Result
                          ↑                                   ↓
                          └───────────────────────────────────┘
```

### Key Classes
| Class | File | Responsibility |
|-------|------|----------------|
| `Main` | `Main.kt` | Game entry, screen management |
| `GameScreen` | `screens/GameScreen.kt` | Main gameplay loop |
| `LevelManager` | `systems/LevelManager.kt` | Note spawning from JSON |
| `AudioManager` | `systems/AudioManager.kt` | Dual-track music playback |
| `ScoreManager` | `systems/ScoreManager.kt` | Points, combos, ranks |
| `CollisionSystem` | `systems/CollisionSystem.kt` | Hit detection |
| `NotePlatform` | `entities/NotePlatform.kt` | Note rendering & state |

### Data Flow
```
JSON (level_data.json)
    ↓
LevelManager (spawns notes)
    ↓
NotePlatform (visual + timing)
    ↓
CollisionSystem (hit detection)
    ↓
ScoreManager (points) + AudioManager (melody volume)
```

## Coding Conventions

### Screens
```kotlin
class MyScreen(private val game: Main) : Screen {
    override fun show() { }      // Initialize
    override fun render(delta: Float) { }  // Update + draw
    override fun dispose() { }   // Cleanup
}
```

### Navigation
```kotlin
game.setScreenAndDispose(NewScreen(game))
```

### Viewport Standard
```kotlin
ExtendViewport(1920f, 1080f, camera)
```

### Asset Access
```kotlin
game.assets.getButton("name")    // Texture
game.assets.playClick()          // Sound
game.assets.menuMusic            // Music
```

## Level Data Format
File: `assets/levels/level_X/level_data.json`
```json
[
  {"id": 0, "time": 1.5, "duration": 0.3, "lane": 0},
  {"id": 1, "time": 2.0, "duration": 0.3, "lane": 1}
]
```
- `time`: Hit timing in seconds (synced to music)
- `lane`: 0 = bottom, 1 = top
- `duration`: Note length (currently unused for gameplay)

## Game Constants
File: `utils/Constants.kt`

| Constant | Default | Description |
|----------|---------|-------------|
| `SCROLL_SPEED` | 8.0f | Note movement speed |
| `WINDOW_PERFECT` | 0.05f | ±50ms for perfect hit |
| `WINDOW_GOOD` | 0.10f | ±100ms for good hit |
| `WINDOW_OKAY` | 0.18f | ±180ms for okay hit |
| `LANES` | 2 | Number of lanes |
| `SPAWN_AHEAD_TIME` | 3.0f | Seconds before note reaches hit zone |

## Difficulty System
File: `data/GameOptions.kt`

| Level | Speed | Score Multiplier |
|-------|-------|------------------|
| Easy | 1.0x | 1.0x |
| Medium | 1.5x | 1.5x |
| Hard | 2.0x | 2.0x |
| Expert | 2.5x | 2.5x |

## Common Modifications

### Add New Screen
1. Create `screens/NewScreen.kt`
2. Implement libGDX `Screen` interface
3. Navigate: `game.setScreenAndDispose(NewScreen(game))`

### Add New Level
1. Create `assets/levels/level_N/`
2. Add: `level_data.json`, `backing.ogg`, `melody.ogg`
3. Add background layers
4. Register in `data/LevelConfiguration.kt`

### Modify Timing/Scoring
- Hit windows: `Constants.kt` → `WINDOW_*`
- Point values: `CollisionSystem.kt` → `shoot()` method
- Ranks: `ScoreManager.kt` → `getRank()` method

### Add New Audio Track
1. Place `.ogg` file in level folder
2. Modify `AudioManager.kt` to load additional track
3. Update `Level.kt` data class if needed

## Testing
- Run with `./gradlew lwjgl3:run`
- Test on Desktop before Android/iOS
- Check logs for `Score`, `GameScreen` tags

## Do NOT
- Modify `build.gradle` without understanding libGDX setup
- Change package structure (breaks Android manifest)
- Remove `dispose()` calls (causes memory leaks)
- Use blocking calls in `render()` (causes frame drops)

## Dependencies
Managed in `gradle/libs.versions.toml`:
- libGDX (core, graphics, audio)
- Kotlin stdlib
- Platform-specific backends
