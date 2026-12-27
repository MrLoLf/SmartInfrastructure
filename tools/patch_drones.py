#!/usr/bin/env python3
"""Expand drone models to detailed quadcopters in every version tree.

- Mining/combat: canopy, camera, cargo, landing gear, antenna,
  motor housings, hub + cross-blade rotors (spinning, alternating),
  combat gun / radar / missile pods.
- Renderers: hover bobbing + banking.
"""
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parent.parent

# ---------------------------------------------------------------- Fabric B
def patch_fabric_b(path, combat):
    t = pathlib.Path(path).read_text()
    if "blade_x" in t:
        print("already patched", path)
        return
    # Replace constructor hardware block: from body creation to this.model init.
    start = t.index('ModelPartData body = root.addChild("body"')
    end = t.index('this.model = new ModelPart(data, context);')
    hw = '''ModelPartData body = root.addChild("body", ModelPartBuilder.create()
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
'''
    if combat:
        hw += '''    arm.addChild("missile_" + names[i], ModelPartBuilder.create()
            .cuboid(-0.5f, -2.0f, -0.5f, 1.0f, 2.0f, 1.0f, TexturedModelData.getDefaultUvTransform()));
'''
    hw += '''}
'''
    if combat:
        hw += '''body.addChild("gun", ModelPartBuilder.create()
        .cuboid(-1.0f, -3.0f, 1.0f, 2.0f, 2.0f, 4.0f, TexturedModelData.getDefaultUvTransform()));
body.addChild("radar", ModelPartBuilder.create()
        .cuboid(-2.0f, 2.0f, 0.0f, 4.0f, 1.0f, 3.0f, TexturedModelData.getDefaultUvTransform()));
'''
    t = t[:start] + hw + t[end:]
    # Animated render: alternating rotor spin + hover bobbing + banking.
    old = """        for (ModelPart rotor : rotors) {
            rotor.yaw = (entity.age + 1.0f) * 0.8f;
        }
        matrices.push();
        matrices.translate(0.0, 0.5, 0.0);"""
    new = """        float phase = entity.age + 1.0f;
        float[] spinDir = {1.0f, -1.0f, -1.0f, 1.0f};
        for (int i = 0; i < rotors.size(); i++) {
            rotors.get(i).yaw = spinDir[i] * phase * 1.6f;
        }
        matrices.push();
        matrices.translate(0.0, 0.5 + (float) Math.sin(phase * 0.35) * 0.08, 0.0);
        matrices.multiply(net.minecraft.util.math.RotationAxis.Z_NEGATIVE.rotationDegrees((float) (Math.sin(phase * 0.35) * 4.0)));
        matrices.multiply(net.minecraft.util.math.RotationAxis.X_NEGATIVE.rotationDegrees((float) (Math.sin(phase * 0.35 + 1.2) * 2.0)));"""
    assert old in t, f"render pattern not found in {path}"
    t = t.replace(old, new)
    pathlib.Path(path).write_text(t)
    print("patched", path)

