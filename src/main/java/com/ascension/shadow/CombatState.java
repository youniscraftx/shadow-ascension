package com.ascension.shadow;

/** Mana and cooldowns. Not saved: it refills after death or rejoining. */
public class CombatState {
    public float mana = 100;
    public final long[] readyAt = new long[Skill.values().length];
}
