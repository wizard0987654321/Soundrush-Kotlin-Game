#!/usr/bin/env python3
"""Debug MIDI tempo and timing"""

import mido
import sys

if len(sys.argv) < 2:
    print("Usage: python debug_midi_tempo.py file.mid")
    sys.exit(1)

mid = mido.MidiFile(sys.argv[1])

print(f"MIDI File: {sys.argv[1]}")
print(f"Ticks per beat: {mid.ticks_per_beat}")
print(f"Number of tracks: {len(mid.tracks)}")
print()

# Check for tempo changes
print("=" * 60)
print("TEMPO EVENTS:")
print("=" * 60)

for i, track in enumerate(mid.tracks):
    tick = 0
    for msg in track:
        tick += msg.time
        if msg.type == 'set_tempo':
            tempo_us = msg.tempo
            bpm = 60000000 / tempo_us
            print(f"Track {i}, Tick {tick}: Tempo = {bpm:.2f} BPM ({tempo_us} µs/beat)")

print()
print("=" * 60)
print("FIRST 10 NOTE EVENTS (merged):")
print("=" * 60)

msgs = mido.merge_tracks(mid.tracks)
tick = 0
count = 0

for msg in msgs:
    tick += msg.time
    if msg.type == 'note_on' and msg.velocity > 0:
        print(f"Tick {tick:6d}, Channel {msg.channel}, Note {msg.note:3d}, Velocity {msg.velocity:3d}")
        count += 1
        if count >= 10:
            break

print()
print("=" * 60)
print("TIME SIGNATURE & KEY SIGNATURE:")
print("=" * 60)

for i, track in enumerate(mid.tracks):
    for msg in track:
        if msg.type == 'time_signature':
            print(f"Track {i}: Time signature = {msg.numerator}/{msg.denominator}")
        if msg.type == 'key_signature':
            print(f"Track {i}: Key signature = {msg.key}")
