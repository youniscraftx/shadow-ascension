package com.ascension.shadow;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class HunterEvents {
    private HunterEvents() {}

    public static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim instanceof ShadowSoldier) return;

        // Kills made by your shadows count as yours.
        Entity killer = event.getSource().getEntity();
        if (killer instanceof ShadowSoldier soldier) killer = soldier.owner();
        if (!(killer instanceof ServerPlayer player) || victim == player) return;

        float base = Math.max(1.0F, victim.getMaxHealth() / 2.0F);
        float bonus = 1.0F + Hunters.get(player).intelligence() * 0.02F;
        Hunters.addXp(player, Math.round(base * bonus));
        Monsters.onKill(player, victim);
        if (victim instanceof Enemy) Arise.remember(player, victim);
    }

    /** Sense gives a 0.5% chance per point to deal 1.5x damage. */
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        LivingEntity target = event.getEntity();
        if (target == player) return;
        if (event.getSource().getDirectEntity() == player) weaponEffect(player, target);
        if (player.getRandom().nextFloat() >= Hunters.get(player).sense() * 0.005F) return;

        event.setAmount(event.getAmount() * 1.5F);
        player.serverLevel().sendParticles(ParticleTypes.ENCHANTED_HIT,
                target.getX(), target.getY(0.6), target.getZ(), 20, 0.3, 0.3, 0.3, 0.2);
    }

    private static void weaponEffect(ServerPlayer player, LivingEntity target) {
        ItemStack weapon = player.getMainHandItem();
        if (weapon.is(ModItems.NIGHT_FANG.get())) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
        } else if (weapon.is(ModItems.MONARCH_BLADE.get())) {
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
            player.heal(1.0F);
        } else if (weapon.is(ModItems.MOONLIT_KATANA.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1));
        } else if (weapon.is(ModItems.FROST_EDGE.get())) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3));
        } else if (weapon.is(ModItems.EMBER_GREATSWORD.get())) {
            target.igniteForSeconds(5);
        } else if (weapon.is(ModItems.TITAN_HAMMER.get())) {
            target.knockback(1.5, player.getX() - target.getX(), player.getZ() - target.getZ());
        }
    }

    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        refresh(event.getEntity(), false);
        event.getEntity().sendSystemMessage(Component.translatable("message.shadowascension.welcome"));
    }

    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        refresh(event.getEntity(), !event.isEndConquered());
    }

    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        refresh(event.getEntity(), false);
    }

    private static void refresh(Object entity, boolean heal) {
        if (!(entity instanceof ServerPlayer player)) return;
        Hunters.applyStats(player, Hunters.get(player));
        if (heal) player.setHealth(player.getMaxHealth());
        Hunters.sync(player);
    }

    /** Test commands for operators: /ascend xp <amount> and /ascend reset */
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ascend")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("xp")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1_000_000))
                                .executes(ctx -> {
                                    Hunters.addXp(ctx.getSource().getPlayerOrException(),
                                            IntegerArgumentType.getInteger(ctx, "amount"));
                                    return 1;
                                })))
                .then(Commands.literal("reset")
                        .executes(ctx -> {
                            Hunters.set(ctx.getSource().getPlayerOrException(), HunterData.DEFAULT);
                            return 1;
                        })));
    }
}
