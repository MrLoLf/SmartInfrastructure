package net.smartinfrastructure.entity;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Spawns a lit TNT entity at the given position. */
public final class TntEntityHelper {
    private TntEntityHelper() { }

    public static void spawn(World world, BlockPos pos, LivingEntity igniter) {
        TntEntity tnt = new TntEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, igniter);
        tnt.setFuse(20);
        world.spawnEntity(tnt);
    }
}
