package net.smartinfrastructure.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EnergyDisplayScreen extends Screen {
    private final int energy;
    private final int capacity;

    public EnergyDisplayScreen(int energy, int capacity) {
        super(Component.translatable("gui.smartinfrastructure.energy.title"));
        this.energy = energy;
        this.capacity = capacity;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, Component.translatable("gui.smartinfrastructure.energy.stored", energy, capacity), 20, height / 2 - 10, 0xFFFFFF);
        graphics.drawString(font, Component.translatable("gui.smartinfrastructure.energy.hint"), 20, height / 2 + 12, 0xAAAAAA);
    }
}
