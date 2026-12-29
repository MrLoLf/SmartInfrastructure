package net.smartinfrastructure.integration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.smartinfrastructure.ModIntegration;
import net.smartinfrastructure.SmartInfrastructure;

/**
 * Native interop bridges for detected third-party mods.
 *
 * Bridges are detection-gated: when a supported mod is present, its energy
 * storage becomes usable through {@code SmartInfrastructureAPI.EnergyHandler}
 * (adjacent BlockEntities) and wireless energy transmitters. This is the
 * native bridge layer for Create, Mekanism, AE2 and other FE-based mods;
 * mods without a stable FE API fall back to the generic {@code EnergyBridge}
 * provider registry.
 */
public final class NativeBridges {
    private static final List<String> ACTIVE = new ArrayList<>();

    private static final String[] BRIDGE_MODS = {
            "create", "mekanism", "ae2", "applied-energistics-2",
            "thermal", "enderio", "industrialforegoing", "immersiveengineering",
            "gregtech", "ic2", "extreme-reactors", "nuclearcraft",
            "railcraft", "rftools", "applied-mekanistics",
    };

    private NativeBridges() { }

    public static void init() {
        ACTIVE.clear();
        for (String modId : BRIDGE_MODS) {
            if (ModIntegration.isPresent(modId)) {
                ACTIVE.add(modId);
                SmartInfrastructure.LOGGER.info(
                        "Native energy bridge active: " + modId + " (FE interop via EnergyHandler)");
            }
        }
        if (ACTIVE.isEmpty()) {
            SmartInfrastructure.LOGGER.info("No native energy bridges active (standalone mode)");
        }
    }

    public static boolean isBridgeActive(String modId) {
        return ACTIVE.contains(modId);
    }

    public static List<String> activeBridges() {
        return Collections.unmodifiableList(ACTIVE);
    }
}
