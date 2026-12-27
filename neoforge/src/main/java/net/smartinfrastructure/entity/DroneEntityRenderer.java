package net.smartinfrastructure.entity;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.smartinfrastructure.SmartInfrastructure;

public class DroneEntityRenderer extends EntityRenderer<MiningDroneEntity> {
    private final DroneModel model;

    public DroneEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new DroneModel(RenderType::entityCutout, false);
    }

    @Override
    public void render(MiningDroneEntity entity, float yaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        model.animateRotors(entity.tickCount + partialTicks);
        poseStack.pushPose();
        float phase = entity.tickCount + partialTicks;
        poseStack.translate(0.0F, 1.0F + (float) Math.sin(phase * 0.35) * 0.08, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) (Math.sin(phase * 0.35) * 4.0)));
        poseStack.mulPose(Axis.XP.rotationDegrees((float) (Math.sin(phase * 0.35 + 1.2) * 2.0)));
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutout(getTextureLocation(entity)));
        model.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(MiningDroneEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(SmartInfrastructure.MOD_ID, "textures/entity/drone.png");
    }
}
