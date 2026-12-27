package net.smartinfrastructure.block;

import net.minecraft.block.BlockRenderType;

import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.smartinfrastructure.blockentity.EnergyStorageBlockEntity;

public class EnergyStorageBlock extends BlockWithEntity {

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }
    public static final com.mojang.serialization.MapCodec<EnergyStorageBlock> CODEC = createCodec(settings -> new EnergyStorageBlock(settings));

    @Override
    protected com.mojang.serialization.MapCodec<? extends EnergyStorageBlock> getCodec() {
        return CODEC;
    }
    public EnergyStorageBlock() {
        this(Settings.create().registryKey(net.minecraft.registry.RegistryKey.<Block>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "block")), net.minecraft.util.Identifier.of("smartinfrastructure", "energy_storage"))).hardness(4.0f).resistance(8.0f));
    }

    public EnergyStorageBlock(AbstractBlock.Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyStorageBlockEntity(pos, state);
    }
}
