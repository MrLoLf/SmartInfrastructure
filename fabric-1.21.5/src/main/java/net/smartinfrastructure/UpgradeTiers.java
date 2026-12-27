package net.smartinfrastructure;

/**
 * Upgrade tiers 0 (base) .. 5. Upgrade cards set the absolute tier of a block.
 * Multipliers scale generation, capacity, speed and range.
 */
public final class UpgradeTiers {
    public static final int MAX_TIER = 5;

    private static final double[] GENERATION = {1.0, 1.5, 2.0, 3.0, 4.5, 7.0};
    private static final double[] CAPACITY = {1.0, 2.0, 4.0, 8.0, 16.0, 32.0};

    private UpgradeTiers() { }

    public static int clamp(int tier) {
        return Math.max(0, Math.min(MAX_TIER, tier));
    }

    /** Energy generation multiplier for tier. */
    public static double generationMultiplier(int tier) {
        return GENERATION[clamp(tier)];
    }

    /** Storage capacity multiplier for tier. */
    public static double capacityMultiplier(int tier) {
        return CAPACITY[clamp(tier)];
    }

    /** Speed multiplier for drones / mining tools. */
    public static double speedMultiplier(int tier) {
        return 1.0 + 0.25 * clamp(tier);
    }

    /** Scan / detection range multiplier. */
    public static double rangeMultiplier(int tier) {
        return 1.0 + 0.25 * clamp(tier);
    }

    /** Damage multiplier for combat drones. */
    public static double damageMultiplier(int tier) {
        return 1.0 + 0.5 * clamp(tier);
    }
}
