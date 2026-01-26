# SoundRush Tools

## MIDI Spotlight Analyzer

Konvertiert MIDI-Dateien in das SoundRush Level-Format mit Spotlight-System.

### Installation

```bash
cd tools
pip install -r requirements.txt
```

### Verwendung

```bash
python midi_spotlight_analyzer.py dein_song.mid -o ../assets/levels/level_2/
```

### Optionen

| Option | Beschreibung | Standard |
|--------|--------------|----------|
| `-o, --output` | Ausgabe-Ordner | `.` |
| `-s, --segment` | Spotlight-Segment-Dauer (Sekunden) | `4.0` |
| `-v, --verbose` | Detaillierte Ausgabe | `false` |

### Output-Dateien

Das Skript erstellt:
- `level_data.json` - Noten für das Gameplay
- `spotlight_timeline.json` - Instrument-Wechsel-Info

### Audio-Dateien vorbereiten

Nach dem Analysieren zeigt das Skript, welche Audio-Dateien du brauchst:

```
REQUIRED AUDIO FILES:
  - backing.ogg    (immer erforderlich)
  - piano.ogg      (wenn Piano im Spotlight)
  - guitar.ogg     (wenn Gitarre im Spotlight)
  ...
```

**Wichtig:** Die Namen müssen exakt mit den Instrument-Namen übereinstimmen!

### Beispiel-Workflow

1. MIDI-Datei in `tools/` legen
2. Skript ausführen:
   ```bash
   python midi_spotlight_analyzer.py song.mid -o ../assets/levels/level_2/
   ```
3. Audio-Dateien erstellen (z.B. mit DAW oder MIDI-zu-Audio-Konverter)
4. Audio-Dateien in den Level-Ordner kopieren
5. Spiel starten und testen

### MIDI-Quellen

- [MuseScore](https://musescore.com/) - Kostenlose Noten mit MIDI-Export
- [FreeMidi.org](https://freemidi.org/) - Kostenlose MIDI-Dateien
- Eigene MIDI-Dateien aus DAW exportieren

### Audio aus MIDI erstellen

**Option 1: Online-Converter**
- [OnlineSequencer](https://onlinesequencer.net/)
- [SoundFont-basierte Konverter](https://www.zamzar.com/convert/midi-to-ogg/)

**Option 2: DAW (bessere Qualität)**
1. MIDI in DAW importieren (FL Studio, Ableton, etc.)
2. Jede Spur einzeln als Audio exportieren
3. In OGG konvertieren

### Ordnerstruktur für Level 2

```
assets/levels/level_2/
├── level_data.json         # Vom Skript generiert
├── spotlight_timeline.json # Vom Skript generiert
├── backing.ogg             # Hintergrund-Track (immer spielend)
├── piano.ogg               # Piano-Spur (spielt wenn im Spotlight)
├── guitar.ogg              # Gitarren-Spur (spielt wenn im Spotlight)
└── ...                     # Weitere Instrumente nach Bedarf
```
