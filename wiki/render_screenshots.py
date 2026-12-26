#!/usr/bin/env python3
"""Render wiki screenshots/diagrams from the mod's real in-game textures.

Usage: python3 wiki/render_screenshots.py
Outputs: wiki/images/*.png (960x540).
"""
import os, random, math
from PIL import Image, ImageDraw, ImageFont, ImageEnhance

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX_BLOCK = os.path.join(ROOT, "src/main/resources/assets/smartinfrastructure/textures/block")
TEX_ITEM = os.path.join(ROOT, "src/main/resources/assets/smartinfrastructure/textures/item")
TEX_ENTITY = os.path.join(ROOT, "src/main/resources/assets/smartinfrastructure/textures/entity")
OUT = os.path.join(ROOT, "wiki", "images")
os.makedirs(OUT, exist_ok=True)
W, H = 960, 540
GROUND_Y = 360

def font(bold=False, size=20):
    paths = ["/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" if bold
             else "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
             "/usr/share/fonts/liberation/LiberationSans-Bold.ttf" if bold
             else "/usr/share/fonts/liberation/LiberationSans-Regular.ttf"]
    for p in paths:
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()

def load_tex(kind, name):
    d = {"block": TEX_BLOCK, "item": TEX_ITEM, "entity": TEX_ENTITY}[kind]
    p = os.path.join(d, name + ".png")
    if os.path.exists(p):
        return Image.open(p).convert("RGB")
    print(f"WARN missing texture: {p}")
    return Image.new("RGB", (16, 16), (200, 40, 40))

def darken(img, f):
    return ImageEnhance.Brightness(img).enhance(f)

def warp_face(tex, size, coeffs, mask_poly):
    """Warp texture onto a parallelogram face; return face image + mask."""
    face = tex.transform((size[0], size[1]), Image.AFFINE, coeffs, resample=Image.BICUBIC)
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).polygon(mask_poly, fill=255)
    return face, mask

def voxel_cube(img, cx, cy, w, h, tex):
    """Draw an isometric voxel cube centered at (cx, cy) (top vertex at cy-h)."""
    # Top face (rhombus): bbox (2w, 2h) at (cx-w, cy-h)
    face, mask = warp_face(tex, (2*w, 2*h),
        (8/w, 8/h, -8, -8/w, 8/h, 8),
        [(w, 0), (2*w, h), (w, 2*h), (0, h)])
    img.paste(face, (cx-w, cy-h), mask)
    # Left face: bbox (w, 2h) at (cx-w, cy)
    face, mask = warp_face(darken(tex, 0.75), (w, 2*h),
        (16/w, 0, 0, -16/w, 16/h, 0),
        [(0, 0), (w, h), (w, 2*h), (0, h)])
    img.paste(face, (cx-w, cy), mask)
    # Right face: bbox (w, 2h) at (cx, cy)
    face, mask = warp_face(darken(tex, 0.55), (w, 2*h),
        (-16/w, 0, 16, 16/w, 16/h, -16),
        [(w, 0), (0, h), (0, 2*h), (w, h)])
    img.paste(face, (cx, cy), mask)

def scene_base(seed=1, ground="grass"):
    img = Image.new("RGB", (W, H), (135, 206, 235))
    d = ImageDraw.Draw(img, "RGBA")
    # sky gradient
    for y in range(GROUND_Y):
        t = y / GROUND_Y
        d.line([(0, y), (W, y)], fill=(int(135 - 30*t), int(206 - 40*t), int(235 - 20*t)))
    # ground: grass top strip + dirt below (synthesized noise)
    rng = random.Random(seed)
    if ground == "grass":
        d.rectangle([0, GROUND_Y, W, GROUND_Y+60], fill=(96, 140, 60))
        for y in range(GROUND_Y, GROUND_Y+60):
            for x in range(0, W, 4):
                d.rectangle([x, y, x+3, y], fill=(rng.randint(80, 110), rng.randint(120, 150), rng.randint(40, 70)))
        d.rectangle([0, GROUND_Y+60, W, H], fill=(120, 80, 50))
        for y in range(GROUND_Y+60, H):
            for x in range(0, W, 4):
                d.rectangle([x, y, x+3, y], fill=(rng.randint(100, 135), rng.randint(65, 90), rng.randint(40, 60)))
    elif ground == "stone":
        d.rectangle([0, GROUND_Y, W, H], fill=(130, 130, 130))
        for y in range(GROUND_Y, H, 8):
            for x in range(0, W, 8):
                d.rectangle([x, y, x+7, y+7], fill=(rng.randint(115, 145),)*3)
    return img

