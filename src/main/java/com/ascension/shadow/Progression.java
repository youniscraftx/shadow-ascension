package com.ascension.shadow;

/** Leveling rules. No Minecraft imports, so the numbers are easy to tune and test. */
public final class Progression {
    public static final int MAX_LEVEL = 100;
    public static final int POINTS_PER_LEVEL = 3;
    public static final int MAX_STAT = 100;

    private Progression() {}

    public static int xpToNext(int level) {
        return 25 + 15 * (level - 1);
    }

    public static String rank(int level) {
        if (level >= 75) return "S";
        if (level >= 55) return "A";
        if (level >= 40) return "B";
        if (level >= 25) return "C";
        if (level >= 10) return "D";
        return "E";
    }
}
