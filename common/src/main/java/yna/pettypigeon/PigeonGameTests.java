package yna.pettypigeon;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.Vec3;

/** Checks that run inside a real Minecraft server, the same ones on both loaders. */
public final class PigeonGameTests {
    public static final String ROOM = "pettypigeon:test_room";

    private PigeonGameTests() {}

    public static void aSlapOffendsTheBirdAndTheFlockHears(GameTestHelper test) {
        Player player = player(test);
        Pigeon slapped = pigeon(test, 3);
        Pigeon witness = pigeon(test, 6);
        slapped.hurt(test.getLevel().damageSources().playerAttack(player), 1);
        test.assertTrue(slapped.grudges().mood(player.getUUID()) == Mood.OFFENDED, "the bird should be offended");
        test.assertTrue(witness.grudges().score(player.getUUID()) == -20, "the witness should be half as angry");
        test.succeed();
    }

    /** The whole joke, from the slap to the splat, without any help from the test. */
    public static void anOffendedPigeonGetsItsRevenge(GameTestHelper test) {
        Player player = player(test);
        pigeon(test, 6).grudges().hitBy(player.getUUID());
        test.succeedWhen(() -> {
            test.assertTrue(player.hasEffect(PettyPigeon.splattered()), "the player is still clean");
            test.assertTrue(player.hasEffect(MobEffects.LUCK), "it should bring good luck");
        });
    }

    public static void aPumpkinHidesYourFace(GameTestHelper test) {
        Player player = player(test);
        Pigeon pigeon = pigeon(test, 6);
        pigeon.grudges().hitBy(player.getUUID());
        test.assertTrue(pigeon.findVictim() == player, "it should recognise the player");
        player.getInventory().armor.set(3, new ItemStack(Items.CARVED_PUMPKIN));
        test.assertTrue(pigeon.findVictim() == null, "it should not see through a pumpkin");
        test.succeed();
    }

    public static void aThiefGivesTheItemBackForBread(GameTestHelper test) {
        Player player = player(test);
        Pigeon pigeon = pigeon(test, 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 3));
        pigeon.steal(player);
        test.assertTrue(player.getMainHandItem().getCount() == 2, "it should take exactly one");
        test.assertTrue(pigeon.getMainHandItem().is(Items.DIAMOND), "it should be holding the diamond");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD));
        pigeon.interact(player, InteractionHand.MAIN_HAND);
        test.assertTrue(!pigeon.isCarryingLoot(), "the ransom was paid");
        test.assertItemEntityPresent(Items.DIAMOND, new BlockPos(3, 2, 4), 3);
        test.succeed();
    }

    /** Some servers turn mob drops off. A stolen item is not a mob drop. */
    public static void aDeadThiefStillGivesTheItemBack(GameTestHelper test) {
        Player player = player(test);
        Pigeon pigeon = pigeon(test, 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND));
        pigeon.steal(player);
        GameRules.BooleanValue mobDrops = test.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT);
        mobDrops.set(false, test.getLevel().getServer());
        pigeon.hurt(test.getLevel().damageSources().cactus(), 100);
        mobDrops.set(true, test.getLevel().getServer());
        test.assertItemEntityPresent(Items.DIAMOND, new BlockPos(3, 2, 4), 3);
        test.succeed();
    }

    public static void aFriendGetsAPresent(GameTestHelper test) {
        Player player = player(test);
        Pigeon pigeon = pigeon(test, 6);
        pigeon.grudges().fedBy(player.getUUID());
        pigeon.grudges().fedBy(player.getUUID());
        test.succeedWhen(() -> {
            test.assertTrue(pigeon.grudges().score(player.getUUID()) == 25, "a present should cost a little friendship");
            boolean present = !test.getLevel().getEntitiesOfClass(ItemEntity.class, pigeon.getBoundingBox().inflate(4)).isEmpty();
            test.assertTrue(present, "there should be a present on the floor");
        });
    }

    public static void droppingsFeedTheCrops(GameTestHelper test) {
        BlockPos soil = new BlockPos(4, 2, 4);
        test.setBlock(soil, Blocks.FARMLAND);
        test.setBlock(soil.above(), Blocks.CARROTS);
        Dropping dropping = new Dropping(PettyPigeon.DROPPING, test.getLevel());
        dropping.setPos(test.absoluteVec(new Vec3(4.5, 6, 4.5)));
        test.getLevel().addFreshEntity(dropping);
        test.succeedWhen(() -> test.assertBlockProperty(soil.above(), CropBlock.AGE, (Integer age) -> age > 0, "the carrots should grow"));
    }

    private static Pigeon pigeon(GameTestHelper test, int x) {
        return test.spawn(PettyPigeon.PIGEON, new BlockPos(x, 2, 4));
    }

    private static Player player(GameTestHelper test) {
        Player player = test.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(test.absoluteVec(new Vec3(4.5, 2, 4.5)));
        test.getLevel().addFreshEntity(player);
        return player;
    }
}
