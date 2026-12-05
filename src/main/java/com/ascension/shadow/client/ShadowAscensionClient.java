package com.ascension.shadow.client;

import com.ascension.shadow.HunterData;
import com.ascension.shadow.ModEntities;
import com.ascension.shadow.Network;
import com.ascension.shadow.ShadowAscension;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@Mod(value = ShadowAscension.MOD_ID, dist = Dist.CLIENT)
public class ShadowAscensionClient {
    public static final KeyMapping OPEN_STATUS = new KeyMapping(
            "key.shadowascension.status", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K,
            "key.categories.shadowascension");

    /** Same order as the Skill enum: dash, slash, burst, arise. */
    public static final KeyMapping[] SKILL_KEYS = {
            skillKey("dash", GLFW.GLFW_KEY_R),
            skillKey("slash", GLFW.GLFW_KEY_G),
            skillKey("burst", GLFW.GLFW_KEY_V),
            skillKey("arise", GLFW.GLFW_KEY_Z)
    };

    private static KeyMapping skillKey(String name, int key) {
        return new KeyMapping("key.shadowascension." + name, InputConstants.Type.KEYSYM, key,
                "key.categories.shadowascension");
    }

    public ShadowAscensionClient(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerEntityRenderer(ModEntities.SHADOW_SOLDIER.get(), ShadowSoldierRenderer::new));
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            for (KeyMapping key : SKILL_KEYS) event.register(key);
        });
        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(OPEN_STATUS));
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(ShadowAscension.MOD_ID, "hud"), HunterHud::render));

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            Minecraft mc = Minecraft.getInstance();
            for (int i = 0; i < SKILL_KEYS.length; i++) {
                while (SKILL_KEYS[i].consumeClick()) {
                    if (mc.player != null && mc.screen == null) {
                        PacketDistributor.sendToServer(new Network.SkillPayload(i));
                    }
                }
            }
            while (OPEN_STATUS.consumeClick()) {
                if (mc.player != null && mc.screen == null) mc.setScreen(new StatusScreen());
            }
        });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            ClientHunter.data = HunterData.DEFAULT;
            SystemPopup.clear();
        });
    }
}
