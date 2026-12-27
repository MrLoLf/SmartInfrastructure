package net.smartinfrastructure;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Set;

/** Shared ore definition for mining drones, ore detector and related tools. */
public final class OreBlocks {
    private OreBlocks() { }

    public static final java.util.Set<Block> ORES = new java.util.HashSet<>(java.util.Set.of(
            Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
            Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
            Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
            Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
            Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE,
            Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
            Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE,
            Blocks.NETHER_GOLD_ORE, Blocks.NETHER_QUARTZ_ORE,
            Blocks.ANCIENT_DEBRIS));

    /** Other mods: register an ore block for ore detector / mining drones. */
    public static void registerOre(Block block) {
        if (block != null) ORES.add(block);
    }

    public static boolean isOre(Block block) {
        return ORES.contains(block);
    }
}
