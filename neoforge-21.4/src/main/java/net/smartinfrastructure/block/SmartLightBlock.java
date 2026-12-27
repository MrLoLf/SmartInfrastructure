package net.smartinfrastructure.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class SmartLightBlock extends Block {
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

    public SmartLightBlock() {
        this(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("smartinfrastructure", "smart_light")))
            .strength(1.0f, 3.0f).noCollission()
            .lightLevel(state -> state.getValue(POWERED) ? 15 : 0));
    }

    public SmartLightBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            boolean next = !state.getValue(POWERED);
            if (next && !hasPower(level, pos)) return InteractionResult.FAIL; // blackout: grid empty
            level.setBlock(pos, state.setValue(POWERED, next), 3);
        }
        return InteractionResult.SUCCESS;
    }

    /** Blackout check: lights stay off while adjacent energy storage is empty. */
    private static boolean hasPower(Level level, BlockPos pos) {
        boolean foundStorage = false;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof net.smartinfrastructure.blockentity.EnergyStorageBlockEntity storage) {
                foundStorage = true;
                if (storage.energy() > 0) return true;
            }
        }
        return !foundStorage; // no storage adjacent: standalone toggle
    }

    public static void toggle(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof SmartLightBlock) {
            level.setBlock(pos, state.setValue(POWERED, !state.getValue(POWERED)), 3);
        }
    }
}
