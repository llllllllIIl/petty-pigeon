package yna.pettypigeon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GrudgesTest {
    private final Grudges grudges = new Grudges();
    private final UUID you = UUID.randomUUID();
    private final UUID friend = UUID.randomUUID();

    @Test
    void oneSlapOffendsAndTwoMakeAnEnemy() {
        grudges.hitBy(you);
        assertEquals(Mood.OFFENDED, grudges.mood(you));
        grudges.hitBy(you);
        assertEquals(Mood.SWORN_ENEMY, grudges.mood(you));
    }

    @Test
    void theGrudgeIsPersonal() {
        grudges.hitBy(you);
        assertEquals(Mood.INDIFFERENT, grudges.mood(friend));
    }

    @Test
    void witnessesNeedTwoSlapsOrOneMurder() {
        grudges.sawAttack(you, false);
        assertEquals(Mood.INDIFFERENT, grudges.mood(you));
        grudges.sawAttack(you, false);
        assertEquals(Mood.OFFENDED, grudges.mood(you));
        grudges.sawAttack(friend, true);
        assertEquals(Mood.OFFENDED, grudges.mood(friend));
    }

    @Test
    void breadWorksHalfAsWellOnAnOffendedPigeon() {
        grudges.fedBy(friend);
        assertEquals(15, grudges.score(friend));
        grudges.hitBy(you);
        grudges.fedBy(you);
        assertEquals(-33, grudges.score(you));
        assertEquals(Mood.OFFENDED, grudges.mood(you));
        grudges.fedBy(you);
        assertEquals(Mood.INDIFFERENT, grudges.mood(you));
    }

    @Test
    void twoMealsMakeAFriendAndPresentsUseItUp() {
        grudges.fedBy(friend);
        grudges.fedBy(friend);
        assertEquals(Mood.FRIEND, grudges.mood(friend));
        grudges.gaveGiftTo(friend);
        assertEquals(Mood.INDIFFERENT, grudges.mood(friend));
    }

    @Test
    void grudgesFadeButFriendshipDoesNot() {
        grudges.hitBy(you);
        grudges.fedBy(friend);
        for (int i = 0; i < 40; i++) grudges.forgiveALittle();
        assertEquals(0, grudges.score(you));
        assertEquals(15, grudges.score(friend));
        assertEquals(Map.of(friend, 15), grudges.all());
    }

    @Test
    void scoresStayInsideTheLimits() {
        for (int i = 0; i < 20; i++) {
            grudges.hitBy(you);
            grudges.fedBy(friend);
        }
        assertEquals(-100, grudges.score(you));
        assertEquals(100, grudges.score(friend));
    }

    @Test
    void aSavedGrudgeComesBackTheSame() {
        grudges.hitBy(you);
        Grudges afterReload = new Grudges();
        afterReload.replaceWith(grudges.all());
        assertEquals(grudges.all(), afterReload.all());
        assertTrue(afterReload.mood(you).wantsRevenge());
    }
}