def caption(img, text, sub=""):
    d = ImageDraw.Draw(img, "RGBA")
    d.rectangle([0, H-52, W, H], fill=(0, 0, 0, 170))
    d.text((24, H-46), text, font=font(True, 22), fill=(255, 255, 255))
    if sub:
        d.text((24, H-24), sub, font=font(False, 15), fill=(200, 200, 200))

def paste_icon(img, kind, name, cx, cy, size=64, shadow=True):
    tex = load_tex(kind, name).resize((size, size), Image.NEAREST)
    if shadow:
        d = ImageDraw.Draw(img)
        d.ellipse([cx-size//2+4, cy+size//2-8, cx+size//2+4, cy+size//2+2], fill=(0, 0, 0))
    img.paste(tex, (cx-size//2, cy-size//2))

def redstone_dust(d, x0, y0, x1, y1, step=14):
    n = max(1, int(math.hypot(x1-x0, y1-y0) / step))
    for i in range(n+1):
        x = int(x0 + (x1-x0)*i/n); y = int(y0 + (y1-y0)*i/n)
        d.ellipse([x-4, y-4, x+4, y+4], fill=(220, 30, 30))

def water_pool(d, x0, x1, y0=390, y1=480):
    d.rectangle([x0, y0, x1, y1], fill=(40, 110, 220))
    for yy in range(y0, y1, 12):
        for xx in range(x0, x1, 24):
            d.line([xx, yy, xx+16, yy], fill=(120, 190, 255), width=3)

def lava_pool(d, x0, x1, y0=390, y1=480):
    d.rectangle([x0, y0, x1, y1], fill=(240, 90, 10))
    for yy in range(y0, y1, 10):
        for xx in range(x0, x1, 30):
            d.ellipse([xx, yy, xx+14, yy+6], fill=(255, 200, 40))

# ---------- scene screenshots ----------
def do_scenes():
    # solar panel
    img = scene_base(1); voxel_cube(img, 480, 290, 110, 70, load_tex("block", "solar_panel"))
    caption(img, "Solar Panel", "Generates 20 FE/t into adjacent Energy Storage when exposed to sky light.")
    img.save(f"{OUT}/solar-panel.png")
    # fusion reactor
    img = scene_base(2, "stone"); voxel_cube(img, 480, 285, 120, 75, load_tex("block", "fusion_reactor"))
    caption(img, "Fusion Reactor", "500 FE/t into adjacent Energy Storage — the strongest generator.")
    img.save(f"{OUT}/fusion-reactor.png")
    # energy storage + capacitor
    img = scene_base(3, "stone")
    voxel_cube(img, 330, 300, 90, 60, load_tex("block", "energy_storage"))
    voxel_cube(img, 630, 300, 90, 60, load_tex("block", "energy_capacitor"))
    caption(img, "Energy Storage (100k FE) + Energy Capacitor (1M FE)", "Generators feed adjacent storage. Energy Cell adds 5000 FE.")
    img.save(f"{OUT}/energy-storage.png")
    # wireless network
    img = scene_base(4)
    d = ImageDraw.Draw(img)
    redstone_dust(d, 120, 420, 380, 420); redstone_dust(d, 580, 420, 840, 420)
    voxel_cube(img, 250, 300, 85, 55, load_tex("block", "wireless_transmitter"))
    voxel_cube(img, 710, 300, 85, 55, load_tex("block", "wireless_receiver"))
    d = ImageDraw.Draw(img, "RGBA")
    for r, a in [(70, 160), (110, 100), (150, 60)]:
        d.ellipse([250-r, 260-r, 250+r, 260+r], outline=(255, 80, 80, a), width=3)
    caption(img, "Wireless Transmitter <-> Receiver", "Channels 0-15. Transmitter reads redstone from below; receiver outputs the signal.")
    img.save(f"{OUT}/wireless-network.png")
    # plc controller
    img = scene_base(5)
    d = ImageDraw.Draw(img)
    redstone_dust(d, 140, 420, 420, 420); redstone_dust(d, 540, 420, 820, 420)
    voxel_cube(img, 480, 300, 100, 65, load_tex("block", "plc_controller"))
    caption(img, "PLC Controller", "Right-click to open the node-based program editor.")
    img.save(f"{OUT}/plc-controller.png")
    # mining drone
    img = scene_base(6)
    voxel_cube(img, 300, 300, 85, 55, load_tex("block", "drone_station"))
    paste_icon(img, "entity", "drone", 650, 180, 80)
    d = ImageDraw.Draw(img, "RGBA")
    d.ellipse([610, 230, 690, 245], fill=(0, 0, 0, 80))
    caption(img, "Mining Drone", "Right-click the Drone Station to deploy. Scans for ores (radius 16) and mines them.")
    img.save(f"{OUT}/mining-drone.png")
    # combat drone
    img = scene_base(7)
    voxel_cube(img, 300, 300, 85, 55, load_tex("block", "combat_drone_station"))
    paste_icon(img, "entity", "combat_drone", 640, 190, 80)
    d = ImageDraw.Draw(img)
    d.rectangle([780, 380, 850, 450], fill=(120, 30, 30))
    d.rectangle([790, 390, 800, 400], fill=(255, 255, 0)); d.rectangle([830, 390, 840, 400], fill=(255, 255, 0))
    caption(img, "Combat Drone", "Attacks hostile mobs within radius 16.")
    img.save(f"{OUT}/combat-drone.png")
    # wind turbine
    img = scene_base(8)
    voxel_cube(img, 480, 300, 90, 60, load_tex("block", "wind_turbine"))
    d = ImageDraw.Draw(img)
    for yy in (150, 190, 230):
        d.arc([120, yy-30, 320, yy+30], 0, 180, fill=(255, 255, 255), width=3)
        d.arc([640, yy-30, 840, yy+30], 0, 180, fill=(255, 255, 255), width=3)
    caption(img, "Wind Turbine", "10 FE/t clear, 25 FE/t rain, 40 FE/t thunder. Feeds adjacent storage.")
    img.save(f"{OUT}/wind-turbine.png")
    # water turbine
    img = scene_base(9)
    water_pool(ImageDraw.Draw(img), 60, 400)
    voxel_cube(img, 620, 300, 90, 60, load_tex("block", "water_turbine"))
    caption(img, "Water Turbine", "30 FE/t when water is adjacent. Feeds adjacent storage.")
    img.save(f"{OUT}/water-turbine.png")
    # coal + lava reactor
    img = scene_base(10, "stone")
    lava_pool(ImageDraw.Draw(img), 560, 900)
    voxel_cube(img, 300, 300, 90, 60, load_tex("block", "coal_reactor"))
    voxel_cube(img, 660, 300, 90, 60, load_tex("block", "lava_reactor"))
    caption(img, "Coal Reactor + Lava Reactor", "Coal: 10 FE/t from coal in adjacent chests. Lava: 50 FE/t next to lava.")
    img.save(f"{OUT}/coal-lava-reactor.png")
    # mining tools (tunnel)
    img = Image.new("RGB", (W, H), (25, 25, 30))
    d = ImageDraw.Draw(img)
    for yy in range(0, 540, 20):
        d.line([0, yy, W, yy], fill=(45, 45, 50), width=1)
    voxel_cube(img, 300, 300, 90, 60, load_tex("block", "mining_laser"))
    voxel_cube(img, 660, 300, 90, 60, load_tex("block", "mining_drill"))
    d.line([300, 360, 300, 470], fill=(255, 60, 60), width=5)
    caption(img, "Mining Laser + Mining Drill", "Laser destroys the block below. Drill mines forward and moves into the space.")
    img.save(f"{OUT}/mining-tools.png")
    # upgrade cards + alloys
    img = scene_base(11, "stone")
    for i, card in enumerate(["upgrade_card_1", "upgrade_card_2", "upgrade_card_3", "upgrade_card_4", "upgrade_card_5"]):
        paste_icon(img, "item", card, 140 + i*170, 260, 72)
    for i, alloy in enumerate(["reinforced_alloy", "advanced_alloy", "nano_alloy", "quantum_alloy", "singularity_alloy"]):
        paste_icon(img, "item", alloy, 140 + i*170, 410, 48)
    caption(img, "Upgrade Cards I-V + Alloy Chain", "Use a card on a supported block to raise its tier. Generation up to x7, capacity up to x32.")
    img.save(f"{OUT}/upgrade-cards.png")
    # smart home
    img = Image.new("RGB", (W, H), (90, 80, 70))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 80, W, 420], fill=(150, 130, 110))  # wall
    d.rectangle([0, 420, W, H], fill=(110, 90, 70))     # floor
    voxel_cube(img, 250, 300, 80, 50, load_tex("block", "smart_light"))
    voxel_cube(img, 480, 300, 80, 50, load_tex("block", "smart_door"))
    voxel_cube(img, 710, 300, 80, 50, load_tex("block", "alarm"))
    caption(img, "Smart Light / Smart Door / Alarm", "Toggle with a click or the Remote Tablet. Light emits light, door removes collision, alarm plays a sound.")
    img.save(f"{OUT}/smart-home.png")

# ---------- GUI screenshots ----------
def gui_base():
    img = scene_base(20)
    d = ImageDraw.Draw(img, "RGBA")
    d.rectangle([0, 0, W, H], fill=(0, 0, 0, 140))
    return img, d

def panel(d, x, y, w, h, title):
    d.rectangle([x, y, x+w, y+h], fill=(40, 40, 40), outline=(0, 0, 0), width=2)
    d.rectangle([x+4, y+4, x+w-4, y+h-4], fill=(85, 85, 85), outline=(160, 160, 160), width=1)
    d.text((x+14, y+10), title, font=font(True, 20), fill=(255, 255, 255))

def button(d, x, y, w, h, label, accent=False):
    d.rectangle([x, y, x+w, y+h], fill=(170, 170, 170) if accent else (120, 120, 120), outline=(0, 0, 0), width=1)
    d.rectangle([x+2, y+2, x+w-2, y+h-2], fill=(190, 190, 190) if accent else (140, 140, 140), outline=(255, 255, 255), width=1)
    tw = d.textlength(label, font=font(True, 13))
    d.text((x + (w-tw)/2, y + h/2 - 9), label, font=font(True, 13), fill=(0, 0, 0))

def do_gui():
    # PLC editor
    img, d = gui_base()
    panel(d, 120, 40, 720, 440, "PLC Controller - Node Editor")
    nodes = ["INPUT_REDSTONE", "CONSTANT", "AND", "OR", "NOT", "XOR", "TIMER", "COUNTER", "DELAY",
             "COMPARATOR", "BUFFER", "RANDOM", "PULSE", "ADD", "SUBTRACT", "SR_LATCH", "NAND", "NOR", "XNOR",
             "THRESHOLD", "OUTPUT"]
    for i, n in enumerate(nodes):
        button(d, 140, 80 + (i % 10) * 34, 260, 26, "Add " + n, accent=(n in ("AND", "OUTPUT")))
    for i, n in enumerate(["#1 INPUT_REDSTONE", "#2 AND", "#3 OUTPUT"]):
        button(d, 430, 80 + i * 30, 340, 26, n, accent=(i == 1))
    button(d, 140, 420, 140, 26, "Param -"); button(d, 290, 420, 140, 26, "Param +")
    button(d, 440, 420, 200, 26, "Send program", accent=True)
    d.text((430, 180), "Selected: #2 AND param=0 inputs=[1, -1]", font=font(False, 14), fill=(255, 255, 255))
    d.text((140, 470), "PLC at 0, 64, 0 - nodes: 3", font=font(False, 14), fill=(200, 200, 200))
    caption(img, "PLC Node Editor", "Add nodes, wire inputs, tune params, send. The OUTPUT node drives redstone.")
    img.save(f"{OUT}/plc-editor.png")
    # Energy SCADA
    img, d = gui_base()
    panel(d, 240, 90, 480, 300, "Energy Grid - SCADA")
    d.text((260, 130), "Stored energy: 45,000 / 100,000 FE", font=font(True, 22), fill=(255, 255, 255))
    d.rectangle([260, 170, 700, 196], fill=(40, 40, 40), outline=(0, 0, 0))
    d.rectangle([262, 172, 262 + int(440*0.45), 194], fill=(60, 200, 60))
    d.text((260, 215), "Solar Panel -> Energy Storage", font=font(False, 16), fill=(200, 200, 200))
    d.text((260, 240), "Wireless Energy Transmitter -> channel 3", font=font(False, 16), fill=(200, 200, 200))
    d.text((260, 265), "Wireless Energy Receiver -> Energy Storage", font=font(False, 16), fill=(200, 200, 200))
    caption(img, "Energy Display (SCADA)", "Right-click an Energy Display next to Energy Storage to see stored energy.")
    img.save(f"{OUT}/energy-scada.png")
    # Remote tablet
    img, d = gui_base()
    panel(d, 240, 60, 480, 380, "Remote Tablet")
    for i, label in enumerate(["Toggle device at 12, 65, -3", "Toggle device at 12, 64, -3", "Toggle device at 14, 65, -2"]):
        button(d, 260, 100 + i * 34, 440, 26, label)
    d.text((260, 220), "No smart devices nearby", font=font(False, 16), fill=(200, 200, 200))
    d.text((260, 250), "Aim at a Smart Light / Smart Door and use", font=font(False, 14), fill=(180, 180, 180))
    d.text((260, 270), "the tablet to toggle it directly.", font=font(False, 14), fill=(180, 180, 180))
    caption(img, "Remote Tablet", "Toggles smart lights and doors in range, or opens this device list.")
    img.save(f"{OUT}/remote-tablet.png")

# ---------- how-it-works diagrams ----------
def diagram_box(d, x, y, w, h, title, lines, color=(60, 90, 160)):
    d.rectangle([x, y, x+w, y+h], fill=color, outline=(0, 0, 0), width=2)
    d.rectangle([x+4, y+4, x+w-4, y+h-4], fill=(240, 240, 240), outline=(255, 255, 255), width=1)
    d.text((x+10, y+8), title, font=font(True, 16), fill=(0, 0, 0))
    for i, ln in enumerate(lines):
        d.text((x+10, y+34 + i*20), ln, font=font(False, 13), fill=(40, 40, 40))

def arrow(d, x0, y0, x1, y1, label=""):
    d.line([x0, y0, x1, y1], fill=(20, 20, 20), width=3)
    ang = math.atan2(y1-y0, x1-x0)
    for s in (0.35, -0.35):
        d.line([x1, y1, x1 - 14*math.cos(ang+s), y1 - 14*math.sin(ang+s)], fill=(20, 20, 20), width=3)
    if label:
        d.text(((x0+x1)/2 - 30, (y0+y1)/2 - 22), label, font=font(True, 13), fill=(20, 20, 20))

def do_diagrams():
    # energy flow
    img = Image.new("RGB", (W, H), (245, 245, 245)); d = ImageDraw.Draw(img)
    diagram_box(d, 30, 120, 190, 90, "GENERATORS", ["Solar Panel 20 FE/t", "Fusion Reactor 500 FE/t", "Wind / Water / Coal / Lava"])
    diagram_box(d, 320, 120, 190, 90, "ENERGY STORAGE", ["100k FE (Capacitor 1M)", "adjacent only"])
    diagram_box(d, 610, 120, 190, 90, "WIRELESS ENERGY", ["Transmitter drains storage", "Receiver feeds storage"])
    diagram_box(d, 320, 320, 190, 90, "ENERGY STORAGE", ["remote site"], color=(150, 80, 30))
    arrow(d, 220, 165, 320, 165, "feeds")
    arrow(d, 510, 165, 610, 165, "1000 FE/t")
    arrow(d, 705, 210, 705, 320, "wireless")
    d.text((30, 30), "How energy flows", font=font(True, 28), fill=(0, 0, 0))
    d.text((30, 470), "Generators only feed Energy Storage placed directly adjacent. Wireless energy moves FE between sites on a channel.", font=font(False, 15), fill=(60, 60, 60))
    caption(img, "Energy Flow Diagram", "")
    img.save(f"{OUT}/energy-flow-diagram.png")
    # wireless channels
    img = Image.new("RGB", (W, H), (245, 245, 245)); d = ImageDraw.Draw(img)
    diagram_box(d, 30, 120, 200, 100, "TRANSMITTER", ["reads redstone below", "broadcasts signal"])
    diagram_box(d, 730, 120, 200, 100, "RECEIVER", ["outputs signal", "on its channel"])
    for i in range(16):
        x = 280 + (i % 4) * 105; y = 120 + (i // 4) * 70
        d.rectangle([x, y, x+90, y+50], fill=(220, 230, 255) if i % 2 == 0 else (255, 230, 200), outline=(0, 0, 0))
        d.text((x+10, y+12), f"Channel {i}", font=font(True, 15), fill=(0, 0, 0))
        if i == 3:
            d.rectangle([x-3, y-3, x+93, y+53], outline=(255, 0, 0), width=3)
    d.text((280, 410), "Both sides must be on the same channel (0-15). Use Wireless Remote to cycle channels.", font=font(False, 15), fill=(60, 60, 60))
    d.text((30, 30), "Wireless Channels 0-15", font=font(True, 28), fill=(0, 0, 0))
    caption(img, "Wireless Channels Diagram", "")
    img.save(f"{OUT}/wireless-channels-diagram.png")
    # plc logic
    img = Image.new("RGB", (W, H), (245, 245, 245)); d = ImageDraw.Draw(img)
    diagram_box(d, 30, 150, 200, 90, "INPUT_REDSTONE", ["reads redstone below", "param: none"], color=(180, 60, 60))
    diagram_box(d, 380, 150, 200, 90, "AND", ["input 0 AND input 1", "param: none"], color=(60, 90, 160))
    diagram_box(d, 730, 150, 200, 90, "OUTPUT", ["drives redstone signal", "param: none"], color=(60, 160, 60))
    arrow(d, 230, 195, 380, 195, "")
    arrow(d, 580, 195, 730, 195, "")
    diagram_box(d, 380, 320, 200, 80, "CONSTANT 15", ["fixed signal source"], color=(150, 80, 30))
    arrow(d, 480, 320, 480, 240, "")
    d.text((30, 30), "PLC Logic Example", font=font(True, 28), fill=(0, 0, 0))
    d.text((30, 470), "Wire node inputs to other nodes (or -1 for none). The OUTPUT node value becomes the controller's redstone signal.", font=font(False, 15), fill=(60, 60, 60))
    caption(img, "PLC Logic Diagram", "")
    img.save(f"{OUT}/plc-logic-diagram.png")

if __name__ == "__main__":
    do_scenes()
    do_gui()
    do_diagrams()
    print("done:", sorted(os.listdir(OUT)))
