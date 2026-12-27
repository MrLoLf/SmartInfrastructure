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
    public static final Block ITEM_SENSOR = registerBlock("item_sensor", new ItemSensorBlock());
    public static final Block SIGNAL_AMPLIFIER = registerBlock("signal_amplifier", new SignalAmplifierBlock());
    public static final Block FUSION_REACTOR = registerBlock("fusion_reactor", new FusionReactorBlock());
    public static final Block REMOTE_TRIGGER = registerBlock("remote_trigger", new RemoteTriggerBlock());
    public static final Block COMBAT_DRONE_STATION = registerBlock("combat_drone_station", new CombatDroneStationBlock());
    public static final Block ENERGY_CAPACITOR = registerBlock("energy_capacitor", new EnergyCapacitorBlock());
    public static final Block ENERGY_BARRIER = registerBlock("energy_barrier", new EnergyBarrierBlock());
    public static final Block MOB_GRINDER = registerBlock("mob_grinder", new MobGrinderBlock());
    public static final Block DAY_NIGHT_SWITCH = registerBlock("day_night_switch", new DayNightSwitchBlock());
    public static final Block TNT_REMOTE = registerBlock("tnt_remote", new TntRemoteBlock());
    public static final Block COAL_REACTOR = registerBlock("coal_reactor", new CoalReactorBlock());
    public static final Block LAVA_REACTOR = registerBlock("lava_reactor", new LavaReactorBlock());
    public static final Block WIND_TURBINE = registerBlock("wind_turbine", new WindTurbineBlock());
    public static final Block WATER_TURBINE = registerBlock("water_turbine", new WaterTurbineBlock());
    public static final Block KINETIC_WHEEL = registerBlock("kinetic_wheel", new KineticWheelBlock());
    public static final Block MINING_LASER = registerBlock("mining_laser", new MiningLaserBlock());
    public static final Block ORE_DETECTOR = registerBlock("ore_detector", new OreDetectorBlock());
    public static final Block MINING_DRILL = registerBlock("mining_drill", new MiningDrillBlock());

    // Items
    public static final Item REMOTE_TABLET = net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "remote_tablet"),
            new RemoteTabletItem(new Item.Settings().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.item.Item>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "item")), Identifier.of(MOD_ID, "remote_tablet")))));
    public static final Item ENERGY_CELL = net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "energy_cell"),
            new net.smartinfrastructure.item.EnergyCellItem(new Item.Settings().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.item.Item>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "item")), Identifier.of(MOD_ID, "energy_cell")))));
    public static final Item WIRELESS_REMOTE = net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "wireless_remote"),
            new net.smartinfrastructure.item.WirelessRemoteItem(new Item.Settings().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.item.Item>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "item")), Identifier.of(MOD_ID, "wireless_remote")))));
    public static final Item PLC_PROGRAMMER = net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "plc_programmer"),
            new net.smartinfrastructure.item.PlcProgrammerItem(new Item.Settings().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.item.Item>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "item")), Identifier.of(MOD_ID, "plc_programmer")))));
    public static final Item MINING_DRONE_UPGRADE = net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "mining_drone_upgrade"),
            new net.smartinfrastructure.item.MiningDroneUpgradeItem(new Item.Settings().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.item.Item>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "item")), Identifier.of(MOD_ID, "mining_drone_upgrade")))));
    public static final Item EXPLOSIVE_MINING_CHARGE = net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "explosive_mining_charge"),
            new net.smartinfrastructure.item.ExplosiveMiningChargeItem(new Item.Settings().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.item.Item>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "item")), Identifier.of(MOD_ID, "explosive_mining_charge")))));

    // Upgrade materials (crafting chain, one per tier)
    public static final Item REINFORCED_ALLOY = registerMaterial("reinforced_alloy");
    public static final Item ADVANCED_ALLOY = registerMaterial("advanced_alloy");
    public static final Item NANO_ALLOY = registerMaterial("nano_alloy");
    public static final Item QUANTUM_ALLOY = registerMaterial("quantum_alloy");
    public static final Item SINGULARITY_ALLOY = registerMaterial("singularity_alloy");

    // Upgrade cards (tier 1..5)
    public static final Item UPGRADE_CARD_1 = registerUpgradeCard(1);
    public static final Item UPGRADE_CARD_2 = registerUpgradeCard(2);
    public static final Item UPGRADE_CARD_3 = registerUpgradeCard(3);
    public static final Item UPGRADE_CARD_4 = registerUpgradeCard(4);
    public static final Item UPGRADE_CARD_5 = registerUpgradeCard(5);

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
    public static final BlockEntityType<ItemSensorBlockEntity> ITEM_SENSOR_BE =
            registerBlockEntity("item_sensor", ItemSensorBlockEntity::new, ITEM_SENSOR);
    public static final BlockEntityType<SignalAmplifierBlockEntity> SIGNAL_AMPLIFIER_BE =
            registerBlockEntity("signal_amplifier", SignalAmplifierBlockEntity::new, SIGNAL_AMPLIFIER);
    public static final BlockEntityType<FusionReactorBlockEntity> FUSION_REACTOR_BE =
            registerBlockEntity("fusion_reactor", FusionReactorBlockEntity::new, FUSION_REACTOR);
    public static final BlockEntityType<RemoteTriggerBlockEntity> REMOTE_TRIGGER_BE =
            registerBlockEntity("remote_trigger", RemoteTriggerBlockEntity::new, REMOTE_TRIGGER);
    public static final BlockEntityType<CombatDroneStationBlockEntity> COMBAT_DRONE_STATION_BE =
            registerBlockEntity("combat_drone_station", CombatDroneStationBlockEntity::new, COMBAT_DRONE_STATION);
    public static final BlockEntityType<EnergyCapacitorBlockEntity> ENERGY_CAPACITOR_BE =
            registerBlockEntity("energy_capacitor", EnergyCapacitorBlockEntity::new, ENERGY_CAPACITOR);
    public static final BlockEntityType<EnergyBarrierBlockEntity> ENERGY_BARRIER_BE =
            registerBlockEntity("energy_barrier", EnergyBarrierBlockEntity::new, ENERGY_BARRIER);
    public static final BlockEntityType<MobGrinderBlockEntity> MOB_GRINDER_BE =
            registerBlockEntity("mob_grinder", MobGrinderBlockEntity::new, MOB_GRINDER);
    public static final BlockEntityType<CoalReactorBlockEntity> COAL_REACTOR_BE =
            registerBlockEntity("coal_reactor", CoalReactorBlockEntity::new, COAL_REACTOR);
    public static final BlockEntityType<LavaReactorBlockEntity> LAVA_REACTOR_BE =
            registerBlockEntity("lava_reactor", LavaReactorBlockEntity::new, LAVA_REACTOR);
    public static final BlockEntityType<WindTurbineBlockEntity> WIND_TURBINE_BE =
            registerBlockEntity("wind_turbine", WindTurbineBlockEntity::new, WIND_TURBINE);
    public static final BlockEntityType<WaterTurbineBlockEntity> WATER_TURBINE_BE =
            registerBlockEntity("water_turbine", WaterTurbineBlockEntity::new, WATER_TURBINE);
    public static final BlockEntityType<KineticWheelBlockEntity> KINETIC_WHEEL_BE =
            registerBlockEntity("kinetic_wheel", KineticWheelBlockEntity::new, KINETIC_WHEEL);
    public static final BlockEntityType<MiningLaserBlockEntity> MINING_LASER_BE =
            registerBlockEntity("mining_laser", MiningLaserBlockEntity::new, MINING_LASER);
    public static final BlockEntityType<OreDetectorBlockEntity> ORE_DETECTOR_BE =
            registerBlockEntity("ore_detector", OreDetectorBlockEntity::new, ORE_DETECTOR);
    public static final BlockEntityType<MiningDrillBlockEntity> MINING_DRILL_BE =
            registerBlockEntity("mining_drill", MiningDrillBlockEntity::new, MINING_DRILL);

    // Entities
    public static final EntityType<MiningDroneEntity> MINING_DRONE = net.minecraft.registry.Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "mining_drone"),
            EntityType.Builder.<MiningDroneEntity>create(MiningDroneEntity::create, net.minecraft.entity.SpawnGroup.MISC)
                    .maxTrackingRange(64)
                    .eyeHeight(0.4f)
                    .dimensions(0.6f, 0.6f)
                    .build(net.minecraft.registry.RegistryKey.of(Registries.ENTITY_TYPE.getKey(), Identifier.of(MOD_ID, "mining_drone"))));

    public static final EntityType<net.smartinfrastructure.entity.CombatDroneEntity> COMBAT_DRONE = net.minecraft.registry.Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "combat_drone"),
            EntityType.Builder.<net.smartinfrastructure.entity.CombatDroneEntity>create(net.smartinfrastructure.entity.CombatDroneEntity::create, net.minecraft.entity.SpawnGroup.MISC)
                    .maxTrackingRange(64)
                    .eyeHeight(0.4f)
                    .dimensions(0.6f, 0.6f)
                    .build(net.minecraft.registry.RegistryKey.of(Registries.ENTITY_TYPE.getKey(), Identifier.of(MOD_ID, "combat_drone"))));

    private static Item registerMaterial(String name) {
        return net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), new Item(new Item.Settings().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.item.Item>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "item")), Identifier.of(MOD_ID, "combat_drone"))).registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.item.Item>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "item")), Identifier.of(MOD_ID, name)))));
    }

    private static Item registerUpgradeCard(int tier) {
        return net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, "upgrade_card_" + tier),
                new net.smartinfrastructure.item.UpgradeCardItem(new Item.Settings().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.item.Item>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "item")), Identifier.of(MOD_ID, "upgrade_card_" + tier))), tier));
    }

    private static Block registerBlock(String name, Block block) {
        Block registered = net.minecraft.registry.Registry.register(Registries.BLOCK, Identifier.of(MOD_ID, name), block);
        net.minecraft.registry.Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), new BlockItem(registered, new Item.Settings().registryKey(net.minecraft.registry.RegistryKey.<net.minecraft.item.Item>of(net.minecraft.registry.RegistryKey.ofRegistry(net.minecraft.util.Identifier.of("minecraft", "item")), Identifier.of(MOD_ID, name)))));
        return registered;
    }

    private static <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(String name,
            net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.Factory<T> factory, Block... blocks) {
        return net.minecraft.registry.Registry.register(Registries.BLOCK_ENTITY_TYPE, Identifier.of(MOD_ID, name),
                net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(factory, blocks).build());
    }

    @Override
    public void onInitialize() {
        ModConfig.load(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("config"));
        LOGGER.info("SmartInfrastructure 1.5.0 initializing (1.21.1, node-based PLC, wireless redstone + energy)");
        ModIntegration.check();
        Payloads.registerServer();
    }
}
