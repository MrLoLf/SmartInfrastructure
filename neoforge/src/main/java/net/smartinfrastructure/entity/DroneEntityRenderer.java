package net.smartinfrastructure.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.smartinfrastructure.SmartInfrastructure;

/** Placeholder renderer (drone is functional, visual model planned for a later release). */
public class DroneEntityRenderer extends EntityRenderer<MiningDroneEntity> {
    public DroneEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(MiningDroneEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        // Visual model planned for a later release.
    }

    @Override
    public ResourceLocation getTextureLocation(MiningDroneEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(SmartInfrastructure.MOD_ID, "textures/entity/drone.png");
    }
}
