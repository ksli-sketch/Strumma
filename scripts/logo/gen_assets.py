#
# Strumma (2026)
# © Akumaki
# GPL-3.0 License | Contributors: see git history
#
"""Generates every Strumma logo asset from one geometry definition.

Usage:
    python3 scripts/logo/gen_assets.py <repository root>

Requires Node.js with the `playwright` package resolvable from the global
npm root, and a Chromium build Playwright can launch. Vector resources are
written directly; PNG files are rasterised by render.js in headless Chromium.

The pick outline (pick.txt) and the "S" outline (s_outline.txt) are path data
in a 108 x 108 adaptive-icon view box.
"""
import os
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "..", ".."))
NODE_PATH = subprocess.check_output(["npm", "root", "-g"], text=True).strip()
WORK = tempfile.mkdtemp(prefix="strumma-logo-")

PICK = open(os.path.join(HERE, "pick.txt")).read().strip()
S_OUTLINE = open(os.path.join(HERE, "s_outline.txt")).read().strip()

BG_TOP = "#0E3A4A"
BG_BOTTOM = "#0B6B6F"
PICK_TOP = "#FFC857"
PICK_BOTTOM = "#FF6B45"
INK = "#0E2A36"
STRING = "#8FE9DC"

STRINGS = ["M-4,47 L112,33", "M-4,61 L112,47", "M-4,75 L112,61"]


def write(path, text):
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as handle:
        handle.write(text)


def master_svg(size=432, strings=True):
    lines = "".join(f'<path d="{d}"/>' for d in STRINGS) if strings else ""
    return f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="{size}" height="{size}">
  <title>Strumma</title>
  <defs>
    <linearGradient id="strumma-bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="{BG_TOP}"/>
      <stop offset="1" stop-color="{BG_BOTTOM}"/>
    </linearGradient>
    <linearGradient id="strumma-pick" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="{PICK_TOP}"/>
      <stop offset="1" stop-color="{PICK_BOTTOM}"/>
    </linearGradient>
  </defs>
  <rect width="108" height="108" fill="url(#strumma-bg)"/>
  <g fill="none" stroke="{STRING}" stroke-opacity="0.35" stroke-width="1.6" stroke-linecap="round">{lines}</g>
  <path d="{PICK}" fill="url(#strumma-pick)"/>
  <path d="{S_OUTLINE}" fill="{INK}"/>
</svg>
"""


def mark_svg(fill="#FFFFFF", size=240):
    return f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="24 25 60 60" width="{size}" height="{size}">
  <title>Strumma</title>
  <path fill="{fill}" fill-rule="evenodd" d="{PICK} {S_OUTLINE}"/>
</svg>
"""


def variant_svg(background, pick_top, pick_bottom, ink):
    # Icon-pack sources are drawn inside an 18dp inset, so the pick is scaled up
    # to keep the same optical size as the default adaptive icon.
    return f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="1024" height="1024">
  <defs>
    <linearGradient id="pick" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="{pick_top}"/>
      <stop offset="1" stop-color="{pick_bottom}"/>
    </linearGradient>
  </defs>
  <rect x="0" y="0" width="108" height="108" fill="{background}"/>
  <g transform="translate(54 55) scale(1.45) translate(-54 -55)">
    <path d="{PICK}" fill="url(#pick)"/>
    <path d="{S_OUTLINE}" fill="{ink}"/>
  </g>
</svg>
"""


def render(svg_text, out_path, size, mask="none"):
    tmp = os.path.join(WORK, "render.svg")
    with open(tmp, "w", encoding="utf-8") as handle:
        handle.write(svg_text)
    full = os.path.join(ROOT, out_path) if not os.path.isabs(out_path) else out_path
    os.makedirs(os.path.dirname(full), exist_ok=True)
    subprocess.check_call(
        ["node", os.path.join(HERE, "render.js"), tmp, full, str(size), mask],
        env={**os.environ, "NODE_PATH": NODE_PATH},
    )


def vector(path_xml, viewport=108, size=108, group=None):
    body = path_xml if group is None else f"    <group {group}>\n{path_xml}    </group>\n"
    return f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="{size}dp"
    android:height="{size}dp"
    android:viewportWidth="{viewport}"
    android:viewportHeight="{viewport}">
{body}</vector>
"""


