package com.ascension.shadow;

import com.ascension.shadow.client.ClientHunter;
import net.minecraft.network.RegistryFriendlyByteBuf;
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
}
