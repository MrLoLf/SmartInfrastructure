package net.smartinfrastructure.entity;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

import java.util.List;

public class CombatDroneEntityRenderer extends EntityRenderer<CombatDroneEntity> {
    private final ModelPart model;
    private final List<ModelPart> rotors;

    public CombatDroneEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData body = root.addChild("body",
                ModelPartBuilder.create().cuboid(-3.0f, -2.0f, -3.0f, 6.0f, 4.0f, 6.0f), ModelTransform.NONE);
        DroneEntityRenderer.addDroneHardware(root, body, true);
        this.model = TexturedModelData.of(data, 64, 64).createModel();
        this.rotors = DroneEntityRenderer.collectRotors(this.model);
    }

    @Override
    public void render(CombatDroneEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        float phase = entity.age + tickDelta;
        float[] spinDir = {1.0f, -1.0f, -1.0f, 1.0f};
        for (int i = 0; i < rotors.size(); i++) {
            rotors.get(i).yaw = spinDir[i] * phase * 1.6f;
        }
        matrices.push();
        matrices.translate(0.0, 0.5 + Math.sin(phase * 0.35) * 0.08, 0.0);
        matrices.multiply(RotationAxis.NEGATIVE_Z.rotationDegrees((float) (Math.sin(phase * 0.35) * 4.0)));
        matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees((float) (Math.sin(phase * 0.35 + 1.2) * 2.0)));
        VertexConsumer vc = vertexConsumers.getBuffer(
                RenderLayer.getEntitySolid(Identifier.of("smartinfrastructure", "textures/entity/combat_drone.png")));
        model.render(matrices, vc, light, 0);
        matrices.pop();
    }

    @Override
    public Identifier getTexture(CombatDroneEntity entity) {
        return Identifier.of("smartinfrastructure", "textures/entity/combat_drone.png");
    }
}
