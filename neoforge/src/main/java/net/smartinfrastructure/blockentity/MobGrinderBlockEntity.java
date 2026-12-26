package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.smartinfrastructure.SmartInfrastructure;

public class MobGrinderBlockEntity extends BlockEntity implements TickableBlockEntity {
    public MobGrinderBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.MOB_GRINDER_BE.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide() || level.getGameTime() % 10 != 0) return;
        AABB box = new AABB(pos).inflate(net.smartinfrastructure.ModConfig.MOB_GRINDER_RADIUS);
        for (LivingEntity target : level.getEntities(EntityTypeTest.forClass(LivingEntity.class), box, e -> e instanceof Monster && e.isAlive())) {
            target.hurt(level.damageSources().generic(), 2.0f);
        }
    }
}
