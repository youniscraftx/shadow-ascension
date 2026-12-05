package com.ascension.shadow;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

/** A temporary ally. It follows its owner and attacks nearby monsters. */
public class ShadowSoldier extends PathfinderMob {
    private static final int LIFETIME = 20 * 120;
    private UUID ownerId;

    public ShadowSoldier(EntityType<? extends ShadowSoldier> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    public void setOwner(Player player) {
        ownerId = player.getUUID();
    }

    public Player owner() {
        return ownerId == null ? null : level().getPlayerByUUID(ownerId);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
        if (!(level() instanceof ServerLevel server)) return;

        Player owner = owner();
        if (owner == null || !owner.isAlive() || tickCount > LIFETIME) {
            Effects.rise(server, position());
            discard();
            return;
        }
        if (tickCount % 4 == 0) {
            server.sendParticles(Effects.PURPLE, getX(), getY() + 0.8, getZ(), 2, 0.25, 0.6, 0.25, 0);
        }
        if (tickCount % 10 != 0) return;

        double distance = distanceToSqr(owner);
        if (distance > 24 * 24) {
            teleportTo(owner.getX(), owner.getY(), owner.getZ());
            setTarget(null);
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            target = chooseTarget(owner);
            setTarget(target);
        }
        if (target == null) {
            if (distance > 5 * 5) getNavigation().moveTo(owner, 1.25);
            else getNavigation().stop();
        }
    }

    private LivingEntity chooseTarget(Player owner) {
        LivingEntity attacked = owner.getLastHurtMob();
        if (attacked instanceof Enemy && attacked.isAlive() && attacked.distanceToSqr(owner) < 20 * 20) {
            return attacked;
        }
        List<LivingEntity> near = level().getEntitiesOfClass(LivingEntity.class,
                owner.getBoundingBox().inflate(12.0), e -> e instanceof Enemy && e.isAlive() && hasLineOfSight(e));
        LivingEntity best = null;
        for (LivingEntity e : near) {
            if (best == null || distanceToSqr(e) < distanceToSqr(best)) best = e;
        }
        return best;
    }

    /** The owner and other shadows cannot hurt it. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof ShadowSoldier) return false;
        if (ownerId != null && source.getEntity() != null && ownerId.equals(source.getEntity().getUUID())) return false;
        return super.hurt(source, amount);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
