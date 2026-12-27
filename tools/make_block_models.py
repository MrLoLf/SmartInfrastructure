#!/usr/bin/env python3
"""Generate detailed block models + textures for SmartInfrastructure.

Replaces cube_all placeholders with multi-element 3D models (solar panel
on legs, water wheel, drone station, reactors, ...). Assets are
loader-independent and are copied to every version tree by
tools/propagate_assets.py.
"""
import json
import pathlib
import random
import shutil

from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parent.parent
TEX_DIR = ROOT / "src/main/resources/assets/smartinfrastructure/textures/block"
MODEL_DIR = ROOT / "src/main/resources/assets/smartinfrastructure/models/block"

# ---------------------------------------------------------------- textures
# ---------------------------------------------------------------- textures
def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


def grime(im, seed, amount=50):
    """Dark grime + bright dust speckles over the whole texture."""
    rng = random.Random(seed)
    px = im.load()
    for _ in range(amount):
        x, y = rng.randrange(16), rng.randrange(16)
        r, g, b = px[x, y]
        f = rng.choice([0.55, 0.7, 1.25, 1.4])
        px[x, y] = (max(0, min(255, int(r * f))), max(0, min(255, int(g * f))),
                    max(0, min(255, int(b * f))))


def rivets(d, color=(0, 0, 0)):
    for x, y in [(1, 1), (14, 1), (1, 14), (14, 14), (8, 1), (8, 14), (1, 8), (14, 8)]:
        d.rectangle([x, y, x, y], fill=color)


def metal(name, base, seed, accent=None):
    """Metal plate: vertical light->dark gradient, panel seams, rivets,
    edge shading, scratches and grime. Realistic brushed-metal look."""
    im = Image.new("RGB", (16, 16))
    for y in range(16):
        f = 1.28 - 0.58 * (y / 15)
        for x in range(16):
            im.putpixel((x, y), shade(base, f))
    d = ImageDraw.Draw(im)
    # Horizontal shading: light left edge, shadow right edge.
    for y in range(16):
        d.point([0, y], fill=shade(base, 1.45))
        d.point([15, y], fill=shade(base, 0.45))
        d.point([14, y], fill=shade(base, 0.6))
    # Panel seams every 8 px.
    for x in (0, 8):
        d.line([x, 0, x, 15], fill=shade(base, 0.35), width=1)
    for y in (0, 8):
        d.line([0, y, 15, y], fill=shade(base, 0.35), width=1)
    # Scratch marks.
    rng = random.Random(seed + 100)
    for _ in range(4):
        x, y = rng.randrange(14), rng.randrange(14)
        d.line([x, y, x + 2, y], fill=shade(base, 1.5), width=1)
    if accent:
        d.rectangle([0, 12, 15, 13], fill=accent)
        d.rectangle([0, 12, 15, 12], fill=(255, 255, 255))
    grime(im, seed)
    rivets(d)
    im.save(TEX_DIR / f"{name}.png")


def glow(name, base, hot):
    """Glowing energy panel: dark frame, hot core with inner gradient."""
    im = Image.new("RGB", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(base, 1.2 - 0.4 * (y / 15)))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 15, 0], fill=(0, 0, 0))
    d.rectangle([0, 15, 15, 15], fill=(0, 0, 0))
    d.rectangle([0, 0, 0, 15], fill=(0, 0, 0))
    d.rectangle([15, 0, 15, 15], fill=(0, 0, 0))
    # Hot core: bright center fading to hot color at edges.
    for y in range(4, 12):
        for x in range(4, 12):
            dist = max(abs(x - 7.5), abs(y - 7.5)) / 4.0
            f = 1.0 - 0.35 * dist
            c = tuple(min(255, int(v * f)) for v in hot)
            im.putpixel((x, y), c)
    d.rectangle([6, 6, 9, 9], fill=(255, 255, 255))
    d.point([5, 5], fill=(255, 255, 255))
    grime(im, hash(name) % 100, 8)
    im.save(TEX_DIR / f"{name}.png")


