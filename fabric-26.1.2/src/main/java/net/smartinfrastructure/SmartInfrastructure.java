package net.smartinfrastructure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.smartinfrastructure.block.*;
import net.smartinfrastructure.blockentity.*;
import net.smartinfrastructure.entity.CombatDroneEntity;
import net.smartinfrastructure.entity.MiningDroneEntity;
import net.smartinfrastructure.item.*;
import net.smartinfrastructure.network.Payloads;

public class SmartInfrastructure implements ModInitializer {
    public static final String MOD_ID = "smartinfrastructure";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    // Blocks (DeferredHolder)
    public static final WirelessTransmitterBlock WIRELESS_TRANSMITTER = registerBlock("wireless_transmitter", WirelessTransmitterBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final WirelessReceiverBlock WIRELESS_RECEIVER = registerBlock("wireless_receiver", WirelessReceiverBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final PlcControllerBlock PLC_CONTROLLER = registerBlock("plc_controller", PlcControllerBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final ProximitySensorBlock PROXIMITY_SENSOR = registerBlock("proximity_sensor", ProximitySensorBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final LightSensorBlock LIGHT_SENSOR = registerBlock("light_sensor", LightSensorBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final SmartLightBlock SMART_LIGHT = registerBlock("smart_light", SmartLightBlock::new, props -> props.strength(1.0f, 3.0f).noCollision().lightLevel(state -> state.getValue(SmartLightBlock.POWERED) ? 15 : 0));
    public static final SmartDoorBlock SMART_DOOR = registerBlock("smart_door", SmartDoorBlock::new, props -> props.strength(2.5f, 4.0f));
    public static final AlarmBlock ALARM = registerBlock("alarm", AlarmBlock::new, props -> props.strength(1.0f, 3.0f).noCollision());
    public static final SolarPanelBlock SOLAR_PANEL = registerBlock("solar_panel", SolarPanelBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final EnergyStorageBlock ENERGY_STORAGE = registerBlock("energy_storage", EnergyStorageBlock::new, props -> props.strength(4.0f, 6.0f).noCollision());
    public static final EnergyDisplayBlock ENERGY_DISPLAY = registerBlock("energy_display", EnergyDisplayBlock::new, props -> props.strength(1.0f, 3.0f).noCollision());
    public static final DroneStationBlock DRONE_STATION = registerBlock("drone_station", DroneStationBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final WeatherSensorBlock WEATHER_SENSOR = registerBlock("weather_sensor", WeatherSensorBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final WirelessEnergyTransmitterBlock WIRELESS_ENERGY_TRANSMITTER = registerBlock("wireless_energy_transmitter", WirelessEnergyTransmitterBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final WirelessEnergyReceiverBlock WIRELESS_ENERGY_RECEIVER = registerBlock("wireless_energy_receiver", WirelessEnergyReceiverBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final AutoFarmBlock AUTOFARM = registerBlock("auto_farm", AutoFarmBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final ItemSensorBlock ITEM_SENSOR = registerBlock("item_sensor", ItemSensorBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final SignalAmplifierBlock SIGNAL_AMPLIFIER = registerBlock("signal_amplifier", SignalAmplifierBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final FusionReactorBlock FUSION_REACTOR = registerBlock("fusion_reactor", FusionReactorBlock::new, props -> props.strength(4.0f, 6.0f).noCollision());
    public static final RemoteTriggerBlock REMOTE_TRIGGER = registerBlock("remote_trigger", RemoteTriggerBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final CombatDroneStationBlock COMBAT_DRONE_STATION = registerBlock("combat_drone_station", CombatDroneStationBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final EnergyCapacitorBlock ENERGY_CAPACITOR = registerBlock("energy_capacitor", EnergyCapacitorBlock::new, props -> props.strength(5.0f, 7.0f).noCollision());
    public static final EnergyBarrierBlock ENERGY_BARRIER = registerBlock("energy_barrier", EnergyBarrierBlock::new, props -> props.strength(1.0f, 3.0f).noCollision());
    public static final MobGrinderBlock MOB_GRINDER = registerBlock("mob_grinder", MobGrinderBlock::new, props -> props.strength(3.0f, 5.0f).noCollision());
    public static final DayNightSwitchBlock DAY_NIGHT_SWITCH = registerBlock("day_night_switch", DayNightSwitchBlock::new, props -> props.strength(1.0f, 3.0f).noCollision());
    public static final TntRemoteBlock TNT_REMOTE = registerBlock("tnt_remote", TntRemoteBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final CoalReactorBlock COAL_REACTOR = registerBlock("coal_reactor", CoalReactorBlock::new, props -> props.strength(4.0f, 6.0f).noCollision());
    public static final LavaReactorBlock LAVA_REACTOR = registerBlock("lava_reactor", LavaReactorBlock::new, props -> props.strength(4.0f, 6.0f).noCollision());
    public static final WindTurbineBlock WIND_TURBINE = registerBlock("wind_turbine", WindTurbineBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final WaterTurbineBlock WATER_TURBINE = registerBlock("water_turbine", WaterTurbineBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final KineticWheelBlock KINETIC_WHEEL = registerBlock("kinetic_wheel", KineticWheelBlock::new, props -> props.strength(2.0f, 4.0f).noCollision());
    public static final MiningLaserBlock MINING_LASER = registerBlock("mining_laser", MiningLaserBlock::new, props -> props.strength(3.0f, 5.0f).noCollision());
    public static final OreDetectorBlock ORE_DETECTOR = registerBlock("ore_detector", OreDetectorBlock::new, props -> props.strength(3.5f, 5.5f).noCollision());
    public static final MiningDrillBlock MINING_DRILL = registerBlock("mining_drill", MiningDrillBlock::new, props -> props.strength(3.0f, 5.0f).noCollision());

    // Items
    public static final RemoteTabletItem REMOTE_TABLET = registerItem("remote_tablet", RemoteTabletItem::new);
    public static final EnergyCellItem ENERGY_CELL = registerItem("energy_cell", EnergyCellItem::new);
    public static final WirelessRemoteItem WIRELESS_REMOTE = registerItem("wireless_remote", WirelessRemoteItem::new);
    public static final PlcProgrammerItem PLC_PROGRAMMER = registerItem("plc_programmer", PlcProgrammerItem::new);
    public static final MiningDroneUpgradeItem MINING_DRONE_UPGRADE = registerItem("mining_drone_upgrade", MiningDroneUpgradeItem::new);
    public static final ExplosiveMiningChargeItem EXPLOSIVE_MINING_CHARGE = registerItem("explosive_mining_charge", ExplosiveMiningChargeItem::new);
    public static final UpgradeCardItem UPGRADE_CARD_1 = registerItem("upgrade_card_1", props -> new UpgradeCardItem(props, 1));
    public static final UpgradeCardItem UPGRADE_CARD_2 = registerItem("upgrade_card_2", props -> new UpgradeCardItem(props, 2));
    public static final UpgradeCardItem UPGRADE_CARD_3 = registerItem("upgrade_card_3", props -> new UpgradeCardItem(props, 3));
    public static final UpgradeCardItem UPGRADE_CARD_4 = registerItem("upgrade_card_4", props -> new UpgradeCardItem(props, 4));
    public static final UpgradeCardItem UPGRADE_CARD_5 = registerItem("upgrade_card_5", props -> new UpgradeCardItem(props, 5));
    public static final Item REINFORCED_ALLOY = registerItem("reinforced_alloy", Item::new);
    public static final Item ADVANCED_ALLOY = registerItem("advanced_alloy", Item::new);
    public static final Item NANO_ALLOY = registerItem("nano_alloy", Item::new);
    public static final Item QUANTUM_ALLOY = registerItem("quantum_alloy", Item::new);
    public static final Item SINGULARITY_ALLOY = registerItem("singularity_alloy", Item::new);

    // BlockEntities
    public static final BlockEntityType<WirelessTransmitterBlockEntity> WIRELESS_TRANSMITTER_BE = registerBlockEntity("wireless_transmitter", WirelessTransmitterBlockEntity::new, WIRELESS_TRANSMITTER);
    public static final BlockEntityType<WirelessReceiverBlockEntity> WIRELESS_RECEIVER_BE = registerBlockEntity("wireless_receiver", WirelessReceiverBlockEntity::new, WIRELESS_RECEIVER);
    public static final BlockEntityType<PlcControllerBlockEntity> PLC_CONTROLLER_BE = registerBlockEntity("plc_controller", PlcControllerBlockEntity::new, PLC_CONTROLLER);
    public static final BlockEntityType<ProximitySensorBlockEntity> PROXIMITY_SENSOR_BE = registerBlockEntity("proximity_sensor", ProximitySensorBlockEntity::new, PROXIMITY_SENSOR);
    public static final BlockEntityType<LightSensorBlockEntity> LIGHT_SENSOR_BE = registerBlockEntity("light_sensor", LightSensorBlockEntity::new, LIGHT_SENSOR);
    public static final BlockEntityType<SolarPanelBlockEntity> SOLAR_PANEL_BE = registerBlockEntity("solar_panel", SolarPanelBlockEntity::new, SOLAR_PANEL);
    public static final BlockEntityType<EnergyStorageBlockEntity> ENERGY_STORAGE_BE = registerBlockEntity("energy_storage", EnergyStorageBlockEntity::new, ENERGY_STORAGE);
    public static final BlockEntityType<DroneStationBlockEntity> DRONE_STATION_BE = registerBlockEntity("drone_station", DroneStationBlockEntity::new, DRONE_STATION);
    public static final BlockEntityType<WeatherSensorBlockEntity> WEATHER_SENSOR_BE = registerBlockEntity("weather_sensor", WeatherSensorBlockEntity::new, WEATHER_SENSOR);
    public static final BlockEntityType<WirelessEnergyTransmitterBlockEntity> WIRELESS_ENERGY_TRANSMITTER_BE = registerBlockEntity("wireless_energy_transmitter", WirelessEnergyTransmitterBlockEntity::new, WIRELESS_ENERGY_TRANSMITTER);
    public static final BlockEntityType<WirelessEnergyReceiverBlockEntity> WIRELESS_ENERGY_RECEIVER_BE = registerBlockEntity("wireless_energy_receiver", WirelessEnergyReceiverBlockEntity::new, WIRELESS_ENERGY_RECEIVER);
    public static final BlockEntityType<AutoFarmBlockEntity> AUTOFARM_BE = registerBlockEntity("auto_farm", AutoFarmBlockEntity::new, AUTOFARM);
    public static final BlockEntityType<ItemSensorBlockEntity> ITEM_SENSOR_BE = registerBlockEntity("item_sensor", ItemSensorBlockEntity::new, ITEM_SENSOR);
    public static final BlockEntityType<SignalAmplifierBlockEntity> SIGNAL_AMPLIFIER_BE = registerBlockEntity("signal_amplifier", SignalAmplifierBlockEntity::new, SIGNAL_AMPLIFIER);
    public static final BlockEntityType<FusionReactorBlockEntity> FUSION_REACTOR_BE = registerBlockEntity("fusion_reactor", FusionReactorBlockEntity::new, FUSION_REACTOR);
    public static final BlockEntityType<RemoteTriggerBlockEntity> REMOTE_TRIGGER_BE = registerBlockEntity("remote_trigger", RemoteTriggerBlockEntity::new, REMOTE_TRIGGER);
    public static final BlockEntityType<CombatDroneStationBlockEntity> COMBAT_DRONE_STATION_BE = registerBlockEntity("combat_drone_station", CombatDroneStationBlockEntity::new, COMBAT_DRONE_STATION);
    public static final BlockEntityType<EnergyCapacitorBlockEntity> ENERGY_CAPACITOR_BE = registerBlockEntity("energy_capacitor", EnergyCapacitorBlockEntity::new, ENERGY_CAPACITOR);
    public static final BlockEntityType<EnergyBarrierBlockEntity> ENERGY_BARRIER_BE = registerBlockEntity("energy_barrier", EnergyBarrierBlockEntity::new, ENERGY_BARRIER);
    public static final BlockEntityType<MobGrinderBlockEntity> MOB_GRINDER_BE = registerBlockEntity("mob_grinder", MobGrinderBlockEntity::new, MOB_GRINDER);
    public static final BlockEntityType<CoalReactorBlockEntity> COAL_REACTOR_BE = registerBlockEntity("coal_reactor", CoalReactorBlockEntity::new, COAL_REACTOR);
    public static final BlockEntityType<LavaReactorBlockEntity> LAVA_REACTOR_BE = registerBlockEntity("lava_reactor", LavaReactorBlockEntity::new, LAVA_REACTOR);
    public static final BlockEntityType<WindTurbineBlockEntity> WIND_TURBINE_BE = registerBlockEntity("wind_turbine", WindTurbineBlockEntity::new, WIND_TURBINE);
    public static final BlockEntityType<WaterTurbineBlockEntity> WATER_TURBINE_BE = registerBlockEntity("water_turbine", WaterTurbineBlockEntity::new, WATER_TURBINE);
    public static final BlockEntityType<KineticWheelBlockEntity> KINETIC_WHEEL_BE = registerBlockEntity("kinetic_wheel", KineticWheelBlockEntity::new, KINETIC_WHEEL);
    public static final BlockEntityType<MiningLaserBlockEntity> MINING_LASER_BE = registerBlockEntity("mining_laser", MiningLaserBlockEntity::new, MINING_LASER);
    public static final BlockEntityType<OreDetectorBlockEntity> ORE_DETECTOR_BE = registerBlockEntity("ore_detector", OreDetectorBlockEntity::new, ORE_DETECTOR);
    public static final BlockEntityType<MiningDrillBlockEntity> MINING_DRILL_BE = registerBlockEntity("mining_drill", MiningDrillBlockEntity::new, MINING_DRILL);

    // Entities
    public static final EntityType<MiningDroneEntity> MINING_DRONE =
            Registry.register(BuiltInRegistries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "mining_drone"),
                    EntityType.Builder.of(MiningDroneEntity::create, MobCategory.MISC)
                    .sized(0.6f, 0.6f).eyeHeight(0.4f).clientTrackingRange(64).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, net.minecraft.resources.Identifier.fromNamespaceAndPath(MOD_ID, "mining_drone"))));
    public static final EntityType<CombatDroneEntity> COMBAT_DRONE =
            Registry.register(BuiltInRegistries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "combat_drone"),
                    EntityType.Builder.of(CombatDroneEntity::create, MobCategory.MISC)
                    .sized(0.6f, 0.6f).eyeHeight(0.4f).clientTrackingRange(64).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, net.minecraft.resources.Identifier.fromNamespaceAndPath(MOD_ID, "combat_drone"))));

    @Override
    public void onInitialize() {
        ModConfig.load(FabricLoader.getInstance().getGameDir().resolve("config"));
        Payloads.registerServer();
        LOGGER.info("SmartInfrastructure 1.5.0 initializing (Fabric 26.4.1, node-based PLC, wireless redstone + energy)");
        ModIntegration.check();
    }

    private static <T extends Block> T registerBlock(String name,
            java.util.function.Function<net.minecraft.world.level.block.state.BlockBehaviour.Properties, T> factory,
            java.util.function.Function<net.minecraft.world.level.block.state.BlockBehaviour.Properties, net.minecraft.world.level.block.state.BlockBehaviour.Properties> propsFn) {
        ResourceKey<Block> key = ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, name));
        T block = factory.apply(propsFn.apply(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().setId(key)));
        Registry.register(BuiltInRegistries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, name), block);
        Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name), new BlockItem(block, new Item.Properties().setId(ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name)))));
        return block;
    }

    private static <T extends Item> T registerItem(String name,
            java.util.function.Function<Item.Properties, T> factory) {
        T item = factory.apply(new Item.Properties().setId(ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name))));
        Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name), item);
        return item;
    }

    private static <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(String name,
            java.util.function.BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        // 26.1.2 has no public BlockEntityType constructor and its BlockEntitySupplier type is private;
        // invoke the internal register(String, supplier, blocks) via reflection with a dynamic proxy.
        try {
            Class<?> supplierClass = null;
            for (Class<?> c : BlockEntityType.class.getDeclaredClasses()) {
                if (c.getSimpleName().equals("BlockEntitySupplier")) { supplierClass = c; break; }
            }
            if (supplierClass == null) throw new IllegalStateException("BlockEntitySupplier not found");
            Object supplier = java.lang.reflect.Proxy.newProxyInstance(BlockEntityType.class.getClassLoader(),
                    new Class<?>[]{supplierClass},
                    (proxy, method, args) -> factory.apply((BlockPos) args[0], (BlockState) args[1]));
            var method = BlockEntityType.class.getDeclaredMethod("register", String.class, supplierClass, Block[].class);
            method.setAccessible(true);
            @SuppressWarnings("unchecked")
            BlockEntityType<T> type = (BlockEntityType<T>) method.invoke(null, MOD_ID + ":" + name, supplier, blocks);
            return type;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to register block entity type " + name, e);
        }
    }

}