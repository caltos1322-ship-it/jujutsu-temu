package com.example.jujutsumod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/** Expansiones de Dominio activas. */
public final class DomainManager {
    private DomainManager() {}

    public static final int VOID = 1;
    public static final int SHRINE = 2;

    private static final class Domain {
        final ServerLevel level;
        final UUID owner;
        final Vec3 center;
        final double radius;
        final int type;
        int ticksLeft;
        int age;

        Domain(ServerLevel level, UUID owner, Vec3 center, double radius, int type, int ticks) {
            this.level = level;
            this.owner = owner;
            this.center = center;
            this.radius = radius;
            this.type = type;
            this.ticksLeft = ticks;
        }
    }

    private static final List<Domain> DOMAINS = new ArrayList<>();

    public static void clear() { DOMAINS.clear(); }

    public static boolean hasDomain(ServerPlayer p) {
        for (Domain d : DOMAINS) if (d.owner.equals(p.getUUID())) return true;
        return false;
    }

    /** Tipo de dominio que cubre a la entidad (0 = ninguno). */
    public static int typeAt(Entity e) {
        for (Domain d : DOMAINS) {
            if (d.level == e.level() && e.position().distanceTo(d.center) <= d.radius) return d.type;
        }
        return 0;
    }

    public static void start(ServerPlayer owner, int type, double radius, int duration) {
        ServerLevel level = owner.serverLevel();
        Vec3 c = owner.position().add(0.0D, owner.getBbHeight() / 2.0D, 0.0D);
        DOMAINS.add(new Domain(level, owner.getUUID(), c, radius, type, duration));
        ModNetwork.effect(owner, 2);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 2.0F, type == VOID ? 0.6F : 0.4F);
        owner.displayClientMessage(Component.translatable(type == VOID ? "jujutsumod.domain.void" : "jujutsumod.domain.shrine"), true);
    }

    public static void tick() {
        if (DOMAINS.isEmpty()) return;
        Iterator<Domain> it = DOMAINS.iterator();
        while (it.hasNext()) {
            Domain d = it.next();
            ServerPlayer owner = d.level.getServer().getPlayerList().getPlayer(d.owner);
            if (owner == null || !owner.isAlive() || d.ticksLeft <= 0) {
                end(d, owner);
                it.remove();
                continue;
            }
            d.ticksLeft--;
            d.age++;
            if (d.type == VOID) tickVoid(d, owner);
            else tickShrine(d, owner);
        }
    }

    private static void end(Domain d, ServerPlayer owner) {
        if (owner != null) {
            // "Agotamiento": tras expandir el dominio queda poca energía maldita
            JJKData.setCE(owner, JJKData.getMaxCE(owner) * 0.1F);
            ModNetwork.sync(owner);
        }
        d.level.playSound(null, d.center.x, d.center.y, d.center.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 2.0F, 0.5F);
    }

    private static List<LivingEntity> victims(Domain d, ServerPlayer owner) {
        List<LivingEntity> list = d.level.getEntitiesOfClass(LivingEntity.class,
                new AABB(d.center, d.center).inflate(d.radius), x -> x != owner && x.isAlive());
        list.removeIf(e -> e.position().distanceTo(d.center) > d.radius);
        return list;
    }

    private static void tickVoid(Domain d, ServerPlayer owner) {
        ServerLevel level = d.level;
        RandomSource rnd = level.random;
        if (d.age % 2 == 0) {
            for (int i = 0; i < 18; i++) {
                Vec3 dir = new Vec3(rnd.nextGaussian(), rnd.nextGaussian(), rnd.nextGaussian()).normalize();
                Vec3 pos = d.center.add(dir.scale(d.radius));
                FX.p(level, FX.BLACK, pos, 1, 0.0D);
                if (rnd.nextInt(3) == 0) level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0.0D);
            }
            for (int i = 0; i < 6; i++) {
                Vec3 pos = d.center.add((rnd.nextDouble() - 0.5D) * d.radius * 1.6D,
                        (rnd.nextDouble() - 0.5D) * d.radius * 1.6D,
                        (rnd.nextDouble() - 0.5D) * d.radius * 1.6D);
                level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0.01D);
            }
        }
        if (d.age % 5 == 0) {
            for (LivingEntity e : victims(d, owner)) {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 14, 9, false, false, false));
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 14, 2, false, false, false));
                e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 14, 4, false, false, false));
                e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, false, false, false));
                if (e instanceof Mob m) m.setTarget(null);
            }
        }
    }

    private static void tickShrine(Domain d, ServerPlayer owner) {
        ServerLevel level = d.level;
        RandomSource rnd = level.random;
        if (d.age % 2 == 0) {
            for (int i = 0; i < 14; i++) {
                Vec3 dir = new Vec3(rnd.nextGaussian(), rnd.nextGaussian(), rnd.nextGaussian()).normalize();
                Vec3 pos = d.center.add(dir.scale(d.radius));
                FX.p(level, FX.RED, pos, 1, 0.0D);
            }
            for (int i = 0; i < 10; i++) {
                Vec3 pos = d.center.add((rnd.nextDouble() - 0.5D) * d.radius * 1.7D,
                        (rnd.nextDouble() - 0.5D) * d.radius * 1.2D,
                        (rnd.nextDouble() - 0.5D) * d.radius * 1.7D);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0.0D);
            }
        }
        if (d.age % 4 == 0) {
            for (LivingEntity e : victims(d, owner)) {
                JJKUtil.damage(owner, e, 3.5F);
                level.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + e.getBbHeight() / 2.0D, e.getZ(), 6, 0.3, 0.4, 0.3, 0.2D);
            }
        }
        if (d.age % 10 == 0 && JJKUtil.mobGriefing(level)) {
            for (int i = 0; i < 5; i++) {
                Vec3 pos = d.center.add((rnd.nextDouble() - 0.5D) * d.radius * 1.6D,
                        (rnd.nextDouble() - 0.5D) * d.radius,
                        (rnd.nextDouble() - 0.5D) * d.radius * 1.6D);
                JJKUtil.carve(level, pos, 1, 3.0F);
            }
        }
    }
}
