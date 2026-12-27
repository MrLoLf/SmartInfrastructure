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

public class CombatDroneEntityRenderer extends EntityRenderer<CombatDroneEntity, DroneRenderState> {
    private final DroneModel model;
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(SmartInfrastructure.MOD_ID, "textures/entity/combat_drone.png");

    public CombatDroneEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new DroneModel(true);
    }

    @Override
    public DroneRenderState createRenderState() {
        return new DroneRenderState();
    }

    @Override
    public void extractRenderState(CombatDroneEntity entity, DroneRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.rotorPhase = entity.tickCount + partialTicks;
        state.yaw = -entity.getYRot();
    }

    @Override
    public void render(DroneRenderState state, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        model.setupAnim(state);
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F + (float) Math.sin(state.rotorPhase * 0.35) * 0.08, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) (Math.sin(state.rotorPhase * 0.35) * 4.0)));
        poseStack.mulPose(Axis.XP.rotationDegrees((float) (Math.sin(state.rotorPhase * 0.35 + 1.2) * 2.0)));
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutout(TEXTURE));
        model.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(state, poseStack, buffer, packedLight);
    }
}
