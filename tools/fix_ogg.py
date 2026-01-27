#!/usr/bin/env python3
"""
OGG Fixer - Re-encode broken OGG files from MuseScore
======================================================
Automatically finds all .ogg files in current directory,
re-encodes them with ffmpeg, and moves them to the level folder.

Usage:
  python fix_ogg.py --level 3
  python fix_ogg.py --level 1 --quality 8
"""

import subprocess
import argparse
import os
import glob
from pathlib import Path


def fix_ogg_file(input_file, output_file, quality=6):
    """Re-encode OGG file with ffmpeg to fix MuseScore export issues."""
    cmd = [
        'ffmpeg',
        '-i', str(input_file),
        '-c:a', 'libvorbis',
        '-q:a', str(quality),
        '-y',  # Overwrite
        str(output_file)
    ]

    try:
        result = subprocess.run(cmd, capture_output=True, text=True)
        if result.returncode == 0:
            return True
        else:
            print(f"✗ Failed to fix {input_file}")
            print(f"  Error: {result.stderr}")
            return False
    except FileNotFoundError:
        print("Error: ffmpeg not found. Please install ffmpeg first.")
        return False


def main():
    parser = argparse.ArgumentParser(description="Fix OGG files and move to level folder")
    parser.add_argument("--level", type=int, required=True, help="Level number (e.g., 3 for level_3)")
    parser.add_argument("--quality", type=int, default=6, help="Vorbis quality 0-10 (default: 6)")
    args = parser.parse_args()

    # Find all .ogg files in current directory
    ogg_files = glob.glob("*.ogg")

    if not ogg_files:
        print("No .ogg files found in current directory.")
        return

    # Target directory
    project_root = Path(__file__).parent.parent
    level_dir = project_root / "assets" / "levels" / f"level_{args.level}"

    if not level_dir.exists():
        print(f"Warning: {level_dir} does not exist. Creating it...")
        level_dir.mkdir(parents=True, exist_ok=True)

    print(f"Found {len(ogg_files)} OGG file(s) to fix")
    print(f"Target: {level_dir}\n")

    success_count = 0

    for ogg_file in ogg_files:
        input_path = Path(ogg_file)
        output_path = level_dir / input_path.name

        print(f"Processing: {input_path.name}...", end=" ")

        if fix_ogg_file(input_path, output_path, args.quality):
            print(f"✓ Fixed → {output_path.name}")

            # Delete original file
            try:
                input_path.unlink()
                print(f"  ✓ Deleted original")
            except Exception as e:
                print(f"  ✗ Could not delete original: {e}")

            success_count += 1
        else:
            print(f"✗ Failed")

    print(f"\n{success_count}/{len(ogg_files)} files successfully fixed and moved to {level_dir}")


if __name__ == "__main__":
    main()
