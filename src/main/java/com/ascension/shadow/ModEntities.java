package com.ascension.shadow;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ShadowAscension.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ShadowSoldier>> SHADOW_SOLDIER =
            ENTITIES.register("shadow_soldier", () -> EntityType.Builder
                    .<ShadowSoldier>of(ShadowSoldier::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build("shadow_soldier"));

    private ModEntities() {}

    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(SHADOW_SOLDIER.get(), ShadowSoldier.createAttributes().build());
    }
}
