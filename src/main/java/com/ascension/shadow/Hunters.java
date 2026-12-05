package com.ascension.shadow;

import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server-side operations on a player's progress. The server is the only authority. */
public final class Hunters {
    private Hunters() {}

    public static HunterData get(ServerPlayer player) {
        return player.getData(ShadowAscension.HUNTER);
    }

    public static void set(ServerPlayer player, HunterData data) {
        player.setData(ShadowAscension.HUNTER, data);
        applyStats(player, data);
        sync(player);
    }

    public static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new Network.SyncPayload(get(player)));
    }

    public static void popup(ServerPlayer player, Component title, Component text) {
        PacketDistributor.sendToPlayer(player, new Network.PopupPayload(title, text));
    }

    public static void addXp(ServerPlayer player, int amount) {
        HunterData before = get(player);
        HunterData after = before.addXp(amount);
        set(player, after);
        if (after.level() > before.level()) celebrate(player, before.level(), after.level());
    }

    public static void applyStats(ServerPlayer p, HunterData d) {
        modifier(p, Attributes.ATTACK_DAMAGE, "strength", d.strength() * 0.25,
                AttributeModifier.Operation.ADD_VALUE);
        modifier(p, Attributes.MOVEMENT_SPEED, "agility_move", d.agility() * 0.004,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        modifier(p, Attributes.ATTACK_SPEED, "agility_attack", d.agility() * 0.006,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        modifier(p, Attributes.MAX_HEALTH, "vitality", d.vitality() * 0.5,
                AttributeModifier.Operation.ADD_VALUE);
        modifier(p, Attributes.LUCK, "sense", d.sense() * 0.05,
                AttributeModifier.Operation.ADD_VALUE);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static void modifier(ServerPlayer p, Holder<Attribute> attribute, String name,
                                 double value, AttributeModifier.Operation op) {
        AttributeInstance instance = p.getAttribute(attribute);
        if (instance == null) return;
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ShadowAscension.MOD_ID, name);
        if (value == 0) {
            instance.removeModifier(id);
        } else {
            instance.addOrReplacePermanentModifier(new AttributeModifier(id, value, op));
        }
    }

    private static void celebrate(ServerPlayer p, int oldLevel, int newLevel) {
        p.setHealth(p.getMaxHealth());
        popup(p, Component.translatable("message.shadowascension.level_up"),
                Component.translatable("message.shadowascension.level", newLevel));
        Effects.ring(p.serverLevel(), p.position(), 1.5);
        p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 0.8F);
        p.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                p.getX(), p.getY() + 1.0, p.getZ(), 80, 0.5, 0.9, 0.5, 0.05);
        if (!Progression.rank(oldLevel).equals(Progression.rank(newLevel))) {
            popup(p, Component.translatable("popup.shadowascension.rank"),
                    Component.translatable("message.shadowascension.rank_up", Progression.rank(newLevel)));
        }
    }
}
