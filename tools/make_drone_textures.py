#!/usr/bin/env python3
"""Detailed 64x32 entity textures for mining / combat drones.

Uniform detailed metal (panel lines, rivets, hazard stripe, accent)
so any auto-UV part samples a realistic surface.
"""
import pathlib
import random

from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/assets/smartinfrastructure/textures/entity"


def make(name, base, dark, light, accent, seed):
    rng = random.Random(seed)
    im = Image.new("RGB", (64, 32), base)
    d = ImageDraw.Draw(im)
    # top half lighter (sunlit metal), bottom half darker
    d.rectangle([0, 0, 63, 13], fill=light)
    d.rectangle([0, 18, 63, 31], fill=dark)
    # panel seams
    for x in range(0, 64, 8):
        d.line([x, 0, x, 31], fill=dark, width=1)
    for y in (7, 14, 21, 28):
        d.line([0, y, 63, y], fill=dark, width=1)
    # rivets at panel corners
    for x in range(2, 64, 8):
        for y in (2, 10, 20, 29):
            d.point([x, y], fill=(0, 0, 0))
    # accent stripe
    d.rectangle([0, 15, 63, 17], fill=accent)
    d.rectangle([0, 15, 63, 15], fill=(255, 255, 255))
    # hazard stripe
    for i in range(-2, 9):
        d.polygon([(i * 8, 31), (i * 8 + 3, 31), (i * 8 + 6, 28), (i * 8 + 9, 28)],
                  fill=(255, 193, 7))
    # grime speckles
    for _ in range(120):
        x, y = rng.randrange(64), rng.randrange(32)
        d.point([x, y], fill=(0, 0, 0) if rng.random() < 0.5 else (255, 255, 255))
    im.save(OUT / f"{name}.png")
    print("wrote", name)


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    make("drone", (69, 39, 160), (38, 20, 90), (120, 85, 200), (0, 229, 255), 7)
    make("combat_drone", (183, 28, 28), (100, 15, 15), (220, 70, 60), (255, 193, 7), 8)
