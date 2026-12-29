package net.smartinfrastructure.harness;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.WorldCreator;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.smartinfrastructure.SmartInfrastructure;
import net.smartinfrastructure.client.PlcScreen;
import net.smartinfrastructure.entity.CombatDroneEntity;
import net.smartinfrastructure.entity.MiningDroneEntity;
import net.smartinfrastructure.network.Payloads;
import net.smartinfrastructure.plc.PlcNodeType;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.logging.Logger;

/**
 * Dev-only harness: creates a world, builds a scene with solar panels,
 * kinetic wheel / water turbine and drone stations, then takes in-game
 * screenshots. Enabled with -Dscreenshot.harness=true.
 */
public class ScreenshotHarness implements ClientModInitializer {
    private static final Logger LOGGER = Logger.getLogger("ScreenshotHarness");
    private static final Path OUT_DIR = FabricLoader.getInstance().getGameDir().resolve("screenshots");

    private int stage = 0;
    private int counter = 0;
    private int groundY = 64;

    @Override
    public void onInitializeClient() {
        if (!Boolean.getBoolean("screenshot.harness")) return;
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        LOGGER.warning("Screenshot harness active - creating world and building scene");
    }

    private void onTick(MinecraftClient client) {
        switch (stage) {
            case 0 -> {
                if (client.getServer() == null && !(client.currentScreen instanceof CreateWorldScreen)) {
                    if (client.currentScreen != null
                            && client.currentScreen.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")) {
                        if (clickButton(client, "Continue", "Done", "Skip")) {
                            LOGGER.warning("Screenshot harness: dismissed AccessibilityOnboardingScreen");
                        }
                    } else if (clickButton(client, "Singleplayer")) {
                        LOGGER.warning("Screenshot harness: clicked Singleplayer");
                        stage = 1;
                    } else if (++counter > 400) {
                        LOGGER.severe("Screenshot harness: Singleplayer button not found, aborting");
                        client.stop();
                    }
                }
            }
            case 1 -> {
                if (client.currentScreen instanceof CreateWorldScreen screen) {
                    screen.getWorldCreator().setWorldName("screenshot-world");
                    screen.getWorldCreator().setSeed("12345");
                    screen.getWorldCreator().setGameMode(WorldCreator.Mode.CREATIVE);
                    screen.getWorldCreator().setGenerateStructures(false);
                    if (clickButton(client, "Create New World")) {
                        LOGGER.warning("Screenshot harness: clicked Create New World");
                        stage = 2;
                    }
                } else if (clickButton(client, "Create New World")) {
                    LOGGER.warning("Screenshot harness: clicked Create New World (SelectWorldScreen)");
                    stage = 1; // wait for CreateWorldScreen
                } else if (++counter > 400) {
                    LOGGER.severe("Screenshot harness: Create World screen not reached, aborting");
                    client.stop();
                }
            }
            case 2 -> {
                if (client.getServer() != null && client.world != null && client.player != null) {
                    stage = 3;
                    counter = 0;
                }
            }
            case 3 -> {
                if (++counter >= 20) {
                    buildScene(client);
                    stage = 33;
                    counter = 0;
                }
            }
            case 33 -> {
                if (++counter >= 100) {
                    stage = 4;
                    counter = 0;
                }
            }
            case 4 -> {
                if (++counter >= 20) {
                    StringBuilder dump = new StringBuilder("Screenshot harness: grid at gy+1 (server/client):\n");
                    for (int dz = -13; dz <= -7; dz++) {
                        for (int dx = -9; dx <= 0; dx++) {
                            BlockPos bp = new BlockPos(dx, groundY + 1, dz);
                            dump.append("  (").append(dx).append(",").append(dz).append(") server=")
                                    .append(worldStateName(client.getServer().getWorld(World.OVERWORLD), bp))
                                    .append(" client=")
                                    .append(worldStateName(client.world, bp)).append("\n");
                        }
                    }
                    LOGGER.warning(dump.toString());
                    LOGGER.warning("Screenshot harness: blockEntity at panel pos="
                            + client.world.getBlockEntity(new BlockPos(-5, groundY + 1, -10))
                            + " serverBlockEntity="
                            + client.getServer().getWorld(World.OVERWORLD).getBlockEntity(new BlockPos(-5, groundY + 1, -10)));
                    stage = 5;
                    counter = 0;
                }
            }
            case 5 -> {
                if (++counter >= 20) {
                    lookAt(client, new Vec3d(-4.5, groundY + 1.5, -10));
                    stage = 6;
                    counter = 0;
                }
            }
            case 6 -> {
                if (++counter >= 40) {
                    shoot(client, "solar-panel.png");
                    lookAt(client, new Vec3d(6, groundY + 1.5, -10));
                    stage = 7;
                    counter = 0;
                }
            }
            case 7 -> {
                if (++counter >= 40) {
                    shoot(client, "kinetic-wheel-water-turbine.png");
                    lookAt(client, new Vec3d(-0.5, groundY + 2.5, 8));
                    stage = 8;
                    counter = 0;
                }
            }
            case 8 -> {
                if (++counter >= 40) {
                    shoot(client, "drones.png");
                    lookAt(client, new Vec3d(-3, groundY + 1.5, -16));
                    stage = 20;
                    counter = 0;
                }
            }
            case 20 -> {
                if (++counter >= 40) {
                    shoot(client, "redstone-wireless.png");
                    lookAt(client, new Vec3d(1, groundY + 1.5, 15));
                    stage = 21;
                    counter = 0;
                }
            }
            case 21 -> {
                if (++counter >= 40) {
                    shoot(client, "energy-grid.png");
                    lookAt(client, new Vec3d(-7, groundY + 2.5, 13));
                    stage = 22;
                    counter = 0;
                }
            }
            case 22 -> {
                if (++counter >= 40) {
                    shoot(client, "combat-drone.png");
                    lookAt(client, new Vec3d(11, groundY + 1.5, 13));
                    stage = 23;
                    counter = 0;
                }
            }
            case 23 -> {
                if (++counter >= 40) {
                    shoot(client, "mining-drone.png");
                    // Let drones act: mining drone flies to ore, combat drone hunts mobs.
                    lookAt(client, new Vec3d(11, groundY + 2.5, 13));
                    stage = 24;
                    counter = 0;
                }
            }
            case 24 -> {
                if (++counter >= 200) {
                    shoot(client, "drone-mining-action.png");
                    lookAt(client, new Vec3d(-7, groundY + 2.5, 13));
                    stage = 25;
                    counter = 0;
                }
            }
            case 25 -> {
                if (++counter >= 200) {
                    shoot(client, "drone-combat-action.png");
                    lookAt(client, new Vec3d(-6, groundY + 1.5, -5));
                    stage = 26;
                    counter = 0;
                }
            }
            case 26 -> {
                if (++counter >= 40) {
                    shoot(client, "auto-farm.png");
                    lookAt(client, new Vec3d(-4, groundY + 2.0, -18));
                    stage = 27;
                    counter = 0;
                }
            }
            case 27 -> {
                if (++counter >= 40) {
                    shoot(client, "mob-grinder.png");
                    lookAt(client, new Vec3d(-3, groundY + 1.5, 5));
                    stage = 28;
                    counter = 0;
                }
            }
            case 28 -> {
                if (++counter >= 40) {
                    shoot(client, "smart-home.png");
                    lookAt(client, new Vec3d(-3, groundY + 1.5, 11));
                    stage = 29;
                    counter = 0;
                }
            }
            case 29 -> {
                if (++counter >= 40) {
                    shoot(client, "mining-tools.png");
                    stage = 10;
                    counter = 0;
                }
            }
            case 10 -> {
                if (++counter >= 20) {
                    // Place a PLC controller and open its editor GUI.
                    BlockPos plcPos = new BlockPos(0, groundY + 1, 2);
                    client.getServer().getWorld(World.OVERWORLD).setBlockState(
                            plcPos, SmartInfrastructure.PLC_CONTROLLER.getDefaultState(), 3);
                    var sp = client.getServer().getPlayerManager().getPlayerList().get(0);
                    sp.teleport(client.getServer().getWorld(World.OVERWORLD), 0.5, groundY + 1.0, 4.5, 180, 0);
                    java.util.List<Payloads.NodeData> sample = java.util.List.of(
                            new Payloads.NodeData(1, PlcNodeType.CONSTANT, 7, java.util.List.of()),
                            new Payloads.NodeData(2, PlcNodeType.INPUT_REDSTONE, 0, java.util.List.of()),
                            new Payloads.NodeData(3, PlcNodeType.AND, 0, java.util.List.of(1, 2)),
                            new Payloads.NodeData(4, PlcNodeType.OUTPUT, 0, java.util.List.of(3)));
                    client.setScreen(new PlcScreen(plcPos, sample));
                    stage = 11;
                    counter = 0;
                }
            }
            case 11 -> {
                if (++counter >= 30) {
                    shoot(client, "plc-gui.png");
                    stage = 12;
                    counter = 0;
                }
            }
            case 12 -> {
                if (++counter >= 20) {
                    LOGGER.warning("Screenshot harness done - stopping client");
                    client.stop();
                }
            }
            default -> { }
        }
    }