def grid_texture(name, cell, frame, lines, seed, glare=True):
    """Photovoltaic / energy cell grid: shaded cells, busbars, frame,
    glare highlight. Used for solar_cell, solar_frame, energy_core,
    drill_bit (teeth instead of busbars)."""
    im = Image.new("RGB", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade(frame, 1.25 - 0.5 * (y / 15)))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 15, 0], fill=(0, 0, 0))
    d.rectangle([0, 15, 15, 15], fill=(0, 0, 0))
    d.rectangle([0, 0, 0, 15], fill=(0, 0, 0))
    d.rectangle([15, 0, 15, 15], fill=(0, 0, 0))
    for cy in range(4):
        for cx in range(4):
            x0, y0 = 1 + cx * 4, 1 + cy * 4
            # Per-cell shading: light top-left, dark bottom-right.
            for yy in range(y0, y0 + 3):
                for xx in range(x0, x0 + 3):
                    f = 1.3 - 0.45 * ((yy - y0) + (xx - x0)) / 4.0
                    im.putpixel((xx, yy), shade(cell, f))
            # Busbar / tooth diagonal.
            d.line([x0 + 1, y0, x0 + 2, y0 + 2], fill=lines, width=1)
    if glare:
        d.line([3, 14, 12, 3], fill=(255, 255, 255), width=1)
    grime(im, seed, 12)
    im.save(TEX_DIR / f"{name}.png")


