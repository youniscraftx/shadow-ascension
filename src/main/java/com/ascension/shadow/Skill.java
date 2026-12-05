package com.ascension.shadow;

public enum Skill {
    DASH(1, 15, 40), SLASH(5, 25, 80), BURST(10, 50, 300), ARISE(3, 40, 100);

    public final int level;
    public final int mana;
    public final int cooldown;

    Skill(int level, int mana, int cooldown) {
        this.level = level;
        this.mana = mana;
        this.cooldown = cooldown;
    }
}