# ---------------------------------------------------------------- Mojang model
def patch_drone_model(path):
    t = pathlib.Path(path).read_text()
    if "blade_x" in t:
        print("already patched", path)
        return
    # Replace createBodyModel method entirely.
    start = t.index("private static LayerDefinition createBodyModel")
    end = t.index("return LayerDefinition.create(mesh, 16, 16);") + len("return LayerDefinition.create(mesh, 16, 16);")
    new = '''private static LayerDefinition createBodyModel(boolean combat) {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("body",
            CubeListBuilder.create().addBox("body", -3, -2, -3, 6, 4, 6, new CubeDeformation(0), 0, 0),
            PartPose.ZERO);
        root.addOrReplaceChild("canopy",
            CubeListBuilder.create().addBox("canopy", -2, 2, -3, 4, 2, 3, new CubeDeformation(0), 0, 0),
            PartPose.ZERO);
        root.addOrReplaceChild("camera",
            CubeListBuilder.create().addBox("camera", -1, -1, -4, 2, 2, 1, new CubeDeformation(0), 0, 0),
            PartPose.ZERO);
        root.addOrReplaceChild("cargo",
            CubeListBuilder.create().addBox("cargo", -2, -3, -1, 4, 1, 3, new CubeDeformation(0), 0, 0),
            PartPose.ZERO);
        root.addOrReplaceChild("gear_l",
            CubeListBuilder.create().addBox("gear_l", -2, -4, -2, 1, 2, 1, new CubeDeformation(0), 0, 0),
            PartPose.ZERO);
        root.addOrReplaceChild("gear_r",
            CubeListBuilder.create().addBox("gear_r", 2, -4, 2, 1, 2, 1, new CubeDeformation(0), 0, 0),
            PartPose.ZERO);
        root.addOrReplaceChild("antenna",
            CubeListBuilder.create().addBox("antenna", -1, 2, 2, 1, 3, 1, new CubeDeformation(0), 0, 0),
            PartPose.ZERO);
        if (combat) {
            root.addOrReplaceChild("gun",
                CubeListBuilder.create().addBox("gun", -1, -3, 1, 2, 2, 4, new CubeDeformation(0), 0, 0),
                PartPose.ZERO);
            root.addOrReplaceChild("radar",
                CubeListBuilder.create().addBox("radar", -2, 2, 0, 4, 1, 3, new CubeDeformation(0), 0, 0),
                PartPose.ZERO);
        }
        int[][] corners = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        String[] names = {"nw", "ne", "sw", "se"};
        for (int i = 0; i < corners.length; i++) {
            int dx = corners[i][0], dz = corners[i][1];
            var arm = root.addOrReplaceChild("arm_" + names[i],
                CubeListBuilder.create().addBox("arm", dx - 1, -1, dz - 1, 2, 1, 2, new CubeDeformation(0), 0, 0),
                PartPose.ZERO);
            arm.addOrReplaceChild("motor_" + names[i],
                CubeListBuilder.create().addBox("motor", -1, 0, -1, 2, 2, 2, new CubeDeformation(0), 0, 0),
                PartPose.ZERO);
            var rotor = arm.addOrReplaceChild("rotor_" + names[i],
                CubeListBuilder.create().addBox("rotor", -1, 2, -1, 2, 1, 2, new CubeDeformation(0), 0, 0),
                PartPose.ZERO);
            rotor.addOrReplaceChild("blade_x_" + names[i],
                CubeListBuilder.create().addBox("blade_x", -3, 3, -0.5f, 6, 0.5f, 1, new CubeDeformation(0), 0, 0),
                PartPose.ZERO);
            rotor.addOrReplaceChild("blade_z_" + names[i],
                CubeListBuilder.create().addBox("blade_z", -0.5f, 3, -3, 1, 0.5f, 6, new CubeDeformation(0), 0, 0),
                PartPose.ZERO);
            if (combat) {
                arm.addOrReplaceChild("missile_" + names[i],
                    CubeListBuilder.create().addBox("missile", -0.5f, -2, -0.5f, 1, 2, 1, new CubeDeformation(0), 0, 0),
                    PartPose.ZERO);
            }
        }
        return LayerDefinition.create(mesh, 64, 32);
    }'''
    t = t[:start] + new + t[end:]
    # Alternating rotor spin.
    if "public void animateRotors" in t:
        old = """    public void animateRotors(float angle) {
        for (ModelPart rotor : rotors) {
            rotor.yRot = angle;
        }
    }"""
        new_anim = """    public void animateRotors(float phase) {
        float[] spinDir = {1.0f, -1.0f, -1.0f, 1.0f};
        for (int i = 0; i < rotors.length; i++) {
            rotors[i].yRot = spinDir[i] * phase * 1.6f;
        }
    }"""
        assert old in t, f"animateRotors pattern not found in {path}"
        t = t.replace(old, new_anim)
    elif "setupAnim" in t:
        old = """    public void setupAnim(DroneRenderState state) {
        float angle = state.rotorPhase * 0.8f;
        for (ModelPart rotor : rotors) {
            rotor.yRot = angle;
        }
    }"""
        new_anim = """    public void setupAnim(DroneRenderState state) {
        float[] spinDir = {1.0f, -1.0f, -1.0f, 1.0f};
        for (int i = 0; i < rotors.length; i++) {
            rotors[i].yRot = spinDir[i] * state.rotorPhase * 1.6f;
        }
    }"""
        assert old in t, f"setupAnim pattern not found in {path}"
        t = t.replace(old, new_anim)
    pathlib.Path(path).write_text(t)
    print("patched", path)

# ---------------------------------------------------------------- Mojang renderers
def patch_neoforge_state_renderer(path):
    t = pathlib.Path(path).read_text()
    if "sin(state.rotorPhase * 0.35)" in t:
        print("already patched", path)
        return
    old = """        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yaw));"""
    new = """        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F + (float) Math.sin(state.rotorPhase * 0.35) * 0.08, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) (Math.sin(state.rotorPhase * 0.35) * 4.0)));
        poseStack.mulPose(Axis.XP.rotationDegrees((float) (Math.sin(state.rotorPhase * 0.35 + 1.2) * 2.0)));"""
    assert old in t, f"neoforge state render pattern not found in {path}"
    pathlib.Path(path).write_text(t.replace(old, new))
    print("patched", path)

