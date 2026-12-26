package net.smartinfrastructure;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.smartinfrastructure.block.*;
import net.smartinfrastructure.blockentity.*;
import net.smartinfrastructure.entity.MiningDroneEntity;
import net.smartinfrastructure.item.RemoteTabletItem;
import net.smartinfrastructure.network.Payloads;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SmartInfrastructure implements ModInitializer {
    public static final String MOD_ID = "smartinfrastructure";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // Blocks
    public static final Block WIRELESS_TRANSMITTER = registerBlock("wireless_transmitter", new WirelessTransmitterBlock());
    public static final Block WIRELESS_RECEIVER = registerBlock("wireless_receiver", new WirelessReceiverBlock());
    public static final Block PLC_CONTROLLER = registerBlock("plc_controller", new PlcControllerBlock());
    public static final Block PROXIMITY_SENSOR = registerBlock("proximity_sensor", new ProximitySensorBlock());
    public static final Block LIGHT_SENSOR = registerBlock("light_sensor", new LightSensorBlock());
    public static final Block SMART_LIGHT = registerBlock("smart_light", new SmartLightBlock());
    public static final Block SMART_DOOR = registerBlock("smart_door", new SmartDoorBlock());
    public static final Block ALARM = registerBlock("alarm", new AlarmBlock());
    public static final Block SOLAR_PANEL = registerBlock("solar_panel", new SolarPanelBlock());
    public static final Block ENERGY_STORAGE = registerBlock("energy_storage", new EnergyStorageBlock());
    public static final Block ENERGY_DISPLAY = registerBlock("energy_display", new EnergyDisplayBlock());
    public static final Block DRONE_STATION = registerBlock("drone_station", new DroneStationBlock());
    public static final Block WEATHER_SENSOR = registerBlock("weather_sensor", new WeatherSensorBlock());
    public static final Block WIRELESS_ENERGY_TRANSMITTER = registerBlock("wireless_energy_transmitter", new WirelessEnergyTransmitterBlock());
    public static final Block WIRELESS_ENERGY_RECEIVER = registerBlock("wireless_energy_receiver", new WirelessEnergyReceiverBlock());
    public static final Block AUTOFARM = registerBlock("auto_farm", new AutoFarmBlock());

    // Items
    public static final Item REMOTE_TABLET = net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "remote_tablet"),
            new RemoteTabletItem(new Item.Settings()));
    public static final Item ENERGY_CELL = net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "energy_cell"),
            new net.smartinfrastructure.item.EnergyCellItem(new Item.Settings()));

    // BlockEntities
    public static final BlockEntityType<WirelessTransmitterBlockEntity> WIRELESS_TRANSMITTER_BE =
            registerBlockEntity("wireless_transmitter", WirelessTransmitterBlockEntity::new, WIRELESS_TRANSMITTER);
    public static final BlockEntityType<WirelessReceiverBlockEntity> WIRELESS_RECEIVER_BE =
            registerBlockEntity("wireless_receiver", WirelessReceiverBlockEntity::new, WIRELESS_RECEIVER);
    public static final BlockEntityType<PlcControllerBlockEntity> PLC_CONTROLLER_BE =
            registerBlockEntity("plc_controller", PlcControllerBlockEntity::new, PLC_CONTROLLER);
    public static final BlockEntityType<ProximitySensorBlockEntity> PROXIMITY_SENSOR_BE =
            registerBlockEntity("proximity_sensor", ProximitySensorBlockEntity::new, PROXIMITY_SENSOR);
    public static final BlockEntityType<LightSensorBlockEntity> LIGHT_SENSOR_BE =
            registerBlockEntity("light_sensor", LightSensorBlockEntity::new, LIGHT_SENSOR);
    public static final BlockEntityType<SolarPanelBlockEntity> SOLAR_PANEL_BE =
            registerBlockEntity("solar_panel", SolarPanelBlockEntity::new, SOLAR_PANEL);
    public static final BlockEntityType<EnergyStorageBlockEntity> ENERGY_STORAGE_BE =
            registerBlockEntity("energy_storage", EnergyStorageBlockEntity::new, ENERGY_STORAGE);
    public static final BlockEntityType<DroneStationBlockEntity> DRONE_STATION_BE =
            registerBlockEntity("drone_station", DroneStationBlockEntity::new, DRONE_STATION);
    public static final BlockEntityType<WeatherSensorBlockEntity> WEATHER_SENSOR_BE =
            registerBlockEntity("weather_sensor", WeatherSensorBlockEntity::new, WEATHER_SENSOR);
    public static final BlockEntityType<WirelessEnergyTransmitterBlockEntity> WIRELESS_ENERGY_TRANSMITTER_BE =
            registerBlockEntity("wireless_energy_transmitter", WirelessEnergyTransmitterBlockEntity::new, WIRELESS_ENERGY_TRANSMITTER);
    public static final BlockEntityType<WirelessEnergyReceiverBlockEntity> WIRELESS_ENERGY_RECEIVER_BE =
            registerBlockEntity("wireless_energy_receiver", WirelessEnergyReceiverBlockEntity::new, WIRELESS_ENERGY_RECEIVER);
    public static final BlockEntityType<AutoFarmBlockEntity> AUTOFARM_BE =
            registerBlockEntity("auto_farm", AutoFarmBlockEntity::new, AUTOFARM);

    // Entities
    public static final EntityType<MiningDroneEntity> MINING_DRONE = net.minecraft.registry.Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "mining_drone"),
            EntityType.Builder.<MiningDroneEntity>create(MiningDroneEntity::create, net.minecraft.entity.SpawnGroup.MISC)
                    .maxTrackingRange(64)
                    .eyeHeight(0.4f)
                    .dimensions(0.6f, 0.6f)
                    .build());

    private static Block registerBlock(String name, Block block) {
        Block registered = net.minecraft.registry.Registry.register(Registries.BLOCK, Identifier.of(MOD_ID, name), block);
        net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), new BlockItem(registered, new Item.Settings()));
        return registered;
    }

    private static <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(String name,
            BlockEntityType.BlockEntityFactory<T> factory, Block... blocks) {
        return net.minecraft.registry.Registry.register(Registries.BLOCK_ENTITY_TYPE, Identifier.of(MOD_ID, name),
                BlockEntityType.Builder.create(factory, blocks).build());
    }

    @Override
    public void onInitialize() {
        LOGGER.info("SmartInfrastructure 1.1.0 initializing (1.21.1, node-based PLC, wireless redstone + energy)");
        ModIntegration.check();
        Payloads.registerServer();
    }
}