    private boolean clickButton(MinecraftClient client, String... needles) {
        if (client.currentScreen == null) return false;
        for (var element : client.currentScreen.children()) {
            if (element instanceof net.minecraft.client.gui.widget.ButtonWidget button) {
                String msg = button.getMessage().getString();
                for (String needle : needles) {
                    if (msg.contains(needle)) {
                        button.onPress();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static String worldStateName(net.minecraft.world.World world, BlockPos pos) {
        try {
            return String.valueOf(world.getBlockState(pos).getBlock());
        } catch (Exception e) {
            return "ERR:" + e;
        }
    }

    private static int worldTopY(MinecraftClient client) {
        return client.getServer().getWorld(World.OVERWORLD)
                .getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, 0, 2);
    }

    private static void teleportPlayer(MinecraftClient client, double x, double y, double z, float yaw, float pitch) {
        var server = client.getServer();
        if (server == null || server.getPlayerManager().getPlayerList().isEmpty()) return;
        net.minecraft.server.network.ServerPlayerEntity serverPlayer =
                server.getPlayerManager().getPlayerList().get(0);
        serverPlayer.teleport(server.getWorld(World.OVERWORLD), x, y, z, yaw, pitch);
    }

    private void buildScene(MinecraftClient client) {
        ServerWorld world = client.getServer().getWorld(World.OVERWORLD);
        // Spawn may be underground (cave); pick the highest surface height in the area.
        int maxY = Integer.MIN_VALUE;
        for (int dx = -20; dx <= 20; dx += 2) {
            for (int dz = -20; dz <= 20; dz += 2) {
                maxY = Math.max(maxY, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, dx, dz));
            }
        }
        groundY = maxY >= 40 ? maxY : 70;
        int gy = groundY;
        world.setTimeOfDay(6000);
        world.setWeather(6000, 0, false, false);
        // Flatten a 40x40 area.
        for (int dx = -20; dx <= 20; dx++) {
            for (int dz = -20; dz <= 20; dz++) {
                world.setBlockState(new BlockPos(dx, gy - 2, dz), Blocks.DIRT.getDefaultState(), 3);
                world.setBlockState(new BlockPos(dx, gy - 1, dz), Blocks.STONE.getDefaultState(), 3);
                world.setBlockState(new BlockPos(dx, gy, dz), Blocks.GRASS_BLOCK.getDefaultState(), 3);
                for (int dy = 1; dy <= 6; dy++) {
                    world.setBlockState(new BlockPos(dx, gy + dy, dz), Blocks.AIR.getDefaultState(), 3);
                }
            }
        }
        // Solar panels: row of 4 at z=-10 (plus a vanilla redstone block for comparison).
        for (int x = -6; x <= -3; x++) {
            world.setBlockState(new BlockPos(x, gy + 1, -10), SmartInfrastructure.SOLAR_PANEL.getDefaultState(), 3);
        }
        // Kinetic wheel + water turbine at z=-10, each in a flowing-water channel:
        // water sources on the ring edges, air in the middle so water actually flows.
        world.setBlockState(new BlockPos(4, gy + 1, -10), SmartInfrastructure.KINETIC_WHEEL.getDefaultState(), 3);
        world.setBlockState(new BlockPos(8, gy + 1, -10), SmartInfrastructure.WATER_TURBINE.getDefaultState(), 3);
        for (int dx : new int[] {3, 5}) {
            for (int dz = -11; dz <= -9; dz++) {
                world.setBlockState(new BlockPos(dx, gy, dz), Blocks.WATER.getDefaultState(), 3);
            }
        }
        world.setBlockState(new BlockPos(4, gy, -10), Blocks.WATER.getDefaultState(), 3);
        for (int dx : new int[] {7, 9}) {
            for (int dz = -11; dz <= -9; dz++) {
                world.setBlockState(new BlockPos(dx, gy, dz), Blocks.WATER.getDefaultState(), 3);
            }
        }
        world.setBlockState(new BlockPos(8, gy, -10), Blocks.WATER.getDefaultState(), 3);
        // Drone stations at z=+8 and drones hovering above them.
        BlockPos miningStation = new BlockPos(-4, gy + 1, 8);
        BlockPos combatStation = new BlockPos(3, gy + 1, 8);
        world.setBlockState(miningStation, SmartInfrastructure.DRONE_STATION.getDefaultState(), 3);
        world.setBlockState(combatStation, SmartInfrastructure.COMBAT_DRONE_STATION.getDefaultState(), 3);
        MiningDroneEntity miningDrone = MiningDroneEntity.create(SmartInfrastructure.MINING_DRONE, world);
        miningDrone.setStationPos(miningStation);
        miningDrone.setPosition(miningStation.getX() + 0.5, gy + 2.5, miningStation.getZ() + 0.5);
        world.spawnEntity(miningDrone);
        CombatDroneEntity combatDrone = CombatDroneEntity.create(SmartInfrastructure.COMBAT_DRONE, world);
        combatDrone.setStationPos(combatStation);
        combatDrone.setPosition(combatStation.getX() + 0.5, gy + 2.5, combatStation.getZ() + 0.5);
        world.spawnEntity(combatDrone);
        // Redstone build at z=-16: transmitter -> wire -> amplifier -> receiver + lamps.
        world.setBlockState(new BlockPos(-7, gy + 1, -16), SmartInfrastructure.WIRELESS_TRANSMITTER.getDefaultState(), 3);
        world.setBlockState(new BlockPos(-3, gy + 1, -16), SmartInfrastructure.SIGNAL_AMPLIFIER.getDefaultState(), 3);
        world.setBlockState(new BlockPos(1, gy + 1, -16), SmartInfrastructure.WIRELESS_RECEIVER.getDefaultState(), 3);
        for (int x = -6; x <= 0; x++) {
            world.setBlockState(new BlockPos(x, gy + 1, -16), Blocks.REDSTONE_WIRE.getDefaultState(), 3);
        }
        for (int x = -6; x <= 2; x++) {
            world.setBlockState(new BlockPos(x, gy + 2, -16), Blocks.REDSTONE_LAMP.getDefaultState(), 3);
        }
        // Energy grid at z=15: wireless energy in/out, storage, capacitor, display, reactors.
        world.setBlockState(new BlockPos(-6, gy + 1, 15), SmartInfrastructure.WIRELESS_ENERGY_TRANSMITTER.getDefaultState(), 3);
        world.setBlockState(new BlockPos(-4, gy + 1, 15), SmartInfrastructure.ENERGY_STORAGE.getDefaultState(), 3);
        world.setBlockState(new BlockPos(-2, gy + 1, 15), SmartInfrastructure.ENERGY_CAPACITOR.getDefaultState(), 3);
        world.setBlockState(new BlockPos(0, gy + 1, 15), SmartInfrastructure.ENERGY_DISPLAY.getDefaultState(), 3);
        world.setBlockState(new BlockPos(2, gy + 1, 15), SmartInfrastructure.COAL_REACTOR.getDefaultState(), 3);
        world.setBlockState(new BlockPos(4, gy + 1, 15), SmartInfrastructure.LAVA_REACTOR.getDefaultState(), 3);
        world.setBlockState(new BlockPos(6, gy + 1, 15), SmartInfrastructure.FUSION_REACTOR.getDefaultState(), 3);
        world.setBlockState(new BlockPos(8, gy + 1, 15), SmartInfrastructure.WIRELESS_ENERGY_RECEIVER.getDefaultState(), 3);
        // Combat scene at z=13, x=-10..-6: combat drone station + hostile mobs.
        BlockPos combatStation2 = new BlockPos(-8, gy + 1, 13);
        world.setBlockState(combatStation2, SmartInfrastructure.COMBAT_DRONE_STATION.getDefaultState(), 3);
        CombatDroneEntity combatDrone2 = CombatDroneEntity.create(SmartInfrastructure.COMBAT_DRONE, world);
        combatDrone2.setStationPos(combatStation2);
        combatDrone2.setPosition(combatStation2.getX() + 0.5, gy + 2.5, combatStation2.getZ() + 0.5);
        world.spawnEntity(combatDrone2);
        for (int[] m : new int[][] {{-6, 13}, {-5, 14}, {-6, 12}}) {
            var zombie = net.minecraft.entity.EntityType.ZOMBIE.create(world);
            zombie.setPosition(m[0] + 0.5, gy + 1, m[1] + 0.5);
            world.spawnEntity(zombie);
        }
        var skeleton = net.minecraft.entity.EntityType.SKELETON.create(world);
        skeleton.setPosition(-7.5, gy + 1, 13.5);
        world.spawnEntity(skeleton);
        // Mining scene at z=13, x=10..13: ore wall + mining drone station.
        BlockPos miningStation2 = new BlockPos(12, gy + 1, 13);
        world.setBlockState(miningStation2, SmartInfrastructure.DRONE_STATION.getDefaultState(), 3);
        MiningDroneEntity miningDrone2 = MiningDroneEntity.create(SmartInfrastructure.MINING_DRONE, world);
        miningDrone2.setStationPos(miningStation2);
        miningDrone2.setPosition(miningStation2.getX() + 0.5, gy + 2.5, miningStation2.getZ() + 0.5);
        world.spawnEntity(miningDrone2);
        world.setBlockState(new BlockPos(10, gy + 1, 13), Blocks.DIAMOND_ORE.getDefaultState(), 3);
        world.setBlockState(new BlockPos(11, gy + 1, 13), Blocks.GOLD_ORE.getDefaultState(), 3);
        world.setBlockState(new BlockPos(10, gy + 2, 13), Blocks.REDSTONE_ORE.getDefaultState(), 3);
        world.setBlockState(new BlockPos(11, gy + 2, 13), Blocks.ANCIENT_DEBRIS.getDefaultState(), 3);
        world.setBlockState(new BlockPos(10, gy + 1, 12), Blocks.IRON_ORE.getDefaultState(), 3);
        world.setBlockState(new BlockPos(11, gy + 1, 12), Blocks.LAPIS_ORE.getDefaultState(), 3);
        // Auto farm at z=-5: auto farm block + mature wheat rows on farmland.
        world.setBlockState(new BlockPos(-6, gy + 1, -5), SmartInfrastructure.AUTOFARM.getDefaultState(), 3);
        for (int x = -8; x <= -4; x++) {
            for (int z : new int[] {-6, -4}) {
                world.setBlockState(new BlockPos(x, gy, z), Blocks.FARMLAND.getDefaultState(), 3);
                world.setBlockState(new BlockPos(x, gy + 1, z),
                        Blocks.WHEAT.getDefaultState().with(net.minecraft.block.CropBlock.AGE, 7), 3);
            }
        }
        // Mob grinder at z=-18 with victims.
        world.setBlockState(new BlockPos(-4, gy + 1, -18), SmartInfrastructure.MOB_GRINDER.getDefaultState(), 3);
        for (int[] m : new int[][] {{-4, -18}, {-3, -18}, {-5, -18}}) {
            var victim = net.minecraft.entity.EntityType.ZOMBIE.create(world);
            victim.setPosition(m[0] + 0.5, gy + 2, m[1] + 0.5);
            world.spawnEntity(victim);
        }
        // Smart home at z=5: door, lit smart light, alarm, sensors.
        world.setBlockState(new BlockPos(-6, gy + 1, 5), SmartInfrastructure.SMART_DOOR.getDefaultState(), 3);
        world.setBlockState(new BlockPos(-4, gy + 1, 5),
                SmartInfrastructure.SMART_LIGHT.getDefaultState()
                        .with(net.smartinfrastructure.block.SmartLightBlock.POWERED, true), 3);
        world.setBlockState(new BlockPos(-2, gy + 1, 5), SmartInfrastructure.ALARM.getDefaultState(), 3);
        world.setBlockState(new BlockPos(0, gy + 1, 5), SmartInfrastructure.PROXIMITY_SENSOR.getDefaultState(), 3);
        world.setBlockState(new BlockPos(2, gy + 1, 5), SmartInfrastructure.WEATHER_SENSOR.getDefaultState(), 3);
        // Mining tools at z=11: energy barrier, remote trigger, laser, drill + ore.
        world.setBlockState(new BlockPos(-6, gy + 1, 11), SmartInfrastructure.ENERGY_BARRIER.getDefaultState(), 3);
        world.setBlockState(new BlockPos(-4, gy + 1, 11), SmartInfrastructure.REMOTE_TRIGGER.getDefaultState(), 3);
        world.setBlockState(new BlockPos(-2, gy + 1, 11), SmartInfrastructure.MINING_LASER.getDefaultState(), 3);
        world.setBlockState(new BlockPos(0, gy + 1, 11), SmartInfrastructure.MINING_DRILL.getDefaultState(), 3);
        world.setBlockState(new BlockPos(-2, gy + 1, 12), Blocks.DIAMOND_ORE.getDefaultState(), 3);
        world.setBlockState(new BlockPos(-1, gy + 1, 12), Blocks.GOLD_ORE.getDefaultState(), 3);
        LOGGER.warning("Screenshot harness: scene built (groundY=" + gy
                + ", panel=" + world.getBlockState(new BlockPos(-5, gy + 1, -10))
                + ", wheel=" + world.getBlockState(new BlockPos(4, gy + 1, -10))
                + ", turbine=" + world.getBlockState(new BlockPos(8, gy + 1, -10))
                + ", station=" + world.getBlockState(miningStation));
    }

    /** Teleports the player to a viewpoint 7 blocks in front of the target and aims at it. */
    private void lookAt(MinecraftClient client, Vec3d target) {
        PlayerEntity player = client.player;
        Vec3d toTarget = target;
        Vec3d dir = toTarget.subtract(new Vec3d(0, 0, 0));
        // Camera offset: back away from target along horizontal direction, elevated.
        double len = Math.hypot(dir.x, dir.z);
        Vec3d offset = len > 0.001
                ? new Vec3d(-dir.x / len * 7, 0, -dir.z / len * 7)
                : new Vec3d(0, 0, 7);
        Vec3d camPos = new Vec3d(toTarget.x + offset.x, groundY + 3, toTarget.z + offset.z);
        // Eye position for aiming: camera position + eye height.
        Vec3d eye = new Vec3d(camPos.x, camPos.y + 1.62, camPos.z);
        Vec3d d = target.subtract(eye);
        float yaw = (float) (Math.atan2(-d.x, d.z) * 180 / Math.PI);
        float pitch = (float) (-Math.atan2(d.y, Math.hypot(d.x, d.z)) * 180 / Math.PI);
        teleportPlayer(client, camPos.x, camPos.y, camPos.z, yaw, pitch);
        LOGGER.warning("Screenshot harness: camera at " + camPos + " yaw=" + yaw + " pitch=" + pitch);
    }

    private static void setRotation(PlayerEntity player, float yaw, float pitch) {
        try {
            setField(player, "yaw", yaw);
            setField(player, "pitch", pitch);
        } catch (ReflectiveOperationException e) {
            LOGGER.severe("Screenshot harness: setRotation failed: " + e);
        }
    }

    private static void setField(Object target, String name, float value) throws ReflectiveOperationException {
        Class<?> clazz = target.getClass();
        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField(name);
                field.setAccessible(true);
                field.setFloat(target, value);
                return;
            } catch (NoSuchFieldException ignored) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private void shoot(MinecraftClient client, String name) {
        File dir = OUT_DIR.toFile();
        dir.mkdirs();
        ScreenshotRecorder.saveScreenshot(dir, name, client.getFramebuffer(), text -> { });
        LOGGER.warning("Screenshot harness: saved " + name);
    }
}