def gradient_fill(kind, start, end, colors):
    stops = "".join(
        f'                <item android:color="{c}" android:offset="{o}" />\n' for o, c in colors
    )
    return f"""        <aapt:attr name="android:fillColor">
            <gradient
                android:type="{kind}"
                android:startX="{start[0]}"
                android:startY="{start[1]}"
                android:endX="{end[0]}"
                android:endY="{end[1]}">
{stops}            </gradient>
        </aapt:attr>
"""


def android_resources():
    res = "app/src/main/res"
    background = vector(
        "    <path android:pathData=\"M0,0h108v108h-108z\">\n"
        + gradient_fill("linear", (0, 0), (108, 108), [(0, BG_TOP), (1, BG_BOTTOM)])
        + "    </path>\n"
        + "".join(
            f'    <path\n        android:pathData="{d}"\n        android:strokeColor="{STRING}"\n'
            f'        android:strokeAlpha="0.35"\n        android:strokeWidth="1.6"\n'
            f'        android:strokeLineCap="round" />\n'
            for d in STRINGS
        )
    )
    write(f"{res}/drawable/ic_launcher_background.xml", background)

    foreground = vector(
        f'    <path android:pathData="{PICK}">\n'
        + gradient_fill("linear", (54, 27), (54, 83), [(0, PICK_TOP), (1, PICK_BOTTOM)])
        + "    </path>\n"
        + f'    <path\n        android:fillColor="{INK}"\n        android:pathData="{S_OUTLINE}" />\n'
    )
    write(f"{res}/drawable/ic_launcher_foreground.xml", foreground)

    monochrome = vector(
        f'    <path\n        android:fillColor="#FFFFFFFF"\n        android:fillType="evenOdd"\n'
        f'        android:pathData="{PICK} {S_OUTLINE}" />\n'
    )
    write(f"{res}/drawable/ic_launcher_monochrome.xml", monochrome)

    # Tight single-colour mark used for notifications, widgets, splash and in-app logos.
    mark = vector(
        f'        <path\n            android:fillColor="#FFFFFFFF"\n            android:fillType="evenOdd"\n'
        f'            android:pathData="{PICK} {S_OUTLINE}" />\n',
        viewport=60,
        size=24,
        group='android:translateX="-24"\n        android:translateY="-25"',
    )
    write(f"{res}/drawable/small_icon.xml", mark)
    write(f"{res}/drawable/app_icon_small.xml", mark.replace('android:width="24dp"', 'android:width="185dp"').replace('android:height="24dp"', 'android:height="185dp"'))
    write(f"{res}/drawable/about_splash.xml", mark.replace('android:width="24dp"', 'android:width="185dp"').replace('android:height="24dp"', 'android:height="185dp"'))
    write(f"{res}/drawable/about_appbar.xml", mark)

    adaptive = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
"""
    for folder in ("mipmap-anydpi-v26", "mipmap-anydpi-v31"):
        write(f"{res}/{folder}/ic_launcher.xml", adaptive)
        write(f"{res}/{folder}/ic_launcher_round.xml", adaptive)

    for density, size in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
        render(master_svg(), f"{res}/mipmap-{density}/ic_launcher.png", size, "squircle")
        render(master_svg(), f"{res}/mipmap-{density}/ic_launcher_round.png", size, "circle")


def store_and_docs():
    write("assets/strumma-logo.svg", master_svg())
    write("assets/strumma-mark.svg", mark_svg(fill=INK))
    render(master_svg(), "assets/ic_launcher-playstore.png", 512)
    render(master_svg(), "fastlane/metadata/android/en-US/images/icon.png", 512)
    render(master_svg(), "assets/strumma-logo-256.png", 256, "squircle")


def screenshot_html(html, out_path, width, height):
    tmp = os.path.join(WORK, "page.html")
    with open(tmp, "w", encoding="utf-8") as handle:
        handle.write(html)
    script = os.path.join(WORK, "shot.js")
    with open(script, "w", encoding="utf-8") as handle:
        handle.write(
            "const { chromium } = require('playwright');\n"
            f"(async () => {{ const b = await chromium.launch(); const p = await b.newPage({{ viewport: {{ width: {width}, height: {height} }} }});\n"
            f"await p.goto('file://{tmp}'); await p.waitForTimeout(300); await p.screenshot({{ path: process.argv[2] }}); await b.close(); }})();\n"
        )
    full = os.path.join(ROOT, out_path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    subprocess.check_call(["node", script, full], env={**os.environ, "NODE_PATH": NODE_PATH})


def tv_banner(out_path):
    # Android TV launcher banner: 320x180dp, rendered at xhdpi (2x).
    font = os.path.join(ROOT, "app/src/main/res/font/poppins.ttf")
    logo = master_svg(size=200)
    html = f"""<html><head><style>
