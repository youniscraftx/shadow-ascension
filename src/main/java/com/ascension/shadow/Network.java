package com.ascension.shadow;

import com.ascension.shadow.client.ClientHunter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class Network {
    private Network() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(SyncPayload.TYPE, SyncPayload.CODEC,
                (payload, context) -> ClientHunter.data = payload.data());
        registrar.playToClient(CombatPayload.TYPE, CombatPayload.CODEC,
                (payload, context) -> ClientHunter.combat = payload);
        registrar.playToClient(PopupPayload.TYPE, PopupPayload.CODEC,
                (payload, context) -> ClientHunter.popup(payload));
        registrar.playToServer(SkillPayload.TYPE, SkillPayload.CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            Skill[] skills = Skill.values();
            if (payload.skill() >= 0 && payload.skill() < skills.length) Skills.use(player, skills[payload.skill()]);
        });
        registrar.playToServer(BuyPayload.TYPE, BuyPayload.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) Shop.buy(player, payload.offer());
        });
        registrar.playToServer(SpendPayload.TYPE, SpendPayload.CODEC, (payload, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            Stat[] stats = Stat.values();
            // Never trust values sent by a client.
            if (payload.stat() < 0 || payload.stat() >= stats.length || payload.amount() <= 0) return;
            Hunters.set(player, Hunters.get(player).spend(stats[payload.stat()], payload.amount()));
        });
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ShadowAscension.MOD_ID, path);
    }

    public record SyncPayload(HunterData data) implements CustomPacketPayload {
        public static final Type<SyncPayload> TYPE = new Type<>(id("sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.fromCodec(HunterData.CODEC), SyncPayload::data,
                SyncPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SpendPayload(int stat, int amount) implements CustomPacketPayload {
        public static final Type<SpendPayload> TYPE = new Type<>(id("spend"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SpendPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SpendPayload::stat,
                ByteBufCodecs.VAR_INT, SpendPayload::amount,
                SpendPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SkillPayload(int skill) implements CustomPacketPayload {
        public static final Type<SkillPayload> TYPE = new Type<>(id("skill"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SkillPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SkillPayload::skill,
                SkillPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record CombatPayload(int mana, int maxMana, int dash, int slash, int burst, int arise, int quest)
            implements CustomPacketPayload {
        public static final Type<CombatPayload> TYPE = new Type<>(id("combat"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CombatPayload> CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.mana());
                    buf.writeVarInt(p.maxMana());
                    buf.writeVarInt(p.dash());
                    buf.writeVarInt(p.slash());
                    buf.writeVarInt(p.burst());
                    buf.writeVarInt(p.arise());
                    buf.writeVarInt(p.quest());
                },
                buf -> new CombatPayload(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                        buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record PopupPayload(Component title, Component text) implements CustomPacketPayload {
        public static final Type<PopupPayload> TYPE = new Type<>(id("popup"));
        public static final StreamCodec<RegistryFriendlyByteBuf, PopupPayload> CODEC = StreamCodec.composite(
                ComponentSerialization.STREAM_CODEC, PopupPayload::title,
                ComponentSerialization.STREAM_CODEC, PopupPayload::text,
                PopupPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record BuyPayload(int offer) implements CustomPacketPayload {
        public static final Type<BuyPayload> TYPE = new Type<>(id("buy"));
        public static final StreamCodec<RegistryFriendlyByteBuf, BuyPayload> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, BuyPayload::offer,
                BuyPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
