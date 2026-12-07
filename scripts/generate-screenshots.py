#!/usr/bin/env python3
"""Render source-derived SVG UI mockups to PNG; never captures a device."""
from pathlib import Path
import argparse
import cairosvg

ROOT = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser()
parser.add_argument("--out", default="docs/screenshots/renders")
args = parser.parse_args()
out = Path(args.out)
out.mkdir(parents=True, exist_ok=True)
for name, width, height in [
    ("dashboard-preview.svg", 1080, 2340),
    ("trading-preview.svg", 1080, 2340),
    ("settings-preview.svg", 1080, 2340),
    ("desktop-preview.svg", 1920, 1080),
]:
    source = ROOT / "docs" / "screenshots" / name
    if not source.is_file():
        raise SystemExit(f"Missing preview source: {source}")
    target = out / (source.stem + ".png")
    cairosvg.svg2png(url=str(source), write_to=str(target), output_width=width, output_height=height)
    print(f"Rendered illustrative mockup: {target} ({width}x{height})")
print("NOTICE: these are vector mockup renders, not screenshots captured from an Android device.")
