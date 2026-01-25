#!/usr/bin/env python3
"""
MIDI Spotlight Analyzer - SCAN MODE UPDATE
==========================================
Usage:
  1. Scan file:   python midi_analyze.py song.mid --scan
  2. Generate:    python midi_analyze.py song.mid --prefer piano,strings --top 2
"""

import mido
import json
import argparse
import os
import re
import bisect
from statistics import median

# -----------------------------
# Configuration
# -----------------------------

# Welche Instrumente sollen zusammengefasst werden?
MERGE_BASES = {"piano", "strings", "choir", "brass", "guitar", "sax"} 

# Instrumente, die auf 2 Lanes verteilt werden (tief/hoch)
TWO_LANE_INSTRUMENTS = {"piano", "guitar", "choir", "synth_lead"}

# Gewichtung für die Auswahl (nur relevant wenn du nicht --prefer nutzt)
INSTRUMENT_WEIGHTS = {
    "piano": 2.5, "guitar": 2.2, "synth_lead": 2.0, "sax": 2.0,
    "strings": 0.7, "choir": 0.6, "drums": 0.05
}

# Mindest-Vorlaufzeit in Sekunden vor dem ersten Note-On
LEAD_IN_SECONDS = 5.0

# Strings: nur hohe Noten zaehlen (0.0-1.0, z.B. 0.85 = oberste 15%)
STRINGS_HIGH_PITCH_PERCENTILE = 0.85

# -----------------------------
# Helpers & Core
# -----------------------------

def sanitize_name(name: str) -> str:
    name = (name or "").strip()
    name = re.sub(r'[<>:"/\\|?*\x00-\x1F]', '', name)
    name = re.sub(r'\s+', '_', name)
    return name.lower() or "track"

def unique_name(base: str, used: dict) -> str:
    if base not in used:
        used[base] = 1
        return base
    used[base] += 1
    return f"{base}_{used[base]}"

GM_GROUPS = {
    **{p: "piano" for p in range(0, 8)},
    **{p: "glockenspiel" for p in range(8, 16)},
    **{p: "organ" for p in range(16, 24)},
    **{p: "guitar" for p in range(24, 32)},
    **{p: "bass" for p in range(32, 40)},
    **{p: "strings" for p in range(40, 46)}, 46: "harp", 47: "timpani",
    48: "strings", 49: "strings", 50: "synth_strings", 51: "synth_strings",
    52: "choir", 53: "choir", 54: "synth_voice", 55: "orchestra_hit",
    56: "trumpet", 57: "trombone", 58: "tuba", 59: "muted_trumpet",
    60: "horn", 61: "brass", 62: "synth_brass", 63: "synth_brass",
    **{p: "sax" for p in range(64, 68)}, 68: "oboe", 69: "english_horn",
    70: "bassoon", 71: "clarinet", **{p: "flute" for p in range(72, 80)},
    **{p: "synth_lead" for p in range(80, 88)}, **{p: "synth_pad" for p in range(88, 96)},
    **{p: "fx" for p in range(96, 104)}, **{p: "ethnic" for p in range(104, 112)},
    **{p: "percussion" for p in range(112, 120)}, **{p: "sound_fx" for p in range(120, 128)},
}

def program_to_name(program: int, channel: int) -> str:
    if channel == 9: return "drums"
    return GM_GROUPS.get(program, f"unknown_{program}")

def grouped_name(original: str) -> str:
    n = sanitize_name(original)
    base = n.split("_", 1)[0] if "_" in n else n
    return base if base in MERGE_BASES else n

def build_tempo_map(mid):
    default_tempo = 500000
    tpq = mid.ticks_per_beat
    merged_msgs = mido.merge_tracks(mid.tracks)
    events = [(0, default_tempo)]
    abs_tick = 0
    for msg in merged_msgs:
        abs_tick += msg.time
        if msg.type == "set_tempo": events.append((abs_tick, msg.tempo))
    
    ticks, tempos, times = [], [], []
    current_time = 0.0
    last_tick, last_tempo = 0, events[0][1]
    for tick, tempo in events:
        if tick < last_tick: continue
        dt = tick - last_tick
        current_time += (dt / tpq) * (last_tempo / 1_000_000)
        ticks.append(tick); tempos.append(tempo); times.append(current_time)
        last_tick = tick; last_tempo = tempo
    return ticks, tempos, times, tpq

def get_seconds(abs_tick, ticks, tempos, times, tpq):
    idx = bisect.bisect_right(ticks, abs_tick) - 1
    idx = max(idx, 0)
    return times[idx] + ((abs_tick - ticks[idx]) / tpq) * (tempos[idx] / 1_000_000)

