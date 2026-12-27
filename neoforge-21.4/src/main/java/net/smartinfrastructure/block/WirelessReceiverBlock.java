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
import net.smartinfrastructure.blockentity.WirelessReceiverBlockEntity;
import net.smartinfrastructure.blockentity.TickableBlockEntity;

public class WirelessReceiverBlock extends BaseEntityBlock {

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<WirelessReceiverBlock> CODEC = simpleCodec(WirelessReceiverBlock::new);
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty CHANNEL =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("channel", 0, 15);
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty POWER =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("power", 0, 15);

    public WirelessReceiverBlock() {
        this(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("smartinfrastructure", "wireless_receiver")))
            .strength(3.5f, 5.5f).noCollission());
        this.registerDefaultState(this.stateDefinition.any().setValue(CHANNEL, 0).setValue(POWER, 0));
    }

    public WirelessReceiverBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends WirelessReceiverBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHANNEL);
        builder.add(POWER);
    }

    @Override
    public boolean isSignalSource(BlockState state) { return true; }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter world, BlockPos pos, Direction direction) {
        return state.getValue(POWER);
    }

    @Override
    public int getSignal(BlockState state, BlockGetter world, BlockPos pos, Direction direction) {
        return state.getValue(POWER);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WirelessReceiverBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }
}
