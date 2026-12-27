package net.smartinfrastructure.blockentity;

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
