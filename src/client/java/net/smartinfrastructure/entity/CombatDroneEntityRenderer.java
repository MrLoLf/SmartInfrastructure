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
        // Arms + rotors (same layout as mining drone)
        int[][] corners = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        String[] names = {"nw", "ne", "sw", "se"};
        for (int i = 0; i < corners.length; i++) {
            int dx = corners[i][0], dz = corners[i][1];
            ModelPartData arm = root.addChild("arm_" + names[i],
                    ModelPartBuilder.create().cuboid(dx - 1.0f, -1.0f, dz - 1.0f, 2.0f, 1.0f, 2.0f), ModelTransform.NONE);
            arm.addChild("rotor_" + names[i],
                    ModelPartBuilder.create().cuboid(-1.5f, 1.0f, -1.5f, 3.0f, 1.0f, 3.0f), ModelTransform.NONE);
        }
        body.addChild("gun",
                ModelPartBuilder.create().cuboid(-1.0f, -3.0f, 1.0f, 2.0f, 2.0f, 4.0f), ModelTransform.NONE);
        this.model = TexturedModelData.of(data, 64, 64).createModel();
        this.rotors = List.of(
                this.model.getChild("arm_nw").getChild("rotor_nw"),
                this.model.getChild("arm_ne").getChild("rotor_ne"),
                this.model.getChild("arm_sw").getChild("rotor_sw"),
                this.model.getChild("arm_se").getChild("rotor_se"));
    }

    @Override
    public void render(CombatDroneEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        for (ModelPart rotor : rotors) {
            rotor.yaw = (entity.age + 1.0f) * 0.8f;
        }
        matrices.push();
        matrices.translate(0.0, 0.5, 0.0);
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
