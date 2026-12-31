package yna.pettypigeon.goal;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import yna.pettypigeon.Pigeon;

/** Fly over the head of whoever offended you, and let go. A roof is a perfectly good defence. */
public class BombingRunGoal extends ChaseGoal {
    public BombingRunGoal(Pigeon pigeon) {
        super(pigeon);
    }

    @Override
    protected Player choosePlayer() {
        return pigeon.isCarryingLoot() ? null : pigeon.findVictim();
    }

    @Override
    protected Vec3 destination(Player player) {
        return player.position().add(0, player.getBbHeight() + 2.5, 0);
    }

    @Override
    protected boolean isCloseEnough(Player player) {
        double x = pigeon.getX() - player.getX();
        double z = pigeon.getZ() - player.getZ();
        return x * x + z * z < 0.5 * 0.5 && pigeon.getY() > player.getEyeY() + 1 && pigeon.hasLineOfSight(player);
    }

    @Override
    protected void act(Player player) {
        pigeon.letGo();
    }

    /** Between 12 and 30 seconds: long enough to clean up, get distracted, and think it is over. */
    @Override
    protected int pause() {
        return 12 * 20 + pigeon.getRandom().nextInt(18 * 20);
    }
}
