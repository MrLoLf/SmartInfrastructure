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
        this(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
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
            level.setBlock(pos, state.setValue(POWERED, !state.getValue(POWERED)), 3);
        }
        return InteractionResult.SUCCESS;
    }

    public static void toggle(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof SmartLightBlock) {
            level.setBlock(pos, state.setValue(POWERED, !state.getValue(POWERED)), 3);
        }
    }
}
