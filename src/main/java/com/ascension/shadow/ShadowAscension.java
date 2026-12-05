package com.ascension.shadow;

import com.mojang.serialization.Codec;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(ShadowAscension.MOD_ID)
public class ShadowAscension {
    public static final String MOD_ID = "shadowascension";

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<HunterData>> HUNTER =
            ATTACHMENTS.register("hunter", () -> AttachmentType.builder(() -> HunterData.DEFAULT)
                    .serialize(HunterData.CODEC)
                    .copyOnDeath()
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CombatState>> COMBAT =
            ATTACHMENTS.register("combat", () -> AttachmentType.builder(() -> new CombatState()).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> QUEST =
            ATTACHMENTS.register("quest", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT)
                    .copyOnDeath()
                    .build());

    public ShadowAscension(IEventBus modBus) {
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        modBus.addListener(ModEntities::attributes);
        modBus.addListener(ModItems::addToTab);
        NeoForge.EVENT_BUS.addListener(Skills::tick);
        NeoForge.EVENT_BUS.addListener(Monsters::onJoin);
        ATTACHMENTS.register(modBus);
        modBus.addListener(Network::register);

        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, HunterEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(HunterEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(HunterEvents::onLogin);
        NeoForge.EVENT_BUS.addListener(HunterEvents::onRespawn);
        NeoForge.EVENT_BUS.addListener(HunterEvents::onChangeDimension);
        NeoForge.EVENT_BUS.addListener(HunterEvents::onCommands);
    }
}
