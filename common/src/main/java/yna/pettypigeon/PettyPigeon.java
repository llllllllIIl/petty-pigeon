package yna.pettypigeon;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootTable;

/** Everything the mod adds to the game. Each loader calls {@link #registerAll} in its own way. */
public final class PettyPigeon {
    public static final String MOD_ID = "pettypigeon";

    public static final EntityType<Pigeon> PIGEON = EntityType.Builder.of(Pigeon::new, MobCategory.CREATURE)
            .sized(0.45F, 0.65F).eyeHeight(0.55F).clientTrackingRange(8).build("pigeon");
    public static final EntityType<Dropping> DROPPING = EntityType.Builder.<Dropping>of(Dropping::new, MobCategory.MISC)
            .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(5).build("dropping");

    public static final Item DROPPING_ITEM = new DroppingItem(new Item.Properties());
    public static final Item SPAWN_EGG = new SpawnEggItem(PIGEON, 0x8D99A6, 0x3F7D63, new Item.Properties());
    public static final MobEffect SPLATTERED = new SplatteredEffect();

    public static final SoundEvent COO = sound("coo");
    public static final SoundEvent GRUMBLE = sound("grumble");
    public static final SoundEvent SPLAT = sound("splat");

    public static final TagKey<Item> PIGEON_FOOD = TagKey.create(Registries.ITEM, id("pigeon_food"));
    public static final TagKey<Biome> HAS_PIGEONS = TagKey.create(Registries.BIOME, id("has_pigeons"));
    public static final ResourceKey<LootTable> GIFTS = ResourceKey.create(Registries.LOOT_TABLE, id("gameplay/pigeon_gift"));

    private PettyPigeon() {}

    public interface Registrar {
        <T> void register(Registry<T> registry, String name, T value);
    }

    public static void registerAll(Registrar registrar) {
        registrar.register(BuiltInRegistries.ENTITY_TYPE, "pigeon", PIGEON);
        registrar.register(BuiltInRegistries.ENTITY_TYPE, "dropping", DROPPING);
        registrar.register(BuiltInRegistries.ITEM, "dropping", DROPPING_ITEM);
        registrar.register(BuiltInRegistries.ITEM, "pigeon_spawn_egg", SPAWN_EGG);
        registrar.register(BuiltInRegistries.MOB_EFFECT, "splattered", SPLATTERED);
        registrar.register(BuiltInRegistries.SOUND_EVENT, "coo", COO);
        registrar.register(BuiltInRegistries.SOUND_EVENT, "grumble", GRUMBLE);
        registrar.register(BuiltInRegistries.SOUND_EVENT, "splat", SPLAT);
    }

    public static Holder<MobEffect> splattered() {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(SPLATTERED);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private static SoundEvent sound(String name) {
        return SoundEvent.createVariableRangeEvent(id(name));
    }
}
