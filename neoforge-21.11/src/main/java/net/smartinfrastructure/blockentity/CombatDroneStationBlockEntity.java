package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

import java.util.UUID;

public class CombatDroneStationBlockEntity extends BlockEntity implements Upgradeable {
    private UUID droneUuid;
    private int upgradeTier;

    public CombatDroneStationBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.COMBAT_DRONE_STATION_BE.get(), pos, state);
    }

    public UUID droneUuid() { return droneUuid; }
    public void setDroneUuid(UUID uuid) { droneUuid = uuid; setChanged(); }

    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) { upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier); setChanged(); }

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        if (droneUuid != null) output.putString("drone_uuid", droneUuid.toString());
        output.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        input.getString("drone_uuid").ifPresent(value -> {
            try { droneUuid = UUID.fromString(value); }
            catch (IllegalArgumentException ignored) { }
        });
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(input.getIntOr("upgrade_tier", 0));
    }
}
