package net.smartinfrastructure.entity;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.CameraRenderState;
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
    public void submit(DroneRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        model.setupAnim(state);
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yaw));
        submitNodeCollector.submitModel(model, state, poseStack,
            model.renderType(TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor, null);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}
