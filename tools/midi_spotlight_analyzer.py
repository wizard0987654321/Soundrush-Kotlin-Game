#!/usr/bin/env python3
"""
MIDI Spotlight Analyzer - SMART MELODY VERSION
==============================================
Lösung für Flat-Velocity MIDIs:
- Erkennt automatisch, ob die Lautstärke variiert.
- Falls Lautstärke gleich ("Flat"): Nutzt Pitch (Höhe) und Duration (Länge) zur Auswahl.
- Falls Lautstärke dynamisch: Nutzt Velocity + Pitch.
- Behält den "First Note Priority" bei (wichtig für das Taktgefühl).
"""

import mido
import json
import argparse
import os
import bisect
from statistics import median, stdev

# -----------------------------
# Config
# -----------------------------
MERGE_BASES = {"piano", "strings", "choir", "brass", "guitar", "synth", "keys"} 
TWO_LANE_INSTRUMENTS = {"piano", "guitar", "synth_lead", "keys"}

# -----------------------------
# Precision Core
# -----------------------------
class TempoMap:
    def __init__(self, mid):
        self.tpq = mid.ticks_per_beat
        events = []
        for track in mid.tracks:
            t = 0
            for msg in track:
                t += msg.time
                if msg.type == 'set_tempo': events.append((t, msg.tempo))
        events.sort(key=lambda x: x[0])
        self.segments = []
        curr_tick, curr_time, curr_tempo = 0, 0.0, 500000
        if not events or events[0][0] > 0: events.insert(0, (0, curr_tempo))
        for tick, tempo in events:
            if tick > curr_tick:
                dur = (tick - curr_tick) * (curr_tempo / self.tpq) / 1000000.0
                self.segments.append({'st': curr_tick, 'mt': curr_tempo/self.tpq, 'time': curr_time})
                curr_time += dur
                curr_tick = tick
            curr_tempo = tempo
        self.segments.append({'st': curr_tick, 'mt': curr_tempo/self.tpq, 'time': curr_time})
        self.starts = [s['st'] for s in self.segments]

    def tick_to_time(self, tick):
        idx = bisect.bisect_right(self.starts, tick) - 1
        s = self.segments[max(0, idx)]
        return s['time'] + ((tick - s['st']) * s['mt'] / 1000000.0)

# -----------------------------
# Parsing
# -----------------------------
def get_name(prog, ch):
    if ch == 9: return "drums"
    if 0<=prog<8: return "piano"
    if 16<=prog<24: return "organ"
    if 24<=prog<32: return "guitar"
    if 40<=prog<52: return "strings"
    if 56<=prog<64: return "brass"
    if 80<=prog<88: return "synth_lead"
    return "unknown"

def parse_midi(path):
    mid = mido.MidiFile(path, clip=True)
    tmap = TempoMap(mid)
    notes = []

    # Extract track names from MIDI
    track_names = {}
    for i, track in enumerate(mid.tracks):
        for msg in track:
            if msg.type == 'track_name':
                track_names[i] = msg.name
                break

    msgs = mido.merge_tracks(mid.tracks)
    progs = {i:0 for i in range(16)}
    active = {}
    tick = 0

    for msg in msgs:
        tick += msg.time
        if msg.type == 'program_change':
            progs[msg.channel] = msg.program
        elif msg.type == 'note_on' and msg.velocity > 0:
            active[(msg.channel, msg.note)] = (tmap.tick_to_time(tick), msg.velocity, progs[msg.channel], msg.channel)
        elif msg.type == 'note_off' or (msg.type == 'note_on' and msg.velocity == 0):
            k = (msg.channel, msg.note)
            if k in active:
                s, vel, p, ch = active.pop(k)
                e = tmap.tick_to_time(tick)
                dur = e - s
                if dur > 0.02:
                    base = get_name(p, ch)
                    for m in MERGE_BASES:
                        if m in base: base = m

                    # Keep channels separate (don't merge)
                    track_name = f"{base}_ch{ch}"
                    notes.append({
                        "name": track_name,
                        "t": s,
                        "d": dur,
                        "p": msg.note,
                        "v": vel,
                        "channel": ch,
                        "program": p
                    })

    return notes, track_names

def group_tracks(notes):
    g = {}
    for n in notes:
        if n["name"] not in g: g[n["name"]] = []
        g[n["name"]].append(n)
    return g

# -----------------------------
# INTELLIGENT REDUCTION
# -----------------------------

