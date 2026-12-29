package net.smartinfrastructure;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.smartinfrastructure.block.*;
import net.smartinfrastructure.blockentity.*;
import net.smartinfrastructure.entity.CombatDroneEntity;
import net.smartinfrastructure.entity.MiningDroneEntity;
import net.smartinfrastructure.entity.DroneEntityRenderer;
import net.smartinfrastructure.entity.CombatDroneEntityRenderer;
import net.smartinfrastructure.item.*;
import net.smartinfrastructure.network.Payloads;

@Mod(SmartInfrastructure.MOD_ID)
public class SmartInfrastructure {
    public static final String MOD_ID = "smartinfrastructure";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public static final net.neoforged.neoforge.registries.DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final net.neoforged.neoforge.registries.DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, MOD_ID);

    // Blocks (DeferredHolder)
    public static final DeferredHolder<Block, WirelessTransmitterBlock> WIRELESS_TRANSMITTER = BLOCKS.registerBlock("wireless_transmitter", WirelessTransmitterBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, WirelessReceiverBlock> WIRELESS_RECEIVER = BLOCKS.registerBlock("wireless_receiver", WirelessReceiverBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, PlcControllerBlock> PLC_CONTROLLER = BLOCKS.registerBlock("plc_controller", PlcControllerBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, ProximitySensorBlock> PROXIMITY_SENSOR = BLOCKS.registerBlock("proximity_sensor", ProximitySensorBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, LightSensorBlock> LIGHT_SENSOR = BLOCKS.registerBlock("light_sensor", LightSensorBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, SmartLightBlock> SMART_LIGHT = BLOCKS.registerBlock("smart_light", SmartLightBlock::new, props -> props.strength(1.0f, 3.0f).noCollision().lightLevel(state -> state.getValue(SmartLightBlock.POWERED) ? 15 : 0));
    public static final DeferredHolder<Block, SmartDoorBlock> SMART_DOOR = BLOCKS.registerBlock("smart_door", SmartDoorBlock::new, props -> props.strength(2.5f, 4.0f));
    public static final DeferredHolder<Block, AlarmBlock> ALARM = BLOCKS.registerBlock("alarm", AlarmBlock::new, props -> props.strength(1.0f, 3.0f).noCollision());
    public static final DeferredHolder<Block, SolarPanelBlock> SOLAR_PANEL = BLOCKS.registerBlock("solar_panel", SolarPanelBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final DeferredHolder<Block, EnergyStorageBlock> ENERGY_STORAGE = BLOCKS.registerBlock("energy_storage", EnergyStorageBlock::new, props -> props.strength(4.0f, 6.0f).noCollision());
    public static final DeferredHolder<Block, EnergyDisplayBlock> ENERGY_DISPLAY = BLOCKS.registerBlock("energy_display", EnergyDisplayBlock::new, props -> props.strength(1.0f, 3.0f).noCollision());
    public static final DeferredHolder<Block, DroneStationBlock> DRONE_STATION = BLOCKS.registerBlock("drone_station", DroneStationBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, WeatherSensorBlock> WEATHER_SENSOR = BLOCKS.registerBlock("weather_sensor", WeatherSensorBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, WirelessEnergyTransmitterBlock> WIRELESS_ENERGY_TRANSMITTER = BLOCKS.registerBlock("wireless_energy_transmitter", WirelessEnergyTransmitterBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, WirelessEnergyReceiverBlock> WIRELESS_ENERGY_RECEIVER = BLOCKS.registerBlock("wireless_energy_receiver", WirelessEnergyReceiverBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, AutoFarmBlock> AUTOFARM = BLOCKS.registerBlock("auto_farm", AutoFarmBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final DeferredHolder<Block, ItemSensorBlock> ITEM_SENSOR = BLOCKS.registerBlock("item_sensor", ItemSensorBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, SignalAmplifierBlock> SIGNAL_AMPLIFIER = BLOCKS.registerBlock("signal_amplifier", SignalAmplifierBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, FusionReactorBlock> FUSION_REACTOR = BLOCKS.registerBlock("fusion_reactor", FusionReactorBlock::new, props -> props.strength(4.0f, 6.0f).noCollision());
    public static final DeferredHolder<Block, RemoteTriggerBlock> REMOTE_TRIGGER = BLOCKS.registerBlock("remote_trigger", RemoteTriggerBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, CombatDroneStationBlock> COMBAT_DRONE_STATION = BLOCKS.registerBlock("combat_drone_station", CombatDroneStationBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, EnergyCapacitorBlock> ENERGY_CAPACITOR = BLOCKS.registerBlock("energy_capacitor", EnergyCapacitorBlock::new, props -> props.strength(5.0f, 7.0f).noCollision());
    public static final DeferredHolder<Block, EnergyBarrierBlock> ENERGY_BARRIER = BLOCKS.registerBlock("energy_barrier", EnergyBarrierBlock::new, props -> props.strength(1.0f, 3.0f).noCollision());
    public static final DeferredHolder<Block, MobGrinderBlock> MOB_GRINDER = BLOCKS.registerBlock("mob_grinder", MobGrinderBlock::new, props -> props.strength(3.0f, 5.0f).noCollision());
    public static final DeferredHolder<Block, DayNightSwitchBlock> DAY_NIGHT_SWITCH = BLOCKS.registerBlock("day_night_switch", DayNightSwitchBlock::new, props -> props.strength(1.0f, 3.0f).noCollision());
    public static final DeferredHolder<Block, TntRemoteBlock> TNT_REMOTE = BLOCKS.registerBlock("tnt_remote", TntRemoteBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final DeferredHolder<Block, CoalReactorBlock> COAL_REACTOR = BLOCKS.registerBlock("coal_reactor", CoalReactorBlock::new, props -> props.strength(4.0f, 6.0f).noCollision());
    public static final DeferredHolder<Block, LavaReactorBlock> LAVA_REACTOR = BLOCKS.registerBlock("lava_reactor", LavaReactorBlock::new, props -> props.strength(4.0f, 6.0f).noCollision());
    public static final DeferredHolder<Block, WindTurbineBlock> WIND_TURBINE = BLOCKS.registerBlock("wind_turbine", WindTurbineBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final DeferredHolder<Block, WaterTurbineBlock> WATER_TURBINE = BLOCKS.registerBlock("water_turbine", WaterTurbineBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final DeferredHolder<Block, KineticWheelBlock> KINETIC_WHEEL = BLOCKS.registerBlock("kinetic_wheel", KineticWheelBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final DeferredHolder<Block, MiningLaserBlock> MINING_LASER = BLOCKS.registerBlock("mining_laser", MiningLaserBlock::new, props -> props.strength(3.0f, 5.0f).noCollision());
    public static final DeferredHolder<Block, OreDetectorBlock> ORE_DETECTOR = BLOCKS.registerBlock("ore_detector", OreDetectorBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final DeferredHolder<Block, MiningDrillBlock> MINING_DRILL = BLOCKS.registerBlock("mining_drill", MiningDrillBlock::new, props -> props.strength(3.0f, 5.0f).noCollision());

    // Items
    public static final DeferredHolder<Item, RemoteTabletItem> REMOTE_TABLET = ITEMS.registerItem("remote_tablet", RemoteTabletItem::new);
    public static final DeferredHolder<Item, EnergyCellItem> ENERGY_CELL = ITEMS.registerItem("energy_cell", EnergyCellItem::new);
    public static final DeferredHolder<Item, WirelessRemoteItem> WIRELESS_REMOTE = ITEMS.registerItem("wireless_remote", WirelessRemoteItem::new);
    public static final DeferredHolder<Item, PlcProgrammerItem> PLC_PROGRAMMER = ITEMS.registerItem("plc_programmer", PlcProgrammerItem::new);
    public static final DeferredHolder<Item, MiningDroneUpgradeItem> MINING_DRONE_UPGRADE = ITEMS.registerItem("mining_drone_upgrade", MiningDroneUpgradeItem::new);
    public static final DeferredHolder<Item, ExplosiveMiningChargeItem> EXPLOSIVE_MINING_CHARGE = ITEMS.registerItem("explosive_mining_charge", ExplosiveMiningChargeItem::new);
    public static final DeferredHolder<Item, UpgradeCardItem> UPGRADE_CARD_1 = ITEMS.registerItem("upgrade_card_1", props -> new UpgradeCardItem(props, 1));
    public static final DeferredHolder<Item, UpgradeCardItem> UPGRADE_CARD_2 = ITEMS.registerItem("upgrade_card_2", props -> new UpgradeCardItem(props, 2));
    public static final DeferredHolder<Item, UpgradeCardItem> UPGRADE_CARD_3 = ITEMS.registerItem("upgrade_card_3", props -> new UpgradeCardItem(props, 3));
    public static final DeferredHolder<Item, UpgradeCardItem> UPGRADE_CARD_4 = ITEMS.registerItem("upgrade_card_4", props -> new UpgradeCardItem(props, 4));
    public static final DeferredHolder<Item, UpgradeCardItem> UPGRADE_CARD_5 = ITEMS.registerItem("upgrade_card_5", props -> new UpgradeCardItem(props, 5));
    public static final DeferredHolder<Item, Item> REINFORCED_ALLOY = ITEMS.registerItem("reinforced_alloy", Item::new);
    public static final DeferredHolder<Item, Item> ADVANCED_ALLOY = ITEMS.registerItem("advanced_alloy", Item::new);
    public static final DeferredHolder<Item, Item> NANO_ALLOY = ITEMS.registerItem("nano_alloy", Item::new);
    public static final DeferredHolder<Item, Item> QUANTUM_ALLOY = ITEMS.registerItem("quantum_alloy", Item::new);
    public static final DeferredHolder<Item, Item> SINGULARITY_ALLOY = ITEMS.registerItem("singularity_alloy", Item::new);

    // Block items for all blocks (registered after blocks)
    static {
        for (DeferredHolder<Block, ?> holder : BLOCKS.getEntries()) {
            ITEMS.registerSimpleBlockItem(holder.getId().getPath(), holder::get, Item.Properties::new);
        }
    }

    // BlockEntities
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WirelessTransmitterBlockEntity>> WIRELESS_TRANSMITTER_BE =
            BLOCK_ENTITIES.register("wireless_transmitter", () -> new BlockEntityType<>(WirelessTransmitterBlockEntity::new, WIRELESS_TRANSMITTER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WirelessReceiverBlockEntity>> WIRELESS_RECEIVER_BE =
            BLOCK_ENTITIES.register("wireless_receiver", () -> new BlockEntityType<>(WirelessReceiverBlockEntity::new, WIRELESS_RECEIVER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlcControllerBlockEntity>> PLC_CONTROLLER_BE =
            BLOCK_ENTITIES.register("plc_controller", () -> new BlockEntityType<>(PlcControllerBlockEntity::new, PLC_CONTROLLER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProximitySensorBlockEntity>> PROXIMITY_SENSOR_BE =
            BLOCK_ENTITIES.register("proximity_sensor", () -> new BlockEntityType<>(ProximitySensorBlockEntity::new, PROXIMITY_SENSOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LightSensorBlockEntity>> LIGHT_SENSOR_BE =
            BLOCK_ENTITIES.register("light_sensor", () -> new BlockEntityType<>(LightSensorBlockEntity::new, LIGHT_SENSOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarPanelBlockEntity>> SOLAR_PANEL_BE =
            BLOCK_ENTITIES.register("solar_panel", () -> new BlockEntityType<>(SolarPanelBlockEntity::new, SOLAR_PANEL.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyStorageBlockEntity>> ENERGY_STORAGE_BE =
            BLOCK_ENTITIES.register("energy_storage", () -> new BlockEntityType<>(EnergyStorageBlockEntity::new, ENERGY_STORAGE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DroneStationBlockEntity>> DRONE_STATION_BE =
            BLOCK_ENTITIES.register("drone_station", () -> new BlockEntityType<>(DroneStationBlockEntity::new, DRONE_STATION.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WeatherSensorBlockEntity>> WEATHER_SENSOR_BE =
            BLOCK_ENTITIES.register("weather_sensor", () -> new BlockEntityType<>(WeatherSensorBlockEntity::new, WEATHER_SENSOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WirelessEnergyTransmitterBlockEntity>> WIRELESS_ENERGY_TRANSMITTER_BE =
            BLOCK_ENTITIES.register("wireless_energy_transmitter", () -> new BlockEntityType<>(WirelessEnergyTransmitterBlockEntity::new, WIRELESS_ENERGY_TRANSMITTER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WirelessEnergyReceiverBlockEntity>> WIRELESS_ENERGY_RECEIVER_BE =
            BLOCK_ENTITIES.register("wireless_energy_receiver", () -> new BlockEntityType<>(WirelessEnergyReceiverBlockEntity::new, WIRELESS_ENERGY_RECEIVER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoFarmBlockEntity>> AUTOFARM_BE =
            BLOCK_ENTITIES.register("auto_farm", () -> new BlockEntityType<>(AutoFarmBlockEntity::new, AUTOFARM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemSensorBlockEntity>> ITEM_SENSOR_BE =
            BLOCK_ENTITIES.register("item_sensor", () -> new BlockEntityType<>(ItemSensorBlockEntity::new, ITEM_SENSOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SignalAmplifierBlockEntity>> SIGNAL_AMPLIFIER_BE =
            BLOCK_ENTITIES.register("signal_amplifier", () -> new BlockEntityType<>(SignalAmplifierBlockEntity::new, SIGNAL_AMPLIFIER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FusionReactorBlockEntity>> FUSION_REACTOR_BE =
            BLOCK_ENTITIES.register("fusion_reactor", () -> new BlockEntityType<>(FusionReactorBlockEntity::new, FUSION_REACTOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RemoteTriggerBlockEntity>> REMOTE_TRIGGER_BE =
            BLOCK_ENTITIES.register("remote_trigger", () -> new BlockEntityType<>(RemoteTriggerBlockEntity::new, REMOTE_TRIGGER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CombatDroneStationBlockEntity>> COMBAT_DRONE_STATION_BE =
            BLOCK_ENTITIES.register("combat_drone_station", () -> new BlockEntityType<>(CombatDroneStationBlockEntity::new, COMBAT_DRONE_STATION.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyCapacitorBlockEntity>> ENERGY_CAPACITOR_BE =
            BLOCK_ENTITIES.register("energy_capacitor", () -> new BlockEntityType<>(EnergyCapacitorBlockEntity::new, ENERGY_CAPACITOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyBarrierBlockEntity>> ENERGY_BARRIER_BE =
            BLOCK_ENTITIES.register("energy_barrier", () -> new BlockEntityType<>(EnergyBarrierBlockEntity::new, ENERGY_BARRIER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MobGrinderBlockEntity>> MOB_GRINDER_BE =
            BLOCK_ENTITIES.register("mob_grinder", () -> new BlockEntityType<>(MobGrinderBlockEntity::new, MOB_GRINDER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoalReactorBlockEntity>> COAL_REACTOR_BE =
            BLOCK_ENTITIES.register("coal_reactor", () -> new BlockEntityType<>(CoalReactorBlockEntity::new, COAL_REACTOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LavaReactorBlockEntity>> LAVA_REACTOR_BE =
            BLOCK_ENTITIES.register("lava_reactor", () -> new BlockEntityType<>(LavaReactorBlockEntity::new, LAVA_REACTOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindTurbineBlockEntity>> WIND_TURBINE_BE =
            BLOCK_ENTITIES.register("wind_turbine", () -> new BlockEntityType<>(WindTurbineBlockEntity::new, WIND_TURBINE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterTurbineBlockEntity>> WATER_TURBINE_BE =
            BLOCK_ENTITIES.register("water_turbine", () -> new BlockEntityType<>(WaterTurbineBlockEntity::new, WATER_TURBINE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticWheelBlockEntity>> KINETIC_WHEEL_BE =
            BLOCK_ENTITIES.register("kinetic_wheel", () -> new BlockEntityType<>(KineticWheelBlockEntity::new, KINETIC_WHEEL.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MiningLaserBlockEntity>> MINING_LASER_BE =
            BLOCK_ENTITIES.register("mining_laser", () -> new BlockEntityType<>(MiningLaserBlockEntity::new, MINING_LASER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OreDetectorBlockEntity>> ORE_DETECTOR_BE =
            BLOCK_ENTITIES.register("ore_detector", () -> new BlockEntityType<>(OreDetectorBlockEntity::new, ORE_DETECTOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MiningDrillBlockEntity>> MINING_DRILL_BE =
            BLOCK_ENTITIES.register("mining_drill", () -> new BlockEntityType<>(MiningDrillBlockEntity::new, MINING_DRILL.get()));

    // Client-only entity renderer registrations (NeoForge 26.x), created lazily on the client dist.
    // Entities
    public static final DeferredHolder<EntityType<?>, EntityType<MiningDroneEntity>> MINING_DRONE =
            ENTITY_TYPES.register("mining_drone", () -> EntityType.Builder.of(MiningDroneEntity::create, MobCategory.MISC)
                    .sized(0.6f, 0.6f).eyeHeight(0.4f).clientTrackingRange(64).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "mining_drone"))));
    public static final DeferredHolder<EntityType<?>, EntityType<CombatDroneEntity>> COMBAT_DRONE =
            ENTITY_TYPES.register("combat_drone", () -> EntityType.Builder.of(CombatDroneEntity::create, MobCategory.MISC)
                    .sized(0.6f, 0.6f).eyeHeight(0.4f).clientTrackingRange(64).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "combat_drone"))));

    public SmartInfrastructure(IEventBus modEventBus) {
        ModConfig.load(net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get());
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(this::registerPayloads);
        if (FMLEnvironment.getDist().isClient()) {
            modEventBus.addListener(this::onClientRenderers);
        }
        LOGGER.info("SmartInfrastructure 1.5.1 initializing (NeoForge 1.21.1, node-based PLC, wireless redstone + energy)");
        ModIntegration.check();
    }

    private void onClientRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MINING_DRONE.get(), DroneEntityRenderer::new);
        event.registerEntityRenderer(COMBAT_DRONE.get(), CombatDroneEntityRenderer::new);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        Payloads.registerServer(registrar);
        if (FMLEnvironment.getDist().isClient()) {
            net.smartinfrastructure.client.ClientNetwork.registerClient(registrar);
        }
    }

}
