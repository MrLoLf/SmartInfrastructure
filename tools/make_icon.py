#!/usr/bin/env python3
"""Generate the SmartInfrastructure mod icon + publish icons.

Usage: python3 tools/make_icon.py
Outputs: publish/icons/icon-{64,128,256,512}.png, curseforge-icon.png,
modrinth-icon.png, and assets/smartinfrastructure/icon.png in every tree
(src, neoforge, neoforge26).
"""
import os, shutil
from PIL import Image, ImageDraw, ImageEnhance

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX = os.path.join(ROOT, "src/main/resources/assets/smartinfrastructure/textures/block/solar_panel.png")
OUT = os.path.join(ROOT, "publish", "icons")
os.makedirs(OUT, exist_ok=True)

def darken(img, f):
    return ImageEnhance.Brightness(img).enhance(f)

def warp_face(tex, size, coeffs, mask_poly):
    face = tex.transform((size[0], size[1]), Image.AFFINE, coeffs, resample=Image.BICUBIC)
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).polygon(mask_poly, fill=255)
    return face, mask

def voxel_cube(img, cx, cy, w, h, tex):
    face, mask = warp_face(tex, (2*w, 2*h),
        (8/w, 8/h, -8, -8/w, 8/h, 8),
        [(w, 0), (2*w, h), (w, 2*h), (0, h)])
    img.paste(face, (cx-w, cy-h), mask)
    face, mask = warp_face(darken(tex, 0.75), (w, 2*h),
        (16/w, 0, 0, -16/w, 16/h, 0),
        [(0, 0), (w, h), (w, 2*h), (0, h)])
    img.paste(face, (cx-w, cy), mask)
    face, mask = warp_face(darken(tex, 0.55), (w, 2*h),
        (-16/w, 0, 16, 16/w, 16/h, -16),
        [(w, 0), (0, h), (0, 2*h), (w, h)])
    img.paste(face, (cx, cy), mask)

def make_icon(size):
    img = Image.new("RGB", (size, size))
    d = ImageDraw.Draw(img, "RGBA")
    # dark tech background
    for y in range(size):
        t = y / size
        d.line([(0, y), (size, y)], fill=(int(26 - 10*t), int(26 - 8*t), int(46 + 20*t)))
    # circuit traces
    step = max(8, size // 8)
    for x in range(0, size, step):
        d.line([(x, 0), (x, size)], fill=(255, 90, 30, 25), width=1)
    for y in range(0, size, step):
        d.line([(0, y), (size, y)], fill=(255, 90, 30, 25), width=1)
    tex = Image.open(TEX).convert("RGB")
    scale = size / 128.0
    w = max(8, int(44 * scale)); h = max(6, int(28 * scale))
    cx, cy = size // 2, int(size * 0.42)
    # energy glow behind cube
    d.ellipse([cx - w - 6, cy - h - 6, cx + w + 6, cy + h + 6], fill=(255, 120, 20, 60))
    voxel_cube(img, cx, cy, w, h, tex)
    # ground shadow
    d.ellipse([cx - w, cy + h + 2, cx + w, cy + h + 6], fill=(0, 0, 0, 90))
    return img

if __name__ == "__main__":
    master = make_icon(128)
    master.save(f"{OUT}/icon-128.png")
    master.resize((256, 256), Image.NEAREST).save(f"{OUT}/icon-256.png")
    master.resize((512, 512), Image.NEAREST).save(f"{OUT}/icon-512.png")
    master.resize((64, 64), Image.NEAREST).save(f"{OUT}/icon-64.png")
    shutil.copyfile(f"{OUT}/icon-128.png", f"{OUT}/curseforge-icon.png")
    shutil.copyfile(f"{OUT}/icon-256.png", f"{OUT}/modrinth-icon.png")
    for tree in ["src/main/resources/assets/smartinfrastructure",
                 "neoforge/src/main/resources/assets/smartinfrastructure",
                 "neoforge26/src/main/resources/assets/smartinfrastructure"]:
        dst = os.path.join(ROOT, tree, "icon.png")
        shutil.copyfile(f"{OUT}/icon-64.png", dst)
        print("icon ->", dst)
    print("publish icons written to", OUT)