def calculate_importance(note, is_flat_velocity, bucket_start_time):
    """
    Berechnet einen Score, wie wichtig eine Note ist.
    """
    score = 0.0
    
    # 1. PITCH (Tonhöhe): Hohe Noten sind meistens die Melodie
    # (Faktor 1.0)
    score += note["p"] * 1.0
    
    # 2. DURATION (Länge): Lange Noten sind wichtiger als kurze Stolper-Noten
    # (Sehr starker Faktor, wenn Velocity fehlt)
    score += note["d"] * 50.0 
    
    # 3. VELOCITY (Lautstärke): Nur nutzen, wenn sie variiert
    if not is_flat_velocity:
        score += note["v"] * 2.0
        
    # 4. TIMING PRIORITY (WICHTIG!)
    # Noten, die früher im Zeitfenster sind (näher am Beat), werden bevorzugt.
    # Sonst fühlt sich das Spiel "laggy" an.
    time_offset = note["t"] - bucket_start_time
    # Bestrafe Verspätung: Pro 0.1s Verspätung ziehen wir massiv Punkte ab.
    score -= time_offset * 500.0 
    
    return score

def smart_reduce(notes, target_nps):
    if not notes: return []
    notes.sort(key=lambda x: x["t"])
    
    # Check Velocity Variance
    velocities = [n["v"] for n in notes]
    is_flat_velocity = False
    if len(velocities) > 10:
        # Wenn fast alle Noten gleich laut sind (Standardabweichung < 5)
        if stdev(velocities) < 5.0:
            is_flat_velocity = True
            print("  -> Info: Flat Velocity detected. Using Pitch/Duration logic.")
    
    bucket_size = 1.0 / target_nps
    filtered = []
    
    start_time = notes[0]["t"]
    end_time = notes[-1]["t"]
    current_bucket_start = start_time
    
    note_idx = 0
    while current_bucket_start < end_time:
        bucket_end = current_bucket_start + bucket_size
        bucket_notes = []
        
        # Sammle Noten im Fenster
        while note_idx < len(notes) and notes[note_idx]["t"] < bucket_end:
            bucket_notes.append(notes[note_idx])
            note_idx += 1
            
        if bucket_notes:
            # Beste Note auswählen basierend auf Score
            winner = max(bucket_notes, key=lambda n: calculate_importance(n, is_flat_velocity, current_bucket_start))
            
            # WICHTIG: Akkorde auflösen
            # Wenn es im Bucket eine andere Note gibt, die fast zur GLEICHEN Zeit startet
            # (< 0.05s Unterschied), aber viel höher ist, nehmen wir die höhere.
            # (Das korrigiert Fälle, wo der Daumen vor dem kleinen Finger spielt).
            simultaneous_notes = [n for n in bucket_notes if abs(n["t"] - winner["t"]) < 0.05]
            if len(simultaneous_notes) > 1:
                winner = max(simultaneous_notes, key=lambda n: n["p"]) # Nimm den höchsten Ton des Akkords
                
            filtered.append(winner)
            
        current_bucket_start += bucket_size
        
    return filtered

# -----------------------------
# Export
# -----------------------------

