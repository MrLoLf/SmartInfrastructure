package net.smartinfrastructure.block;

import net.minecraft.world.level.block.RenderShape;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import net.smartinfrastructure.blockentity.PlcControllerBlockEntity;
import net.smartinfrastructure.blockentity.TickableBlockEntity;
import net.smartinfrastructure.network.Payloads;

public class PlcControllerBlock extends BaseEntityBlock {

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty SIGNAL =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("signal", 0, 15);
    public static final com.mojang.serialization.MapCodec<PlcControllerBlock> CODEC = simpleCodec(PlcControllerBlock::new);

    public PlcControllerBlock() {
        this(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("smartinfrastructure", "plc_controller"))).strength(3.5f, 5.5f).noCollission());
    }

    public PlcControllerBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
registerDefaultState(this.stateDefinition.any().setValue(SIGNAL, 0));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends PlcControllerBlock> codec() { return CODEC; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIGNAL);
    }

    @Override
    public boolean isSignalSource(BlockState state) { return true; }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter world, BlockPos pos, net.minecraft.core.Direction direction) {
        return state.getValue(SIGNAL);
    }

    @Override
    public int getSignal(BlockState state, BlockGetter world, BlockPos pos, net.minecraft.core.Direction direction) {
        return state.getValue(SIGNAL);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PlcControllerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof PlcControllerBlockEntity be) {
            PacketDistributor.sendToPlayer(serverPlayer, Payloads.openPlcGui(pos, be.program()));
        }
        return InteractionResult.SUCCESS;
    }
}
