#!/usr/bin/env python3
"""Replace hardcoded GUI/chat strings with translatable keys in all trees.

Yarn (Fabric 1.21.x): Text.translatable. Mojang (NeoForge + Fabric 26.x):
Component.translatable. Detected per file by which literal class it uses.
"""
import pathlib

TREES = ["."] + [f"fabric-{v}" for v in
    ["1.21.4", "1.21.5", "1.21.8", "1.21.10", "1.21.11", "26.1.2", "26.2", "26.3", "26.4.1"]] + \
    ["neoforge", "neoforge-21.4", "neoforge-21.5", "neoforge-21.8", "neoforge-21.10",
     "neoforge-21.11", "neoforge-26.1", "neoforge-26.2", "neoforge-26.3", "neoforge26"]

def patch_file(path, yarn_replacements, moj_replacements):
    if not path.exists():
        return
    t = path.read_text()
    if "translatable(" in t and "gui.smartinfrastructure" in t:
        return
    is_yarn = "Text.literal" in t
    repl = yarn_replacements if is_yarn else moj_replacements
    for old, new in repl:
        if old in t:
            t = t.replace(old, new)
    path.write_text(t)
    print("patched", path)

PLC_YARN = [
    ('Text.literal("PLC Controller — Node Editor")', 'Text.translatable("gui.smartinfrastructure.plc.title")'),
    ('Text.literal("Add " + type.name())', 'Text.translatable("gui.smartinfrastructure.plc.add", type.name())'),
    ('Text.literal("Param -")', 'Text.translatable("gui.smartinfrastructure.plc.param_decrease")'),
    ('Text.literal("Param +")', 'Text.translatable("gui.smartinfrastructure.plc.param_increase")'),
    ('Text.literal("Input 0: next source")', 'Text.translatable("gui.smartinfrastructure.plc.input_next", 0)'),
    ('Text.literal("Input 1: next source")', 'Text.translatable("gui.smartinfrastructure.plc.input_next", 1)'),
    ('Text.literal("Remove selected")', 'Text.translatable("gui.smartinfrastructure.plc.remove_selected")'),
    ('Text.literal("Send program")', 'Text.translatable("gui.smartinfrastructure.plc.send_program")'),
    ('Text.literal("#" + n.id() + " " + n.type().name())', 'Text.translatable("gui.smartinfrastructure.plc.node_button", n.id(), n.type().name())'),
    ('Text.literal("Selected #" + n.id() + " " + n.type().name() + " param=" + n.param() + " inputs=" + n.inputs())',
     'Text.translatable("gui.smartinfrastructure.plc.selected", n.id(), n.type().name(), n.param(), n.inputs())'),
    ('Text.literal("PLC at " + pos + " — nodes: " + nodes.size())',
     'Text.translatable("gui.smartinfrastructure.plc.footer", pos, nodes.size())'),
]
PLC_MOJANG = [
    ('Component.literal("PLC Controller — Node Editor")', 'Component.translatable("gui.smartinfrastructure.plc.title")'),
    ('Component.literal("Add " + type.name())', 'Component.translatable("gui.smartinfrastructure.plc.add", type.name())'),
    ('Component.literal("Param -")', 'Component.translatable("gui.smartinfrastructure.plc.param_decrease")'),
    ('Component.literal("Param +")', 'Component.translatable("gui.smartinfrastructure.plc.param_increase")'),
    ('Component.literal("Input 0: next source")', 'Component.translatable("gui.smartinfrastructure.plc.input_next", 0)'),
    ('Component.literal("Input 1: next source")', 'Component.translatable("gui.smartinfrastructure.plc.input_next", 1)'),
    ('Component.literal("Remove selected")', 'Component.translatable("gui.smartinfrastructure.plc.remove_selected")'),
    ('Component.literal("Send program")', 'Component.translatable("gui.smartinfrastructure.plc.send_program")'),
    ('Component.literal("#" + n.id() + " " + n.type().name())', 'Component.translatable("gui.smartinfrastructure.plc.node_button", n.id(), n.type().name())'),
    ('graphics.drawString(font, "# " + n.id() + " " + n.type().name() + " param=" + n.param() + " inputs=" + n.inputs(), 430, height - 30, 0xFFFFFF)',
     'graphics.drawString(font, Component.translatable("gui.smartinfrastructure.plc.selected", n.id(), n.type().name(), n.param(), n.inputs()), 430, height - 30, 0xFFFFFF)'),
    ('graphics.drawString(font, "PLC at " + pos + " — nodes: " + nodes.size(), 10, height - 30, 0xAAAAAA)',
     'graphics.drawString(font, Component.translatable("gui.smartinfrastructure.plc.footer", pos, nodes.size()), 10, height - 30, 0xAAAAAA)'),
]

