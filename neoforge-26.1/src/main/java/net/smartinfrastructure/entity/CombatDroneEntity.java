package net.smartinfrastructure.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.smartinfrastructure.SmartInfrastructure;

public class CombatDroneEntity extends Entity {
    private BlockPos stationPos = BlockPos.ZERO;
    private LivingEntity target;
    private int attackCooldown;

    public CombatDroneEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static CombatDroneEntity create(EntityType<CombatDroneEntity> type, Level level) {
        return new CombatDroneEntity(type, level);
    }

    public void setStationPos(BlockPos pos) { stationPos = pos; }

    private int upgradeTier() {
        return level().getBlockEntity(stationPos) instanceof net.smartinfrastructure.blockentity.CombatDroneStationBlockEntity be ? be.upgradeTier() : 0;
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) { }

    @Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false; // drones are invulnerable
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
        input.getLong("station_pos").ifPresent(v -> stationPos = BlockPos.of(v));
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
        output.putLong("station_pos", stationPos.asLong());
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (!level().getBlockState(stationPos).is(SmartInfrastructure.COMBAT_DRONE_STATION)) {
            discard();
            return;
        }
        if (target != null && (!target.isAlive() || position().distanceTo(target.position()) > net.smartinfrastructure.ModConfig.COMBAT_DRONE_ATTACK_RADIUS)) {
            target = null;
        }
        if (target == null) {
            AABB box = new AABB(position(), position()).inflate(net.smartinfrastructure.ModConfig.COMBAT_DRONE_ATTACK_RADIUS);
            java.util.List<LivingEntity> candidates = level().getEntities(EntityTypeTest.forClass(LivingEntity.class), box, e -> e instanceof net.minecraft.world.entity.monster.Monster && e.isAlive());
            if (!candidates.isEmpty()) {
                target = candidates.stream().min(java.util.Comparator.comparingDouble(e -> position().distanceTo(e.position()))).orElse(null);
            }
        }
        Vec3 dest = target != null
                ? target.position().add(new Vec3(0, 1.2, 0))
                : new Vec3(stationPos.getX() + 0.5, stationPos.getY() + 1.5, stationPos.getZ() + 0.5);
        Vec3 to = dest.subtract(position()).normalize().scale(0.4 * net.smartinfrastructure.UpgradeTiers.speedMultiplier(upgradeTier()));
        setDeltaMovement(to.x, to.y, to.z);
        if (target != null && position().distanceTo(target.position()) < 2.2 && ++attackCooldown % 10 == 0) {
            target.hurt(level().damageSources().generic(), (float) (4.0 * net.smartinfrastructure.UpgradeTiers.damageMultiplier(upgradeTier())));
        }
    }
}