@font-face {{ font-family: Poppins; src: url('file://{font}'); }}
body {{ margin:0; }}
.card {{ width:640px; height:360px; display:flex; align-items:center; justify-content:center; gap:36px; box-sizing:border-box;
  background: linear-gradient(135deg, {BG_TOP}, {BG_BOTTOM}); font-family: Poppins, sans-serif; color:#F4F1EA; }}
.logo {{ width:156px; height:156px; border-radius:35px; overflow:hidden; box-shadow:0 12px 32px rgba(0,0,0,.35); flex:none; }}
.logo svg {{ width:156px; height:156px; }}
h1 {{ font-size:74px; margin:0; font-weight:700; letter-spacing:-1px; line-height:1; }}
</style></head><body><div class="card"><div class="logo">{logo}</div><h1>Strumma</h1></div></body></html>"""
    screenshot_html(html, out_path, 640, 360)


def feature_graphic(out_path):
    font = os.path.join(ROOT, "app/src/main/res/font/poppins.ttf")
    logo = master_svg(size=300)
    html = f"""<html><head><style>
@font-face {{ font-family: Poppins; src: url('file://{font}'); }}
body {{ margin:0; }}
.card {{ width:1024px; height:500px; display:flex; align-items:center; gap:56px; padding:0 88px; box-sizing:border-box;
  background: linear-gradient(135deg, {BG_TOP}, {BG_BOTTOM}); font-family: Poppins, sans-serif; color:#F4F1EA; overflow:hidden; position:relative; }}
.logo {{ width:260px; height:260px; border-radius:58px; overflow:hidden; box-shadow:0 18px 48px rgba(0,0,0,.35); flex:none; }}
.logo svg {{ width:260px; height:260px; }}
h1 {{ font-size:96px; margin:0; font-weight:700; letter-spacing:-1px; line-height:1; }}
p {{ font-size:30px; margin:18px 0 0; color:{PICK_TOP}; }}
</style></head><body><div class="card"><div class="logo">{logo}</div><div><h1>Strumma</h1><p>Your music, beautifully played.</p></div></div></body></html>"""
    screenshot_html(html, out_path, 1024, 500)


VARIANTS = [
    ("strumma-midnight", "Midnight", "#101820", "#FFC857", "#FF6B45", "#101820"),
    ("strumma-daylight", "Daylight", "#F4EFE6", "#14B8A6", "#0B6B6F", "#F4EFE6"),
    ("strumma-neon", "Neon", "#1B1035", "#FF4FD8", "#6C5CFF", "#FFFFFF"),
    ("strumma-mono", "Mono", "#F2F2F2", "#2B2B2B", "#111111", "#F2F2F2"),
]


def icon_pack():
    import json

    metadata = []
    for ident, name, background, top, bottom, ink in VARIANTS:
        source = f"{ident}.svg"
        write(f"IconPack/svg/{source}", variant_svg(background, top, bottom, ink))
        render(variant_svg(background, top, bottom, ink), f"IconPack/previews/{ident}.png", 256, "squircle")
        metadata.append(
            {
                "Id": ident,
                "Name": name,
                "Author": "Akumaki",
                "Source": source,
                "BackgroundMode": "integrated",
            }
        )
    write("IconPack/metadata.json", json.dumps(metadata, indent=2) + "\n")


if __name__ == "__main__":
    android_resources()
    store_and_docs()
    feature_graphic("fastlane/metadata/android/en-US/images/featureGraphic.png")
    tv_banner("app/src/tv/res/drawable-xhdpi/tv_banner.png")
    icon_pack()
    print("assets generated")
