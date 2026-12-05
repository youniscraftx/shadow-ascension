package com.ascension.shadow;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ShadowAscension.MOD_ID);

    public static final DeferredItem<Item> MANA_CRYSTAL =
            ITEMS.register("mana_crystal", () -> new Item(new Item.Properties()));
    public static final DeferredItem<SwordItem> HUNTER_DAGGER =
            ITEMS.register("hunter_dagger", () -> sword(Tiers.IRON, 2, -1.6F, Rarity.UNCOMMON));
    public static final DeferredItem<SwordItem> NIGHT_FANG =
            ITEMS.register("night_fang", () -> sword(Tiers.DIAMOND, 4, -1.8F, Rarity.RARE));
    public static final DeferredItem<SwordItem> MONARCH_BLADE =
            ITEMS.register("monarch_blade", () -> new SwordItem(Tiers.NETHERITE, new Item.Properties().rarity(Rarity.EPIC)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 8, -2.2F))));

    private ModItems() {}

    private static SwordItem sword(Tier tier, int damage, float speed, Rarity rarity) {
        return new SwordItem(tier, new Item.Properties().rarity(rarity)
                .attributes(SwordItem.createAttributes(tier, damage, speed)));
    }

    public static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.COMBAT) return;
        event.accept(MANA_CRYSTAL.get());
        event.accept(HUNTER_DAGGER.get());
        event.accept(NIGHT_FANG.get());
        event.accept(MONARCH_BLADE.get());
    }
}
