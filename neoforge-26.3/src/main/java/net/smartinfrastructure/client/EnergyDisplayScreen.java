package net.smartinfrastructure.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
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
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(font, "Stored energy: " + energy + " / " + capacity + " FE", 20, height / 2 - 10, 0xFFFFFF);
        graphics.text(font, "Solar panels feed adjacent Energy Storage automatically.", 20, height / 2 + 12, 0xAAAAAA);
    }
}
