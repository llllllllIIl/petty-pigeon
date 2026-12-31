package yna.pettypigeon.neoforge;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import yna.pettypigeon.PettyPigeon;
import yna.pettypigeon.PigeonGameTests;

/** Tells NeoForge which checks to run: ./gradlew :neoforge:runGameTestServer */
@GameTestHolder(PettyPigeon.MOD_ID)
@PrefixGameTestTemplate(false)
public class NeoForgeGameTests {
    @GameTest(template = "test_room")
    public static void aSlapOffendsTheBirdAndTheFlockHears(GameTestHelper test) {
        PigeonGameTests.aSlapOffendsTheBirdAndTheFlockHears(test);
    }

    @GameTest(template = "test_room", timeoutTicks = 600)
    public static void anOffendedPigeonGetsItsRevenge(GameTestHelper test) {
        PigeonGameTests.anOffendedPigeonGetsItsRevenge(test);
    }

    @GameTest(template = "test_room")
    public static void aPumpkinHidesYourFace(GameTestHelper test) {
        PigeonGameTests.aPumpkinHidesYourFace(test);
    }

    @GameTest(template = "test_room")
    public static void aThiefGivesTheItemBackForBread(GameTestHelper test) {
        PigeonGameTests.aThiefGivesTheItemBackForBread(test);
    }

    @GameTest(template = "test_room")
    public static void aDeadThiefStillGivesTheItemBack(GameTestHelper test) {
        PigeonGameTests.aDeadThiefStillGivesTheItemBack(test);
    }

    @GameTest(template = "test_room", timeoutTicks = 600)
    public static void aFriendGetsAPresent(GameTestHelper test) {
        PigeonGameTests.aFriendGetsAPresent(test);
    }

    @GameTest(template = "test_room")
    public static void droppingsFeedTheCrops(GameTestHelper test) {
        PigeonGameTests.droppingsFeedTheCrops(test);
    }
}
