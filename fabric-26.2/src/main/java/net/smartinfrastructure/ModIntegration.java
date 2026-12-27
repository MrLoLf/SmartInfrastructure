package net.smartinfrastructure;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Optional integration detection (soft dependencies, no compile-time deps).
 * Detects Create, AE2, Mekanism and CC:Tweaked at startup. Native API bridges
 * are planned; until then, detected mods enable the EnergyBridge hooks and
 * future interop features.
 */
public final class ModIntegration {
    public static boolean CREATE_PRESENT;
    public static boolean AE2_PRESENT;
    public static boolean MEKANISM_PRESENT;
    public static boolean COMPUTER_CRAFT_PRESENT;

    private static final String[][] INTEGRATIONS = {
            {"create", "Create (Redstone Link bridge planned)"},
            {"ae2", "Applied Energistics 2 (energy bridge planned)"},
            {"applied-energistics-2", "Applied Energistics 2 (energy bridge planned)"},
            {"mekanism", "Mekanism (energy grid bridge planned)"},
            {"cc-tweaked", "CC:Tweaked (computer control planned)"},
            {"computercraft", "ComputerCraft (computer control planned)"},
    };

    private ModIntegration() { }

    public static void check() {
        for (String[] entry : INTEGRATIONS) {
            if (FabricLoader.getInstance().isModLoaded(entry[0])) {
                SmartInfrastructure.LOGGER.info("Integration detected: {} - {}", entry[0], entry[1]);
                switch (entry[0]) {
                    case "create" -> CREATE_PRESENT = true;
                    case "ae2", "applied-energistics-2" -> AE2_PRESENT = true;
                    case "mekanism" -> MEKANISM_PRESENT = true;
                    case "cc-tweaked", "computercraft" -> COMPUTER_CRAFT_PRESENT = true;
                }
            }
        }
        SmartInfrastructure.LOGGER.info("Integration check done (standalone mode is fully supported).");
    }
}
