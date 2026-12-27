#!/usr/bin/env python3
"""Realistic item icons for SmartInfrastructure.

Block items: 3D cube icon (top/left/right faces with shading) sampled
from the block's primary texture. Non-block items: ingots, upgrade
cards with Roman numerals, battery, devices, remote.
"""
import pathlib
import random

from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parent.parent
TEX_DIR = ROOT / "src/main/resources/assets/smartinfrastructure/textures/item"
BLOCK_TEX = ROOT / "src/main/resources/assets/smartinfrastructure/textures/block"


def shade_px(px, f):
    return tuple(max(0, min(255, int(v * f))) for v in px[:3]) + px[3:]


def cube_icon(name, primary_texture):
    """Draw a 3D block icon using the block's primary texture."""
    src = Image.open(BLOCK_TEX / f"{primary_texture}.png").convert("RGBA")
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    # Faces: top (light), left (normal), right (dark). Sample source with
    # offset so faces show different parts of the texture.
    def face(box, src_off, f):
        x0, y0, x1, y1 = box
        for yy in range(y0, y1 + 1):
            for xx in range(x0, x1 + 1):
                sx = (xx - x0 + src_off[0]) % 16
                sy = (yy - y0 + src_off[1]) % 16
                im.putpixel((xx, yy), shade_px(src.getpixel((sx, sy)), f))
    face((4, 1, 11, 5), (0, 0), 1.25)    # top
    face((2, 6, 7, 13), (0, 8), 1.0)     # left
    face((8, 6, 13, 13), (8, 8), 0.7)    # right
    d = ImageDraw.Draw(im)
    d.line([2, 6, 7, 6], fill=(0, 0, 0))
    d.line([8, 6, 13, 6], fill=(0, 0, 0))
    d.line([2, 6, 2, 13], fill=(0, 0, 0))
    d.line([13, 6, 13, 13], fill=(0, 0, 0))
    d.line([2, 13, 13, 13], fill=(0, 0, 0))
    d.line([4, 1, 11, 1], fill=(0, 0, 0))
    d.line([4, 1, 2, 6], fill=(0, 0, 0))
    d.line([11, 1, 13, 6], fill=(0, 0, 0))
    d.line([4, 5, 11, 5], fill=(0, 0, 0))
    im.save(TEX_DIR / f"{name}.png")


BLOCK_PRIMARY = {
    "solar_panel": "solar_cell", "kinetic_wheel": "metal_rust",
    "water_turbine": "metal_red", "drone_station": "metal_purple",
    "combat_drone_station": "metal_red", "wind_turbine": "metal_light",
    "energy_storage": "energy_core", "energy_capacitor": "energy_core",
    "fusion_reactor": "energy_core", "coal_reactor": "coal_top",
    "lava_reactor": "lava", "mining_laser": "laser_head",
    "mining_drill": "drill_bit", "plc_controller": "screen",
    "proximity_sensor": "sensor_eye", "light_sensor": "glow_orange",
    "weather_sensor": "sensor_eye", "ore_detector": "sensor_eye",
    "item_sensor": "sensor_eye", "wireless_transmitter": "antenna_top",
    "wireless_energy_transmitter": "antenna_top",
    "wireless_receiver": "metal_dark", "wireless_energy_receiver": "metal_dark",
    "signal_amplifier": "glow_cyan", "smart_light": "glow_orange",
    "energy_barrier": "glow_cyan", "smart_door": "metal_dark",
    "alarm": "alarm_red", "energy_display": "screen_energy",
    "mob_grinder": "drill_bit", "auto_farm": "crop",
    "day_night_switch": "control_panel", "remote_trigger": "control_panel",
    "tnt_remote": "tnt_explosive",
}


