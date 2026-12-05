package com.ascension.shadow;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Immutable snapshot of one player's progress. */
public record HunterData(int level, int xp, int points,
                         int strength, int agility, int vitality, int intelligence, int sense) {

    public static final HunterData DEFAULT = new HunterData(1, 0, 0, 0, 0, 0, 0, 0);

    public static final Codec<HunterData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("level").forGetter(HunterData::level),
            Codec.INT.fieldOf("xp").forGetter(HunterData::xp),
            Codec.INT.fieldOf("points").forGetter(HunterData::points),
            Codec.INT.fieldOf("strength").forGetter(HunterData::strength),
            Codec.INT.fieldOf("agility").forGetter(HunterData::agility),
            Codec.INT.fieldOf("vitality").forGetter(HunterData::vitality),
            Codec.INT.fieldOf("intelligence").forGetter(HunterData::intelligence),
            Codec.INT.fieldOf("sense").forGetter(HunterData::sense)
    ).apply(i, HunterData::new));

    public int stat(Stat s) {
        return switch (s) {
            case STRENGTH -> strength;
            case AGILITY -> agility;
            case VITALITY -> vitality;
            case INTELLIGENCE -> intelligence;
            case SENSE -> sense;
        };
    }

    public HunterData addXp(int amount) {
        int lv = level;
        int pts = points;
        long total = (long) xp + Math.max(0, amount);
        while (lv < Progression.MAX_LEVEL && total >= Progression.xpToNext(lv)) {
            total -= Progression.xpToNext(lv);
            lv++;
            pts += Progression.POINTS_PER_LEVEL;
        }
        if (lv >= Progression.MAX_LEVEL) total = 0;
        return new HunterData(lv, (int) total, pts, strength, agility, vitality, intelligence, sense);
    }

    /** Spends up to {@code amount} points, limited by what is available and the stat cap. */
    public HunterData spend(Stat s, int amount) {
        int n = Math.min(Math.min(amount, points), Progression.MAX_STAT - stat(s));
        if (n <= 0) return this;
        return new HunterData(level, xp, points - n,
                strength + (s == Stat.STRENGTH ? n : 0),
                agility + (s == Stat.AGILITY ? n : 0),
                vitality + (s == Stat.VITALITY ? n : 0),
                intelligence + (s == Stat.INTELLIGENCE ? n : 0),
                sense + (s == Stat.SENSE ? n : 0));
    }
}
