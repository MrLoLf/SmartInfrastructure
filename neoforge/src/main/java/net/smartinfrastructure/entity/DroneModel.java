package net.smartinfrastructure.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

/** Voxel drone: central body, four arms with spinning rotors; combat variant adds a gun. */
public class DroneModel extends Model {
    private final ModelPart root;
    private final ModelPart[] rotors;

    public DroneModel(Function<ResourceLocation, RenderType> renderType, boolean combat) {
        super(renderType);
        this.root = createBodyModel(combat).bakeRoot();
        this.rotors = new ModelPart[] {
            root.getChild("arm_nw").getChild("rotor_nw"),
            root.getChild("arm_ne").getChild("rotor_ne"),
            root.getChild("arm_sw").getChild("rotor_sw"),
            root.getChild("arm_se").getChild("rotor_se"),
        };
    }

    public void animateRotors(float angle) {
        for (ModelPart rotor : rotors) {
            rotor.yRot = angle;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int overlay, int extra) {
        root.render(poseStack, buffer, packedLight, overlay, extra);
    }

    private static LayerDefinition createBodyModel(boolean combat) {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body",
            CubeListBuilder.create().addBox("body", -3, -2, -3, 6, 4, 6, new CubeDeformation(0), 0, 0),
            PartPose.ZERO);
        if (combat) {
            root.addOrReplaceChild("gun",
                CubeListBuilder.create().addBox("gun", -1, -3, 1, 2, 2, 4, new CubeDeformation(0), 0, 0),
                PartPose.ZERO);
        }
        int[][] corners = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        String[] names = {"nw", "ne", "sw", "se"};
        for (int i = 0; i < corners.length; i++) {
            int dx = corners[i][0], dz = corners[i][1];
            var arm = root.addOrReplaceChild("arm_" + names[i],
                CubeListBuilder.create().addBox("arm", dx - 1, -1, dz - 1, 2, 1, 2, new CubeDeformation(0), 0, 0),
                PartPose.ZERO);
            arm.addOrReplaceChild("rotor_" + names[i],
                CubeListBuilder.create().addBox("rotor", -1.5f, 1, -1.5f, 3, 1, 3, new CubeDeformation(0), 0, 0),
                PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 16, 16);
    }
}
