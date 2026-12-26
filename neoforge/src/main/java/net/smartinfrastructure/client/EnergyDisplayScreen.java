package net.smartinfrastructure.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EnergyDisplayScreen extends Screen {
    private final int energy;
    private final int capacity;

    public EnergyDisplayScreen(int energy, int capacity) {
        super(Component.literal("Energy Grid — SCADA"));
        this.energy = energy;
        this.capacity = capacity;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, "Stored energy: " + energy + " / " + capacity + " FE", 20, height / 2 - 10, 0xFFFFFF);
        graphics.drawString(font, "Solar panels feed adjacent Energy Storage automatically.", 20, height / 2 + 12, 0xAAAAAA);
    }
}
