package yna.pettypigeon;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * What one pigeon thinks of every player it has met. All the reputation rules are here, and there is no
 * Minecraft code on purpose: GrudgesTest can check them in a second, without starting the game.
 */
public final class Grudges {
    private static final int LIMIT = 100;
    private static final int FED = 15;
    private static final int HIT = -40;
    /** Killing a pigeon in front of its friends hurts your name three times as much as slapping it. */
    private static final int KILLED = 3 * HIT;

    private final Map<UUID, Integer> scores = new HashMap<>();

    public int score(UUID player) {
        return scores.getOrDefault(player, 0);
    }

    public Mood mood(UUID player) {
        return Mood.of(score(player));
    }

    public void hitBy(UUID player) {
        change(player, HIT);
    }

    /** An offended pigeon eats your bread anyway, but it is only half as impressed. */
    public void fedBy(UUID player) {
        change(player, score(player) < 0 ? FED / 2 : FED);
    }

    /** Word spreads through the flock: a witness gets half as angry as the victim. */
    public void sawAttack(UUID player, boolean killed) {
        change(player, (killed ? KILLED : HIT) / 2);
    }

    /** Friendship has a price: every present uses up some of it, so you have to keep feeding the bird. */
    public void gaveGiftTo(UUID player) {
        change(player, -5);
    }

    /** Time heals, slowly. Only grudges fade: a friend stays a friend. */
    public void forgiveALittle() {
        scores.replaceAll((player, score) -> score < 0 ? score + 1 : score);
        scores.values().removeIf(score -> score == 0);
    }

    public Map<UUID, Integer> all() {
        return Map.copyOf(scores);
    }

    public void replaceWith(Map<UUID, Integer> saved) {
        scores.clear();
        saved.forEach(this::change);
    }

    private void change(UUID player, int amount) {
        int score = Math.clamp(score(player) + amount, -LIMIT, LIMIT);
        if (score == 0) scores.remove(player);
        else scores.put(player, score);
    }
}
