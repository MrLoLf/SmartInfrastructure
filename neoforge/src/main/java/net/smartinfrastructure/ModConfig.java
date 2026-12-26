package net.smartinfrastructure;

/** Central tuning constants (hardcoded for v1.1; server config file planned for v1.2). */
public final class ModConfig {
    private ModConfig() { }

    public static final int PROXIMITY_RADIUS = 8;
    public static final int DRONE_SCAN_RADIUS = 16;
    public static final int AUTOFARM_RADIUS = 3;
    public static final int AUTOFARM_TICK_INTERVAL = 40;
    public static final int ENERGY_CELL_CHARGE = 5000;
    public static final int WIRELESS_ENERGY_RATE = 1000; // FE per tick transferred
    public static final int ENERGY_STORAGE_CAPACITY = 100_000;
    public static final int ENERGY_CAPACITOR_CAPACITY = 1_000_000;
    public static final int MOB_GRINDER_RADIUS = 4;
    public static final int TNT_REMOTE_RADIUS = 8;
}
