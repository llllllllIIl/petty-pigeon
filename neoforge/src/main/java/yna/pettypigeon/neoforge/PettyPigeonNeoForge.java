package yna.pettypigeon.neoforge;

import net.minecraft.core.Registry;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import yna.pettypigeon.PettyPigeon;
import yna.pettypigeon.Pigeon;

/** Where pigeons appear is decided by data/pettypigeon/neoforge/biome_modifier/pigeon_spawns.json. */
@Mod(PettyPigeon.MOD_ID)
public class PettyPigeonNeoForge {
    public PettyPigeonNeoForge(IEventBus bus) {
        bus.addListener(this::register);
        bus.addListener(this::attributes);
        bus.addListener(this::spawnPlacements);
        bus.addListener(this::creativeTabs);
    }

    /** NeoForge fires this event once per registry, and ignores the entries that belong to the others. */
    private void register(RegisterEvent event) {
        PettyPigeon.registerAll(new PettyPigeon.Registrar() {
            @Override
            public <T> void register(Registry<T> registry, String name, T value) {
                event.register(registry.key(), PettyPigeon.id(name), () -> value);
            }
        });
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(PettyPigeon.PIGEON, Pigeon.createAttributes().build());
    }

    private void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(PettyPigeon.PIGEON, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Pigeon::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) event.accept(PettyPigeon.SPAWN_EGG);
        if (event.getTabKey() == CreativeModeTabs.COMBAT) event.accept(PettyPigeon.DROPPING_ITEM);
    }
}