def patch_neoforge_renderer(path):
    t = pathlib.Path(path).read_text()
    if "sin(phase * 0.35)" in t:
        print("already patched", path)
        return
    old = """        model.animateRotors(entity.tickCount + partialTicks);
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));"""
    new = """        model.animateRotors(entity.tickCount + partialTicks);
        poseStack.pushPose();
        float phase = entity.tickCount + partialTicks;
        poseStack.translate(0.0F, 1.0F + (float) Math.sin(phase * 0.35) * 0.08, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) (Math.sin(phase * 0.35) * 4.0)));
        poseStack.mulPose(Axis.XP.rotationDegrees((float) (Math.sin(phase * 0.35 + 1.2) * 2.0)));"""
    assert old in t, f"neoforge render pattern not found in {path}"
    pathlib.Path(path).write_text(t.replace(old, new))
    print("patched", path)

def patch_26_renderer(path):
    t = pathlib.Path(path).read_text()
    if "sin(state.rotorPhase * 0.35)" in t:
        print("already patched", path)
        return
    old = """        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F, 0.0F);
        poseStack.rotate(Axis.YP, state.yaw);"""
    new = """        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F + (float) Math.sin(state.rotorPhase * 0.35) * 0.08, 0.0F);
        poseStack.rotate(Axis.YP, state.yaw);
        poseStack.rotate(Axis.ZP, (float) (Math.sin(state.rotorPhase * 0.35) * 4.0));
        poseStack.rotate(Axis.XP, (float) (Math.sin(state.rotorPhase * 0.35 + 1.2) * 2.0));"""
    assert old in t, f"26 renderer pattern not found in {path}"
    pathlib.Path(path).write_text(t.replace(old, new))
    print("patched", path)


def main():
    # Fabric 1.21.4-1.21.11 (TexturedModelData.create API)
    for d in ["fabric-1.21.4", "fabric-1.21.5", "fabric-1.21.8", "fabric-1.21.10", "fabric-1.21.11"]:
        for f, combat in [("DroneEntityRenderer", False), ("CombatDroneEntityRenderer", True)]:
            patch_fabric_b(ROOT / d / "src/client/java/net/smartinfrastructure/entity" / f"{f}.java", combat)
    # Mojang models (NeoForge 21.x + 26.x, Fabric 26.x)
    for d in ["neoforge", "neoforge-21.4", "neoforge-21.5", "neoforge-21.8", "neoforge-21.10",
              "neoforge-21.11", "neoforge-26.1", "neoforge-26.2", "neoforge-26.3", "neoforge26"]:
        patch_drone_model(ROOT / d / "src/main/java/net/smartinfrastructure/entity/DroneModel.java")
    for d in ["fabric-26.1.2", "fabric-26.2", "fabric-26.3", "fabric-26.4.1"]:
        patch_drone_model(ROOT / d / "src/client/java/net/smartinfrastructure/entity/DroneModel.java")
    # NeoForge 21.1 renderers (entity-based render())
    for f in ["DroneEntityRenderer", "CombatDroneEntityRenderer"]:
        patch_neoforge_renderer(ROOT / "neoforge" / f"src/main/java/net/smartinfrastructure/entity/{f}.java")
    # NeoForge 21.4-21.8 renderers (render-state render(), mulPose)
    for d in ["neoforge-21.4", "neoforge-21.5", "neoforge-21.8"]:
        for f in ["DroneEntityRenderer", "CombatDroneEntityRenderer"]:
            patch_neoforge_state_renderer(ROOT / d / f"src/main/java/net/smartinfrastructure/entity/{f}.java")
    # 26.x + 21.10/21.11 renderers (submit())
    for d in ["neoforge-26.1", "neoforge-26.2", "neoforge-26.3", "neoforge26",
              "neoforge-21.10", "neoforge-21.11"]:
        for f in ["DroneEntityRenderer", "CombatDroneEntityRenderer"]:
            patch_26_renderer(ROOT / d / f"src/main/java/net/smartinfrastructure/entity/{f}.java")
    for d in ["fabric-26.1.2", "fabric-26.2", "fabric-26.3", "fabric-26.4.1"]:
        for f in ["DroneEntityRenderer", "CombatDroneEntityRenderer"]:
            patch_26_renderer(ROOT / d / f"src/client/java/net/smartinfrastructure/entity/{f}.java")


if __name__ == "__main__":
    main()
