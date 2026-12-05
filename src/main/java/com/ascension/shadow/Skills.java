package com.ascension.shadow;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public final class Skills {
    private Skills() {}

    public static int maxMana(ServerPlayer player) {
        return 100 + Hunters.get(player).intelligence() * 3;
    }

    public static void use(ServerPlayer player, Skill skill) {
        if (!player.isAlive() || player.isSpectator()) return;
        CombatState state = player.getData(ShadowAscension.COMBAT);
        long now = player.serverLevel().getGameTime();
        if (Hunters.get(player).level() < skill.level) {
            say(player, Component.translatable("message.shadowascension.locked", skill.level));
            return;
        }
        if (now < state.readyAt[skill.ordinal()]) return;
        if (skill == Skill.ARISE && !Arise.ready(player)) return;
        if (state.mana < skill.mana) {
            say(player, Component.translatable("message.shadowascension.no_mana"));
            return;
        }
        state.mana -= skill.mana;
        state.readyAt[skill.ordinal()] = now + skill.cooldown;
        switch (skill) {
            case DASH -> dash(player);
            case SLASH -> slash(player);
            case BURST -> burst(player);
            case ARISE -> Arise.raise(player);
        }
        sync(player);
    }

    private static void say(ServerPlayer player, Component text) {
        player.displayClientMessage(text, true);
    }

    private static void dash(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize().scale(1.8);
        player.setDeltaMovement(flat.x, 0.25, flat.z);
        player.hurtMarked = true;
        effects(player, 30);
        player.getData(ShadowAscension.COMBAT).trailUntil = player.serverLevel().getGameTime() + 10;
        sound(player, SoundEvents.ENDERMAN_TELEPORT, 1.4F);
    }

    private static void slash(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        float damage = 6.0F + Hunters.get(player).strength() * 0.2F;
        for (LivingEntity target : enemies(player, 6.0)) {
            Vec3 to = target.getEyePosition().subtract(player.getEyePosition()).normalize();
            if (look.dot(to) > 0.4) target.hurt(player.damageSources().playerAttack(player), damage);
        }
        for (int i = 1; i <= 5; i++) {
            Vec3 at = player.getEyePosition().add(look.scale(i));
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y - 0.3, at.z, 2, 0.4, 0.1, 0.4, 0);
        }
        Effects.arc(level, player.getEyePosition(), look);
        sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F);
    }

    private static void burst(ServerPlayer player) {
        HunterData data = Hunters.get(player);
        float damage = 10.0F + data.strength() * 0.2F + data.intelligence() * 0.1F;
        for (LivingEntity target : enemies(player, 7.0)) {
            target.hurt(player.damageSources().playerAttack(player), damage);
            target.knockback(1.5, player.getX() - target.getX(), player.getZ() - target.getZ());
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
        }
        effects(player, 120);
        for (double radius = 2.0; radius <= 7.0; radius += 2.5) {
            Effects.ring(player.serverLevel(), player.position(), radius);
        }
        sound(player, SoundEvents.WARDEN_SONIC_BOOM, 0.8F);
    }

    /** Only hostile mobs, so skills never hurt pets, villagers or other players. */
    private static List<LivingEntity> enemies(ServerPlayer player, double radius) {
        return player.serverLevel().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                e -> e instanceof Enemy && e.isAlive() && player.hasLineOfSight(e));
    }

    private static void effects(ServerPlayer player, int count) {
        double spread = count > 100 ? 2.5 : 0.4;
        player.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                player.getX(), player.getY() + 0.8, player.getZ(), count, spread, 0.6, spread, 0.05);
    }

    private static void sound(ServerPlayer player, net.minecraft.sounds.SoundEvent event, float pitch) {
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                event, SoundSource.PLAYERS, 1.0F, pitch);
    }

    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CombatState state = player.getData(ShadowAscension.COMBAT);
        ServerLevel level = player.serverLevel();
        // Dash afterimage.
        if (level.getGameTime() < state.trailUntil && state.trailUntil - level.getGameTime() <= 10) {
            level.sendParticles(Effects.PURPLE, player.getX(), player.getY() + 1.0, player.getZ(),
                    18, 0.2, 0.6, 0.2, 0);
        }
        if (player.tickCount % 5 != 0) return;
        // Weapon aura.
        if (player.getMainHandItem().is(ModItems.MONARCH_BLADE.get())) {
            level.sendParticles(Effects.PURPLE, player.getX(), player.getY() + 0.5, player.getZ(),
                    6, 0.4, 0.5, 0.4, 0);
        } else if (player.getMainHandItem().is(ModItems.NIGHT_FANG.get())) {
            level.sendParticles(Effects.BLUE, player.getX(), player.getY() + 0.5, player.getZ(),
                    3, 0.4, 0.5, 0.4, 0);
        }
        state.mana = Math.min(maxMana(player), state.mana + 1.5F);
        sync(player);
    }

    public static void sync(ServerPlayer player) {
        CombatState state = player.getData(ShadowAscension.COMBAT);
        long now = player.serverLevel().getGameTime();
        PacketDistributor.sendToPlayer(player, new Network.CombatPayload(
                (int) state.mana, maxMana(player),
                left(state, Skill.DASH, now), left(state, Skill.SLASH, now), left(state, Skill.BURST, now),
                left(state, Skill.ARISE, now),
                player.getData(ShadowAscension.QUEST)));
    }

    private static int left(CombatState state, Skill skill, long now) {
        // Capped because game time differs between dimensions.
        return (int) Math.max(0, Math.min(skill.cooldown, state.readyAt[skill.ordinal()] - now));
    }
}
