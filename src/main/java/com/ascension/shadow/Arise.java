package com.ascension.shadow;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.Iterator;

/** Raises recently defeated monsters as shadow soldiers. */
public final class Arise {
    public static final int MAX_SOLDIERS = 5;

    private Arise() {}

    public static void remember(ServerPlayer player, LivingEntity victim) {
        CombatState state = player.getData(ShadowAscension.COMBAT);
        state.fallen.addFirst(new CombatState.Fallen(victim.level().dimension(), victim.position(),
                victim.getMaxHealth(), victim.level().getGameTime() + 20 * 30));
        while (state.fallen.size() > MAX_SOLDIERS) state.fallen.removeLast();
        Effects.rise(player.serverLevel(), victim.position());
    }

    private static int count(ServerPlayer player) {
        return player.serverLevel().getEntitiesOfClass(ShadowSoldier.class,
                player.getBoundingBox().inflate(64.0), s -> s.isAlive() && s.owner() == player).size();
    }

    /** True if there is something to raise and room for it. */
    public static boolean ready(ServerPlayer player) {
        CombatState state = player.getData(ShadowAscension.COMBAT);
        long now = player.serverLevel().getGameTime();
        state.fallen.removeIf(f -> f.expires() < now || !f.dimension().equals(player.level().dimension()));
        if (state.fallen.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.shadowascension.no_fallen"), true);
            return false;
        }
        if (count(player) >= MAX_SOLDIERS) {
            player.displayClientMessage(Component.translatable("message.shadowascension.army_full"), true);
            return false;
        }
        return true;
    }

    public static void raise(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        CombatState state = player.getData(ShadowAscension.COMBAT);
        int room = MAX_SOLDIERS - count(player);
        int raised = 0;
        Iterator<CombatState.Fallen> it = state.fallen.iterator();
        while (it.hasNext() && raised < room) {
            CombatState.Fallen fallen = it.next();
            ShadowSoldier soldier = ModEntities.SHADOW_SOLDIER.get().create(level);
            if (soldier == null) break;
            soldier.moveTo(fallen.position().x, fallen.position().y, fallen.position().z, player.getYRot(), 0);
            soldier.setOwner(player);
            HunterData data = Hunters.get(player);
            set(soldier, true, 20.0 + fallen.maxHealth() * 0.5 + data.intelligence());
            set(soldier, false, 4.0 + fallen.maxHealth() * 0.05 + data.intelligence() * 0.1);
            soldier.setHealth(soldier.getMaxHealth());
            level.addFreshEntity(soldier);
            Effects.rise(level, fallen.position());
            it.remove();
            raised++;
        }
        if (raised == 0) return;
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.5F, 1.4F);
        Hunters.popup(player, Component.translatable("popup.shadowascension.arise"),
                Component.translatable("popup.shadowascension.arise.text", raised));
    }

    private static void set(ShadowSoldier soldier, boolean health, double value) {
        AttributeInstance instance = soldier.getAttribute(health ? Attributes.MAX_HEALTH : Attributes.ATTACK_DAMAGE);
        if (instance != null) instance.setBaseValue(value);
    }
}
