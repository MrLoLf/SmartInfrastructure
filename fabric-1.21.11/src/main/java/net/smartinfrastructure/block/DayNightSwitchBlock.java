package net.smartinfrastructure.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DayNightSwitchBlock extends Block {
    public DayNightSwitchBlock() {
        super(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.block.Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "day_night_switch"))).hardness(1.0f).resistance(3.0f).nonOpaque());
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (world instanceof ServerWorld serverWorld) {
            // Day starts at 1000, night at 18000 (tick 0-23999). Toggle between them.
            serverWorld.setTimeOfDay(world.getTimeOfDay() < 12000 ? 18000L : 1000L);
        }
        return ActionResult.SUCCESS;
    }
}
