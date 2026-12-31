package yna.pettypigeon.goal;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import yna.pettypigeon.Mood;
import yna.pettypigeon.Pigeon;

/** Sworn enemies also lose what they are holding. Server owners can stop this with the mobGriefing game rule. */
public class StealGoal extends ChaseGoal {
    public StealGoal(Pigeon pigeon) {
        super(pigeon);
    }

    @Override
    protected Player choosePlayer() {
        if (pigeon.isCarryingLoot() || !pigeon.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return null;
        Player victim = pigeon.findVictim();
        boolean worthIt = victim != null && !victim.getMainHandItem().isEmpty()
                && pigeon.grudges().mood(victim.getUUID()) == Mood.SWORN_ENEMY;
        return worthIt ? victim : null;
    }

    @Override
    protected Vec3 destination(Player player) {
        return player.getEyePosition();
    }

    @Override
    protected boolean isCloseEnough(Player player) {
        return pigeon.getBoundingBox().inflate(0.4).intersects(player.getBoundingBox());
    }

    @Override
    protected void act(Player player) {
        pigeon.steal(player);
    }

    @Override
    protected int pause() {
        return 30 * 20;
    }
}
