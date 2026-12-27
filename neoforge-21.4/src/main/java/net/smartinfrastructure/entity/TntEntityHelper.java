package net.smartinfrastructure.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;

public final class TntEntityHelper {
    private TntEntityHelper() { }

    public static void spawn(Level level, BlockPos pos, LivingEntity igniter) {
        PrimedTnt tnt = new PrimedTnt(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, igniter);
        tnt.setFuse(20);
        level.addFreshEntity(tnt);
    }
}
