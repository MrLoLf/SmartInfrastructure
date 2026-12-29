package net.smartinfrastructure.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.entity.CombatDroneEntityRenderer;
import net.smartinfrastructure.entity.DroneEntityRenderer;
import net.smartinfrastructure.network.Payloads;

public class SmartInfrastructureClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        net.smartinfrastructure.UpdateChecker.check();
        EntityRendererRegistry.register(SmartInfrastructure.MINING_DRONE, DroneEntityRenderer::new);
        EntityRendererRegistry.register(SmartInfrastructure.COMBAT_DRONE, CombatDroneEntityRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenPlcGuiPayload.ID,
                (payload, context) -> context.client().execute(
                        () -> context.client().setScreen(new PlcScreen(payload.pos(), payload.nodes()))));

        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenTabletGuiPayload.ID,
                (payload, context) -> context.client().execute(
                        () -> context.client().setScreen(new TabletScreen())));

        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenEnergyGuiPayload.ID,
                (payload, context) -> context.client().execute(
                        () -> context.client().setScreen(new EnergyDisplayScreen(payload.energy(), payload.capacity()))));
    }
}
