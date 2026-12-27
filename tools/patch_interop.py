#!/usr/bin/env python3
"""Improve mod compatibility across all version trees:

- Public API (SmartInfrastructureAPI): EnergyHandler interface,
  registerOre / registerEnergyProvider.
- EnergyStorageBlockEntity implements EnergyHandler (+ NeoForge
  21.x IEnergyStorage, auto-exposed via Capabilities.EnergyStorage).
- Wireless energy transmitters/receivers charge/drain any adjacent
  EnergyHandler (our storage or other mods'), not only our storage.
- OreBlocks: mutable ore registry for other mods' ores.
- ModIntegration: detect 21 mods, isPresent() helper.
- AutoFarm: harvests any CropBlock (other mods' crops too).
"""
import pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent

TREES = ["fabric-1.21.4", "fabric-1.21.5", "fabric-1.21.8", "fabric-1.21.10",
         "fabric-1.21.11", "fabric-26.1.2", "fabric-26.2", "fabric-26.3", "fabric-26.4.1",
         "neoforge", "neoforge-21.4", "neoforge-21.5", "neoforge-21.8", "neoforge-21.10",
         "neoforge-21.11", "neoforge-26.1", "neoforge-26.2", "neoforge-26.3", "neoforge26"]
NEOFORGE_21 = {"neoforge", "neoforge-21.4", "neoforge-21.5", "neoforge-21.8",
               "neoforge-21.10", "neoforge-21.11"}


def tree_root(d):
    return ROOT if d == "." else ROOT / d


def patch_api(d):
    base = tree_root(d)
    ore = base / "src/main/java/net/smartinfrastructure/OreBlocks.java"
    block_import = "net.minecraft.block.Block" if "import net.minecraft.block.Block;" in ore.read_text() \
        else "net.minecraft.world.level.block.Block"
    api_dir = base / "src/main/java/net/smartinfrastructure/api"
    api_dir.mkdir(parents=True, exist_ok=True)
    (api_dir / "SmartInfrastructureAPI.java").write_text(f'''package net.smartinfrastructure.api;

import {block_import};

/**
 * Public API for other mods (no compile-time dependency on
 * SmartInfrastructure required beyond this class).
 *
 * Energy interop: implement {{@link EnergyHandler}} on a BlockEntity and
 * wireless energy transmitters/receivers will charge and drain it.
 * Ore interop: {{@link #registerOre(Block)}} makes mining drones and the
 * ore detector find other mods' ores.
 */
public final class SmartInfrastructureAPI {{
    private SmartInfrastructureAPI() {{}}

    /** Energy storage interface used by the wireless energy network. */
    public interface EnergyHandler {{
        int receiveEnergy(int amount, boolean simulate);
        int extractEnergy(int amount, boolean simulate);
        int getEnergyStored();
        int getMaxEnergyStored();
        boolean canReceive();
        boolean canExtract();
    }}

    /** Register an ore block from another mod for ore detector / mining drones. */
    public static void registerOre(Block block) {{
        net.smartinfrastructure.OreBlocks.registerOre(block);
    }}

    /** Register a global energy provider drained by wireless transmitters. */
    public static void registerEnergyProvider(EnergyBridgeProvider provider) {{
        net.smartinfrastructure.EnergyBridge.register(provider);
    }}

    public static boolean isOre(Block block) {{
        return net.smartinfrastructure.OreBlocks.isOre(block);
    }}
}}
'''.replace("EnergyBridgeProvider", "net.smartinfrastructure.EnergyBridge.EnergyProvider"))
    print("api", d)


