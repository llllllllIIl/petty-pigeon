package yna.pettypigeon.goal;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import yna.pettypigeon.Pigeon;

/** Pick a player, fly to a point near them, do one thing, then wait. The three goals below only fill in the blanks. */
abstract class ChaseGoal extends Goal {
    private static final int GIVE_UP_AFTER = 15 * 20;

    protected final Pigeon pigeon;
    @Nullable
    protected Player player;
    private int readyAt;
    private int chasingFor;

    ChaseGoal(Pigeon pigeon) {
        this.pigeon = pigeon;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Nullable
    protected abstract Player choosePlayer();

    protected abstract Vec3 destination(Player player);

    protected abstract boolean isCloseEnough(Player player);

    protected abstract void act(Player player);

    /** Ticks to wait before trying again. */
    protected abstract int pause();

    @Override
    public boolean canUse() {
        if (pigeon.tickCount < readyAt) return false;
        player = choosePlayer();
        return player != null;
    }

    @Override
    public boolean canContinueToUse() {
        return player != null && player.isAlive() && pigeon.distanceToSqr(player) < 32 * 32 && chasingFor < GIVE_UP_AFTER;
    }

    @Override
    public void start() {
        chasingFor = 0;
    }

    @Override
    public void stop() {
        player = null;
        readyAt = pigeon.tickCount + pause();
        pigeon.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (player == null) return; // the game can tick a goal once more after it is done
        chasingFor++;
        pigeon.getLookControl().setLookAt(player);
        Vec3 goal = destination(player);
        if (pigeon.distanceToSqr(goal) < 4 * 4) {
            pigeon.getNavigation().stop();
            pigeon.getMoveControl().setWantedPosition(goal.x, goal.y, goal.z, 1.4);
        } else if (chasingFor % 5 == 1) {
            pigeon.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.6);
        }
        if (isCloseEnough(player)) {
            act(player);
            player = null; // done: canContinueToUse is now false
        }
    }
}
