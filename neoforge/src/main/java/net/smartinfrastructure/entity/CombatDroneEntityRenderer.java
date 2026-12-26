package net.smartinfrastructure.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.smartinfrastructure.SmartInfrastructure;

public class CombatDroneEntityRenderer extends EntityRenderer<CombatDroneEntity> {
    public CombatDroneEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(CombatDroneEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    }

    @Override
    public ResourceLocation getTextureLocation(CombatDroneEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(SmartInfrastructure.MOD_ID, "textures/entity/combat_drone.png");
    }
}
