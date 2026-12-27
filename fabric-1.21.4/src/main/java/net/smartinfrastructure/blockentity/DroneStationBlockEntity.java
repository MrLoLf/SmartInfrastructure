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
    public void writeNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        if (droneUuid != null) nbt.putString("drone_uuid", droneUuid.toString());
        nbt.putBoolean("upgraded", upgraded);
        nbt.putInt("upgrade_tier", upgradeTier);
        long[] waypointData = new long[waypoints.size()];
        for (int i = 0; i < waypoints.size(); i++) waypointData[i] = waypoints.get(i).asLong();
        nbt.putLongArray("waypoints", waypointData);
    }

    @Override
    public void readNbt(NbtCompound nbt, net.minecraft.registry.RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        if (nbt.contains("drone_uuid")) {
            try { droneUuid = UUID.fromString(nbt.getString("drone_uuid")); }
            catch (IllegalArgumentException ignored) { }
        }
        upgraded = nbt.getBoolean("upgraded");
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(nbt.getInt("upgrade_tier"));
        waypoints.clear();
        for (long packed : nbt.getLongArray("waypoints")) waypoints.add(BlockPos.fromLong(packed));
    }
    @Override public int upgradeTier() { return upgradeTier; }
    @Override public void setUpgradeTier(int tier) {
        upgradeTier = net.smartinfrastructure.UpgradeTiers.clamp(tier);
        upgraded = upgradeTier > 0;
        markDirty();
    }
}
