#!/usr/bin/env python3
"""Rewrite WirelessEnergyState / WirelessNetworkState with persistence
and transmitter refcounting, and hook onLoad/onRemoved + first-tick load
into transmitter block entities."""
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parent.parent

ENERGY_STATE = '''package net.smartinfrastructure.blockentity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Wireless energy channel state. In-memory at runtime, persisted to a
 * config file so channels survive restarts, and refcounted so a channel
 * is cleared when its last transmitter unloads or is removed.
 */
public final class WirelessEnergyState {
    private static final Map<Integer, Integer> CHANNELS = new HashMap<>();
    private static final Map<Integer, Integer> TRANSMITTERS = new HashMap<>();
    private static Path configFile;
    private static boolean loaded;

    private WirelessEnergyState() { }

    /** Load persisted channel rates once (called from a transmitter tick). */
    public static void load(Path file) {
        configFile = file;
        if (loaded) return;
        loaded = true;
        if (file == null || !Files.exists(file)) return;
        try (var in = Files.newInputStream(file)) {
            Properties props = new Properties();
            props.load(in);
            for (String key : props.stringPropertyNames()) {
                try {
                    int channel = Integer.parseInt(key);
                    int rate = Integer.parseInt(props.getProperty(key, "0"));
                    if (rate > 0) CHANNELS.put(channel, rate);
                } catch (NumberFormatException ignored) { }
            }
        } catch (IOException ignored) { }
    }

    public static boolean loaded() { return loaded; }

    public static void registerTransmitter(int channel) {
        TRANSMITTERS.merge(channel, 1, Integer::sum);
    }

    public static void unregisterTransmitter(int channel) {
        int remaining = TRANSMITTERS.getOrDefault(channel, 1) - 1;
        if (remaining <= 0) {
            TRANSMITTERS.remove(channel);
            CHANNELS.remove(channel);
            save();
        } else {
            TRANSMITTERS.put(channel, remaining);
        }
    }

    public static void setChannel(int channel, int rate) {
        if (rate <= 0) {
            if (CHANNELS.remove(channel) != null) save();
        } else if (!Integer.valueOf(rate).equals(CHANNELS.get(channel))) {
            CHANNELS.put(channel, Math.max(0, rate));
            save();
        }
    }

    public static int getChannel(int channel) {
        return CHANNELS.getOrDefault(channel, 0);
    }

    private static void save() {
        if (configFile == null) return;
        try {
            Properties props = new Properties();
            for (Map.Entry<Integer, Integer> e : CHANNELS.entrySet()) {
                props.setProperty(String.valueOf(e.getKey()), String.valueOf(e.getValue()));
            }
            try (var out = Files.newOutputStream(configFile)) {
                props.store(out, "SmartInfrastructure wireless energy channels");
            }
        } catch (IOException ignored) { }
    }
}
'''

NETWORK_STATE = '''package net.smartinfrastructure.blockentity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Wireless redstone channel state. In-memory at runtime, persisted to a
 * config file so channels survive restarts, and refcounted so a channel
 * is cleared when its last transmitter unloads or is removed.
 */
public final class WirelessNetworkState {
    private static final Map<Integer, Integer> CHANNELS = new HashMap<>();
    private static final Map<Integer, Integer> TRANSMITTERS = new HashMap<>();
    private static Path configFile;
    private static boolean loaded;

    private WirelessNetworkState() { }

    /** Load persisted channel signals once (called from a transmitter tick). */
    public static void load(Path file) {
        configFile = file;
        if (loaded) return;
        loaded = true;
        if (file == null || !Files.exists(file)) return;
        try (var in = Files.newInputStream(file)) {
            Properties props = new Properties();
            props.load(in);
            for (String key : props.stringPropertyNames()) {
                try {
                    int channel = Integer.parseInt(key);
                    int signal = Integer.parseInt(props.getProperty(key, "0"));
                    if (signal > 0) CHANNELS.put(channel, Math.min(15, signal));
                } catch (NumberFormatException ignored) { }
            }
        } catch (IOException ignored) { }
    }

    public static boolean loaded() { return loaded; }

    public static void registerTransmitter(int channel) {
        TRANSMITTERS.merge(channel, 1, Integer::sum);
    }

    public static void unregisterTransmitter(int channel) {
        int remaining = TRANSMITTERS.getOrDefault(channel, 1) - 1;
        if (remaining <= 0) {
            TRANSMITTERS.remove(channel);
            CHANNELS.remove(channel);
            save();
        } else {
            TRANSMITTERS.put(channel, remaining);
        }
    }

    public static void setChannel(int channel, int signal) {
        if (signal <= 0) {
            if (CHANNELS.remove(channel) != null) save();
        } else if (!Integer.valueOf(Math.min(15, signal)).equals(CHANNELS.get(channel))) {
            CHANNELS.put(channel, Math.max(0, Math.min(15, signal)));
            save();
        }
    }

    public static int getChannel(int channel) {
        return CHANNELS.getOrDefault(channel, 0);
    }

    private static void save() {
        if (configFile == null) return;
        try {
            Properties props = new Properties();
            for (Map.Entry<Integer, Integer> e : CHANNELS.entrySet()) {
                props.setProperty(String.valueOf(e.getKey()), String.valueOf(e.getValue()));
            }
            try (var out = Files.newOutputStream(configFile)) {
                props.store(out, "SmartInfrastructure wireless redstone channels");
            }
        } catch (IOException ignored) { }
    }
}
'''