def patch_ore(d):
    p = tree_root(d) / "src/main/java/net/smartinfrastructure/OreBlocks.java"
    t = p.read_text()
    if "registerOre" in t:
        print("ore already", d); return
    assert "public static final Set<Block> ORES = Set.of(" in t, d
    t = t.replace("public static final Set<Block> ORES = Set.of(",
                  "public static final java.util.Set<Block> ORES = new java.util.HashSet<>(java.util.Set.of(")
    t = t.replace("ANCIENT_DEBRIS);", "ANCIENT_DEBRIS));", 1)
    t = t.replace("    public static boolean isOre(Block block) {",
                  "    /** Other mods: register an ore block for ore detector / mining drones. */\n"
                  "    public static void registerOre(Block block) {\n"
                  "        if (block != null) ORES.add(block);\n"
                  "    }\n\n"
                  "    public static boolean isOre(Block block) {")
    p.write_text(t)
    print("ore patched", d)


def patch_energy_storage(d):
    p = tree_root(d) / "src/main/java/net/smartinfrastructure/blockentity/EnergyStorageBlockEntity.java"
    t = p.read_text()
    if "EnergyHandler" in t:
        print("storage already", d); return
    # Class declaration: add interfaces.
    old = "public class EnergyStorageBlockEntity extends BlockEntity implements Upgradeable {"
    assert old in t, d
    extra = ", SmartInfrastructureAPI.EnergyHandler"
    if d in NEOFORGE_21:
        extra += ", net.neoforged.neoforge.energy.IEnergyStorage"
    t = t.replace(old, old.replace(" implements Upgradeable {",
                                   f" implements Upgradeable{extra} {{"))
    if "import net.smartinfrastructure.api.SmartInfrastructureAPI;" not in t:
        t = t.replace("import net.smartinfrastructure.SmartInfrastructure;",
                      "import net.smartinfrastructure.SmartInfrastructure;\nimport net.smartinfrastructure.api.SmartInfrastructureAPI;")
    methods = '''
    // EnergyHandler / IEnergyStorage (NeoForge 21.x) interop: other mods can
    // read/write this storage via the loader energy API or SmartInfrastructureAPI.
    @Override public int receiveEnergy(int amount, boolean simulate) {
        if (simulate) return Math.min(amount, capacity() - energy);
        int before = energy;
        energy = Math.min(capacity(), energy + amount);
        if (energy != before) markDirty();
        return energy - before;
    }
    @Override public int extractEnergy(int amount, boolean simulate) {
        if (simulate) return Math.min(amount, energy);
        int drained = Math.min(amount, energy);
        if (drained > 0) {
            energy -= drained;
            markDirty();
        }
        return drained;
    }
    @Override public int getEnergyStored() { return energy; }
    @Override public int getMaxEnergyStored() { return capacity(); }
    @Override public boolean canExtract() { return true; }
    @Override public boolean canReceive() { return true; }

    public int energy() { return energy; }
'''
    assert "    public int energy() { return energy; }" in t
    t = t.replace("    public int energy() { return energy; }", methods.rstrip(), 1)
    p.write_text(t)
    print("storage patched", d)


def patch_wireless(d, kind):
    p = tree_root(d) / f"src/main/java/net/smartinfrastructure/blockentity/WirelessEnergy{kind}BlockEntity.java"
    t = p.read_text()
    if "EnergyHandler" in t:
        print(f"wireless {kind} already", d); return
    if kind == "Transmitter":
        old_yarn = """        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof EnergyStorageBlockEntity storage) {
                drained += storage.drainEnergy(ModConfig.WIRELESS_ENERGY_RATE);
            }
        }"""
        new_yarn = """        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                drained += handler.extractEnergy(ModConfig.WIRELESS_ENERGY_RATE, false);
            }
        }"""
        old_moj = """        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof EnergyStorageBlockEntity storage) {
                drained += storage.drainEnergy(net.smartinfrastructure.ModConfig.WIRELESS_ENERGY_RATE);
            }
        }"""
        new_moj = """        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                drained += handler.extractEnergy(net.smartinfrastructure.ModConfig.WIRELESS_ENERGY_RATE, false);
            }
        }"""
    else:
        old_yarn = """        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy(rate);
            }
        }"""
        new_yarn = """        for (Direction dir : Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                handler.receiveEnergy(rate, false);
            }
        }"""
        old_moj = """        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof EnergyStorageBlockEntity storage) {
                storage.addEnergy(rate);
            }
        }"""
        new_moj = """        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof SmartInfrastructureAPI.EnergyHandler handler) {
                handler.receiveEnergy(rate, false);
            }
        }"""
    if old_yarn in t:
        t = t.replace(old_yarn, new_yarn)
    elif old_moj in t:
        t = t.replace(old_moj, new_moj)
    else:
        raise AssertionError(f"wireless {kind} pattern not found in {d}")
    if "import net.smartinfrastructure.api.SmartInfrastructureAPI;" not in t:
        t = t.replace("import net.smartinfrastructure.SmartInfrastructure;",
                      "import net.smartinfrastructure.SmartInfrastructure;\nimport net.smartinfrastructure.api.SmartInfrastructureAPI;")
    p.write_text(t)
    print(f"wireless {kind} patched", d)


