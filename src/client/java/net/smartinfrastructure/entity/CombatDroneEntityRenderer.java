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

public class CombatDroneEntityRenderer extends EntityRenderer<CombatDroneEntity> {
    private final ModelPart model;

    public DroneEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        TexturedModelData data = TexturedModelData.create();
        ModelPartData root = data.root();
        root.addChild("body", ModelPartBuilder.create()
                .cuboid(-3.0f, -2.0f, -3.0f, 6.0f, 4.0f, 6.0f, TexturedModelData.getDefaultUvTransform()));
        this.model = new ModelPart(data, context);
    }

    @Override
    public void render(CombatDroneEntity entity, float yaw, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.translate(0.0, 0.5, 0.0);
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntitySolid(Identifier.of("smartinfrastructure", "textures/entity/combat_drone.png")));
        model.render(matrices, vc, light, ModelTransformationMode.GUI);
        matrices.pop();
    }

    @Override
    public Identifier getTexture(CombatDroneEntity entity) {
        return Identifier.of("smartinfrastructure", "textures/entity/combat_drone.png");
    }
}
