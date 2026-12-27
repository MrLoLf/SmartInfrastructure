package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.smartinfrastructure.SmartInfrastructure;

import java.util.UUID;

public class CombatDroneStationBlockEntity extends BlockEntity implements Upgradeable {
    private UUID droneUuid;
    private int upgradeTier;

    public CombatDroneStationBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.COMBAT_DRONE_STATION_BE, pos, state);
    }

    public UUID droneUuid() { return droneUuid; }
    public void setDroneUuid(UUID uuid) { droneUuid = uuid; markDirty(); }

    @Override
    public void writeNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        if (droneUuid != null) nbt.putString("drone_uuid", droneUuid.toString());
        nbt.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    public void readNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(nbt.getInt("upgrade_tier").orElse(0));
        if (nbt.contains("drone_uuid")) {
            try { droneUuid = UUID.fromString(nbt.getString("drone_uuid").orElse("")); }
            catch (IllegalArgumentException ignored) { }
        }
    }

    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); markDirty(); }
}
