package net.smartinfrastructure.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/** Hostile-hunting drone: flies to nearest Monster within radius 16 and damages it. */
public class CombatDroneEntity extends Entity {
    private BlockPos stationPos = BlockPos.ORIGIN;
    private LivingEntity target;
    private int attackCooldown;

    public CombatDroneEntity(EntityType<?> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    public static CombatDroneEntity create(EntityType<CombatDroneEntity> type, World world) {
        return new CombatDroneEntity(type, world);
    }

    public void setStationPos(BlockPos pos) { stationPos = pos; }

    @Override
    public void initDataTracker(net.minecraft.entity.data.DataTracker.Builder builder) {
    }

    public boolean damage(net.minecraft.server.world.ServerWorld world, net.minecraft.entity.damage.DamageSource source, float amount) {
        return false; // drones are invulnerable
    }

    protected void writeCustomData(net.minecraft.storage.WriteView view) {
        view.putLong("station_pos", stationPos.asLong());
    }

    @Override
    protected void readCustomData(net.minecraft.storage.ReadView view) {
        view.getOptionalLong("station_pos").ifPresent(v -> stationPos = BlockPos.fromLong(v));
    }

    private int upgradeTier() {
        return getWorld().getBlockEntity(stationPos) instanceof net.smartinfrastructure.blockentity.CombatDroneStationBlockEntity be ? be.upgradeTier() : 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (!getWorld().getBlockState(stationPos).isOf(net.smartinfrastructure.SmartInfrastructure.COMBAT_DRONE_STATION)) {
            discard();
            return;
        }
        if (target != null && (!target.isAlive() || getPos().distanceTo(target.getPos()) > net.smartinfrastructure.ModConfig.COMBAT_DRONE_ATTACK_RADIUS)) {
            target = null;
        }
        if (target == null) {
            Box box = new Box(getBlockPos()).expand(net.smartinfrastructure.ModConfig.COMBAT_DRONE_ATTACK_RADIUS);
            List<LivingEntity> candidates = getWorld().getEntitiesByType(
                    TypeFilter.instanceOf(LivingEntity.class), box, e -> e instanceof net.minecraft.entity.mob.HostileEntity && e.isAlive());
            if (!candidates.isEmpty()) {
                target = candidates.stream().min(java.util.Comparator.comparingDouble(e -> getPos().distanceTo(e.getPos()))).orElse(null);
            }
        }
        Vec3d dest = target != null
                ? target.getPos().add(new Vec3d(0, 1.2, 0))
                : new Vec3d(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        Vec3d to = dest.subtract(getPos()).normalize().multiply(0.4 * net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier()));
        setVelocity(to.x, to.y, to.z);
        if (target != null && getPos().distanceTo(target.getPos()) < 2.2 && ++attackCooldown % 10 == 0) {
            if (getWorld() instanceof net.minecraft.server.world.ServerWorld serverWorld) target.damage(serverWorld, getWorld().getDamageSources().generic(), (float) (4.0 * net.smartinfrastructure.UpgradeTiers.damageMultiplier(upgradeTier())));
        }
    }
}
