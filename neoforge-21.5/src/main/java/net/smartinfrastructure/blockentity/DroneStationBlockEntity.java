package net.smartinfrastructure.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.smartinfrastructure.SmartInfrastructure;

import java.util.UUID;

public class DroneStationBlockEntity extends BlockEntity implements Upgradeable {
    private UUID droneUuid;
    private boolean upgraded;
    private int upgradeTier;

    public DroneStationBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.DRONE_STATION_BE.get(), pos, state);
    }

    public UUID droneUuid() { return droneUuid; }
    public void setDroneUuid(UUID uuid) { droneUuid = uuid; setChanged(); }
    public boolean upgraded() { return upgraded; }
    public void setUpgraded(boolean upgraded) { this.upgraded = upgraded; this.upgradeTier = upgraded ? Math.max(this.upgradeTier, 1) : 0; setChanged(); }

    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) {
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier);
        upgraded = upgradeTier > 0;
        setChanged();
    }

    @Override
    public void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        if (droneUuid != null) tag.putString("drone_uuid", droneUuid.toString());
        tag.putBoolean("upgraded", upgraded);
        tag.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        if (tag.contains("drone_uuid")) {
            try { droneUuid = UUID.fromString(tag.getString("drone_uuid").orElse("")); }
            catch (IllegalArgumentException ignored) { }
        }
        upgraded = tag.getBoolean("upgraded").orElse(false);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tag.getInt("upgrade_tier").orElse(0));
    }
}
