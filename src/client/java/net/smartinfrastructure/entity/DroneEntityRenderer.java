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

public class DroneEntityRenderer extends EntityRenderer<MiningDroneEntity> {
    private final ModelPart model;
    private final List<ModelPart> rotors;

    public DroneEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData body = root.addChild("body",
                ModelPartBuilder.create().cuboid(-3.0f, -2.0f, -3.0f, 6.0f, 4.0f, 6.0f), ModelTransform.NONE);
        addDroneHardware(root, body, false);
        this.model = TexturedModelData.of(data, 64, 64).createModel();
        this.rotors = collectRotors(this.model);
    }

    static void addDroneHardware(ModelPartData root, ModelPartData body, boolean combat) {
        // Sensor dome (canopy) on top-front, front camera, cargo under body.
        body.addChild("canopy", ModelPartBuilder.create()
                .cuboid(-2.0f, 2.0f, -3.0f, 4.0f, 2.0f, 3.0f), ModelTransform.NONE);
        body.addChild("camera", ModelPartBuilder.create()
                .cuboid(-1.0f, -1.0f, -4.0f, 2.0f, 2.0f, 1.0f), ModelTransform.NONE);
        body.addChild("cargo", ModelPartBuilder.create()
                .cuboid(-2.0f, -3.0f, -1.0f, 4.0f, 1.0f, 3.0f), ModelTransform.NONE);
        // Landing gear.
        body.addChild("gear_l", ModelPartBuilder.create()
                .cuboid(-2.0f, -4.0f, -2.0f, 1.0f, 2.0f, 1.0f), ModelTransform.NONE);
        body.addChild("gear_r", ModelPartBuilder.create()
                .cuboid(2.0f, -4.0f, 2.0f, 1.0f, 2.0f, 1.0f), ModelTransform.NONE);
        // Rear antenna.
        body.addChild("antenna", ModelPartBuilder.create()
                .cuboid(-0.5f, 2.0f, 2.0f, 1.0f, 3.0f, 1.0f), ModelTransform.NONE);
        int[][] corners = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        String[] names = {"nw", "ne", "sw", "se"};
        for (int i = 0; i < corners.length; i++) {
            int dx = corners[i][0], dz = corners[i][1];
            ModelPartData arm = root.addChild("arm_" + names[i], ModelPartBuilder.create()
                    .cuboid(dx - 1.0f, -1.0f, dz - 1.0f, 2.0f, 1.0f, 2.0f), ModelTransform.NONE);
            arm.addChild("motor_" + names[i], ModelPartBuilder.create()
                    .cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 2.0f, 2.0f), ModelTransform.NONE);
            ModelPartData rotor = arm.addChild("rotor_" + names[i], ModelPartBuilder.create()
                    .cuboid(-1.0f, 2.0f, -1.0f, 2.0f, 1.0f, 2.0f), ModelTransform.NONE);
            rotor.addChild("blade_x_" + names[i], ModelPartBuilder.create()
                    .cuboid(-3.0f, 3.0f, -0.5f, 6.0f, 0.5f, 1.0f), ModelTransform.NONE);
            rotor.addChild("blade_z_" + names[i], ModelPartBuilder.create()
                    .cuboid(-0.5f, 3.0f, -3.0f, 1.0f, 0.5f, 6.0f), ModelTransform.NONE);
            if (combat) {
                arm.addChild("missile_" + names[i], ModelPartBuilder.create()
                        .cuboid(-0.5f, -2.0f, -0.5f, 1.0f, 2.0f, 1.0f), ModelTransform.NONE);
            }
        }
        if (combat) {
            body.addChild("gun", ModelPartBuilder.create()
                    .cuboid(-1.0f, -3.0f, 1.0f, 2.0f, 2.0f, 4.0f), ModelTransform.NONE);
            body.addChild("radar", ModelPartBuilder.create()
                    .cuboid(-2.0f, 2.0f, 0.0f, 4.0f, 1.0f, 3.0f), ModelTransform.NONE);
        }
    }

    static List<ModelPart> collectRotors(ModelPart root) {
        return List.of(
                root.getChild("arm_nw").getChild("rotor_nw"),
                root.getChild("arm_ne").getChild("rotor_ne"),
                root.getChild("arm_sw").getChild("rotor_sw"),
                root.getChild("arm_se").getChild("rotor_se"));
    }

    @Override
    public void render(MiningDroneEntity entity, float yaw, float tickDelta, MatrixStack matrices,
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
                RenderLayer.getEntitySolid(Identifier.of("smartinfrastructure", "textures/entity/drone.png")));
        model.render(matrices, vc, light, 0);
        matrices.pop();
    }

    @Override
    public Identifier getTexture(MiningDroneEntity entity) {
        return Identifier.of("smartinfrastructure", "textures/entity/drone.png");
    }
}
