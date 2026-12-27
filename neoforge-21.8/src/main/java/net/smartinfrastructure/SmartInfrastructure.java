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
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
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

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, MOD_ID);

    // Blocks (DeferredHolder)
    public static final DeferredHolder<Block, WirelessTransmitterBlock> WIRELESS_TRANSMITTER = BLOCKS.register("wireless_transmitter", () -> new WirelessTransmitterBlock());
    public static final DeferredHolder<Block, WirelessReceiverBlock> WIRELESS_RECEIVER = BLOCKS.register("wireless_receiver", () -> new WirelessReceiverBlock());
    public static final DeferredHolder<Block, PlcControllerBlock> PLC_CONTROLLER = BLOCKS.register("plc_controller", () -> new PlcControllerBlock());
    public static final DeferredHolder<Block, ProximitySensorBlock> PROXIMITY_SENSOR = BLOCKS.register("proximity_sensor", () -> new ProximitySensorBlock());
    public static final DeferredHolder<Block, LightSensorBlock> LIGHT_SENSOR = BLOCKS.register("light_sensor", () -> new LightSensorBlock());
    public static final DeferredHolder<Block, SmartLightBlock> SMART_LIGHT = BLOCKS.register("smart_light", () -> new SmartLightBlock());
    public static final DeferredHolder<Block, SmartDoorBlock> SMART_DOOR = BLOCKS.register("smart_door", () -> new SmartDoorBlock());
    public static final DeferredHolder<Block, AlarmBlock> ALARM = BLOCKS.register("alarm", () -> new AlarmBlock());
    public static final DeferredHolder<Block, SolarPanelBlock> SOLAR_PANEL = BLOCKS.register("solar_panel", () -> new SolarPanelBlock());
    public static final DeferredHolder<Block, EnergyStorageBlock> ENERGY_STORAGE = BLOCKS.register("energy_storage", () -> new EnergyStorageBlock());
    public static final DeferredHolder<Block, EnergyDisplayBlock> ENERGY_DISPLAY = BLOCKS.register("energy_display", () -> new EnergyDisplayBlock());
    public static final DeferredHolder<Block, DroneStationBlock> DRONE_STATION = BLOCKS.register("drone_station", () -> new DroneStationBlock());
    public static final DeferredHolder<Block, WeatherSensorBlock> WEATHER_SENSOR = BLOCKS.register("weather_sensor", () -> new WeatherSensorBlock());
    public static final DeferredHolder<Block, WirelessEnergyTransmitterBlock> WIRELESS_ENERGY_TRANSMITTER = BLOCKS.register("wireless_energy_transmitter", () -> new WirelessEnergyTransmitterBlock());
    public static final DeferredHolder<Block, WirelessEnergyReceiverBlock> WIRELESS_ENERGY_RECEIVER = BLOCKS.register("wireless_energy_receiver", () -> new WirelessEnergyReceiverBlock());
    public static final DeferredHolder<Block, AutoFarmBlock> AUTOFARM = BLOCKS.register("auto_farm", () -> new AutoFarmBlock());
    public static final DeferredHolder<Block, ItemSensorBlock> ITEM_SENSOR = BLOCKS.register("item_sensor", () -> new ItemSensorBlock());
    public static final DeferredHolder<Block, SignalAmplifierBlock> SIGNAL_AMPLIFIER = BLOCKS.register("signal_amplifier", () -> new SignalAmplifierBlock());
    public static final DeferredHolder<Block, FusionReactorBlock> FUSION_REACTOR = BLOCKS.register("fusion_reactor", () -> new FusionReactorBlock());
    public static final DeferredHolder<Block, RemoteTriggerBlock> REMOTE_TRIGGER = BLOCKS.register("remote_trigger", () -> new RemoteTriggerBlock());
    public static final DeferredHolder<Block, CombatDroneStationBlock> COMBAT_DRONE_STATION = BLOCKS.register("combat_drone_station", () -> new CombatDroneStationBlock());
    public static final DeferredHolder<Block, EnergyCapacitorBlock> ENERGY_CAPACITOR = BLOCKS.register("energy_capacitor", () -> new EnergyCapacitorBlock());
    public static final DeferredHolder<Block, EnergyBarrierBlock> ENERGY_BARRIER = BLOCKS.register("energy_barrier", () -> new EnergyBarrierBlock());
    public static final DeferredHolder<Block, MobGrinderBlock> MOB_GRINDER = BLOCKS.register("mob_grinder", () -> new MobGrinderBlock());
    public static final DeferredHolder<Block, DayNightSwitchBlock> DAY_NIGHT_SWITCH = BLOCKS.register("day_night_switch", () -> new DayNightSwitchBlock());
    public static final DeferredHolder<Block, TntRemoteBlock> TNT_REMOTE = BLOCKS.register("tnt_remote", () -> new TntRemoteBlock());
    public static final DeferredHolder<Block, CoalReactorBlock> COAL_REACTOR = BLOCKS.register("coal_reactor", () -> new CoalReactorBlock());
    public static final DeferredHolder<Block, LavaReactorBlock> LAVA_REACTOR = BLOCKS.register("lava_reactor", () -> new LavaReactorBlock());
    public static final DeferredHolder<Block, WindTurbineBlock> WIND_TURBINE = BLOCKS.register("wind_turbine", () -> new WindTurbineBlock());
    public static final DeferredHolder<Block, WaterTurbineBlock> WATER_TURBINE = BLOCKS.register("water_turbine", () -> new WaterTurbineBlock());
    public static final DeferredHolder<Block, KineticWheelBlock> KINETIC_WHEEL = BLOCKS.register("kinetic_wheel", () -> new KineticWheelBlock());
    public static final DeferredHolder<Block, MiningLaserBlock> MINING_LASER = BLOCKS.register("mining_laser", () -> new MiningLaserBlock());
    public static final DeferredHolder<Block, OreDetectorBlock> ORE_DETECTOR = BLOCKS.register("ore_detector", () -> new OreDetectorBlock());
    public static final DeferredHolder<Block, MiningDrillBlock> MINING_DRILL = BLOCKS.register("mining_drill", () -> new MiningDrillBlock());

    // Items
    public static final DeferredHolder<Item, RemoteTabletItem> REMOTE_TABLET = ITEMS.register("remote_tablet", () -> new RemoteTabletItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "remote_tablet")))));
    public static final DeferredHolder<Item, EnergyCellItem> ENERGY_CELL = ITEMS.register("energy_cell", () -> new EnergyCellItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "energy_cell")))));
    public static final DeferredHolder<Item, WirelessRemoteItem> WIRELESS_REMOTE = ITEMS.register("wireless_remote", () -> new WirelessRemoteItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "wireless_remote")))));
    public static final DeferredHolder<Item, PlcProgrammerItem> PLC_PROGRAMMER = ITEMS.register("plc_programmer", () -> new PlcProgrammerItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "plc_programmer")))));
    public static final DeferredHolder<Item, MiningDroneUpgradeItem> MINING_DRONE_UPGRADE = ITEMS.register("mining_drone_upgrade", () -> new MiningDroneUpgradeItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "mining_drone_upgrade")))));
    public static final DeferredHolder<Item, ExplosiveMiningChargeItem> EXPLOSIVE_MINING_CHARGE = ITEMS.register("explosive_mining_charge", () -> new ExplosiveMiningChargeItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "explosive_mining_charge")))));
    public static final DeferredHolder<Item, UpgradeCardItem> UPGRADE_CARD_1 = ITEMS.register("upgrade_card_1", () -> new UpgradeCardItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "upgrade_card_1"))), 1));
    public static final DeferredHolder<Item, UpgradeCardItem> UPGRADE_CARD_2 = ITEMS.register("upgrade_card_2", () -> new UpgradeCardItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "upgrade_card_2"))), 2));
    public static final DeferredHolder<Item, UpgradeCardItem> UPGRADE_CARD_3 = ITEMS.register("upgrade_card_3", () -> new UpgradeCardItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "upgrade_card_3"))), 3));
    public static final DeferredHolder<Item, UpgradeCardItem> UPGRADE_CARD_4 = ITEMS.register("upgrade_card_4", () -> new UpgradeCardItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "upgrade_card_4"))), 4));
    public static final DeferredHolder<Item, UpgradeCardItem> UPGRADE_CARD_5 = ITEMS.register("upgrade_card_5", () -> new UpgradeCardItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "upgrade_card_5"))), 5));
    public static final DeferredHolder<Item, Item> REINFORCED_ALLOY = ITEMS.register("reinforced_alloy", () -> new Item(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "reinforced_alloy")))));
    public static final DeferredHolder<Item, Item> ADVANCED_ALLOY = ITEMS.register("advanced_alloy", () -> new Item(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "advanced_alloy")))));
    public static final DeferredHolder<Item, Item> NANO_ALLOY = ITEMS.register("nano_alloy", () -> new Item(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "nano_alloy")))));
    public static final DeferredHolder<Item, Item> QUANTUM_ALLOY = ITEMS.register("quantum_alloy", () -> new Item(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "quantum_alloy")))));
    public static final DeferredHolder<Item, Item> SINGULARITY_ALLOY = ITEMS.register("singularity_alloy", () -> new Item(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "singularity_alloy")))));

    // Block items for all blocks (registered after blocks)
    static {
        for (DeferredHolder<Block, ?> holder : BLOCKS.getEntries()) {
            ITEMS.register(holder.getId().getPath(), () -> new BlockItem(holder.get(), new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, holder.getId()))));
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
        if (FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(this::onClientRenderers);
        }
        LOGGER.info("SmartInfrastructure 1.5.0 initializing (NeoForge 1.21.1, node-based PLC, wireless redstone + energy)");
        ModIntegration.check();
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        Payloads.registerServer(registrar);
        if (FMLEnvironment.dist.isClient()) {
            net.smartinfrastructure.client.ClientNetwork.registerClient(registrar);
        }
    }

    private void onClientRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MINING_DRONE.get(), DroneEntityRenderer::new);
        event.registerEntityRenderer(COMBAT_DRONE.get(), CombatDroneEntityRenderer::new);
    }
}