def make_textures():
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    metal("metal_dark", (55, 71, 79), 11)
    metal("metal_light", (144, 164, 174), 12)
    metal("metal_rust", (109, 76, 65), 13, accent=(255, 193, 7))
    metal("metal_red", (183, 28, 28), 14)
    metal("metal_purple", (69, 39, 160), 15)
    metal("metal_black", (38, 50, 56), 16)
    glow("glow_red", (120, 20, 20), (255, 61, 61))
    glow("glow_orange", (140, 60, 10), (255, 145, 0))
    glow("glow_cyan", (0, 80, 90), (0, 229, 255))
    glow("glow_purple", (80, 30, 140), (200, 120, 255))
    grid_texture("solar_cell", (13, 71, 161), (38, 50, 56), (100, 181, 246), 21)
    grid_texture("solar_frame", (38, 50, 56), (55, 71, 79), (120, 144, 156), 22)
    grid_texture("energy_core", (0, 120, 130), (38, 50, 56), (0, 229, 255), 23)
    grid_texture("drill_bit", (96, 105, 110), (55, 71, 79), (207, 216, 220), 24)

    # Hazard stripes: shaded diagonal yellow/black with edge darkening.
    im = Image.new("RGB", (16, 16), (255, 193, 7))
    d = ImageDraw.Draw(im)
    for i in range(-2, 6):
        d.polygon([(i * 5, 16), (i * 5 + 2, 16), (i * 5 + 5, 0), (i * 5 + 7, 0)], fill=(0, 0, 0))
    for y in range(16):
        d.point([0, y], fill=(180, 120, 0))
        d.point([15, y], fill=(120, 80, 0))
    d.rectangle([0, 14, 15, 15], fill=(180, 120, 0))
    im.save(TEX_DIR / "hazard.png")

    # Screens: bezel, header bar, live graph, status LEDs, text lines.
    im = Image.new("RGB", (16, 16), (10, 20, 30))
    d = ImageDraw.Draw(im)
    d.rectangle([1, 1, 14, 14], fill=(5, 15, 25))
    d.rectangle([2, 2, 13, 4], fill=(0, 100, 130))
    d.rectangle([2, 2, 5, 3], fill=(255, 255, 255))
    for i, (y, col) in enumerate([(7, (0, 229, 255)), (11, (76, 175, 80)), (13, (255, 193, 7))]):
        d.line([2, y, 13, y - 1], fill=col, width=1)
        d.rectangle([2, y + 1, 4 + i * 3, y + 2], fill=col)
    d.rectangle([12, 2, 13, 3], fill=(255, 61, 61))
    im.save(TEX_DIR / "screen.png")
    im = Image.new("RGB", (16, 16), (15, 10, 25))
    d = ImageDraw.Draw(im)
    d.rectangle([1, 1, 14, 14], fill=(10, 5, 20))
    for i, h in enumerate([4, 9, 6, 12]):
        d.rectangle([2 + i * 4, 14 - h, 4 + i * 4, 14], fill=(0, 229, 255))
    d.line([1, 2, 14, 2], fill=(255, 61, 61))
    d.rectangle([12, 3, 13, 4], fill=(255, 255, 255))
    im.save(TEX_DIR / "screen_energy.png")

    # Sensor eye: housing + concentric lens with specular reflection.
    im = Image.new("RGB", (16, 16), (38, 50, 56))
    d = ImageDraw.Draw(im)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade((38, 50, 56), 1.3 - 0.5 * (y / 15)))
    d.ellipse([2, 2, 13, 13], fill=(0, 0, 0), outline=(100, 181, 246), width=1)
    d.ellipse([4, 4, 11, 11], fill=(20, 40, 70), outline=(0, 229, 255), width=1)
    d.ellipse([6, 6, 9, 9], fill=(0, 229, 255))
    d.ellipse([7, 7, 8, 8], fill=(255, 255, 255))
    d.rectangle([7, 0, 8, 2], fill=(144, 164, 174))
    im.save(TEX_DIR / "sensor_eye.png")

    # Antenna dish with signal arcs.
    im = Image.new("RGB", (16, 16), (55, 71, 79))
    d = ImageDraw.Draw(im)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade((55, 71, 79), 1.3 - 0.5 * (y / 15)))
    d.ellipse([1, 1, 14, 14], fill=(144, 164, 174), outline=(38, 50, 56))
    d.ellipse([6, 6, 9, 9], fill=(255, 193, 7))
    d.line([8, 8, 8, 0], fill=(144, 164, 174))
    for r in (3, 5):
        d.arc([8 - r, 8 - r, 8 + r, 8 + r], 200, 340, fill=(255, 193, 7))
    im.save(TEX_DIR / "antenna_top.png")

    # Radar dish with sweep.
    im = Image.new("RGB", (16, 16), (183, 28, 28))
    d = ImageDraw.Draw(im)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade((183, 28, 28), 1.3 - 0.5 * (y / 15)))
    d.ellipse([1, 1, 14, 14], fill=(120, 20, 20), outline=(255, 61, 61))
    d.line([8, 8, 8, 1], fill=(255, 255, 255), width=2)
    d.ellipse([7, 7, 8, 8], fill=(255, 255, 255))
    d.rectangle([7, 13, 8, 15], fill=(38, 50, 56))
    im.save(TEX_DIR / "radar.png")

    # Weapon: gun body with grip, muzzle and accent.
    im = Image.new("RGB", (16, 16), (38, 50, 56))
    d = ImageDraw.Draw(im)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade((38, 50, 56), 1.3 - 0.5 * (y / 15)))
    d.rectangle([0, 6, 13, 9], fill=(96, 105, 110))
    d.rectangle([0, 6, 13, 7], fill=(207, 216, 220))
    d.rectangle([13, 7, 15, 8], fill=(255, 61, 61))
    d.rectangle([2, 9, 5, 15], fill=(55, 71, 79))
    d.rectangle([2, 9, 3, 15], fill=(96, 105, 110))
    im.save(TEX_DIR / "weapon.png")

    # Laser head: radial glowing lens.
    im = Image.new("RGB", (16, 16), (38, 50, 56))
    d = ImageDraw.Draw(im)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade((38, 50, 56), 1.3 - 0.5 * (y / 15)))
    d.ellipse([4, 4, 11, 11], fill=(120, 20, 20), outline=(255, 61, 61))
    d.ellipse([6, 6, 9, 9], fill=(255, 61, 61))
    d.ellipse([7, 7, 8, 8], fill=(255, 255, 255))
    d.rectangle([0, 7, 15, 8], fill=(96, 105, 110))
    im.save(TEX_DIR / "laser_head.png")

    # Alarm siren: dome with hazard stripe.
    im = Image.new("RGB", (16, 16), (183, 28, 28))
    d = ImageDraw.Draw(im)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade((183, 28, 28), 1.3 - 0.5 * (y / 15)))
    d.ellipse([3, 1, 12, 10], fill=(255, 61, 61), outline=(120, 20, 20))
    d.rectangle([0, 12, 15, 13], fill=(255, 255, 255))
    d.rectangle([0, 14, 15, 15], fill=(120, 20, 20))
    im.save(TEX_DIR / "alarm_red.png")

    # TNT explosive: red body, black band, fuse spark.
    im = Image.new("RGB", (16, 16), (200, 50, 30))
    d = ImageDraw.Draw(im)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade((200, 50, 30), 1.3 - 0.5 * (y / 15)))
    d.rectangle([0, 6, 15, 9], fill=(0, 0, 0))
    d.rectangle([3, 2, 12, 5], fill=(255, 193, 7))
    d.rectangle([3, 10, 12, 13], fill=(255, 193, 7))
    d.line([12, 2, 14, 0], fill=(255, 193, 7))
    d.point([14, 0], fill=(255, 255, 255))
    im.save(TEX_DIR / "tnt_explosive.png")

    # Control panel: 3D buttons and switch.
    im = Image.new("RGB", (16, 16), (38, 50, 56))
    d = ImageDraw.Draw(im)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade((38, 50, 56), 1.3 - 0.5 * (y / 15)))
    for y in (3, 8, 13):
        for x in (2, 7, 12):
            col = (255, 193, 7) if (x + y) % 3 == 0 else (0, 229, 255) if (x + y) % 3 == 1 else (255, 61, 61)
            d.rectangle([x - 1, y - 1, x + 1, y + 1], fill=col)
            d.rectangle([x - 1, y - 1, x, y - 1], fill=(255, 255, 255))
    im.save(TEX_DIR / "control_panel.png")

    # Crops: soil bands with plant sprites.
    im = Image.new("RGB", (16, 16), (101, 67, 33))
    d = ImageDraw.Draw(im)
    for y in range(0, 16, 4):
        d.rectangle([0, y + 2, 15, y + 3], fill=(77, 51, 25))
    for y in (1, 5, 9, 13):
        for x in range(0, 16, 4):
            d.line([x + 1, y + 2, x + 2, y], fill=(46, 125, 50), width=1)
            d.line([x + 2, y + 2, x + 3, y], fill=(120, 200, 90), width=1)
            d.point([x + 2, y], fill=(255, 193, 7))
    grime(im, 49, 20)
    im.save(TEX_DIR / "crop.png")

    # Water: blue gradient, wave highlights, sparkle.
    im = Image.new("RGB", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade((30, 120, 200), 1.3 - 0.5 * (y / 15)))
    d = ImageDraw.Draw(im)
    for y in range(2, 16, 4):
        d.line([0, y, 15, y - 1], fill=(120, 200, 255), width=1)
    rng = random.Random(50)
    for _ in range(8):
        d.point([rng.randrange(16), rng.randrange(16)], fill=(255, 255, 255))
    im.save(TEX_DIR / "water.png")

    # Lava: molten crust with bright blobs.
    im = Image.new("RGB", (16, 16), (200, 60, 10))
    d = ImageDraw.Draw(im)
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), shade((200, 60, 10), 1.2 - 0.4 * (y / 15)))
    rng = random.Random(51)
    for _ in range(14):
        x, y = rng.randrange(0, 13), rng.randrange(0, 13)
        d.ellipse([x, y, x + 3, y + 3], fill=(255, 145, 0))
    for _ in range(6):
        x, y = rng.randrange(0, 13), rng.randrange(0, 13)
        d.ellipse([x, y, x + 2, y + 2], fill=(255, 255, 255))
    im.save(TEX_DIR / "lava.png")

    # Coal top: black with glowing cracks.
    im = Image.new("RGB", (16, 16), (20, 20, 25))
    d = ImageDraw.Draw(im)
    rng = random.Random(52)
    for _ in range(6):
        x, y = rng.randrange(15), rng.randrange(15)
        d.line([x, y, x + rng.randrange(-4, 5), y + rng.randrange(-4, 5)], fill=(255, 145, 0), width=1)
    for _ in range(10):
        d.point([rng.randrange(16), rng.randrange(16)], fill=(255, 100, 0))
    grime(im, 52, 25)
    im.save(TEX_DIR / "coal_top.png")

    # Cage: shaded bars with transparent gaps.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for x in range(0, 17, 4):
        d.rectangle([x, 0, x, 15], fill=(96, 105, 110, 255))
        d.rectangle([x, 0, x, 15], fill=(207, 216, 220, 255))
    for y in range(0, 17, 4):
        d.rectangle([0, y, 15, y], fill=(55, 71, 79, 255))
    im.save(TEX_DIR / "cage.png")

    # Energy barrier: translucent field with glow grid.
    im = Image.new("RGBA", (16, 16), (0, 229, 255, 55))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 15, 15], outline=(180, 240, 255, 255))
    for i in range(4, 16, 4):
        d.line([i, 0, i, 15], fill=(180, 240, 255, 150))
        d.line([0, i, 15, i], fill=(180, 240, 255, 150))
    d.line([0, 15, 15, 0], fill=(255, 255, 255, 200))
    im.save(TEX_DIR / "barrier_field.png")

    # Dark glass: translucent with reflection diagonal.
    im = Image.new("RGBA", (16, 16), (38, 50, 56, 150))
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 15, 15], outline=(120, 144, 156, 255))
    d.line([2, 14, 10, 2], fill=(255, 255, 255, 120), width=1)
    im.save(TEX_DIR / "glass_dark.png")


