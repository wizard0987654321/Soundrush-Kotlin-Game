#!/usr/bin/env python3
"""
WAV to OGG Converter for MuseScore exports
============================================
MuseScore's direct OGG export is often broken.
This script converts WAV files to proper OGG/Vorbis format.

Usage:
  python wav_to_ogg.py input.wav output.ogg
  python wav_to_ogg.py folder/  (converts all WAV files in folder)
"""

import subprocess
import sys
import os
from pathlib import Path


def convert_wav_to_ogg(wav_path, ogg_path, quality=6):
    """
    Convert WAV to OGG using ffmpeg.

    Args:
        wav_path: Input WAV file path
        ogg_path: Output OGG file path
        quality: Vorbis quality (0-10, default 6 = ~192kbps)
    """
    cmd = [
        'ffmpeg',
        '-i', str(wav_path),
        '-c:a', 'libvorbis',
        '-q:a', str(quality),
        '-y',  # Overwrite without asking
        str(ogg_path)
    ]

    try:
        result = subprocess.run(cmd, capture_output=True, text=True)
        if result.returncode == 0:
            print(f"✓ Converted: {wav_path} → {ogg_path}")
            return True
        else:
            print(f"✗ Failed: {wav_path}")
            print(f"  Error: {result.stderr}")
            return False
    except FileNotFoundError:
        print("Error: ffmpeg not found. Please install ffmpeg first.")
        return False


def main():
    if len(sys.argv) < 2:
        print("Usage:")
        print("  python wav_to_ogg.py input.wav [output.ogg]")
        print("  python wav_to_ogg.py folder/")
        sys.exit(1)

    input_path = Path(sys.argv[1])

    # Mode 1: Convert single file
    if input_path.is_file() and input_path.suffix.lower() == '.wav':
        if len(sys.argv) >= 3:
            output_path = Path(sys.argv[2])
        else:
            output_path = input_path.with_suffix('.ogg')

        convert_wav_to_ogg(input_path, output_path)

    # Mode 2: Convert all WAV files in folder
    elif input_path.is_dir():
        wav_files = list(input_path.glob("*.wav")) + list(input_path.glob("*.WAV"))

        if not wav_files:
            print(f"No WAV files found in {input_path}")
            sys.exit(1)

        print(f"Found {len(wav_files)} WAV file(s) in {input_path}\n")

        success_count = 0
        for wav_file in wav_files:
            ogg_file = wav_file.with_suffix('.ogg')
            if convert_wav_to_ogg(wav_file, ogg_file):
                success_count += 1

        print(f"\n{success_count}/{len(wav_files)} files converted successfully.")

    else:
        print(f"Error: {input_path} is not a valid WAV file or directory")
        sys.exit(1)


if __name__ == "__main__":
    main()
