package net.smartinfrastructure.block;

import net.minecraft.world.level.block.RenderShape;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.blockentity.SignalAmplifierBlockEntity;
import net.smartinfrastructure.blockentity.TickableBlockEntity;

public class SignalAmplifierBlock extends BaseEntityBlock {

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<SignalAmplifierBlock> CODEC = simpleCodec(SignalAmplifierBlock::new);
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty SIGNAL =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("signal", 0, 15);

    public SignalAmplifierBlock() {
        this(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("smartinfrastructure", "signal_amplifier")))
            .strength(3.5f, 5.5f).noCollission());
    }

    public SignalAmplifierBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
registerDefaultState(this.stateDefinition.any().setValue(SIGNAL, 0));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends SignalAmplifierBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIGNAL);
    }

    @Override
    public boolean isSignalSource(BlockState state) { return true; }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter world, BlockPos pos, Direction direction) {
        return state.getValue(SIGNAL);
    }

    @Override
    public int getSignal(BlockState state, BlockGetter world, BlockPos pos, Direction direction) {
        return state.getValue(SIGNAL);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SignalAmplifierBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }
}
