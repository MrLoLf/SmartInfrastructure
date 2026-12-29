package net.smartinfrastructure.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.packet.CustomPayload;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.entity.DroneEntityRenderer;
import net.smartinfrastructure.network.Payloads;

public class ClientModInitializer implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        net.smartinfrastructure.UpdateChecker.check();
        // Server registers payload types too; client must register them as well for receiving.
        PayloadTypeRegistry.playS2C().register(new CustomPayload.Type<>(Payloads.OpenPlcGuiPayload.ID, Payloads.OpenPlcGuiPayload.CODEC), Payloads.OpenPlcGuiPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(new CustomPayload.Type<>(Payloads.OpenTabletGuiPayload.ID, Payloads.OpenTabletGuiPayload.CODEC), Payloads.OpenTabletGuiPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(new CustomPayload.Type<>(Payloads.OpenEnergyGuiPayload.ID, Payloads.OpenEnergyGuiPayload.CODEC), Payloads.OpenEnergyGuiPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(new CustomPayload.Type<>(Payloads.PlcUpdatePayload.ID, Payloads.PlcUpdatePayload.CODEC), Payloads.PlcUpdatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(new CustomPayload.Type<>(Payloads.ToggleDevicePayload.ID, Payloads.ToggleDevicePayload.CODEC), Payloads.ToggleDevicePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(new CustomPayload.Type<>(Payloads.OpenPlcGuiPayload.ID, Payloads.OpenPlcGuiPayload.CODEC), Payloads.OpenPlcGuiPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(new CustomPayload.Type<>(Payloads.PlcUpdatePayload.ID, Payloads.PlcUpdatePayload.CODEC), Payloads.PlcUpdatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(new CustomPayload.Type<>(Payloads.OpenTabletGuiPayload.ID, Payloads.OpenTabletGuiPayload.CODEC), Payloads.OpenTabletGuiPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(new CustomPayload.Type<>(Payloads.ToggleDevicePayload.ID, Payloads.ToggleDevicePayload.CODEC), Payloads.ToggleDevicePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(new CustomPayload.Type<>(Payloads.OpenEnergyGuiPayload.ID, Payloads.OpenEnergyGuiPayload.CODEC), Payloads.OpenEnergyGuiPayload.CODEC);

        EntityRendererRegistry.register(SmartInfrastructure.MINING_DRONE, DroneEntityRenderer::new);
        EntityRendererRegistry.register(SmartInfrastructure.COMBAT_DRONE, net.smartinfrastructure.entity.CombatDroneEntityRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(new CustomPayload.Type<>(Payloads.OpenPlcGuiPayload.ID, Payloads.OpenPlcGuiPayload.CODEC),
                (payload, context) -> context.client().execute(
                        () -> context.client().setScreen(new PlcScreen(payload.pos(), payload.nodes()))));

        ClientPlayNetworking.registerGlobalReceiver(new CustomPayload.Type<>(Payloads.OpenTabletGuiPayload.ID, Payloads.OpenTabletGuiPayload.CODEC),
                (payload, context) -> context.client().execute(
                        () -> context.client().setScreen(new TabletScreen())));

        ClientPlayNetworking.registerGlobalReceiver(new CustomPayload.Type<>(Payloads.OpenEnergyGuiPayload.ID, Payloads.OpenEnergyGuiPayload.CODEC),
                (payload, context) -> context.client().execute(
                        () -> context.client().setScreen(new EnergyDisplayScreen(payload.energy(), payload.capacity()))));
    }
}
