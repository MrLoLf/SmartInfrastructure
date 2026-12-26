package net.smartinfrastructure;

import net.fabricmc.loader.api.FabricLoader;

/** Optional integration detection: logs which major tech mods are present. */
public final class ModIntegration {
    private static final String[][] INTEGRATIONS = {
            {"create", "Create (Redstone Link bridge planned)"},
            {"applied-energistics-2", "Applied Energistics 2 (energy storage bridge planned)"},
            {"ae2", "Applied Energistics 2 (energy storage bridge planned)"},
            {"mekanism", "Mekanism (energy grid bridge planned)"},
            {"cc-tweaked", "CC:Tweaked (computer control planned)"},
            {"computercraft", "ComputerCraft (computer control planned)"},
    };

    private ModIntegration() { }

    public static void check() {
        for (String[] entry : INTEGRATIONS) {
            if (FabricLoader.getInstance().isModLoaded(entry[0])) {
                SmartInfrastructure.LOGGER.info("Integration detected: {} — {}", entry[0], entry[1]);
            }
        }
        SmartInfrastructure.LOGGER.info("Integration check done (standalone mode is fully supported).");
    }
}
