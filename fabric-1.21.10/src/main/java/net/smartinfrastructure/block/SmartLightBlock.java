package net.smartinfrastructure.block;

import net.minecraft.state.StateManager;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SmartLightBlock extends Block {
    public static final net.minecraft.state.property.BooleanProperty POWERED =
            net.minecraft.state.property.BooleanProperty.of("powered");

    public SmartLightBlock() {
        super(Settings.create().hardness(1.0f).resistance(3.0f).nonOpaque().luminance(state -> state.get(POWERED) ? 15 : 0));
        setDefaultState(getStateManager().getDefaultState().with(POWERED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }


    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()) {
            BlockState updated = state.with(POWERED, !state.get(POWERED));
            world.setBlockState(pos, updated, 3);
        }
        return ActionResult.SUCCESS;
    }

    public static void toggle(World world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof SmartLightBlock) {
            BlockState updated = state.with(POWERED, !state.get(POWERED));
            world.setBlockState(pos, updated, 3);
        }
    }
}
