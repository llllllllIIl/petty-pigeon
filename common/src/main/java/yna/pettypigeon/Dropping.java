package yna.pettypigeon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * What an offended pigeon drops. Every bad thing here has a good side: it covers your screen but brings good luck,
 * as Italians say, and on a field it works as bone meal. Some farmers will want an angry pigeon.
 */
public class Dropping extends ThrowableItemProjectile {
    private static final int DIRTY_FOR = 10 * 20;
    private static final int LUCKY_FOR = 60 * 20;
    private static final int JOKES = 8;

    public Dropping(EntityType<? extends Dropping> type, Level level) {
        super(type, level);
    }

    public Dropping(LivingEntity thrower) {
        super(PettyPigeon.DROPPING, thrower, thrower.level());
        if (thrower instanceof Pigeon) setPos(thrower.getX(), thrower.getY() - 0.3, thrower.getZ());
    }

    @Override
    protected Item getDefaultItem() {
        return PettyPigeon.DROPPING_ITEM;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (level().isClientSide || !(hit.getEntity() instanceof LivingEntity target)) return;
        target.addEffect(new MobEffectInstance(PettyPigeon.splattered(), DIRTY_FOR, 0, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.LUCK, LUCKY_FOR, 0, false, false, true));
        if (target instanceof Player player) {
            player.displayClientMessage(Component.translatable("message.pettypigeon.splat." + random.nextInt(JOKES)), true);
        }
    }

    /** Droppings fly through plants and land on the soil, so the crop to feed is either here or one block up. */
    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        if (level().isClientSide) return;
        for (BlockPos pos : new BlockPos[] {hit.getBlockPos(), hit.getBlockPos().above()}) {
            if (level().getBlockState(pos).getBlock() instanceof CropBlock && BoneMealItem.growCrop(ItemStack.EMPTY.copy(), level(), pos)) {
                level().levelEvent(1505, pos, 15); // the green bone meal sparkles
                return;
            }
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel level) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, getItem()), getX(), getY(), getZ(), 8, 0.1, 0.1, 0.1, 0.08);
            playSound(PettyPigeon.SPLAT, 1, 0.9F + random.nextFloat() * 0.3F);
            discard();
        }
    }
}
