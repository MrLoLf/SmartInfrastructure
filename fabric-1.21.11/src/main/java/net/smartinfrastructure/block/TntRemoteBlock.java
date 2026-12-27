package net.smartinfrastructure.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.smartinfrastructure.ModConfig;
import net.smartinfrastructure.entity.TntEntityHelper;

public class TntRemoteBlock extends Block {
    public TntRemoteBlock() {
        super(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.block.Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "tnt_remote"))).hardness(2.0f).resistance(4.0f).nonOpaque());
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (world instanceof ServerWorld serverWorld) {
            int r = ModConfig.TNT_REMOTE_RADIUS;
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        BlockPos target = pos.add(dx, dy, dz);
                        if (world.getBlockState(target).getBlock() == Blocks.TNT) {
                            world.setBlockState(target, Blocks.AIR.getDefaultState(), 3);
                            TntEntityHelper.spawn(world, target, player);
                        }
                    }
                }
            }
        }
        return ActionResult.SUCCESS;
    }
}
