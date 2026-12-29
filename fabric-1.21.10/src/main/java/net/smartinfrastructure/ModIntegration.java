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
    public static boolean JEI_PRESENT;
    public static boolean KUBEJS_PRESENT;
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
    public static boolean FTB_QUESTS_PRESENT;
    private static final java.util.Set<String> DETECTED = new java.util.HashSet<>();

    private static final String[][] INTEGRATIONS = {
            {"kubejs", "KubeJS (scripting via vanilla registries by id)"},
            {"jei", "JEI (recipe browsing: all recipes are vanilla crafting recipes)"},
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
            {"ftbquests", "FTB Quests (quest integration)"},
    };

    private ModIntegration() { }

    public static void check() {
        for (String[] entry : INTEGRATIONS) {
            if (FabricLoader.getInstance().isModLoaded(entry[0])) {
                SmartInfrastructure.LOGGER.info("Integration detected: {} - {}", entry[0], entry[1]);
            switch (entry[0]) {
                    case "kubejs" -> KUBEJS_PRESENT = true;
                    case "jei" -> JEI_PRESENT = true;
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
                    case "ftbquests" -> FTB_QUESTS_PRESENT = true;
                    default -> { }
                }
            DETECTED.add(entry[0]);
            }
        }
        SmartInfrastructure.LOGGER.info("Integration check done (standalone mode is fully supported).");
        net.smartinfrastructure.integration.NativeBridges.init();
        net.smartinfrastructure.integration.JeiIntegration.register();
        net.smartinfrastructure.integration.FabricTransferBridge.init();
    }

    /** Whether a mod with the given mod id was detected at startup. */
    public static boolean isPresent(String modId) {
        return DETECTED.contains(modId);
    }
}
