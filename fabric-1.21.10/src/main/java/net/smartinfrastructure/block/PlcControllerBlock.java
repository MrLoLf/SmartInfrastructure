package net.smartinfrastructure.block;

import net.minecraft.block.BlockRenderType;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.*;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.blockentity.PlcControllerBlockEntity;
import net.smartinfrastructure.blockentity.TickableBlockEntity;
import net.smartinfrastructure.network.Payloads;

public class PlcControllerBlock extends BlockWithEntity {

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<PlcControllerBlock> CODEC = createCodec(settings -> new PlcControllerBlock(settings));

    @Override
    protected com.mojang.serialization.MapCodec<? extends PlcControllerBlock> getCodec() {
        return CODEC;
    }
    public static final IntProperty SIGNAL = IntProperty.of("signal", 0, 15);

    public PlcControllerBlock() {
        this(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "plc_controller"))).hardness(3.5f).resistance(6.0f).nonOpaque());
        setDefaultState(getStateManager().getDefaultState().with(SIGNAL, 0));
    }

    public PlcControllerBlock(AbstractBlock.Settings settings) {
        super(settings);
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(SIGNAL);
    }

    @Override
    protected int getWeakRedstonePower(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
        return state.get(SIGNAL);
    }

    @Override
    protected int getStrongRedstonePower(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, net.minecraft.util.math.Direction direction) {
        return state.get(SIGNAL);
    }

    @Override
    protected boolean emitsRedstonePower(BlockState state) {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new PlcControllerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, net.minecraft.util.hit.BlockHitResult hit) {
        if (!world.isClient()&& player instanceof ServerPlayerEntity serverPlayer) {
            if (world.getBlockEntity(pos) instanceof PlcControllerBlockEntity be) {
                ServerPlayNetworking.send(serverPlayer, Payloads.openPlcGui(pos, be.program()));
            }
        }
        return ActionResult.SUCCESS;
    }
}
