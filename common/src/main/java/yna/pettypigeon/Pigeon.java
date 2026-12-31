package yna.pettypigeon;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import yna.pettypigeon.goal.BombingRunGoal;
import yna.pettypigeon.goal.GiveGiftGoal;
import yna.pettypigeon.goal.StealGoal;

/** A pigeon that remembers. What it thinks of you is in {@link Grudges}, what it does about it is in the goals. */
public class Pigeon extends PathfinderMob implements FlyingAnimal, GeoEntity {
    private static final double SIGHT = 24;
    private static final double GOSSIP_RANGE = 16;
    private static final int FORGIVE_EVERY = 20 * 20;
    private static final int KEEPS_LOOT_FOR = 40 * 20;

    /** The client only needs one thing: is this bird angry at somebody nearby? It changes the face and the posture. */
    private static final EntityDataAccessor<Boolean> GRUMPY = SynchedEntityData.defineId(Pigeon.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);
    private final Grudges grudges = new Grudges();
    private int lootTicksLeft;

    public Pigeon(EntityType<? extends Pigeon> type, Level level) {
        super(type, level);
        moveControl = new FlyingMoveControl(this, 10, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FLYING_SPEED, 0.6);
    }

    public static boolean canSpawn(EntityType<Pigeon> type, LevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON) && level.getRawBrightness(pos, 0) > 8;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.4));
        goalSelector.addGoal(2, new StealGoal(this));
        goalSelector.addGoal(3, new BombingRunGoal(this));
        goalSelector.addGoal(4, new TemptGoal(this, 1, food -> food.is(PettyPigeon.PIGEON_FOOD), false));
        goalSelector.addGoal(5, new GiveGiftGoal(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 1));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    // ---- Memory ----

    public Grudges grudges() {
        return grudges;
    }

    /** The player this pigeon hates the most, among the ones it can recognise nearby. */
    @Nullable
    public Player findVictim() {
        return playersItKnows().stream()
                .filter(player -> grudges.mood(player.getUUID()).wantsRevenge())
                .min(Comparator.comparingInt(player -> grudges.score(player.getUUID()))).orElse(null);
    }

    @Nullable
    public Player findFriend() {
        return playersItKnows().stream()
                .filter(player -> grudges.mood(player.getUUID()) == Mood.FRIEND)
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
    }

    /** Pigeons remember faces. Put a carved pumpkin on yours and they have no idea who you are. */
    private List<Player> playersItKnows() {
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(SIGHT), player ->
                EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)
                        && !player.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide && source.getEntity() instanceof Player player) {
            grudges.hitBy(player.getUUID());
            dropLoot();
            for (Pigeon witness : level().getEntitiesOfClass(Pigeon.class, getBoundingBox().inflate(GOSSIP_RANGE), other -> other != this)) {
                witness.grudges.sawAttack(player.getUUID(), isDeadOrDying());
            }
        }
        return hurt;
    }

    /** Before the normal death, because that one drops nothing on servers where mob drops are off. */
    @Override
    public void die(DamageSource source) {
        dropLoot();
        super.die(source);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack food = player.getItemInHand(hand);
        if (!food.is(PettyPigeon.PIGEON_FOOD)) return super.mobInteract(player, hand);
        if (level() instanceof ServerLevel) {
            food.consume(1, player);
            heal(2);
            grudges.fedBy(player.getUUID());
            dropLoot(); // bread is also how you pay the ransom
            triggerAnim("action", "peck");
            Mood mood = grudges.mood(player.getUUID());
            puff(mood.wantsRevenge() ? ParticleTypes.ANGRY_VILLAGER : ParticleTypes.HEART);
            player.displayClientMessage(Component.translatable("message.pettypigeon.fed." + mood.name().toLowerCase(Locale.ROOT)), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % FORGIVE_EVERY == 0) grudges.forgiveALittle();
        if (tickCount % 20 == 0) entityData.set(GRUMPY, findVictim() != null);
        if (isCarryingLoot() && --lootTicksLeft <= 0) dropLoot();
        if (isFlying() && random.nextInt(2400) == 0) letGo(); // no hard feelings, it is just a pigeon
    }

    // ---- Revenge ----

    public void letGo() {
        level().addFreshEntity(new Dropping(this));
        playSound(PettyPigeon.GRUMBLE, 0.8F, 1.3F);
    }

    public boolean isCarryingLoot() {
        return !getMainHandItem().isEmpty();
    }

    /** Takes one item from the player's hand. It is saved with the pigeon and always comes back: see {@link #dropLoot}. */
    public void steal(Player player) {
        ItemStack loot = player.getMainHandItem().split(1);
        if (loot.isEmpty()) return;
        player.displayClientMessage(Component.translatable("message.pettypigeon.stolen", loot.getHoverName()), true);
        setItemSlot(EquipmentSlot.MAINHAND, loot);
        setPersistenceRequired();
        lootTicksLeft = KEEPS_LOOT_FOR;
        playSound(PettyPigeon.GRUMBLE, 1, 1.5F);
    }

    /** It drops the loot when you hit it, feed it, kill it, or after 40 seconds, when it gets bored. */
    private void dropLoot() {
        if (!isCarryingLoot()) return;
        spawnAtLocation(getMainHandItem());
        setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
    }

    public void puff(ParticleOptions particle) {
        if (level() instanceof ServerLevel level) {
            level.sendParticles(particle, getX(), getY() + 0.9, getZ(), 4, 0.2, 0.2, 0.2, 0.02);
        }
    }

    // ---- Flying ----

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    public boolean isFlying() {
        return !onGround();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (isFlying() && getDeltaMovement().y < 0) setDeltaMovement(getDeltaMovement().multiply(1, 0.6, 1));
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    // ---- Save, sound, animation ----

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GRUMPY, false);
    }

    public boolean isGrumpy() {
        return entityData.get(GRUMPY);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ListTag list = new ListTag();
        grudges.all().forEach((player, score) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Player", player);
            entry.putInt("Score", score);
            list.add(entry);
        });
        tag.put("Grudges", list);
        tag.putInt("LootTicksLeft", lootTicksLeft);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        Map<UUID, Integer> saved = new HashMap<>();
        for (Tag entry : tag.getList("Grudges", Tag.TAG_COMPOUND)) {
            CompoundTag grudge = (CompoundTag) entry;
            saved.put(grudge.getUUID("Player"), grudge.getInt("Score"));
        }
        grudges.replaceWith(saved);
        lootTicksLeft = tag.getInt("LootTicksLeft");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isGrumpy() ? PettyPigeon.GRUMBLE : PettyPigeon.COO;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return PettyPigeon.GRUMBLE;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return PettyPigeon.GRUMBLE;
    }

    @Override
    protected float getSoundVolume() {
        return 0.6F;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 3, state -> {
            if (isFlying()) return state.setAndContinue(loop("fly"));
            if (state.isMoving()) return state.setAndContinue(loop("walk"));
            return state.setAndContinue(loop(isGrumpy() ? "huff" : "idle"));
        }));
        controllers.add(new AnimationController<>(this, "action", 2, state -> PlayState.STOP)
                .triggerableAnim("peck", RawAnimation.begin().thenPlay("peck")));
    }

    private static RawAnimation loop(String name) {
        return RawAnimation.begin().thenLoop(name);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }
}
