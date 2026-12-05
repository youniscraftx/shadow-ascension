package com.ascension.shadow;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;

/** Short-lived combat data. Not saved: it resets after death or rejoining. */
public class CombatState {
    public float mana = 100;
    public final long[] readyAt = new long[Skill.values().length];
    public long trailUntil;
    /** Recently defeated monsters that can still be raised. */
    public final Deque<Fallen> fallen = new ArrayDeque<>();

    public record Fallen(ResourceKey<Level> dimension, Vec3 position, float maxHealth, long expires) {}
}
