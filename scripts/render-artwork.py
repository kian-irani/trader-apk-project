#!/usr/bin/env python3
"""Render repository SVG artwork into PNG exports using CairoSVG."""
from pathlib import Path
import argparse
import cairosvg

ROOT = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser()
parser.add_argument("--out", default="artwork-export")
args = parser.parse_args()
out = Path(args.out)
out.mkdir(parents=True, exist_ok=True)

jobs = {
    "assets/banner.svg": ("banner.png", 1600, 500),
    "assets/social-preview.svg": ("social-preview.png", 1280, 640),
    "assets/logo-mark.svg": ("icon-512.png", 512, 512),
    "assets/store-feature.svg": ("store-feature.png", 1024, 500),
    "assets/showcase-collage.svg": ("showcase-collage.png", 1200, 650),
    "assets/feature-planner.svg": ("feature-planner.png", 600, 340),
    "assets/feature-journal.svg": ("feature-journal.png", 600, 340),
    "assets/feature-wellness.svg": ("feature-wellness.png", 600, 340),
    "assets/feature-privacy.svg": ("feature-privacy.png", 600, 340),
    "docs/screenshots/dashboard-preview.svg": ("dashboard-preview.png", 1080, 2340),
    "docs/screenshots/trading-preview.svg": ("trading-preview.png", 1080, 2340),
    "docs/screenshots/settings-preview.svg": ("settings-preview.png", 1080, 2340),
    "docs/screenshots/desktop-preview.svg": ("desktop-preview.png", 1920, 1080),
}
for source, (name, width, height) in jobs.items():
    path = ROOT / source
    if not path.is_file():
        raise SystemExit(f"Missing SVG source: {source}")
    cairosvg.svg2png(url=str(path), write_to=str(out / name), output_width=width, output_height=height)
    size = (out / name).stat().st_size
    limit = 300 * 1024 if name == "banner.png" else 500 * 1024
    if size > limit:
        raise SystemExit(f"PNG exceeds size budget: {name} is {size} bytes (limit {limit})")
    print(f"Rendered {source} -> {out / name} ({width}x{height}, {size} bytes)")
