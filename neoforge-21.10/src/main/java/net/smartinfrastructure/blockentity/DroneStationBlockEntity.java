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
    private final java.util.List<BlockPos> waypoints = new java.util.ArrayList<>();

    public java.util.List<BlockPos> waypoints() {
        return java.util.Collections.unmodifiableList(waypoints);
    }

    /** Add a patrol waypoint (max 8). */
    public void addWaypoint(BlockPos pos) {
        if (pos != null && waypoints.size() < 8 && !waypoints.contains(pos)) {
            waypoints.add(pos.immutable());
            setChanged();
        }
    }

    public void clearWaypoints() {
        if (!waypoints.isEmpty()) { waypoints.clear(); setChanged(); }
    }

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
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        if (droneUuid != null) output.putString("drone_uuid", droneUuid.toString());
        output.putBoolean("upgraded", upgraded);
        output.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        input.getString("drone_uuid").ifPresent(value -> {
            try { droneUuid = UUID.fromString(value); }
            catch (IllegalArgumentException ignored) { }
        });
        upgraded = input.getBooleanOr("upgraded", false);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(input.getIntOr("upgrade_tier", 0));
    }
}
