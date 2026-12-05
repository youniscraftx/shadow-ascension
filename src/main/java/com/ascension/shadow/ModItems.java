package com.ascension.shadow;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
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

    public static final DeferredItem<SwordItem> MOONLIT_KATANA =
            ITEMS.register("moonlit_katana", () -> sword(Tiers.DIAMOND, 3, -1.4F, Rarity.RARE));
    public static final DeferredItem<SwordItem> FROST_EDGE =
            ITEMS.register("frost_edge", () -> sword(Tiers.DIAMOND, 4, -2.2F, Rarity.RARE));
    public static final DeferredItem<SwordItem> EMBER_GREATSWORD =
            ITEMS.register("ember_greatsword", () -> sword(Tiers.NETHERITE, 7, -2.8F, Rarity.EPIC));
    public static final DeferredItem<SwordItem> TITAN_HAMMER =
            ITEMS.register("titan_hammer", () -> sword(Tiers.NETHERITE, 11, -3.3F, Rarity.EPIC));

    private ModItems() {}

    private static SwordItem sword(Tier tier, int damage, float speed, Rarity rarity) {
        return new SwordItem(tier, new Item.Properties().rarity(rarity)
                .attributes(SwordItem.createAttributes(tier, damage, speed)));
    }
}
