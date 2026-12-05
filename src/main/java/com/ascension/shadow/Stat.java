package com.ascension.shadow;

public enum Stat {
    STRENGTH, AGILITY, VITALITY, INTELLIGENCE, SENSE;

    public String translationKey() {
        return "stat.shadowascension." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
