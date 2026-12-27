package net.smartinfrastructure.block;

import net.minecraft.state.StateManager;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class SmartDoorBlock extends Block {
    public static final net.minecraft.state.property.BooleanProperty OPEN =
            net.minecraft.state.property.BooleanProperty.of("open");

    public SmartDoorBlock() {
        super(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.block.Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "smart_door"))).hardness(2.5f).resistance(4.0f).nonOpaque());
        setDefaultState(getStateManager().getDefaultState().with(OPEN, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, ShapeContext ctx) {
        return state.get(OPEN) ? VoxelShapes.empty() : VoxelShapes.fullCube();
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()) {
            BlockState updated = state.with(OPEN, !state.get(OPEN));
            world.setBlockState(pos, updated, 3);
        }
        return ActionResult.SUCCESS;
    }

    public static void toggle(World world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof SmartDoorBlock) {
            BlockState updated = state.with(OPEN, !state.get(OPEN));
            world.setBlockState(pos, updated, 3);
        }
    }
}
