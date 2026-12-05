package com.ascension.shadow.client;

import com.ascension.shadow.ShadowAscension;
import com.ascension.shadow.ShadowSoldier;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class ShadowSoldierRenderer extends HumanoidMobRenderer<ShadowSoldier, HumanoidModel<ShadowSoldier>> {
    private static final ResourceLocation BODY = ResourceLocation.fromNamespaceAndPath(
            ShadowAscension.MOD_ID, "textures/entity/shadow_soldier.png");
    private static final RenderType EYES = RenderType.eyes(ResourceLocation.fromNamespaceAndPath(
            ShadowAscension.MOD_ID, "textures/entity/shadow_soldier_eyes.png"));

    public ShadowSoldierRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        addLayer(new EyesLayer<ShadowSoldier, HumanoidModel<ShadowSoldier>>(this) {
            @Override
            public RenderType renderType() {
                return EYES;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(ShadowSoldier entity) {
        return BODY;
    }
}