TABLET_YARN = [
    ('Text.literal("Remote Tablet")', 'Text.translatable("gui.smartinfrastructure.tablet.title")'),
    ('Text.literal("Toggle device at " + p.toShortString())', 'Text.translatable("gui.smartinfrastructure.tablet.toggle_device", p.toShortString())'),
    ('Text.literal("No smart devices nearby")', 'Text.translatable("gui.smartinfrastructure.tablet.no_devices")'),
    ('Text.literal("Smart Infrastructure — Remote Tablet")', 'Text.translatable("gui.smartinfrastructure.tablet.footer")'),
]
TABLET_MOJANG = [
    ('Component.literal("Remote Tablet")', 'Component.translatable("gui.smartinfrastructure.tablet.title")'),
    ('Component.literal("Toggle device at " + p.toShortString())', 'Component.translatable("gui.smartinfrastructure.tablet.toggle_device", p.toShortString())'),
    ('Component.literal("No smart devices nearby")', 'Component.translatable("gui.smartinfrastructure.tablet.no_devices")'),
    ('graphics.drawString(font, "Smart Infrastructure — Remote Tablet", 20, height - 20, 0xAAAAAA)',
     'graphics.drawString(font, Component.translatable("gui.smartinfrastructure.tablet.footer"), 20, height - 20, 0xAAAAAA)'),
    ('graphics.text(font, "Smart Infrastructure — Remote Tablet", 20, height - 20, 0xAAAAAA)',
     'graphics.text(font, Component.translatable("gui.smartinfrastructure.tablet.footer"), 20, height - 20, 0xAAAAAA)'),
]

ENERGY_YARN = [
    ('Text.literal("Energy Grid — SCADA")', 'Text.translatable("gui.smartinfrastructure.energy.title")'),
    ('Text.literal("Stored energy: " + energy + " / " + capacity + " FE")',
     'Text.translatable("gui.smartinfrastructure.energy.stored", energy, capacity)'),
    ('Text.literal("Solar panels feed adjacent Energy Storage automatically.")',
     'Text.translatable("gui.smartinfrastructure.energy.hint")'),
]
ENERGY_MOJANG = [
    ('Component.literal("Energy Grid — SCADA")', 'Component.translatable("gui.smartinfrastructure.energy.title")'),
    ('graphics.drawString(font, "Stored energy: " + energy + " / " + capacity + " FE", 20, height / 2 - 10, 0xFFFFFF)',
     'graphics.drawString(font, Component.translatable("gui.smartinfrastructure.energy.stored", energy, capacity), 20, height / 2 - 10, 0xFFFFFF)'),
    ('graphics.drawString(font, "Solar panels feed adjacent Energy Storage automatically.", 20, height / 2 + 12, 0xAAAAAA)',
     'graphics.drawString(font, Component.translatable("gui.smartinfrastructure.energy.hint"), 20, height / 2 + 12, 0xAAAAAA)'),
]

DRONE_YARN = [
    ('net.minecraft.text.Text.literal(\n                        "Waypoint added (" + be.waypoints().size() + " total)")',
     'net.minecraft.text.Text.translatable("message.smartinfrastructure.waypoint_added", be.waypoints().size())'),
]
DRONE_MOJANG = [
    ('net.minecraft.network.chat.Component.literal(\n                        "Waypoint added (" + be.waypoints().size() + " total)")',
     'net.minecraft.network.chat.Component.translatable("message.smartinfrastructure.waypoint_added", be.waypoints().size())'),
]

def main():
    for tree in TREES:
        base = pathlib.Path(tree)
        # Client screens live in src/client (Fabric) or src/main (NeoForge).
        for rel in ["src/client/java/net/smartinfrastructure/client/PlcScreen.java",
                    "src/main/java/net/smartinfrastructure/client/PlcScreen.java"]:
            patch_file(base / rel, PLC_YARN, PLC_MOJANG)
        for rel in ["src/client/java/net/smartinfrastructure/client/TabletScreen.java",
                    "src/main/java/net/smartinfrastructure/client/TabletScreen.java"]:
            patch_file(base / rel, TABLET_YARN, TABLET_MOJANG)
        for rel in ["src/client/java/net/smartinfrastructure/client/EnergyDisplayScreen.java",
                    "src/main/java/net/smartinfrastructure/client/EnergyDisplayScreen.java"]:
            patch_file(base / rel, ENERGY_YARN, ENERGY_MOJANG)
        patch_file(base / "src/main/java/net/smartinfrastructure/block/DroneStationBlock.java",
                   DRONE_YARN, DRONE_MOJANG)

if __name__ == "__main__":
    main()
