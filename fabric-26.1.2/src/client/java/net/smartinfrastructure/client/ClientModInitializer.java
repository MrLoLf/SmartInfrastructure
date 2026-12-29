package net.smartinfrastructure.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.packet.CustomPacketPayload;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.entity.CombatDroneEntityRenderer;
import net.smartinfrastructure.entity.DroneEntityRenderer;
import net.smartinfrastructure.network.Payloads;

/** Client-only packet handlers: open GUI screens. Registered only on the client. */
public class ClientModInitializer implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        net.smartinfrastructure.UpdateChecker.check();
        // Payload types are registered on the server; the client must register them too.
        PayloadTypeRegistry.clientboundPlay().register(OpenPlcGuiPayloadType(), Payloads.OpenPlcGuiPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenTabletGuiPayloadType(), Payloads.OpenTabletGuiPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenEnergyGuiPayloadType(), Payloads.OpenEnergyGuiPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PlcUpdatePayloadType(), Payloads.PlcUpdatePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ToggleDevicePayloadType(), Payloads.ToggleDevicePayload.CODEC);

        EntityRendererRegistry.register(SmartInfrastructure.MINING_DRONE, DroneEntityRenderer::new);
        EntityRendererRegistry.register(SmartInfrastructure.COMBAT_DRONE, CombatDroneEntityRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(OpenPlcGuiPayloadType(), (payload, context) -> {
            context.client().execute(() -> context.client().gui.setScreen(new PlcScreen(payload.pos(), payload.nodes())));
        });
        ClientPlayNetworking.registerGlobalReceiver(OpenTabletGuiPayloadType(), (payload, context) -> {
            context.client().execute(() -> context.client().gui.setScreen(new TabletScreen()));
        });
        ClientPlayNetworking.registerGlobalReceiver(OpenEnergyGuiPayloadType(), (payload, context) -> {
            context.client().execute(() -> context.client().gui.setScreen(new EnergyDisplayScreen(payload.energy(), payload.capacity())));
        });
    }

    private static CustomPacketPayload.Type<Payloads.OpenPlcGuiPayload> OpenPlcGuiPayloadType() {
        return Payloads.OpenPlcGuiPayload.TYPE;
    }

    private static CustomPacketPayload.Type<Payloads.OpenTabletGuiPayload> OpenTabletGuiPayloadType() {
        return Payloads.OpenTabletGuiPayload.TYPE;
    }

    private static CustomPacketPayload.Type<Payloads.OpenEnergyGuiPayload> OpenEnergyGuiPayloadType() {
        return Payloads.OpenEnergyGuiPayload.TYPE;
    }

    private static CustomPacketPayload.Type<Payloads.PlcUpdatePayload> PlcUpdatePayloadType() {
        return Payloads.PlcUpdatePayload.TYPE;
    }

    private static CustomPacketPayload.Type<Payloads.ToggleDevicePayload> ToggleDevicePayloadType() {
        return Payloads.ToggleDevicePayload.TYPE;
    }
}