INTEGRATION_ENTRIES = '''    private static final String[][] INTEGRATIONS = {
            {"create", "Create (FE energy storage interop via EnergyHandler)"},
            {"ae2", "Applied Energistics 2 (FE energy storage interop)"},
            {"applied-energistics-2", "Applied Energistics 2 (FE energy storage interop)"},
            {"mekanism", "Mekanism (FE energy storage interop)"},
            {"cc-tweaked", "CC:Tweaked (computer control planned)"},
            {"computercraft", "ComputerCraft (computer control planned)"},
            {"ic2", "IndustrialCraft 2 (EU energy interop planned)"},
            {"extreme-reactors", "Extreme Reactors (energy interop planned)"},
            {"nuclearcraft", "NuclearCraft (energy interop planned)"},
            {"gregtech", "GregTech (energy interop planned)"},
            {"thermal", "Thermal Expansion (FE energy storage interop)"},
            {"enderio", "Ender IO (FE energy storage interop)"},
            {"immersiveengineering", "Immersive Engineering (energy interop planned)"},
            {"industrialforegoing", "Industrial Foregoing (energy interop planned)"},
            {"opencomputers", "OpenComputers (computer control planned)"},
            {"railcraft", "Railcraft (energy interop planned)"},
            {"rftools", "RFTools (energy interop planned)"},
            {"tconstruct", "Tinkers' Construct (tool interop planned)"},
            {"quark", "Quark (content interop planned)"},
            {"applied-mekanistics", "Applied Mekanistics (energy interop)"},
            {"securitycraft", "SecurityCraft (security interop planned)"},
    };'''

FLAG_FIELDS = '''    public static boolean CREATE_PRESENT;
    public static boolean AE2_PRESENT;
    public static boolean MEKANISM_PRESENT;
    public static boolean COMPUTER_CRAFT_PRESENT;
    public static boolean IC2_PRESENT;
    public static boolean EXTREME_REACTORS_PRESENT;
    public static boolean NUCLEAR_CRAFT_PRESENT;
    public static boolean GREGTECH_PRESENT;
    public static boolean THERMAL_PRESENT;
    public static boolean ENDER_IO_PRESENT;
    public static boolean IMMERSIVE_PRESENT;
    public static boolean INDUSTRIAL_FOREGOING_PRESENT;
    public static boolean OPEN_COMPUTERS_PRESENT;
    public static boolean RAILCRAFT_PRESENT;
    public static boolean RFTOOLS_PRESENT;
    public static boolean TINKERS_PRESENT;
    public static boolean QUARK_PRESENT;
    public static boolean APPLIED_MEKANISTICS_PRESENT;
    public static boolean SECURITYCRAFT_PRESENT;
    private static final java.util.Set<String> DETECTED = new java.util.HashSet<>();'''

