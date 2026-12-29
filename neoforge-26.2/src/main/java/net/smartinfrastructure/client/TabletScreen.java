package net.smartinfrastructure.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.network.Payloads;

import java.util.ArrayList;
import java.util.List;

public class TabletScreen extends Screen {
    public TabletScreen() {
        super(Component.translatable("gui.smartinfrastructure.tablet.title"));
    }

    @Override
    protected void init() {
        List<BlockPos> devices = new ArrayList<>();
        Level level = minecraft.level;
        if (level != null && minecraft.player != null) {
            BlockPos origin = minecraft.player.getOnPos();
            for (int dx = -32; dx <= 32; dx++) {
                for (int dy = -16; dy <= 16; dy++) {
                    for (int dz = -32; dz <= 32; dz++) {
                        BlockPos p = origin.offset(dx, dy, dz);
                        BlockState state = level.getBlockState(p);
                        if (!state.isAir() && (state.getBlock() == SmartInfrastructure.SMART_LIGHT.get()
                                || state.getBlock() == SmartInfrastructure.SMART_DOOR.get())) {
                            devices.add(p);
                        }
                    }
                }
            }
        }
        int y = 24;
        for (BlockPos p : devices) {
            addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.tablet.toggle_device", p.toShortString()), b -> {
                ClientPacketDistributor.sendToServer(new Payloads.ToggleDevicePayload(p));
            }).bounds(20, y, 340, 20).build());
            y += 24;
            if (y > height - 20) break;
        }
        if (devices.isEmpty()) {
            addRenderableWidget(Button.builder(Component.translatable("gui.smartinfrastructure.tablet.no_devices"), b -> { }).bounds(20, 24, 340, 20).build());
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(font, Component.translatable("gui.smartinfrastructure.tablet.footer"), 20, height - 20, 0xAAAAAA);
    }
}
