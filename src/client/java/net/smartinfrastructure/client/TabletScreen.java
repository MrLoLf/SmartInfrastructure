package net.smartinfrastructure.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.network.Payloads;

import java.util.ArrayList;
import java.util.List;

/** Remote tablet: lists Smart Lights / Smart Doors near the player, click to toggle. */
public class TabletScreen extends Screen {
    public TabletScreen() {
        super(Text.translatable("gui.smartinfrastructure.tablet.title"));
    }

    @Override
    public void init() {
        List<BlockPos> devices = new ArrayList<>();
        MinecraftClient client = MinecraftClient.getInstance();
        World world = client.world;
        if (world != null && client.player != null) {
            BlockPos origin = client.player.getBlockPos();
            for (int dx = -32; dx <= 32; dx++) {
                for (int dy = -16; dy <= 16; dy++) {
                    for (int dz = -32; dz <= 32; dz++) {
                        BlockPos p = origin.add(dx, dy, dz);
                        if (!world.getBlockState(p).isAir()) {
                            var block = world.getBlockState(p).getBlock();
                            if (block == SmartInfrastructure.SMART_LIGHT || block == SmartInfrastructure.SMART_DOOR) {
                                devices.add(p);
                            }
                        }
                    }
                }
            }
        }
        int y = 24;
        for (BlockPos p : devices) {
            addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.tablet.toggle_device", p.toShortString()), b -> {
                ClientPlayNetworking.send(new Payloads.ToggleDevicePayload(p));
            }).dimensions(20, y, 340, 20).build());
            y += 24;
            if (y > height - 20) break;
        }
        if (devices.isEmpty()) {
            addDrawableChild(ButtonWidget.builder(Text.translatable("gui.smartinfrastructure.tablet.no_devices"), b -> { }).dimensions(20, 24, 340, 20).build());
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawText(textRenderer, Text.translatable("gui.smartinfrastructure.tablet.footer"), 20, height - 20, 0xAAAAAA, false);
    }
}
