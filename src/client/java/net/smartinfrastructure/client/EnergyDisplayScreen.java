package net.smartinfrastructure.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class EnergyDisplayScreen extends Screen {
    private final int energy;
    private final int capacity;

    public EnergyDisplayScreen(int energy, int capacity) {
        super(Text.translatable("gui.smartinfrastructure.energy.title"));
        this.energy = energy;
        this.capacity = capacity;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawText(textRenderer, Text.translatable("gui.smartinfrastructure.energy.stored", energy, capacity), 20, height / 2 - 10, 0xFFFFFF, false);
        ctx.drawText(textRenderer, Text.translatable("gui.smartinfrastructure.energy.hint"), 20, height / 2 + 12, 0xAAAAAA, false);
    }
}