def analyze_midi(midi_path, split_by_channel=False, prefer_gm=False, clip=False):
    mid = mido.MidiFile(midi_path, clip=clip)
    ticks, tempos, times, tpq = build_tempo_map(mid)
    raw_tracks = []
    used_names = {}

    # AUTO-SPLIT (Format 0 logic)
    if split_by_channel:
        print("  -> Parsing Mode: Split by Channel (Format 0/Mixed)")
        merged_iterator = mido.merge_tracks(mid.tracks)
        current_programs = {ch: 0 for ch in range(16)}
        active_notes = {}
        collected_tracks = {}
        abs_tick = 0
        
        for msg in merged_iterator:
            abs_tick += msg.time
            t = get_seconds(abs_tick, ticks, tempos, times, tpq)
            if msg.type == "program_change":
                current_programs[msg.channel] = msg.program
            elif msg.type == "note_on" and msg.velocity > 0:
                prog = current_programs[msg.channel]
                active_notes[(msg.channel, msg.note)] = (t, msg.velocity, prog)
            elif msg.type == "note_off" or (msg.type == "note_on" and msg.velocity == 0):
                key = (msg.channel, msg.note)
                if key in active_notes:
                    start, vel, prog = active_notes.pop(key)
                    dur = max(t - start, 0.05)
                    base = program_to_name(prog, msg.channel)
                    dict_key = f"{base}_{msg.channel}"
                    if dict_key not in collected_tracks:
                        collected_tracks[dict_key] = {"name": base, "program": prog, "channel": msg.channel, "notes": []}
                    collected_tracks[dict_key]["notes"].append({"pitch": msg.note, "time": start, "duration": dur, "velocity": vel})

        track_idx = 0
        for k in sorted(collected_tracks.keys()):
            data = collected_tracks[k]
            if not data["notes"]: continue
            final_name = unique_name(data["name"], used_names)
            data["notes"].sort(key=lambda n: n["time"])
            raw_tracks.append({
                "track_idx": track_idx, "name": final_name, "displayName": final_name,
                "program": data["program"], "channel": data["channel"], "notes": data["notes"]
            })
            track_idx += 1
    else:
        # PRESERVE TRACKS (Format 1)
        for track_idx, track in enumerate(mid.tracks):
            midi_name = ""
            for msg in track:
                if msg.is_meta and msg.type == "track_name":
                    midi_name = (getattr(msg, "name", "") or getattr(msg, "text", "")).strip()
                    break
            
            current_programs = {ch: 0 for ch in range(16)}
            active_notes = {}
            notes = []
            found_progs = set()
            found_chans = set()
            abs_tick = 0
            
            for msg in track:
                abs_tick += msg.time
                t = get_seconds(abs_tick, ticks, tempos, times, tpq)
                if msg.type == "program_change":
                    current_programs[msg.channel] = msg.program
                    found_progs.add(msg.program)
                elif msg.type == "note_on" and msg.velocity > 0:
                    found_chans.add(msg.channel)
                    active_notes[(msg.channel, msg.note)] = (t, msg.velocity, current_programs[msg.channel])
                elif msg.type == "note_off" or (msg.type == "note_on" and msg.velocity == 0):
                    key = (msg.channel, msg.note)
                    if key in active_notes:
                        start, vel, prog = active_notes.pop(key)
                        found_progs.add(prog)
                        notes.append({"pitch": msg.note, "time": start, "duration": max(t-start, 0.05), "velocity": vel})
            
            if not notes: continue
            main_prog = sorted(list(found_progs))[0] if found_progs else 0
            main_chan = sorted(list(found_chans))[0] if found_chans else 0
            gm_name = program_to_name(main_prog, main_chan)
            base = gm_name if (prefer_gm or not midi_name) else sanitize_name(midi_name)
            name = unique_name(base, used_names)
            notes.sort(key=lambda n: n["time"])
            raw_tracks.append({
                "track_idx": track_idx, "name": name, "displayName": midi_name or name,
                "program": main_prog, "channel": main_chan, "notes": notes
            })

    return raw_tracks

