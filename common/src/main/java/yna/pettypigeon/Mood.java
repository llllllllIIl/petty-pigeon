package yna.pettypigeon;

/** How a pigeon feels about one player. The score goes from -100 to 100. */
public enum Mood {
    SWORN_ENEMY, OFFENDED, INDIFFERENT, FRIEND;

    public static Mood of(int score) {
        if (score <= -70) return SWORN_ENEMY;
        if (score <= -30) return OFFENDED;
        return score >= 30 ? FRIEND : INDIFFERENT;
    }

    public boolean wantsRevenge() {
        return this == SWORN_ENEMY || this == OFFENDED;
    }
}
