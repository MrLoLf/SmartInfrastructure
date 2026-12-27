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
        super(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.block.Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "smart_light"))).hardness(1.0f).resistance(3.0f).nonOpaque().luminance(state -> state.get(POWERED) ? 15 : 0));
        setDefaultState(getStateManager().getDefaultState().with(POWERED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }


    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()) {
            boolean next = !state.get(POWERED);
            if (next && !hasPower(world, pos)) return ActionResult.FAIL; // blackout: grid empty
            world.setBlockState(pos, state.with(POWERED, next), 3);
        }
        return ActionResult.SUCCESS;
    }

    /** Blackout check: lights stay off while adjacent energy storage is empty. */
    private static boolean hasPower(World world, BlockPos pos) {
        boolean foundStorage = false;
        for (net.minecraft.util.math.Direction dir : net.minecraft.util.math.Direction.values()) {
            if (world.getBlockEntity(pos.offset(dir)) instanceof net.smartinfrastructure.blockentity.EnergyStorageBlockEntity storage) {
                foundStorage = true;
                if (storage.energy() > 0) return true;
            }
        }
        return !foundStorage; // no storage adjacent: standalone toggle
    }

    public static void toggle(World world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof SmartLightBlock) {
            BlockState updated = state.with(POWERED, !state.get(POWERED));
            world.setBlockState(pos, updated, 3);
        }
    }
}