def generate(tracks, inst, nps, offset):
    raw = tracks.get(inst, [])
    playable = smart_reduce(raw, nps)
    
    out = []
    if playable:
        # Lane Split Median based only on selected notes
        med_p = median([n["p"] for n in playable])
        
        for i, n in enumerate(playable):
            t = n["t"] + offset
            if t < 0: continue
            
            lane = 1 if n["p"] >= med_p else 0
            
            out.append({
                "id": i,
                "time": round(t, 3),
                "duration": round(n["d"], 3),
                "lane": lane,
                "instrument": inst
            })
    return out

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("midi_file")
    parser.add_argument("-o", "--output", default=".")
    parser.add_argument("--nps", type=float, default=4.0, help="Max Notes Per Second (Difficulty)")
    parser.add_argument("--offset", type=float, default=0.0, help="Start offset in seconds (use only if needed)")
    parser.add_argument("--prefer", default="piano")
    parser.add_argument("--auto", action="store_true", help="Skip interactive selection")
    args = parser.parse_args()

    print(f"Reading {args.midi_file}...")
    try:
        notes, track_names = parse_midi(args.midi_file)
    except Exception as e:
        return print(e)

    tracks = group_tracks(notes)

    candidates = list(tracks.keys())
    if not candidates: return print("No tracks found.")

    # Show MIDI track names if available
    if track_names:
        print("\n" + "=" * 60)
        print("MIDI TRACK NAMES (from file):")
        print("=" * 60)
        for idx, name in track_names.items():
            print(f"  Track {idx}: {name}")
        print("=" * 60)

    # Interactive Track Selection
    if not args.auto:
        print("\n" + "=" * 60)
        print("FOUND INSTRUMENT CHANNELS:")
        print("=" * 60)
        sorted_tracks = sorted(candidates, key=lambda c: len(tracks[c]), reverse=True)

        for i, track_name in enumerate(sorted_tracks, 1):
            channel_notes = tracks[track_name]
            note_count = len(channel_notes)

            # Get program number and note range
            if channel_notes:
                program = channel_notes[0].get("program", 0)
                pitches = [n["p"] for n in channel_notes]
                min_pitch = min(pitches)
                max_pitch = max(pitches)

                print(f"  [{i}] {track_name.upper():<20} ({note_count} notes)")
                print(f"      Program: {program:<3} | Pitch range: {min_pitch}-{max_pitch} | Channel: {channel_notes[0]['channel']}")

        print("=" * 60)

        # User Input
        while True:
            try:
                choice = input(f"\nSelect spotlight instrument [1-{len(sorted_tracks)}]: ").strip()
                idx = int(choice) - 1
                if 0 <= idx < len(sorted_tracks):
                    selected = sorted_tracks[idx]
                    break
                else:
                    print(f"Please enter a number between 1 and {len(sorted_tracks)}")
            except (ValueError, KeyboardInterrupt):
                print("\nAborted.")
                return
    else:
        # Auto-Select (old behavior)
        selected = None
        wanted = [p.strip() for p in args.prefer.split(",")]
        for w in wanted:
            for c in candidates:
                if w in c:
                    selected = c
                    break
            if selected: break

        if not selected:
            selected = max(candidates, key=lambda c: len(tracks[c]))

    print(f"\nSelected Instrument: {selected} ({len(tracks[selected])} raw notes)")

    # Show first 5 note timings for debugging
    raw_notes = tracks[selected]
    if raw_notes:
        sorted_notes = sorted(raw_notes, key=lambda n: n["t"])
        print("\nFirst 5 notes (raw MIDI times):")
        for i, note in enumerate(sorted_notes[:5]):
            print(f"  Note {i+1}: t={note['t']:.3f}s, pitch={note['p']}, duration={note['d']:.3f}s")

    # Auto-detect silence offset (first note time)
    if raw_notes and args.offset == 0.0:
        first_note_time = min(n["t"] for n in raw_notes)
        if first_note_time > 0.5:  # More than 0.5s silence at start
            print(f"\n⚠ Detected {first_note_time:.2f}s silence at start!")
            print(f"   Automatically removing silence (shifting notes to t=0)")
            args.offset = -first_note_time  # Negative offset to shift back

    data = generate(tracks, selected, args.nps, args.offset)
    
    os.makedirs(args.output, exist_ok=True)
    with open(os.path.join(args.output, "level_data.json"), "w") as f:
        json.dump(data, f, indent=2)
    
    tl = {"segments": [{"start": 0, "end": 999, "instrument": selected}], "tracks": [{"name": selected}]}
    with open(os.path.join(args.output, "spotlight_timeline.json"), "w") as f:
        json.dump(tl, f, indent=2)

    print(f"Generated {len(data)} smart rhythmic notes.")

    # Export Instructions
    print("\n" + "=" * 60)
    print("EXPORT INSTRUCTIONS FOR DAW (e.g., FL Studio, Ableton)")
    print("=" * 60)

    other_instruments = [name for name in tracks.keys() if name != selected]

    print(f"\n1. Export '{selected}.ogg':")
    print(f"   -> Solo track: {selected.upper()}")
    print(f"   -> This is the spotlight instrument (playable notes)")

    print(f"\n2. Export 'background.ogg':")
    if other_instruments:
        print(f"   -> Solo tracks: {', '.join(other_instruments).upper()}")
    else:
        print(f"   -> Solo ALL tracks EXCEPT {selected.upper()}")
    print(f"   -> This is the backing music (always plays)")

    print(f"\n3. Place both files in: {args.output}")
    print("=" * 60 + "\n")

if __name__ == "__main__":
    main()