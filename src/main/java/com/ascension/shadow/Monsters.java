package com.ascension.shadow;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Elite monsters, crystal drops and the repeating System quest. */
public final class Monsters {
    public static final int QUEST_GOAL = 10;
    private static final String CHECKED = "shadowascension_checked";
    private static final String ELITE = "shadowascension_elite";

    private Monsters() {}

    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof Monster mob) || mob.getMaxHealth() >= 100) return;
        if (mob.getPersistentData().getBoolean(CHECKED)) return;
        mob.getPersistentData().putBoolean(CHECKED, true);
        if (mob.getRandom().nextFloat() >= 0.08F) return;

        mob.getPersistentData().putBoolean(ELITE, true);
        boost(mob, Attributes.MAX_HEALTH, 2.0);
        boost(mob, Attributes.ATTACK_DAMAGE, 0.5);
        boost(mob, Attributes.MOVEMENT_SPEED, 0.15);
        mob.setHealth(mob.getMaxHealth());
        mob.setCustomName(Component.translatable("entity.shadowascension.elite", mob.getType().getDescription())
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        mob.setCustomNameVisible(true);
    }

    private static void boost(Monster mob, Holder<Attribute> attribute, double amount) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance == null) return;
        instance.addOrReplacePermanentModifier(new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(ShadowAscension.MOD_ID, "elite"),
                amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    public static void onKill(ServerPlayer player, LivingEntity victim) {
        if (!(victim instanceof Enemy)) return;
        if (victim.getPersistentData().getBoolean(ELITE)) {
            for (int i = 0; i < 3; i++) victim.spawnAtLocation(ModItems.MANA_CRYSTAL.get());
            Hunters.addXp(player, 60);
        } else if (victim.getRandom().nextFloat() < 0.35F) {
            victim.spawnAtLocation(ModItems.MANA_CRYSTAL.get());
        }

        int kills = player.getData(ShadowAscension.QUEST) + 1;
        if (kills >= QUEST_GOAL) {
            kills = 0;
            int reward = 50 + Hunters.get(player).level() * 10;
            Hunters.popup(player, Component.translatable("popup.shadowascension.quest"),
                    Component.translatable("message.shadowascension.quest_done", reward));
            victim.spawnAtLocation(ModItems.MANA_CRYSTAL.get());
            victim.spawnAtLocation(ModItems.MANA_CRYSTAL.get());
            Hunters.addXp(player, reward);
        }
        player.setData(ShadowAscension.QUEST, kills);
    }
}