TREES = [".", "fabric-1.21.4", "fabric-1.21.5", "fabric-1.21.8", "fabric-1.21.10",
         "fabric-1.21.11", "fabric-26.1.2", "fabric-26.2", "fabric-26.3", "fabric-26.4.1",
         "neoforge", "neoforge-21.4", "neoforge-21.5", "neoforge-21.8", "neoforge-21.10",
         "neoforge-21.11", "neoforge-26.1", "neoforge-26.2", "neoforge-26.3", "neoforge26"]

def base(d):
    return ROOT if d == "." else ROOT / d

def patch_energy_transmitter(d):
    p = base(d) / "src/main/java/net/smartinfrastructure/blockentity/WirelessEnergyTransmitterBlockEntity.java"
    t = p.read_text()
    if "registerTransmitter" in t:
        print("energy tx already", d); return
    is_mojang = "net.minecraft.world.level" in t
    if is_mojang:
        t = t.replace(
            "    @Override\n    public void tick(Level level, BlockPos pos, BlockState state) {\n        if (level.isClientSide()) return;",
            "    @Override\n    public void tick(Level level, BlockPos pos, BlockState state) {\n        if (level.isClientSide()) return;\n        if (!WirelessEnergyState.loaded()) {\n            WirelessEnergyState.load(net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().toPath()\n                    .resolve(\"smartinfrastructure_wireless_energy.properties\"));\n        }")
        t += '''
    @Override
    public void onLoad() {
        super.onLoad();
        WirelessEnergyState.registerTransmitter(getBlockState().getValue(WirelessEnergyTransmitterBlock.CHANNEL));
    }

    @Override
    public void onRemoved() {
        WirelessEnergyState.unregisterTransmitter(getBlockState().getValue(WirelessEnergyTransmitterBlock.CHANNEL));
        super.onRemoved();
    }
'''
    else:
        t = t.replace(
            "    @Override\n    public void tick(World world, BlockPos pos, BlockState state) {\n        if (world.isClient) return;",
            "    @Override\n    public void tick(World world, BlockPos pos, BlockState state) {\n        if (world.isClient) return;\n        if (!WirelessEnergyState.loaded()) {\n            WirelessEnergyState.load(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir()\n                    .resolve(\"smartinfrastructure_wireless_energy.properties\"));\n        }")
        t += '''
    @Override
    public void onLoad() {
        super.onLoad();
        WirelessEnergyState.registerTransmitter(getCachedState().get(WirelessEnergyTransmitterBlock.CHANNEL));
    }

    @Override
    public void onRemoved() {
        WirelessEnergyState.unregisterTransmitter(getCachedState().get(WirelessEnergyTransmitterBlock.CHANNEL));
        super.onRemoved();
    }
'''
    p.write_text(t)
    print("energy tx patched", d)

def patch_redstone_transmitter(d):
    p = base(d) / "src/main/java/net/smartinfrastructure/blockentity/WirelessTransmitterBlockEntity.java"
    t = p.read_text()
    if "registerTransmitter" in t:
        print("redstone tx already", d); return
    is_mojang = "net.minecraft.world.level" in t
    if is_mojang:
        t = t.replace(
            "    @Override\n    public void tick(Level level, BlockPos pos, BlockState state) {\n        if (level.isClientSide()) return;",
            "    @Override\n    public void tick(Level level, BlockPos pos, BlockState state) {\n        if (level.isClientSide()) return;\n        if (!WirelessNetworkState.loaded()) {\n            WirelessNetworkState.load(net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().toPath()\n                    .resolve(\"smartinfrastructure_wireless.properties\"));\n        }")
        t += '''
    @Override
    public void onLoad() {
        super.onLoad();
        WirelessNetworkState.registerTransmitter(getBlockState().getValue(WirelessTransmitterBlock.CHANNEL));
    }

    @Override
    public void onRemoved() {
        WirelessNetworkState.unregisterTransmitter(getBlockState().getValue(WirelessTransmitterBlock.CHANNEL));
        super.onRemoved();
    }
'''
    else:
        # Yarn tick starts with a ServerWorld cast check.
        m = re.search(r"        if \(world\.isClient\(\)? ?\|\| !\(world instanceof ServerWorld serverWorld\)\) return;", t)
        assert m, d
        guard = m.group(0)
        t = t.replace(guard, guard + "\n        if (!WirelessNetworkState.loaded()) {\n            WirelessNetworkState.load(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir()\n                    .resolve(\"smartinfrastructure_wireless.properties\"));\n        }")
        t += '''
    @Override
    public void onLoad() {
        super.onLoad();
        WirelessNetworkState.registerTransmitter(getCachedState().get(WirelessTransmitterBlock.CHANNEL));
    }

    @Override
    public void onRemoved() {
        WirelessNetworkState.unregisterTransmitter(getCachedState().get(WirelessTransmitterBlock.CHANNEL));
        super.onRemoved();
    }
'''
    p.write_text(t)
    print("redstone tx patched", d)

def main():
    for d in TREES:
        (base(d) / "src/main/java/net/smartinfrastructure/blockentity/WirelessEnergyState.java").write_text(ENERGY_STATE)
        (base(d) / "src/main/java/net/smartinfrastructure/blockentity/WirelessNetworkState.java").write_text(NETWORK_STATE)
        patch_energy_transmitter(d)
        patch_redstone_transmitter(d)

if __name__ == "__main__":
    main()
