// SmartInfrastructure KubeJS example (server_scripts).
// All SmartInfrastructure items/blocks are vanilla registry entries by id,
// so no SmartInfrastructure-specific KubeJS API is needed.

serverEvents.recipes(event => {
    // Cheaper solar panel for modpacks that balance energy down.
    event.remove({ id: 'smartinfrastructure:solar_panel' });
    event.shaped('smartinfrastructure:solar_panel', [
        'GGG', 'GLG', 'GGG'
    ], {
        G: 'minecraft:glass',
        L: 'minecraft:redstone_lamp'
    });

    // Bulk energy cell recipe (8x energy_cell from 1 iron block + redstone).
    event.shaped(Item.of('smartinfrastructure:energy_cell', 8), [
        'IRI', 'IRI', 'IRI'
    ], {
        I: 'minecraft:iron_ingot',
        R: 'minecraft:redstone'
    });
});

// Ore registration for mining drones / ore detector is done in-game via
// SmartInfrastructureAPI.registerOre (third-party mods). KubeJS users can
// instead tag ores and use the OreBlocks registry indirectly: any block in
// the #forge:ores tag is considered an ore by the ore detector.
