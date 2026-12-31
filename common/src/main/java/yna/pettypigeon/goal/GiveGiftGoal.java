package yna.pettypigeon.goal;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import yna.pettypigeon.PettyPigeon;
import yna.pettypigeon.Pigeon;

/** Friends get presents. Pigeon presents: a loot table decides which, so a data pack can change them. */
public class GiveGiftGoal extends ChaseGoal {
    public GiveGiftGoal(Pigeon pigeon) {
        super(pigeon);
    }

    @Override
    protected Player choosePlayer() {
        return pigeon.isCarryingLoot() ? null : pigeon.findFriend();
    }

    @Override
    protected Vec3 destination(Player player) {
        return player.position();
    }

    @Override
    protected boolean isCloseEnough(Player player) {
        return pigeon.distanceToSqr(player) < 2 * 2;
    }

    @Override
    protected void act(Player player) {
        ServerLevel level = (ServerLevel) pigeon.level();
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, pigeon.position())
                .withParameter(LootContextParams.THIS_ENTITY, pigeon)
                .create(LootContextParamSets.GIFT);
        level.getServer().reloadableRegistries().getLootTable(PettyPigeon.GIFTS).getRandomItems(params).forEach(pigeon::spawnAtLocation);
        pigeon.grudges().gaveGiftTo(player.getUUID());
        pigeon.puff(ParticleTypes.HEART);
        player.displayClientMessage(Component.translatable("message.pettypigeon.gift"), true);
    }

    @Override
    protected int pause() {
        return 60 * 20 + pigeon.getRandom().nextInt(120 * 20);
    }
}
