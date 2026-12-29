package net.smartinfrastructure.integration;

import net.smartinfrastructure.SmartInfrastructure;

/**
 * Fabric Transfer API bridge (Fabric loader only).
 *
 * The Fabric Transfer API models item/fluid storage, but has no energy
 * storage type. Energy interop on Fabric therefore uses the same
 * {@code SmartInfrastructureAPI.EnergyHandler} contract as NeoForge
 * (adjacent BlockEntities), not a Transfer API storage. This bridge only
 * detects the Transfer API and records the interop mode; it never touches
 * gameplay code.
 */
public final class FabricTransferBridge {
    private FabricTransferBridge() { }

    public static boolean isTransferApiPresent() {
        try {
            Class.forName("net.fabricmc.fabric.api.transfer.v1.storage.Storage");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static void init() {
        if (isTransferApiPresent()) {
            SmartInfrastructure.LOGGER.info(
                    "Fabric Transfer API detected: energy interop via SmartInfrastructureAPI.EnergyHandler "
                    + "(Transfer API has no energy storage type)");
        } else {
            SmartInfrastructure.LOGGER.info("Fabric Transfer API not present (Fabric API too old)");
        }
    }
}
