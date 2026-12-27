package net.smartinfrastructure.block;

import net.minecraft.block.BlockRenderType;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;
import net.smartinfrastructure.blockentity.EnergyBarrierBlockEntity;
import net.smartinfrastructure.blockentity.TickableBlockEntity;

public class EnergyBarrierBlock extends BlockWithEntity {

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
    public static final net.minecraft.state.property.BooleanProperty POWERED =
            net.minecraft.state.property.BooleanProperty.of("powered");
    public static final com.mojang.serialization.MapCodec<EnergyBarrierBlock> CODEC = createCodec(settings -> new EnergyBarrierBlock(settings));

    public EnergyBarrierBlock() { this(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "energy_barrier"))).hardness(1.0f).resistance(3.0f).nonOpaque()); }
    public EnergyBarrierBlock(AbstractBlock.Settings settings) {
        super(settings);
        setDefaultState(getStateManager().getDefaultState().with(POWERED, false));
    }
    @Override protected com.mojang.serialization.MapCodec<? extends EnergyBarrierBlock> getCodec() { return CODEC; }
    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) { builder.add(POWERED); }
    @Override protected VoxelShape getOutlineShape(BlockState state, net.minecraft.world.BlockView world, BlockPos pos, ShapeContext ctx) {
        return state.get(POWERED) ? VoxelShapes.fullCube() : VoxelShapes.empty();
    }
    @Override public BlockEntity createBlockEntity(BlockPos pos, BlockState state) { return new EnergyBarrierBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> net.minecraft.block.entity.BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }
}
