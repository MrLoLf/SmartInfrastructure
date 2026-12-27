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
    protected void writeData(net.minecraft.storage.WriteView view) {
        super.writeData(view);
        if (droneUuid != null) view.putString("drone_uuid", droneUuid.toString());
        view.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    protected void readData(net.minecraft.storage.ReadView view) {
        super.readData(view);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(view.getInt("upgrade_tier", 0));
        view.getOptionalString("drone_uuid").ifPresent(value -> {
            try { droneUuid = UUID.fromString(value); }
            catch (IllegalArgumentException ignored) { }
        });
    }

    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); markDirty(); }
}
