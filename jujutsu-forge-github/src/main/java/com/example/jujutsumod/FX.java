package com.example.jujutsumod;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class FX {
    private FX() {}

    public static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(0.2F, 0.45F, 1.0F), 1.8F);
    public static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(1.0F, 0.1F, 0.1F), 1.8F);
    public static final DustParticleOptions PURPLE = new DustParticleOptions(new Vector3f(0.65F, 0.15F, 1.0F), 2.6F);
    public static final DustParticleOptions BLACK = new DustParticleOptions(new Vector3f(0.04F, 0.0F, 0.08F), 2.2F);

    public static void p(ServerLevel level, ParticleOptions o, Vec3 v, int count, double spread) {
        level.sendParticles(o, v.x, v.y, v.z, count, spread, spread, spread, 0.0D);
    }

    public static void ring(ServerLevel level, ParticleOptions o, Vec3 c, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2.0D * i / points;
            level.sendParticles(o, c.x + Math.cos(a) * radius, c.y, c.z + Math.sin(a) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }
}