# ------------------------------------------------------------------- models
def el(frm, to, tex, faces=None, rotation=None):
    e = {"from": list(frm), "to": list(to)}
    if isinstance(tex, dict):  # per-face texture map passed as 3rd arg
        faces, tex = tex, None
    if faces is None:
        e["faces"] = {k: {"texture": f"#{tex}"} for k in
                      ("down", "up", "north", "south", "east", "west")}
    else:
        e["faces"] = {k: {"texture": f"#{v}"} for k, v in faces.items()}
    if rotation:
        e["rotation"] = rotation
    return e


def face_map(**kw):
    """Per-face texture dict; unspecified faces use 'all' default."""
    return kw


def model(textures, elements):
    return {"textures": {k: f"smartinfrastructure:block/{v}" for k, v in textures.items()},
            "elements": elements}


def all_faces(tex):
    return {k: tex for k in ("down", "up", "north", "south", "east", "west")}


def sensor(head_tex, extra=None):
    els = [
        el([6, 0, 6], [10, 1, 10], "metal_dark"),
        el([7, 1, 7], [9, 12, 9], "metal_light"),
        el([5, 12, 5], [11, 15, 11], head_tex),
    ]
    if extra:
        els += extra
    return els


def sensor_model(head_tex, extra=None):
    texs = {"metal_dark": "metal_dark", "metal_light": "metal_light", head_tex: head_tex}
    if extra:
        for e in extra:
            for f in e.get("faces", {}).values():
                t = f["texture"].lstrip("#")
                texs.setdefault(t, t)
    return model(texs, sensor(head_tex, extra))


