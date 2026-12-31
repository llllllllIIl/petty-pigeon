package yna.pettypigeon.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.Heightmap;
import yna.pettypigeon.PettyPigeon;
import yna.pettypigeon.Pigeon;

public class PettyPigeonFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PettyPigeon.registerAll(new PettyPigeon.Registrar() {
            @Override
            public <T> void register(Registry<T> registry, String name, T value) {
                Registry.register(registry, PettyPigeon.id(name), value);
            }
        });
        FabricDefaultAttributeRegistry.register(PettyPigeon.PIGEON, Pigeon.createAttributes());
        SpawnPlacements.register(PettyPigeon.PIGEON, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Pigeon::canSpawn);
        BiomeModifications.addSpawn(BiomeSelectors.tag(PettyPigeon.HAS_PIGEONS), MobCategory.CREATURE, PettyPigeon.PIGEON, 8, 3, 6);
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(tab -> tab.accept(PettyPigeon.SPAWN_EGG));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(tab -> tab.accept(PettyPigeon.DROPPING_ITEM));
    }
}
