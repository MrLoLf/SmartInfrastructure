package net.smartinfrastructure.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.smartinfrastructure.ModConfig;
import net.smartinfrastructure.entity.TntEntityHelper;

public class TntRemoteBlock extends Block {
    public TntRemoteBlock() {
        this(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("smartinfrastructure", "tnt_remote"))).strength(2.0f, 4.0f).noCollission());
    }

    public TntRemoteBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            int r = ModConfig.TNT_REMOTE_RADIUS;
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        BlockPos target = pos.offset(dx, dy, dz);
                        if (level.getBlockState(target).getBlock() == Blocks.TNT) {
                            level.setBlock(target, Blocks.AIR.defaultBlockState(), 3);
                            TntEntityHelper.spawn(level, target, player);
                        }
                    }
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
}