def ingot(name, base, accent, seed):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    # Ingot: trapezoid with gradient shading.
    for y in range(5, 14):
        f = 1.3 - 0.5 * ((y - 5) / 9)
        col = tuple(max(0, min(255, int(v * f))) for v in base)
        d.line([3 + (y - 5) // 2, y, 13 - (y - 5) // 2, y], fill=col, width=1)
    d.line([3, 5, 13, 5], fill=tuple(min(255, v + 40) for v in base))
    d.line([3, 13, 13, 13], fill=tuple(max(0, v - 50) for v in base))
    d.line([3, 5, 6, 13], fill=(0, 0, 0))
    d.line([13, 5, 10, 13], fill=(0, 0, 0))
    d.rectangle([7, 8, 9, 9], fill=accent)
    rng = random.Random(seed)
    for _ in range(8):
        d.point([rng.randrange(4, 13), rng.randrange(6, 13)], fill=(255, 255, 255))
    im.save(TEX_DIR / f"{name}.png")


# 3x5 pixel font for Roman numerals.
FONT = {
    "I": ["#..", "#..", "#..", "#..", "#.."],
    "V": ["#.#", "#.#", "#.#", "#.#", ".#."],
    "X": ["#.#", "#.#", ".#.", "#.#", "#.#"],
}
def draw_numeral(d, text, x0, y0, color):
    for i, ch in enumerate(text):
        for dy, row in enumerate(FONT[ch]):
            for dx, c in enumerate(row):
                if c == "#":
                    d.point([x0 + i * 4 + dx, y0 + dy], fill=color)


def upgrade_card(tier):
    name = f"upgrade_card_{tier}"
    colors = {1: (180, 120, 60), 2: (200, 200, 210), 3: (255, 193, 7),
              4: (200, 120, 255), 5: (255, 80, 120)}
    accent = colors[tier]
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle([2, 1, 13, 14], fill=(20, 20, 30), outline=(255, 193, 7))
    d.rectangle([2, 1, 13, 3], fill=accent)
    d.rectangle([2, 13, 13, 14], fill=accent)
    # Circuit traces.
    d.line([4, 6, 11, 6], fill=(0, 229, 255), width=1)
    d.line([4, 11, 11, 11], fill=(0, 229, 255), width=1)
    numeral = ["I", "II", "III", "IV", "V"][tier - 1]
    draw_numeral(d, numeral, 5 if len(numeral) == 1 else 4, 7, (255, 255, 255))
    im.save(TEX_DIR / f"{name}.png")


def energy_cell():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle([6, 1, 9, 3], fill=(96, 105, 110))
    d.rectangle([3, 4, 12, 13], fill=(38, 50, 56), outline=(0, 229, 255))
    for i, on in enumerate([True, True, True, False]):
        d.rectangle([4 + i * 2, 7, 5 + i * 2, 11], fill=(0, 229, 255) if on else (30, 60, 70))
    d.rectangle([3, 4, 12, 5], fill=(120, 144, 156))
    im.save(TEX_DIR / "energy_cell.png")


def explosive_charge():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle([3, 4, 12, 14], fill=(200, 50, 30), outline=(0, 0, 0))
    d.rectangle([3, 8, 12, 10], fill=(0, 0, 0))
    d.line([11, 4, 13, 1], fill=(120, 80, 40))
    d.point([13, 1], fill=(255, 193, 7))
    d.point([14, 1], fill=(255, 255, 255))
    im.save(TEX_DIR / "explosive_mining_charge.png")


def chip(name, glyph_color):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle([4, 4, 11, 11], fill=(38, 50, 56), outline=(144, 164, 174))
    for x in (5, 7, 9, 11):
        d.line([x, 2, x, 4], fill=(144, 164, 174))
        d.line([x, 11, x, 13], fill=(144, 164, 174))
    for y in (5, 7, 9, 11):
        d.line([2, y, 4, y], fill=(144, 164, 174))
        d.line([11, y, 13, y], fill=(144, 164, 174))
    d.rectangle([6, 6, 9, 9], fill=glyph_color)
    d.point([7, 7], fill=(255, 255, 255))
    im.save(TEX_DIR / f"{name}.png")


def device(name, kind):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if kind == "tablet":
        d.rectangle([3, 2, 12, 13], fill=(20, 20, 30), outline=(144, 164, 174))
        d.rectangle([4, 3, 11, 11], fill=(5, 15, 25))
        d.line([4, 5, 11, 5], fill=(0, 229, 255))
        d.line([4, 8, 10, 8], fill=(76, 175, 80))
        d.rectangle([5, 12, 10, 12], fill=(255, 193, 7))
    elif kind == "programmer":
        d.rectangle([4, 2, 11, 14], fill=(55, 71, 79), outline=(0, 0, 0))
        d.rectangle([5, 3, 10, 7], fill=(5, 15, 25))
        d.line([5, 5, 10, 5], fill=(0, 229, 255))
        for x in (5, 7, 9):
            d.rectangle([x, 10, x, 11], fill=(255, 61, 61))
        d.rectangle([5, 9, 10, 9], fill=(255, 193, 7))
    else:  # wireless_remote
        d.rectangle([5, 2, 10, 14], fill=(38, 50, 56), outline=(0, 0, 0))
        d.rectangle([6, 3, 9, 6], fill=(0, 229, 255))
        for y in (9, 11, 13):
            d.rectangle([6, y, 9, y], fill=(255, 61, 61))
    im.save(TEX_DIR / f"{name}.png")


def main():
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    for name, primary in BLOCK_PRIMARY.items():
        cube_icon(name, primary)
    ingot("reinforced_alloy", (120, 130, 140), (255, 193, 7), 1)
    ingot("advanced_alloy", (255, 193, 7), (255, 255, 255), 2)
    ingot("nano_alloy", (180, 220, 255), (0, 229, 255), 3)
    ingot("quantum_alloy", (140, 80, 220), (255, 120, 255), 4)
    ingot("singularity_alloy", (30, 30, 40), (255, 80, 120), 5)
    for tier in range(1, 6):
        upgrade_card(tier)
    energy_cell()
    explosive_charge()
    chip("mining_drone_upgrade", (255, 61, 61))
    device("plc_programmer", "programmer")
    device("remote_tablet", "tablet")
    device("wireless_remote", "remote")
    print("item textures done")


if __name__ == "__main__":
    main()
