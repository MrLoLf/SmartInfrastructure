package net.smartinfrastructure.blockentity;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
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
            waypoints.add(pos);
            markDirty();
        }
    }

    public void clearWaypoints() {
        if (!waypoints.isEmpty()) { waypoints.clear(); markDirty(); }
    }

    public DroneStationBlockEntity(BlockPos pos, BlockState state) {
        super(SmartInfrastructure.DRONE_STATION_BE, pos, state);
    }

    public UUID droneUuid() { return droneUuid; }
    public void setDroneUuid(UUID uuid) { droneUuid = uuid; markDirty(); }
    public boolean upgraded() { return upgraded; }
    public void setUpgraded(boolean upgraded) { this.upgraded = upgraded; this.upgradeTier = upgraded ? Math.max(this.upgradeTier, 1) : 0; markDirty(); }

    @Override
    protected void writeData(net.minecraft.storage.WriteView view) {
        super.writeData(view);
        if (droneUuid != null) view.putString("drone_uuid", droneUuid.toString());
        view.putBoolean("upgraded", upgraded);
        view.putInt("upgrade_tier", upgradeTier);
    }

    @Override
    protected void readData(net.minecraft.storage.ReadView view) {
        super.readData(view);
        view.getOptionalString("drone_uuid").ifPresent(value -> {
            try { droneUuid = UUID.fromString(value); }
            catch (IllegalArgumentException ignored) { }
        });
        upgraded = view.getBoolean("upgraded", false);
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(view.getInt("upgrade_tier", 0));
    }
    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) {
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier);
        upgraded = upgradeTier > 0;
        markDirty();
    }
}