def tower(beacon_tex):
    return [
        el([7, 0, 7], [9, 15, 9], "metal_light"),
        el([4, 12, 7], [12, 14, 9], "metal_dark"),
        el([7, 12, 7], [9, 14, 9], beacon_tex),
        el([5, 15, 5], [11, 16, 11], "antenna_top"),
    ]


def tower_model(beacon_tex):
    return model({"metal_light": "metal_light", "metal_dark": "metal_dark",
                  "antenna_top": "antenna_top", beacon_tex: beacon_tex}, tower(beacon_tex))


def console(panel_tex):
    return [
        el([4, 0, 2], [12, 1, 6], "metal_dark"),
        el([5, 1, 3], [11, 11, 5], {"north": panel_tex, "south": "metal_dark", "east": "metal_dark",
                                    "west": "metal_dark", "up": "metal_dark", "down": "metal_dark"}),
        el([7, 11, 3], [9, 13, 5], "metal_light"),
    ]


def console_model(panel_tex):
    return model({"metal_dark": "metal_dark", "metal_light": "metal_light", panel_tex: panel_tex},
                 console(panel_tex))


def make_models():
    MODEL_DIR.mkdir(parents=True, exist_ok=True)
    M = {}

    # --- solar panel: tilted photovoltaic panel on legs
    M["solar_panel"] = model(
        {"solar_cell": "solar_cell", "solar_frame": "solar_frame", "metal_dark": "metal_dark"},
        [
            el([0, 0, 0], [16, 1, 16], "metal_dark"),
            el([1, 1, 0], [2, 9, 2], "metal_dark"),
            el([14, 1, 0], [15, 9, 2], "metal_dark"),
            el([1, 1, 14], [2, 3, 15], "metal_dark"),
            el([14, 1, 14], [15, 3, 15], "metal_dark"),
            el([7, 1, 7], [9, 5, 9], "metal_dark"),
            el([0, 5, 0], [16, 6, 16], {"up": "solar_cell", "down": "solar_frame", "north": "solar_frame",
                                       "south": "solar_frame", "east": "solar_frame", "west": "solar_frame"},
               rotation={"axis": "x", "angle": 22.5, "origin": [8, 5, 8]}),
        ])

    # --- kinetic wheel: water wheel with rim, spokes, paddles
    M["kinetic_wheel"] = model(
        {"metal_rust": "metal_rust", "metal_dark": "metal_dark", "metal_light": "metal_light"},
        [
            el([4, 0, 6], [12, 1, 10], "metal_dark"),
            el([6, 0, 2], [10, 7, 4], "metal_dark"),
            el([6, 0, 12], [10, 7, 14], "metal_dark"),
            el([7, 7, 2], [9, 9, 14], "metal_dark"),
            el([2, 13, 6], [14, 15, 9], "metal_rust"),   # rim top
            el([2, 1, 6], [14, 3, 9], "metal_rust"),     # rim bottom
            el([2, 3, 6], [4, 13, 9], "metal_rust"),     # rim left
            el([12, 3, 6], [14, 13, 9], "metal_rust"),   # rim right
            el([6, 6, 6], [10, 10, 10], "metal_light"),  # hub
            el([4, 7, 6], [12, 9, 9], "metal_light"),    # spoke horizontal
            el([7, 3, 6], [9, 13, 9], "metal_light"),    # spoke vertical
            el([6, 15, 9], [10, 16, 11], "metal_rust"),  # paddles
            el([6, 1, 9], [10, 3, 11], "metal_rust"),
            el([1, 6, 9], [3, 10, 11], "metal_rust"),
            el([13, 6, 9], [15, 10, 11], "metal_rust"),
        ])

    # --- water turbine: water wheel in a channel, blue
    M["water_turbine"] = model(
        {"water": "water", "metal_dark": "metal_dark", "metal_red": "metal_red", "glow_cyan": "glow_cyan"},
        [
            el([0, 0, 5], [16, 2, 11], "water"),
            el([6, 0, 2], [10, 7, 4], "metal_dark"),
            el([6, 0, 12], [10, 7, 14], "metal_dark"),
            el([7, 7, 2], [9, 9, 14], "metal_dark"),
            el([2, 12, 6], [14, 14, 9], "metal_red"),
            el([2, 2, 6], [14, 4, 9], "metal_red"),
            el([2, 4, 6], [4, 12, 9], "metal_red"),
            el([12, 4, 6], [14, 12, 9], "metal_red"),
            el([6, 6, 6], [10, 10, 10], "metal_red"),
            el([4, 7, 6], [12, 9, 9], "metal_red"),
            el([7, 3, 6], [9, 12, 9], "metal_red"),
            el([6, 14, 6], [10, 16, 10], "metal_dark"),
            el([7, 14, 7], [9, 16, 9], "glow_cyan"),
        ])

    # --- drone stations
    M["drone_station"] = model(
        {"metal_dark": "metal_dark", "metal_light": "metal_light", "metal_purple": "metal_purple",
         "hazard": "hazard", "glow_purple": "glow_purple", "screen": "screen"},
        [
            el([1, 0, 1], [15, 1, 15], {"up": "hazard", "down": "metal_dark", "north": "metal_dark",
                                       "south": "metal_dark", "east": "metal_dark", "west": "metal_dark"}),
            el([2, 3, 6], [5, 5, 10], "metal_dark"),
            el([11, 3, 6], [14, 5, 10], "metal_dark"),
            el([6, 1, 6], [10, 9, 10], {"north": "screen", "south": "metal_light", "east": "metal_light",
                                        "west": "metal_light", "up": "metal_dark", "down": "metal_dark"}),
            el([7, 9, 7], [9, 13, 9], "metal_purple"),
            el([7, 13, 7], [9, 15, 9], "glow_purple"),
        ])
    M["combat_drone_station"] = model(
        {"metal_dark": "metal_dark", "metal_black": "metal_black", "metal_red": "metal_red",
         "weapon": "weapon", "radar": "radar", "glow_red": "glow_red"},
        [
            el([1, 0, 1], [15, 1, 15], "metal_red"),
            el([6, 1, 6], [10, 10, 10], "metal_black"),
            el([7, 10, 0], [9, 12, 6], "weapon"),
            el([6, 10, 6], [10, 12, 10], "metal_black"),
            el([5, 12, 5], [11, 15, 11], "radar"),
            el([7, 15, 7], [9, 16, 9], "glow_red"),
        ])

    # --- wind turbine
    M["wind_turbine"] = model(
        {"metal_light": "metal_light", "metal_dark": "metal_dark"},
        [
            el([7, 0, 7], [9, 16, 9], "metal_light"),
            el([5, 13, 5], [11, 15, 11], "metal_dark"),
            el([7, 13, 2], [9, 15, 4], "metal_dark"),
            el([7, 13, 2], [9, 16, 4], "metal_light"),   # blade up
            el([2, 10, 2], [5, 13, 4], "metal_light"),   # blade lower-left
            el([11, 10, 2], [14, 13, 4], "metal_light"), # blade lower-right
        ])

    # --- energy storage / capacitor / reactors
    M["energy_storage"] = model(
        {"metal_dark": "metal_dark", "metal_light": "metal_light", "energy_core": "energy_core", "glow_cyan": "glow_cyan"},
        [
            el([4, 0, 4], [12, 1, 12], "metal_dark"),
            el([4, 1, 4], [12, 13, 12], {"north": "energy_core", "south": "energy_core", "east": "metal_dark",
                                         "west": "metal_dark", "up": "metal_dark", "down": "metal_dark"}),
            el([5, 13, 5], [11, 15, 11], "metal_dark"),
            el([12, 5, 6], [14, 7, 8], "metal_light"),
            el([12, 7, 6], [14, 9, 8], "glow_cyan"),
        ])
    M["energy_capacitor"] = model(
        {"metal_dark": "metal_dark", "energy_core": "energy_core", "glow_cyan": "glow_cyan"},
        [
            el([4, 0, 4], [12, 1, 12], "metal_dark"),
            el([5, 1, 5], [11, 13, 11], "energy_core"),
            el([6, 13, 6], [10, 15, 10], "metal_dark"),
            el([6, 15, 6], [8, 16, 8], "glow_cyan"),
            el([8, 15, 8], [10, 16, 10], "glow_cyan"),
        ])
    M["fusion_reactor"] = model(
        {"metal_dark": "metal_dark", "metal_black": "metal_black", "energy_core": "energy_core", "glow_cyan": "glow_cyan"},
        [
            el([1, 0, 1], [15, 1, 15], "metal_dark"),
            el([4, 1, 4], [12, 13, 12], {"north": "energy_core", "south": "metal_black", "east": "metal_black",
                                         "west": "metal_black", "up": "metal_black", "down": "metal_black"}),
            el([5, 13, 5], [11, 14, 11], "glow_cyan"),
            el([6, 14, 6], [10, 16, 10], "metal_dark"),
        ])
    M["coal_reactor"] = model(
        {"metal_dark": "metal_dark", "metal_black": "metal_black", "coal_top": "coal_top"},
        [
            el([3, 0, 3], [13, 1, 13], "metal_dark"),
            el([4, 1, 4], [12, 12, 12], "metal_black"),
            el([5, 12, 5], [11, 13, 11], "coal_top"),
            el([6, 13, 6], [10, 16, 10], "metal_dark"),
        ])
    M["lava_reactor"] = model(
        {"metal_dark": "metal_dark", "metal_red": "metal_red", "lava": "lava"},
        [
            el([3, 0, 3], [13, 1, 13], "metal_dark"),
            el([4, 1, 4], [12, 12, 12], "metal_red"),
            el([5, 12, 5], [11, 13, 11], "lava"),
            el([6, 13, 6], [10, 16, 10], "metal_dark"),
        ])

    # --- mining
    M["mining_laser"] = model(
        {"metal_dark": "metal_dark", "laser_head": "laser_head", "glow_red": "glow_red"},
        [
            el([3, 0, 3], [13, 1, 13], "metal_dark"),
            el([4, 1, 4], [12, 6, 12], "laser_head"),
            el([7, 3, 0], [9, 5, 4], "metal_dark"),
            el([7, 2, 0], [9, 4, 1], "glow_red"),
            el([7, 6, 7], [9, 8, 9], "metal_dark"),
        ])
    M["mining_drill"] = model(
        {"metal_dark": "metal_dark", "drill_bit": "drill_bit"},
        [
            el([3, 0, 3], [13, 1, 13], "metal_dark"),
            el([5, 1, 5], [11, 11, 11], "drill_bit"),
            el([6, 11, 6], [10, 13, 10], "metal_dark"),
            el([0, 6, 6], [6, 10, 10], "drill_bit"),
        ])

    # --- PLC controller
    M["plc_controller"] = model(
        {"metal_dark": "metal_dark", "metal_light": "metal_light", "screen": "screen"},
        [
            el([2, 0, 2], [14, 1, 14], "metal_dark"),
            el([4, 1, 4], [12, 9, 12], "metal_dark"),
            el([5, 5, 3], [11, 8, 4], {"north": "screen", "south": "metal_dark", "east": "metal_dark",
                                       "west": "metal_dark", "up": "metal_dark", "down": "metal_dark"}),
            el([12, 3, 6], [14, 6, 10], "metal_light"),
            el([7, 9, 7], [9, 11, 9], "metal_light"),
        ])

    # --- sensors
    M["proximity_sensor"] = sensor_model("sensor_eye")
    M["light_sensor"] = sensor_model("glow_orange")
    M["weather_sensor"] = sensor_model("sensor_eye",
        [el([7, 15, 7], [9, 16, 9], "antenna_top")])
    M["ore_detector"] = sensor_model("sensor_eye",
        [el([4, 11, 4], [12, 12, 12], "metal_light")])
    M["item_sensor"] = model(
        {"metal_dark": "metal_dark", "metal_light": "metal_light", "sensor_eye": "sensor_eye"},
        [
            el([4, 0, 4], [12, 1, 12], "metal_dark"),
            el([3, 1, 3], [13, 3, 13], "metal_light"),
            el([7, 3, 7], [9, 12, 9], "metal_dark"),
            el([5, 12, 5], [11, 15, 11], "sensor_eye"),
        ])

    # --- wireless
    M["wireless_transmitter"] = tower_model("glow_cyan")
    M["wireless_energy_transmitter"] = tower_model("glow_purple")
    for name, tip in [("wireless_receiver", "glow_cyan"), ("wireless_energy_receiver", "glow_purple")]:
        M[name] = model(
            {"metal_dark": "metal_dark", "metal_light": "metal_light", tip: tip},
            [
                el([3, 0, 3], [13, 1, 13], "metal_dark"),
                el([5, 1, 5], [11, 6, 11], "metal_dark"),
                el([7, 6, 7], [9, 11, 9], "metal_light"),
                el([7, 11, 7], [9, 12, 9], tip),
            ])
    M["signal_amplifier"] = model(
        {"metal_dark": "metal_dark", "glow_cyan": "glow_cyan"},
        [
            el([4, 0, 4], [12, 1, 12], "metal_dark"),
            el([5, 1, 5], [11, 10, 11], {"north": "glow_cyan", "south": "metal_dark", "east": "metal_dark",
                                         "west": "metal_dark", "up": "metal_dark", "down": "metal_dark"}),
            el([7, 10, 7], [9, 14, 9], "metal_dark"),
            el([7, 14, 7], [9, 15, 9], "glow_cyan"),
        ])

    # --- light / barrier / door / alarm / display / grinder / farm
    M["smart_light"] = model(
        {"metal_dark": "metal_dark", "glow_orange": "glow_orange"},
        [el([7, 0, 7], [9, 11, 9], "metal_dark"),
         el([5, 11, 5], [11, 14, 11], "glow_orange"),
         el([6, 14, 6], [10, 15, 10], "metal_dark")])
    M["energy_barrier"] = model(
        {"metal_dark": "metal_dark", "barrier_field": "barrier_field"},
        [el([0, 0, 0], [1, 12, 1], "metal_dark"),
         el([15, 0, 15], [16, 12, 16], "metal_dark"),
         el([0, 12, 0], [16, 13, 1], "metal_dark"),
         el([0, 0, 0], [16, 12, 1], "barrier_field")])
    M["smart_door"] = model(
        {"metal_dark": "metal_dark", "metal_light": "metal_light"},
        [el([0, 0, 0], [2, 16, 2], "metal_dark"),
         el([14, 0, 0], [16, 16, 2], "metal_dark"),
         el([0, 14, 0], [16, 16, 2], "metal_dark"),
         el([2, 0, 0], [14, 14, 2], "metal_dark"),
         el([7, 6, 2], [9, 8, 3], "metal_light")])
    M["alarm"] = model(
        {"metal_dark": "metal_dark", "alarm_red": "alarm_red", "glow_red": "glow_red"},
        [el([5, 0, 5], [11, 1, 11], "metal_dark"),
         el([5, 1, 5], [11, 9, 11], {"north": "alarm_red", "south": "metal_dark", "east": "metal_dark",
                                     "west": "metal_dark", "up": "metal_dark", "down": "metal_dark"}),
         el([6, 9, 6], [10, 12, 10], "alarm_red"),
         el([7, 12, 7], [9, 14, 9], "glow_red")])
    M["energy_display"] = model(
        {"metal_dark": "metal_dark", "screen_energy": "screen_energy"},
        [el([7, 0, 7], [9, 2, 9], "metal_dark"),
         el([4, 2, 6], [12, 13, 8], {"north": "screen_energy", "south": "metal_dark", "east": "metal_dark",
                                     "west": "metal_dark", "up": "metal_dark", "down": "metal_dark"}),
         el([4, 13, 6], [12, 14, 8], "metal_dark")])
    M["mob_grinder"] = model(
        {"metal_dark": "metal_dark", "drill_bit": "drill_bit", "cage": "cage"},
        [el([2, 0, 2], [14, 1, 14], "metal_dark"),
         el([2, 1, 2], [3, 12, 4], "metal_dark"),
         el([13, 1, 12], [14, 12, 14], "metal_dark"),
         el([3, 12, 3], [13, 14, 13], "cage"),
         el([4, 8, 4], [12, 10, 12], "drill_bit"),
         el([4, 1, 4], [12, 3, 12], "cage")])
    M["auto_farm"] = model(
        {"metal_dark": "metal_dark", "metal_light": "metal_light", "crop": "crop"},
        [el([1, 0, 1], [15, 1, 15], "metal_dark"),
         el([3, 1, 3], [13, 4, 13], "crop"),
         el([3, 4, 3], [4, 9, 5], "metal_dark"),
         el([12, 4, 11], [13, 9, 13], "metal_dark"),
         el([3, 9, 7], [13, 11, 9], "metal_dark"),
         el([11, 1, 11], [14, 6, 14], "metal_light")])

    # --- consoles
    M["day_night_switch"] = console_model("control_panel")
    M["remote_trigger"] = console_model("control_panel")
    M["tnt_remote"] = console_model("tnt_explosive")

    for name, data in M.items():
        (MODEL_DIR / f"{name}.json").write_text(json.dumps(data, indent=2) + "\n")
    print(f"wrote {len(M)} models")


if __name__ == "__main__":
    make_textures()
    make_models()
    print("done")
