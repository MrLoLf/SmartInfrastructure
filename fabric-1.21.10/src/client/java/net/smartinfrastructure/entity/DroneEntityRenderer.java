package net.smartinfrastructure.entity;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.ModelPartBuilder;
import net.minecraft.client.render.model.ModelTransformationMode;
import net.minecraft.client.render.model.TexturedModelData;
import net.minecraft.client.render.model.json.ModelPartData;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MatrixStack;

import java.util.List;

public class DroneEntityRenderer extends EntityRenderer<MiningDroneEntity> {
    private final ModelPart model;
    private final List<ModelPart> rotors;

    public DroneEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        TexturedModelData data = TexturedModelData.create();
        ModelPartData root = data.root();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create()
        .cuboid(-3.0f, -2.0f, -3.0f, 6.0f, 4.0f, 6.0f, TexturedModelData.getDefaultUvTransform()));
body.addChild("canopy", ModelPartBuilder.create()
        .cuboid(-2.0f, 2.0f, -3.0f, 4.0f, 2.0f, 3.0f, TexturedModelData.getDefaultUvTransform()));
body.addChild("camera", ModelPartBuilder.create()
        .cuboid(-1.0f, -1.0f, -4.0f, 2.0f, 2.0f, 1.0f, TexturedModelData.getDefaultUvTransform()));
body.addChild("cargo", ModelPartBuilder.create()
        .cuboid(-2.0f, -3.0f, -1.0f, 4.0f, 1.0f, 3.0f, TexturedModelData.getDefaultUvTransform()));
body.addChild("gear_l", ModelPartBuilder.create()
        .cuboid(-2.0f, -4.0f, -2.0f, 1.0f, 2.0f, 1.0f, TexturedModelData.getDefaultUvTransform()));
body.addChild("gear_r", ModelPartBuilder.create()
        .cuboid(2.0f, -4.0f, 2.0f, 1.0f, 2.0f, 1.0f, TexturedModelData.getDefaultUvTransform()));
body.addChild("antenna", ModelPartBuilder.create()
        .cuboid(-0.5f, 2.0f, 2.0f, 1.0f, 3.0f, 1.0f, TexturedModelData.getDefaultUvTransform()));
int[][] corners = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
String[] names = {"nw", "ne", "sw", "se"};
for (int i = 0; i < corners.length; i++) {
    int dx = corners[i][0], dz = corners[i][1];
    ModelPartData arm = root.addChild("arm_" + names[i], ModelPartBuilder.create()
            .cuboid(dx - 1.0f, -1.0f, dz - 1.0f, 2.0f, 1.0f, 2.0f, TexturedModelData.getDefaultUvTransform()));
    arm.addChild("motor_" + names[i], ModelPartBuilder.create()
            .cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 2.0f, 2.0f, TexturedModelData.getDefaultUvTransform()));
    ModelPartData rotor = arm.addChild("rotor_" + names[i], ModelPartBuilder.create()
            .cuboid(-1.0f, 2.0f, -1.0f, 2.0f, 1.0f, 2.0f, TexturedModelData.getDefaultUvTransform()));
    rotor.addChild("blade_x_" + names[i], ModelPartBuilder.create()
            .cuboid(-3.0f, 3.0f, -0.5f, 6.0f, 0.5f, 1.0f, TexturedModelData.getDefaultUvTransform()));
    rotor.addChild("blade_z_" + names[i], ModelPartBuilder.create()
            .cuboid(-0.5f, 3.0f, -3.0f, 1.0f, 0.5f, 6.0f, TexturedModelData.getDefaultUvTransform()));
}
this.model = new ModelPart(data, context);
        this.rotors = collectRotors(this.model);
    }

    private static void addDroneHardware(ModelPartData root, ModelPartData body, boolean combat) {
        int[][] corners = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        String[] names = {"nw", "ne", "sw", "se"};
        for (int i = 0; i < corners.length; i++) {
            int dx = corners[i][0], dz = corners[i][1];
            ModelPartData arm = root.addChild("arm_" + names[i], ModelPartBuilder.create()
                    .cuboid(dx - 1.0f, -1.0f, dz - 1.0f, 2.0f, 1.0f, 2.0f, TexturedModelData.getDefaultUvTransform()));
            arm.addChild("rotor_" + names[i], ModelPartBuilder.create()
                    .cuboid(-1.5f, 1.0f, -1.5f, 3.0f, 1.0f, 3.0f, TexturedModelData.getDefaultUvTransform()));
        }
        if (combat) {
            body.addChild("gun", ModelPartBuilder.create()
                    .cuboid(-1.0f, -3.0f, 1.0f, 2.0f, 2.0f, 4.0f, TexturedModelData.getDefaultUvTransform()));
        }
    }

    private static List<ModelPart> collectRotors(ModelPart root) {
        return List.of(
            root.getChild("arm_nw").getChild("rotor_nw"),
            root.getChild("arm_ne").getChild("rotor_ne"),
            root.getChild("arm_sw").getChild("rotor_sw"),
            root.getChild("arm_se").getChild("rotor_se"));
    }

    @Override
    public void render(MiningDroneEntity entity, float yaw, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        float phase = entity.age + 1.0f;
        float[] spinDir = {1.0f, -1.0f, -1.0f, 1.0f};
        for (int i = 0; i < rotors.size(); i++) {
            rotors.get(i).yaw = spinDir[i] * phase * 1.6f;
        }
        matrices.push();
        matrices.translate(0.0, 0.5 + (float) Math.sin(phase * 0.35) * 0.08, 0.0);
        matrices.multiply(net.minecraft.util.math.RotationAxis.Z_NEGATIVE.rotationDegrees((float) (Math.sin(phase * 0.35) * 4.0)));
        matrices.multiply(net.minecraft.util.math.RotationAxis.X_NEGATIVE.rotationDegrees((float) (Math.sin(phase * 0.35 + 1.2) * 2.0)));
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntitySolid(Identifier.of("smartinfrastructure", "textures/entity/drone.png")));
        model.render(matrices, vc, light, ModelTransformationMode.GUI);
        matrices.pop();
    }

    @Override
    public Identifier getTexture(MiningDroneEntity entity) {
        return Identifier.of("smartinfrastructure", "textures/entity/drone.png");
    }
}