def merge_tracks(raw_tracks):
    grouped = {}
    for tr in raw_tracks:
        gname = grouped_name(tr["name"])
        if gname not in grouped:
            grouped[gname] = {"channels": set(), "programs": set(), "notes": []}
        grouped[gname]["channels"].add(tr["channel"])
        grouped[gname]["programs"].add(tr["program"])
        grouped[gname]["notes"].extend(tr["notes"])

    tracks_data = {}
    for name, g in grouped.items():
        g["notes"].sort(key=lambda n: n["time"])
        if not g["notes"]: continue
        avg_pitch = sum(n["pitch"] for n in g["notes"]) / len(g["notes"])
        tracks_data[name] = {
            "name": name, "notes": g["notes"], "total_notes": len(g["notes"]),
            "first_note_sec": g["notes"][0]["time"], "last_note_sec": g["notes"][-1]["time"],
            "avg_pitch": avg_pitch, "channels": sorted(list(g["channels"]))
        }
    return tracks_data

# -----------------------------
# Spotlight & Export
# -----------------------------

def select_top_instruments(tracks_data, top_n=4, preferred=None):
    # 1. Force preferred
    selected = []
    if preferred:
        for p in preferred:
            # Exact match first
            if p in tracks_data and p not in selected:
                selected.append(p)
            # Partial match second
            else:
                for k in tracks_data.keys():
                    if p in k and k not in selected:
                        selected.append(k)

    # 2. Fill rest with score
    scored = []
    for name, tr in tracks_data.items():
        if name in selected: continue
        duration = max(tr["last_note_sec"] - tr["first_note_sec"], 0.001)
        density = tr["total_notes"] / duration
        score = density * 50.0 + (tr.get("avg_pitch", 0)/127.0) * 100.0
        w = INSTRUMENT_WEIGHTS.get(base_family(name), 1.0)
        # Partial match weight
        for k, weight in INSTRUMENT_WEIGHTS.items():
            if k in name: w = weight
        score *= w
        scored.append((score, name))
    
    scored.sort(reverse=True, key=lambda x: x[0])
    for _, name in scored:
        if len(selected) >= top_n: break
        selected.append(name)
    return selected[:top_n]

def base_family(name):
    return name.split("_")[0]

def calculate_spotlight(tracks_data, segment_duration=2.0, candidates=None):
    if not tracks_data: return []
    max_time = max(t["notes"][-1]["time"] + t["notes"][-1]["duration"] for t in tracks_data.values())
    per_track_notes = {k: v["notes"] for k, v in tracks_data.items() if k in candidates}
    
    segments = []
    current_time = 0.0
    recent = []
    last_inst = None
    
    while current_time < max_time:
        end = current_time + segment_duration
        best_inst = None
        best_score = -1.0
        
        for inst, notes in per_track_notes.items():
            seg_notes = [n for n in notes if current_time <= n["time"] < end]
            if not seg_notes: continue
            
            # Polyphony penalty
            unique_starts = len(set(n["time"] for n in seg_notes))
            poly_ratio = len(seg_notes) / max(1, unique_starts)
            score = len(seg_notes) / (poly_ratio ** 0.8)
            
            # Weighting
            w = INSTRUMENT_WEIGHTS.get(base_family(inst), 1.0)
            score *= w
            if inst in recent: score *= 0.4
            
            if score > best_score:
                best_score = score
                best_inst = inst
        
        if best_inst:
            segments.append({"start": round(current_time, 3), "end": round(end, 3), "instrument": best_inst})
            recent.append(best_inst)
            if len(recent) > 2: recent.pop(0)
            last_inst = best_inst
        elif last_inst:
             segments.append({"start": round(current_time, 3), "end": round(end, 3), "instrument": last_inst})

        current_time = end

    # Merge
    merged = []
    for s in segments:
        if merged and merged[-1]["instrument"] == s["instrument"]: merged[-1]["end"] = s["end"]
        else: merged.append(s)
    return merged