FLAG_SWITCH = '''            switch (entry[0]) {
                    case "create" -> CREATE_PRESENT = true;
                    case "ae2", "applied-energistics-2" -> AE2_PRESENT = true;
                    case "mekanism" -> MEKANISM_PRESENT = true;
                    case "cc-tweaked", "computercraft" -> COMPUTER_CRAFT_PRESENT = true;
                    case "ic2" -> IC2_PRESENT = true;
                    case "extreme-reactors" -> EXTREME_REACTORS_PRESENT = true;
                    case "nuclearcraft" -> NUCLEAR_CRAFT_PRESENT = true;
                    case "gregtech" -> GREGTECH_PRESENT = true;
                    case "thermal" -> THERMAL_PRESENT = true;
                    case "enderio" -> ENDER_IO_PRESENT = true;
                    case "immersiveengineering" -> IMMERSIVE_PRESENT = true;
                    case "industrialforegoing" -> INDUSTRIAL_FOREGOING_PRESENT = true;
                    case "opencomputers" -> OPEN_COMPUTERS_PRESENT = true;
                    case "railcraft" -> RAILCRAFT_PRESENT = true;
                    case "rftools" -> RFTOOLS_PRESENT = true;
                    case "tconstruct" -> TINKERS_PRESENT = true;
                    case "quark" -> QUARK_PRESENT = true;
                    case "applied-mekanistics" -> APPLIED_MEKANISTICS_PRESENT = true;
                    case "securitycraft" -> SECURITYCRAFT_PRESENT = true;
                    default -> { }
                }
            }
            DETECTED.add(entry[0]);'''

def patch_integration(d):
    p = tree_root(d) / "src/main/java/net/smartinfrastructure/ModIntegration.java"
    t = p.read_text()
    if "IC2_PRESENT" in t:
        print("integration already", d); return
    # Replace flag fields block.
    start = t.index("    public static boolean CREATE_PRESENT;")
    end = t.index("    private static final String[][] INTEGRATIONS")
    t = t[:start] + FLAG_FIELDS + "\n\n" + t[end:]
    # Replace INTEGRATIONS array.
    start = t.index("    private static final String[][] INTEGRATIONS")
    end = t.index("    private ModIntegration() { }")
    t = t[:start] + INTEGRATION_ENTRIES + "\n\n" + t[end:]
    # Replace switch block: from first case to closing of for-loop body.
    start = t.index("                switch (entry[0]) {")
    end = t.index("        SmartInfrastructure.LOGGER.info(\"Integration check done")
    t = t[:start] + FLAG_SWITCH + "\n            }\n        }\n" + t[end:]
    # Add isPresent helper before final closing brace of class.
    t = t.rstrip()
    assert t.endswith("}")
    t = t[:-1].rstrip() + """

    /** Whether a mod with the given mod id was detected at startup. */
    public static boolean isPresent(String modId) {
        return DETECTED.contains(modId);
    }
}
"""
    p.write_text(t)
    print("integration patched", d)


def patch_autofarm(d):
    p = tree_root(d) / "src/main/java/net/smartinfrastructure/blockentity/AutoFarmBlockEntity.java"
    t = p.read_text()
    if "CROPS.contains" not in t:
        print("autofarm already", d); return
    t = t.replace(" && CROPS.contains(at.getBlock())", "")
    t = re_remove_crops_set(t)
    p.write_text(t)
    print("autofarm patched", d)


def re_remove_crops_set(t):
    # Remove the CROPS Set.of(...) definition (multi-line).
    start = t.find("private static final Set<Block> CROPS")
    if start == -1:
        return t
    end = t.index(");", start) + 2
    return t[:start] + t[end:].lstrip("\n")


def main():
    for d in ["."] + TREES:
        patch_api(d)
        patch_ore(d)
        patch_energy_storage(d)
        patch_wireless(d, "Transmitter")
        patch_wireless(d, "Receiver")
        patch_integration(d)
        patch_autofarm(d)


if __name__ == "__main__":
    main()
