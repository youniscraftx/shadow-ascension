package com.ascension.shadow;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

import java.util.List;
import java.util.function.Supplier;

/** The System shop. Prices are paid in mana crystals. */
public final class Shop {
    public record Offer(Supplier<ItemStack> stack, int price, int level) {}

    public static final List<Offer> OFFERS = List.of(
            potion(Potions.STRONG_HEALING, 3, 1),
            potion(Potions.STRONG_SWIFTNESS, 4, 1),
            potion(Potions.STRONG_STRENGTH, 6, 5),
            potion(Potions.LONG_REGENERATION, 6, 5),
            new Offer(() -> new ItemStack(Items.COOKED_BEEF, 8), 3, 1),
            new Offer(() -> new ItemStack(Items.GOLDEN_APPLE), 8, 5),
            new Offer(() -> new ItemStack(ModItems.HUNTER_DAGGER.get()), 10, 1),
            new Offer(() -> new ItemStack(ModItems.MOONLIT_KATANA.get()), 30, 10),
            new Offer(() -> new ItemStack(ModItems.NIGHT_FANG.get()), 35, 10),
            new Offer(() -> new ItemStack(ModItems.FROST_EDGE.get()), 45, 20),
            new Offer(() -> new ItemStack(ModItems.EMBER_GREATSWORD.get()), 80, 30),
            new Offer(() -> new ItemStack(ModItems.TITAN_HAMMER.get()), 90, 35),
            new Offer(() -> new ItemStack(ModItems.MONARCH_BLADE.get()), 150, 50));

    private Shop() {}

    private static Offer potion(Holder<Potion> potion, int price, int level) {
        return new Offer(() -> PotionContents.createItemStack(Items.POTION, potion), price, level);
    }

    public static void buy(ServerPlayer player, int index) {
        if (!player.isAlive() || player.isSpectator() || index < 0 || index >= OFFERS.size()) return;
        Offer offer = OFFERS.get(index);
        if (Hunters.get(player).level() < offer.level()) return;

        Item crystal = ModItems.MANA_CRYSTAL.get();
        Inventory inventory = player.getInventory();
        if (inventory.countItem(crystal) < offer.price()) {
            player.displayClientMessage(Component.translatable("message.shadowascension.no_crystals"), true);
            return;
        }
        int owed = offer.price();
        for (int i = 0; i < inventory.getContainerSize() && owed > 0; i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.is(crystal)) continue;
            int taken = Math.min(owed, stack.getCount());
            stack.shrink(taken);
            owed -= taken;
        }
        ItemStack bought = offer.stack().get();
        if (!inventory.add(bought)) player.drop(bought, false);
        player.containerMenu.broadcastChanges();
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 0.7F);
    }
}
