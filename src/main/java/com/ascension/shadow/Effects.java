package com.ascension.shadow;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Particle shapes shared by skills and weapons. */
public final class Effects {
    public static final DustParticleOptions PURPLE = new DustParticleOptions(new Vector3f(0.55F, 0.15F, 1.0F), 1.4F);
    public static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(0.25F, 0.65F, 1.0F), 1.2F);

    private Effects() {}

    public static void ring(ServerLevel level, Vec3 center, double radius) {
        for (int i = 0; i < 48; i++) {
            double angle = Math.PI * 2 * i / 48;
            level.sendParticles(PURPLE, center.x + Math.cos(angle) * radius, center.y + 0.2,
                    center.z + Math.sin(angle) * radius, 2, 0.05, 0.1, 0.05, 0);
        }
    }

    /** A crescent in front of the player. */
    public static void arc(ServerLevel level, Vec3 eye, Vec3 look) {
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
        Vec3 side = new Vec3(-flat.z, 0, flat.x);
        for (double radius = 2.0; radius <= 4.0; radius += 1.0) {
            for (int i = -12; i <= 12; i++) {
                double angle = i * 0.09;
                Vec3 at = eye.add(flat.scale(Math.cos(angle) * radius))
                        .add(side.scale(Math.sin(angle) * radius))
                        .add(0, -0.4 + i * 0.03, 0);
                level.sendParticles(radius > 3 ? BLUE : PURPLE, at.x, at.y, at.z, 1, 0, 0, 0, 0);
            }
        }
    }

    public static void rise(ServerLevel level, Vec3 at) {
        level.sendParticles(PURPLE, at.x, at.y + 1.0, at.z, 60, 0.4, 1.0, 0.4, 0);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y + 0.1, at.z, 40, 0.5, 0.1, 0.5, 0.08);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.5, at.z, 25, 0.3, 0.6, 0.3, 0.02);
    }
}
