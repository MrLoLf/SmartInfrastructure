package net.smartinfrastructure.entity;

import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class DroneRenderState extends EntityRenderState {
    /** Rotor animation phase (entity tickCount + partialTicks). */
    public float rotorPhase;
    /** Body yaw in degrees. */
    public float yaw;
}
