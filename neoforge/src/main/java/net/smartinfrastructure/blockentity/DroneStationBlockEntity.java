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
    public void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        if (droneUuid != null) tag.putString("drone_uuid", droneUuid.toString());
        tag.putBoolean("upgraded", upgraded);
        tag.putInt("upgrade_tier", upgradeTier);
        long[] waypointData = new long[waypoints.size()];
        for (int i = 0; i < waypoints.size(); i++) waypointData[i] = waypoints.get(i).asLong();
        tag.putLongArray("waypoints", waypointData);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        if (tag.contains("drone_uuid")) {
            try { droneUuid = UUID.fromString(tag.getString("drone_uuid")); }
            catch (IllegalArgumentException ignored) { }
        }
        upgraded = tag.getBoolean("upgraded");
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tag.getInt("upgrade_tier"));
        waypoints.clear();
        for (long packed : tag.getLongArray("waypoints")) waypoints.add(BlockPos.of(packed));
    }
}
