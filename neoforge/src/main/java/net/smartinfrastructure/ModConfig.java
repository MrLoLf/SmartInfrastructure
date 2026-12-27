package net.smartinfrastructure;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.function.IntConsumer;
import java.util.logging.Logger;

/**
 * Central tuning constants. Overridable at runtime via
 * {@code config/smartinfrastructure.properties} (key=value), loaded once at
 * mod init; invalid or negative values keep the defaults.
 */
public final class ModConfig {
    private static final Logger LOGGER = Logger.getLogger("smartinfrastructure");

    public static int PROXIMITY_RADIUS = 8;
    public static int DRONE_SCAN_RADIUS = 16;
    public static int COMBAT_DRONE_ATTACK_RADIUS = 16;
    public static int AUTOFARM_RADIUS = 3;
    public static int AUTOFARM_TICK_INTERVAL = 40;
    public static int ENERGY_CELL_CHARGE = 5000;
    public static int WIRELESS_ENERGY_RATE = 1000; // FE per tick transferred
    public static int ENERGY_STORAGE_CAPACITY = 100_000;
    public static int ENERGY_CAPACITOR_CAPACITY = 1_000_000;
    public static int MOB_GRINDER_RADIUS = 4;
    public static int TNT_REMOTE_RADIUS = 8;

    private ModConfig() { }

    public static void load(Path configDir) {
        Path file = configDir.resolve("smartinfrastructure.properties");
        if (!Files.isRegularFile(file)) {
            LOGGER.warning("No smartinfrastructure.properties in " + configDir + ", using defaults");
            return;
        }
        try (var in = Files.newInputStream(file)) {
            Properties props = new Properties();
            props.load(in);
            setInt(props, "proximity_radius", v -> PROXIMITY_RADIUS = v);
            setInt(props, "drone_scan_radius", v -> DRONE_SCAN_RADIUS = v);
            setInt(props, "combat_drone_attack_radius", v -> COMBAT_DRONE_ATTACK_RADIUS = v);
            setInt(props, "autofarm_radius", v -> AUTOFARM_RADIUS = v);
            setInt(props, "autofarm_tick_interval", v -> AUTOFARM_TICK_INTERVAL = v);
            setInt(props, "energy_cell_charge", v -> ENERGY_CELL_CHARGE = v);
            setInt(props, "wireless_energy_rate", v -> WIRELESS_ENERGY_RATE = v);
            setInt(props, "energy_storage_capacity", v -> ENERGY_STORAGE_CAPACITY = v);
            setInt(props, "energy_capacitor_capacity", v -> ENERGY_CAPACITOR_CAPACITY = v);
            setInt(props, "mob_grinder_radius", v -> MOB_GRINDER_RADIUS = v);
            setInt(props, "tnt_remote_radius", v -> TNT_REMOTE_RADIUS = v);
            LOGGER.info("Loaded smartinfrastructure config from " + file);
        } catch (IOException e) {
            LOGGER.warning("Failed to load " + file + ": " + e.getMessage());
        }
    }

    private static void setInt(Properties props, String key, IntConsumer setter) {
        String value = props.getProperty(key);
        if (value == null) return;
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < 0) LOGGER.warning("Ignoring negative value for " + key);
            else setter.accept(parsed);
        } catch (NumberFormatException e) {
            LOGGER.warning("Ignoring invalid value for " + key + ": " + value);
        }
    }
}
