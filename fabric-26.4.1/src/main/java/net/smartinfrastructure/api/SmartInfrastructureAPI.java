package net.smartinfrastructure.api;

import net.minecraft.world.level.block.Block;

/**
 * Public API for other mods (no compile-time dependency on
 * SmartInfrastructure required beyond this class).
 *
 * Energy interop: implement {@link EnergyHandler} on a BlockEntity and
 * wireless energy transmitters/receivers will charge and drain it.
 * Ore interop: {@link #registerOre(Block)} makes mining drones and the
 * ore detector find other mods' ores.
 */
public final class SmartInfrastructureAPI {
    private SmartInfrastructureAPI() {}

    /** Energy storage interface used by the wireless energy network. */
    public interface EnergyHandler {
        int receiveEnergy(int amount, boolean simulate);
        int extractEnergy(int amount, boolean simulate);
        int getEnergyStored();
        int getMaxEnergyStored();
        boolean canReceive();
        boolean canExtract();
    }

    /** Register an ore block from another mod for ore detector / mining drones. */
    public static void registerOre(Block block) {
        net.smartinfrastructure.OreBlocks.registerOre(block);
    }

    /** Register a global energy provider drained by wireless transmitters. */
    public static void registerEnergyProvider(net.smartinfrastructure.EnergyBridge.EnergyProvider provider) {
        net.smartinfrastructure.EnergyBridge.register(provider);
    }

    public static boolean isOre(Block block) {
        return net.smartinfrastructure.OreBlocks.isOre(block);
    }
}
