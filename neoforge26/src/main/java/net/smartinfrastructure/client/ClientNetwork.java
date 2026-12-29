package net.smartinfrastructure.client;

import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.smartinfrastructure.network.Payloads;

/** Client-only packet handlers: open GUI screens. Must only be called on the client dist. */
public final class ClientNetwork {
    private ClientNetwork() { }

    public static void registerClient(PayloadRegistrar registrar) {
        net.smartinfrastructure.UpdateChecker.check();
        registrar.playToClient(Payloads.OpenPlcGuiPayload.TYPE, Payloads.OpenPlcGuiPayload.CODEC, (payload, context) -> {
            Minecraft.getInstance().gui.setScreen(new PlcScreen(payload.pos(), payload.nodes()));
        });
        registrar.playToClient(Payloads.OpenTabletGuiPayload.TYPE, Payloads.OpenTabletGuiPayload.CODEC, (payload, context) -> {
            Minecraft.getInstance().gui.setScreen(new TabletScreen());
        });
        registrar.playToClient(Payloads.OpenEnergyGuiPayload.TYPE, Payloads.OpenEnergyGuiPayload.CODEC, (payload, context) -> {
            Minecraft.getInstance().gui.setScreen(new EnergyDisplayScreen(payload.energy(), payload.capacity()));
        });
    }
}
