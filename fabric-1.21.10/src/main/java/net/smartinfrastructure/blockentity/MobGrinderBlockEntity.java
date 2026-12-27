package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.smartinfrastructure.ModConfig;
import net.smartinfrastructure.SmartInfrastructure;

public class MobGrinderBlockEntity extends BlockEntity implements TickableBlockEntity {
    public MobGrinderBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.MOB_GRINDER_BE, pos, state);
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state) {
        if (world.isClient()|| world.getTime() % 10 != 0) return;
        Box box = new Box(pos).expand(ModConfig.MOB_GRINDER_RADIUS);
        for (LivingEntity target : world.getEntitiesByType(
                TypeFilter.instanceOf(LivingEntity.class), box, e -> e instanceof Monster && e.isAlive())) {
            if (world instanceof net.minecraft.server.world.ServerWorld serverWorld) target.damage(serverWorld, world.getDamageSources().generic(), 2.0f);
        }
    }
}
