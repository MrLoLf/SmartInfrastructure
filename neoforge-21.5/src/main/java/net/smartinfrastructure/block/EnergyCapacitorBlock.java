package net.smartinfrastructure.block;

import net.minecraft.world.level.block.RenderShape;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.blockentity.EnergyCapacitorBlockEntity;
import net.smartinfrastructure.blockentity.TickableBlockEntity;

public class EnergyCapacitorBlock extends BaseEntityBlock {

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<EnergyCapacitorBlock> CODEC = simpleCodec(EnergyCapacitorBlock::new);

    public EnergyCapacitorBlock() {
        this(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("smartinfrastructure", "energy_capacitor")))
            .strength(5.0f, 7.0f).noCollission());
    }

    public EnergyCapacitorBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends EnergyCapacitorBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyCapacitorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (w, pos, s, be) -> { if (be instanceof TickableBlockEntity t) t.tick(w, pos, s); };
    }
}
