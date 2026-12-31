package yna.pettypigeon.fabric;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import yna.pettypigeon.PigeonGameTests;

/** Tells Fabric which checks to run: ./gradlew :fabric:runGametest */
public class FabricGameTests implements FabricGameTest {
    @GameTest(template = PigeonGameTests.ROOM)
    public void aSlapOffendsTheBirdAndTheFlockHears(GameTestHelper test) {
        PigeonGameTests.aSlapOffendsTheBirdAndTheFlockHears(test);
    }

    @GameTest(template = PigeonGameTests.ROOM, timeoutTicks = 600)
    public void anOffendedPigeonGetsItsRevenge(GameTestHelper test) {
        PigeonGameTests.anOffendedPigeonGetsItsRevenge(test);
    }

    @GameTest(template = PigeonGameTests.ROOM)
    public void aPumpkinHidesYourFace(GameTestHelper test) {
        PigeonGameTests.aPumpkinHidesYourFace(test);
    }

    @GameTest(template = PigeonGameTests.ROOM)
    public void aThiefGivesTheItemBackForBread(GameTestHelper test) {
        PigeonGameTests.aThiefGivesTheItemBackForBread(test);
    }

    @GameTest(template = PigeonGameTests.ROOM)
    public void aDeadThiefStillGivesTheItemBack(GameTestHelper test) {
        PigeonGameTests.aDeadThiefStillGivesTheItemBack(test);
    }

    @GameTest(template = PigeonGameTests.ROOM, timeoutTicks = 600)
    public void aFriendGetsAPresent(GameTestHelper test) {
        PigeonGameTests.aFriendGetsAPresent(test);
    }

    @GameTest(template = PigeonGameTests.ROOM)
    public void droppingsFeedTheCrops(GameTestHelper test) {
        PigeonGameTests.droppingsFeedTheCrops(test);
    }
}
