package yna.pettypigeon;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Dirt on your screen (drawn by SplatOverlay). The game already sends effects to the client, so no packets are needed. */
public class SplatteredEffect extends MobEffect {
    public SplatteredEffect() {
        super(MobEffectCategory.NEUTRAL, 0xE9E4DA);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    /** Returning false ends the effect: jump in the water, or stand in the rain, and you are clean. */
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        return !entity.isInWaterOrRain();
    }
}
