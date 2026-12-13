#!/usr/bin/env python3
"""Render SVG artwork and source-derived UI previews into PNG export files."""
from pathlib import Path
import argparse
import xml.etree.ElementTree as ET
import cairosvg
from PIL import Image, ImageDraw, ImageFont, features

ROOT = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser()
parser.add_argument("--out", default="artwork-export")
args = parser.parse_args()
out = Path(args.out)
out.mkdir(parents=True, exist_ok=True)

JOBS = {
    "assets/diagram-architecture.svg": ("diagram-architecture.png", 1600, 900),
    "assets/diagram-how-it-works.svg": ("diagram-how-it-works.png", 1600, 900),
    "assets/diagram-routine-planner.svg": ("diagram-routine-planner.png", 1600, 900),
    "assets/diagram-daily-planner.svg": ("diagram-daily-planner.png", 1600, 900),
    "assets/banner.svg": ("banner.png", 1600, 500),
    "assets/banner-light.svg": ("banner-light.png", 1600, 500),
    "assets/social-preview.svg": ("social-preview.png", 1280, 640),
    "assets/logo-mark.svg": ("icon-512.png", 512, 512),
    "assets/apple-touch-icon.svg": ("apple-touch-icon.png", 180, 180),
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
    "docs-site/favicon.svg": ("favicon.png", 64, 64),
}

FONT_PATH = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"

def fa_text(draw, box, position, text, size, color, fill):
    draw.rectangle(box, fill=fill)
    font = ImageFont.truetype(FONT_PATH, size)
    draw.text(position, text, font=font, fill=color, anchor="ra", direction="rtl", language="fa")