def generate_level_data(tracks_data, segments, max_nps=None):
    out = []
    nid = 0
    piano_med = 60
    if "piano" in tracks_data:
        piano_med = median([n["pitch"] for n in tracks_data["piano"]["notes"]])

    def filter_strings_notes(notes):
        if not notes:
            return notes
        pitches = sorted(n["pitch"] for n in notes)
        if len(pitches) == 1:
            threshold = pitches[0]
        else:
            idx = int(round((len(pitches) - 1) * STRINGS_HIGH_PITCH_PERCENTILE))
            threshold = pitches[max(0, min(idx, len(pitches) - 1))]
        high = [n for n in notes if n["pitch"] >= threshold]
        if not high:
            return notes
        best_by_time = {}
        for n in high:
            t = n["time"]
            best = best_by_time.get(t)
            if best is None or n["pitch"] > best["pitch"]:
                best_by_time[t] = n
        return list(best_by_time.values())

    for seg in segments:
        inst = seg["instrument"]
        notes = [n for n in tracks_data[inst]["notes"] if seg["start"] <= n["time"] < seg["end"]]

        if base_family(inst) == "strings":
            notes = filter_strings_notes(notes)
        
        if max_nps:
            window = 1.0/max_nps
            filtered = []
            last_t = -99
            for n in sorted(notes, key=lambda x: (x["time"], -x["velocity"])):
                if n["time"] - last_t >= window:
                    filtered.append(n); last_t = n["time"]
            notes = filtered

        for n in notes:
            lane = 0
            if inst in TWO_LANE_INSTRUMENTS:
                thresh = piano_med if "piano" in inst else median([x["pitch"] for x in notes])
                lane = 1 if n["pitch"] >= thresh else 0
            out.append({"id": nid, "time": round(n["time"], 3), "duration": round(n["duration"], 3), "lane": lane, "instrument": inst})
            nid += 1
    return sorted(out, key=lambda x: (x["time"], x["lane"]))

def apply_lead_in(level_data, segments, lead_in_seconds):
    if not level_data or lead_in_seconds <= 0:
        return level_data, segments
    min_time = min(n["time"] for n in level_data)
    if min_time >= lead_in_seconds:
        return level_data, segments
    delta = round(lead_in_seconds - min_time, 3)
    for n in level_data:
        n["time"] = round(n["time"] + delta, 3)
    for seg in segments:
        seg["start"] = round(seg["start"] + delta, 3)
        seg["end"] = round(seg["end"] + delta, 3)
    return level_data, segments

# -----------------------------
# Main
# -----------------------------

def print_track_table(tracks_data):
    print(f"\n{'NAME':<20} | {'NOTES':<6} | {'CHANNELS':<10} | {'AVG PITCH':<10} | {'RANGE (sec)':<15}")
    print("-" * 75)
    for name, data in sorted(tracks_data.items(), key=lambda x: -x[1]["total_notes"]):
        chans = ",".join(map(str, data['channels']))
        rng = f"{data['first_note_sec']:.1f}-{data['last_note_sec']:.1f}"
        print(f"{name:<20} | {data['total_notes']:<6} | {chans:<10} | {data['avg_pitch']:<10.1f} | {rng:<15}")
    print("-" * 75)

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("midi_file")
    parser.add_argument("-o", "--output", default=".")
    parser.add_argument("--scan", action="store_true", help="Only scan and list tracks, then exit")
    parser.add_argument("--top", type=int, default=2)
    parser.add_argument("--prefer", default="")
    parser.add_argument("--clip-midi", action="store_true")
    args = parser.parse_args()

    if not os.path.exists(args.midi_file): return print("File not found")

    # Auto-detect format 0
    auto_split = False
    try:
        mid = mido.MidiFile(args.midi_file, clip=args.clip_midi)
        if mid.type == 0 or sum(1 for t in mid.tracks if any(m.type=='note_on' for m in t)) <= 1:
            auto_split = True
            print("Auto: Format 0 detected -> Splitting channels.")
    except: pass

    # 1. Analyze
    raw_tracks = analyze_midi(args.midi_file, split_by_channel=auto_split, clip=args.clip_midi)
    tracks_data = merge_tracks(raw_tracks)
    
    # 2. Print Table (Always do this)
    print("\nFOUND INSTRUMENTS (MERGED):")
    print_track_table(tracks_data)

    if args.scan:
        print("\nScan complete. Use the names above with --prefer to generate the level.")
        print("Example: python script.py song.mid --prefer piano,guitar --top 2")
        return

    # 3. Select & Generate
    prefer_list = [p.strip() for p in args.prefer.split(",") if p.strip()]
    candidates = select_top_instruments(tracks_data, top_n=args.top, preferred=prefer_list)
    print(f"\nSELECTED SPOTLIGHT: {candidates}")

    segments = calculate_spotlight(tracks_data, candidates=candidates)
    level_data = generate_level_data(tracks_data, segments, max_nps=10.0)
    level_data, segments = apply_lead_in(level_data, segments, LEAD_IN_SECONDS)

    os.makedirs(args.output, exist_ok=True)
    with open(os.path.join(args.output, "level_data.json"), "w") as f: json.dump(level_data, f, indent=2)
    with open(os.path.join(args.output, "spotlight_timeline.json"), "w") as f: 
        json.dump({"segments": segments, "tracks": [{"name": k} for k in candidates]}, f, indent=2)

    print(f"\nExported {len(level_data)} notes to {args.output}")

if __name__ == "__main__":
    main()