def shape_persian_labels(image_path: Path) -> None:
    if not features.check("raqm"):
        raise SystemExit("Pillow must be built with libraqm for correctly shaped Persian text.")
    image = Image.open(image_path).convert("RGB")
    draw = ImageDraw.Draw(image)
    bg = (11, 15, 20)
    surface = (18, 26, 34)
    white = (230, 237, 243)
    muted = (139, 152, 165)

    if image_path.name == "banner.png":
        fa_text(draw, (86, 380, 890, 448), (860, 386), "برنامه‌ریزی زندگی، ساخت عادت و ثبت منظم معاملات", 25, white, bg)
    elif image_path.name == "social-preview.png":
        fa_text(draw, (92, 400, 900, 452), (865, 402), "برنامه‌ریزی زندگی و ژورنال معاملاتی", 23, muted, surface)
    elif image_path.name == "store-feature.png":
        fa_text(draw, (72, 370, 900, 435), (865, 376), "برنامه‌ریزی · عادت‌ها · ژورنال معاملاتی", 24, (170, 184, 194), (15, 25, 22))
    elif image_path.name == "dashboard-preview.png":
        fa_text(draw, (58, 250, 1010, 370), (1000, 260), "امروز", 72, white, bg)
        fa_text(draw, (58, 375, 1010, 450), (1000, 384), "برنامه و پیشرفت روزانه", 36, muted, bg)
        fa_text(draw, (95, 560, 985, 640), (960, 572), "پیشرفت امروز", 44, white, surface)
        fa_text(draw, (90, 1000, 985, 1070), (960, 1008), "اقدام بعدی", 38, muted, surface)
        fa_text(draw, (90, 1110, 985, 1210), (960, 1120), "مرور بازار", 54, white, surface)
        time_font = ImageFont.truetype(FONT_PATH, 42)
        draw.text((132, 1230), "10:00", font=time_font, fill=(227, 179, 65), anchor="ls")
        fa_text(draw, (48, 1350, 1010, 1440), (990, 1358), "فعالیت‌های امروز", 50, white, bg)
        fa_text(draw, (70, 1500, 985, 1635), (950, 1510), "روتین صبحگاهی", 42, white, surface)
        fa_text(draw, (70, 1690, 985, 1820), (950, 1700), "آماده‌سازی ترید", 42, white, surface)
        fa_text(draw, (70, 1885, 985, 2010), (950, 1895), "تمرین ورزشی", 42, white, surface)
    elif image_path.name == "trading-preview.png":
        fa_text(draw, (58, 250, 1010, 370), (1000, 260), "ژورنال معاملاتی", 66, white, bg)
        fa_text(draw, (58, 375, 1010, 450), (1000, 384), "ثبت دستی و بازبینی معاملات", 35, muted, bg)
        fa_text(draw, (90, 560, 985, 640), (960, 572), "معاملات ثبت‌شده", 39, muted, surface)
        for top, baseline in [(1000, 1008), (1315, 1323), (1630, 1638)]:
            fa_text(draw, (90, top, 985, top + 72), (960, baseline), "نمونه نمایشی · اطلاعات ساختگی", 32, muted, surface)
        # Repaint the trade CTA with a shaped Persian label; CairoSVG does not shape complex scripts.
        draw.rectangle((72, 1880, 1008, 2005), fill=(27, 42, 23))
        cta_font = ImageFont.truetype(FONT_PATH, 42)
        draw.text((540, 1962), "افزودن معامله", font=cta_font, fill=white, anchor="mm", direction="rtl", language="fa")
    elif image_path.name == "settings-preview.png":
        fa_text(draw, (58, 250, 1010, 370), (1000, 260), "تنظیمات", 66, white, bg)
        fa_text(draw, (58, 375, 1010, 450), (1000, 384), "ترجیحات و مرکز دسترسی‌ها", 35, muted, bg)
        fa_text(draw, (90, 520, 985, 645), (960, 565), "زبان و منطقه زمانی", 34, white, surface)
        fa_text(draw, (90, 600, 985, 700), (960, 640), "تنظیمات ذخیره‌شده روی دستگاه", 25, muted, surface)
        fa_text(draw, (90, 775, 985, 900), (960, 820), "واحدها و نماد اصلی", 34, white, surface)
        fa_text(draw, (90, 855, 985, 955), (960, 895), "ترجیحات نمایش و بازار", 25, muted, surface)
        fa_text(draw, (90, 1030, 985, 1155), (960, 1075), "اعلان‌های برنامه", 34, white, surface)
        fa_text(draw, (90, 1110, 985, 1210), (960, 1150), "نیازمند مجوز Android", 25, muted, surface)
        fa_text(draw, (90, 1350, 985, 1485), (960, 1395), "ثبت اعلان MT5 با رضایت دوگانه", 30, white, surface)
        fa_text(draw, (90, 1440, 985, 1545), (960, 1480), "تطبیق دقیق؛ رویداد مبهم در صف بازبینی", 22, muted, surface)
        fa_text(draw, (72, 1765, 1008, 1890), (540, 1810), "ذخیره تنظیمات", 34, white, (27, 42, 23))

    image.save(image_path, optimize=True)

for source, (name, width, height) in JOBS.items():
    path = ROOT / source
    if not path.is_file():
        raise SystemExit(f"Missing SVG source: {source}")
    target = out / name
    print(f"Rendering {source}", flush=True)
    ET.parse(path)
    cairosvg.svg2png(url=str(path), write_to=str(target), output_width=width, output_height=height)
    if name in {"banner.png", "social-preview.png", "store-feature.png", "dashboard-preview.png", "trading-preview.png", "settings-preview.png"}:
        shape_persian_labels(target)
    size = target.stat().st_size
    limit = 300 * 1024 if name == "banner.png" else 500 * 1024
    if size > limit:
        raise SystemExit(f"PNG exceeds size budget: {name} is {size} bytes (limit {limit})")
    print(f"Rendered {source} -> {target} ({width}x{height}, {size} bytes)")

print("NOTICE: phone and desktop UI previews are illustrative mockups, not device screenshots.")
