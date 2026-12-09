package com.example.jujutsumod;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Lógica de todas las habilidades (se ejecuta solo en el servidor). */
public final class Abilities {
    private Abilities() {}

    // acciones: 0-3 habilidades, 4 técnica maldita inversa, 5 refuerzo, 6 pasiva
    public static void handle(ServerPlayer p, int action) {
        Technique t = JJKData.getTechnique(p);
        if (t == Technique.NONE) {
            msg(p, "jujutsumod.msg.no_technique");
            return;
        }
        switch (action) {
            case 0, 1, 2, 3 -> useAbility(p, t, action);
            case 4 -> reverseTechnique(p, t);
            case 5 -> toggleReinforcement(p, t);
            case 6 -> toggleInfinity(p, t);
            default -> { }
        }
    }

    private static void msg(ServerPlayer p, String key) {
        p.displayClientMessage(Component.translatable(key), true);
    }

    private static void useAbility(ServerPlayer p, Technique t, int slot) {
        if (JJKData.cooldownRemaining(p, slot) > 0) return;
        if (slot == 3 && DomainManager.hasDomain(p)) return;
        float cost = t.cost(slot) * JJKData.costMultiplier(p);
        if (t.usesCE()) {
            if (JJKData.getCE(p) < cost) {
                msg(p, "jujutsumod.msg.no_ce");
                return;
            }
            JJKData.addCE(p, -cost);
        }
        JJKData.setCooldown(p, slot, t.cooldown(slot));
        switch (t) {
            case LIMITLESS -> limitless(p, slot);
            case SHRINE -> shrine(p, slot);
            case HEAVENLY -> heavenly(p, slot);
            default -> { }
        }
        ModNetwork.sync(p);
    }

    // =========================== LIMITLESS ===========================
    private static void limitless(ServerPlayer p, int slot) {
        switch (slot) {
            case 0 -> blue(p);
            case 1 -> red(p);
            case 2 -> purple(p);
            case 3 -> DomainManager.start(p, DomainManager.VOID, 14.0D, 200);
            default -> { }
        }
    }

    /** Azul: punto de atracción que arrastra a todo durante 2,5 s. */
    private static void blue(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Vec3 center = JJKUtil.target(p, 22.0D, null);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.2F, 1.8F);
        ModNetwork.effect(p, 4);
        Scheduler.add(new Scheduler.Task() {
            int t = 0;

            @Override
            public boolean tick() {
                if (t >= 50) return true;
                AABB box = new AABB(center, center).inflate(8.0D);
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, x -> x != p && x.isAlive())) {
                    Vec3 mid = e.position().add(0.0D, e.getBbHeight() / 2.0D, 0.0D);
                    Vec3 dir = center.subtract(mid);
                    double dist = dir.length();
                    if (dist > 9.0D) continue;
                    double speed = dist < 1.2D ? 0.05D : Math.min(0.9D, 0.3D + 0.5D / Math.max(dist, 1.0D));
                    e.setDeltaMovement(dir.normalize().scale(speed));
                    e.hurtMarked = true;
                    e.fallDistance = 0.0F;
                    if (t % 10 == 0) JJKUtil.damage(p, e, 2.5F);
                }
                double a = t * 0.55D;
                double r = 0.6D + 2.8D * (1.0D - t / 50.0D);
                for (int i = 0; i < 4; i++) {
                    double ang = a + i * Math.PI / 2.0D;
                    FX.p(level, FX.BLUE, center.add(Math.cos(ang) * r, Math.sin(ang * 1.5D) * 0.7D, Math.sin(ang) * r), 1, 0.0D);
                }
                FX.p(level, FX.BLUE, center, 3, 0.25D);
                if (t % 5 == 0) {
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z, 6, 0.4, 0.4, 0.4, 0.05D);
                }
                t++;
                return false;
            }
        });
    }

    /** Rojo: explosión repulsiva. */
    private static void red(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Vec3 c = JJKUtil.target(p, 24.0D, null);
        ModNetwork.effect(p, 4);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.5F, 0.7F);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(6.5D), x -> x != p && x.isAlive())) {
            Vec3 away = e.position().add(0.0D, e.getBbHeight() / 2.0D, 0.0D).subtract(c);
            Vec3 base = away.lengthSqr() < 0.01D ? p.getLookAngle() : away.normalize();
            e.setDeltaMovement(base.scale(2.4D).add(0.0D, 0.5D, 0.0D));
            e.hurtMarked = true;
            JJKUtil.damage(p, e, 14.0F);
        }
        level.explode(p, c.x, c.y, c.z, 3.0F, Level.ExplosionInteraction.MOB);
        FX.p(level, FX.RED, c, 120, 2.2D);
        level.sendParticles(ParticleTypes.FLAME, c.x, c.y, c.z, 60, 1.5, 1.5, 1.5, 0.15D);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 1, 0, 0, 0, 0.0D);
    }

    /** Púrpura: carga con dos orbes que convergen y luego un rayo devastador. */
    private static void purple(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        ModNetwork.effect(p, 1);
        level.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 2.0F, 0.5F);
        Scheduler.add(new Scheduler.Task() {
            int t = 0;

            @Override
            public boolean tick() {
                if (!p.isAlive()) return true;
                Vec3 eye = p.getEyePosition();
                Vec3 look = p.getLookAngle();
                Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
                double spread = 2.4D * (1.0D - t / 35.0D);
                Vec3 base = eye.add(look.scale(2.4D)).add(0.0D, -0.2D, 0.0D);
                FX.p(level, FX.BLUE, base.add(right.scale(spread)), 4, 0.12D);
                FX.p(level, FX.RED, base.subtract(right.scale(spread)), 4, 0.12D);
                if (t == 35) {
                    fireBeam(p, eye.add(look.scale(1.5D)), look);
                    return true;
                }
                t++;
                return false;
            }
        });
    }

    private static void fireBeam(ServerPlayer p, Vec3 origin, Vec3 dir) {
        ServerLevel level = p.serverLevel();
        ModNetwork.effect(p, 5);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 2.0F, 0.4F);
        Set<UUID> hit = new HashSet<>();
        Scheduler.add(new Scheduler.Task() {
            double s = 0.0D;

            @Override
            public boolean tick() {
                for (int i = 0; i < 4; i++) {
                    s += 1.0D;
                    Vec3 pos = origin.add(dir.scale(s));
                    FX.p(level, FX.PURPLE, pos, 14, 0.9D);
                    level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 3, 0.6, 0.6, 0.6, 0.02D);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(3.0D), x -> x != p && x.isAlive())) {
                        if (hit.add(e.getUUID())) {
                            JJKUtil.damage(p, e, 32.0F);
                            e.setDeltaMovement(dir.scale(1.6D).add(0.0D, 0.4D, 0.0D));
                            e.hurtMarked = true;
                        }
                    }
                    if (JJKUtil.mobGriefing(level)) JJKUtil.carve(level, pos, 2, Float.MAX_VALUE);
                }
                return s >= 52.0D;
            }
        });
    }

    // ============================ SHRINE ============================
    private static void shrine(ServerPlayer p, int slot) {
        switch (slot) {
            case 0 -> dismantle(p);
            case 1 -> cleave(p);
            case 2 -> fuga(p);
            case 3 -> DomainManager.start(p, DomainManager.SHRINE, 16.0D, 200);
            default -> { }
        }
    }

    /** Desmantelar: abanico de tres cortes a distancia. */
    private static void dismantle(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Vec3 eye = p.getEyePosition().add(0.0D, -0.2D, 0.0D);
        Vec3 base = p.getLookAngle();
        Set<UUID> hit = new HashSet<>();
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.5F, 0.7F);
        for (int k = -1; k <= 1; k++) {
            slash(p, eye, base.yRot((float) Math.toRadians(k * 14.0D)), 16.0D, hit);
        }
        ModNetwork.effect(p, 4);
    }

    private static void slash(ServerPlayer p, Vec3 origin, Vec3 dir, double len, Set<UUID> hit) {
        ServerLevel level = p.serverLevel();
        int n = 0;
        for (double d = 1.0D; d <= len; d += 0.75D, n++) {
            Vec3 pos = origin.add(dir.scale(d));
            level.sendParticles(ParticleTypes.CRIT, pos.x, pos.y, pos.z, 2, 0.08, 0.08, 0.08, 0.05D);
            FX.p(level, FX.RED, pos, 1, 0.05D);
            if (n % 3 == 0) level.sendParticles(ParticleTypes.SWEEP_ATTACK, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0.0D);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(0.9D), x -> x != p && x.isAlive())) {
                if (hit.add(e.getUUID())) JJKUtil.damage(p, e, 9.0F);
            }
            if (JJKUtil.mobGriefing(level)) JJKUtil.carve(level, pos, 1, 0.8F);
        }
    }

    /** Corte: el daño crece con la vida máxima del objetivo. */
    private static void cleave(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Vec3 c = JJKUtil.target(p, 16.0D, null);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.6F, 0.6F);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(2.5D), x -> x != p && x.isAlive())) {
            JJKUtil.damage(p, e, Math.min(80.0F, 8.0F + e.getMaxHealth() * 0.35F));
        }
        for (int i = 0; i < 6; i++) {
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, c.x + (level.random.nextDouble() - 0.5D) * 3.0D,
                    c.y + (level.random.nextDouble() - 0.5D) * 2.0D, c.z + (level.random.nextDouble() - 0.5D) * 3.0D, 1, 0, 0, 0, 0.0D);
        }
        level.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 40, 1.0, 1.0, 1.0, 0.3D);
        FX.p(level, FX.RED, c, 40, 1.2D);
        ModNetwork.effect(p, 4);
    }

    /** Fuga: flecha de fuego (bola de fuego explosiva). */
    private static void fuga(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        LargeFireball fb = new LargeFireball(level, p, look.x, look.y, look.z, 4);
        fb.setPos(eye.x + look.x * 1.6D, eye.y + look.y * 1.6D - 0.3D, eye.z + look.z * 1.6D);
        fb.setDeltaMovement(look.scale(1.8D));
        level.addFreshEntity(fb);
        level.playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 2.0F, 0.6F);
        ModNetwork.effect(p, 4);
    }

    // ========================== HEAVENLY ============================
    private static void heavenly(ServerPlayer p, int slot) {
        ServerLevel level = p.serverLevel();
        switch (slot) {
            case 0 -> {
                Vec3 look = p.getLookAngle();
                p.setDeltaMovement(look.x * 2.4D, Math.max(0.25D, look.y * 1.2D), look.z * 2.4D);
                p.hurtMarked = true;
                p.fallDistance = 0.0F;
                level.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.2D, p.getZ(), 25, 0.4, 0.1, 0.4, 0.05D);
                level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.5F, 1.4F);
            }
            case 1 -> {
                Vec3 c = p.position();
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(6.0D), x -> x != p && x.isAlive())) {
                    Vec3 away = e.position().subtract(c);
                    Vec3 base = away.lengthSqr() < 0.01D ? Vec3.ZERO : away.normalize();
                    e.setDeltaMovement(base.scale(1.6D).add(0.0D, 0.7D, 0.0D));
                    e.hurtMarked = true;
                    JJKUtil.damage(p, e, 12.0F);
                }
                for (int r = 1; r <= 6; r++) FX.ring(level, ParticleTypes.CLOUD, c.add(0.0D, 0.2D, 0.0D), r, 8 + r * 4);
                level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 0.3D, c.z, 4, 1.5, 0.1, 1.5, 0.0D);
                level.playSound(null, p.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.5F, 0.6F);
                ModNetwork.effect(p, 4);
            }
            case 2 -> {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 3));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 2));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1));
                p.addEffect(new MobEffectInstance(MobEffects.JUMP, 120, 1));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.0D, p.getZ(), 30, 0.5, 0.8, 0.5, 0.3D);
                level.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_RIPTIDE_3, SoundSource.PLAYERS, 1.2F, 1.2F);
            }
            case 3 -> {
                int dur = 240;
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, dur, 4));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, dur, 3));
                p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, dur, 1));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, dur, 1));
                ModNetwork.effect(p, 2);
                level.playSound(null, p.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.0F, 1.5F);
                Scheduler.add(new Scheduler.Task() {
                    int t = 0;

                    @Override
                    public boolean tick() {
                        if (!p.isAlive() || t >= 240) return true;
                        if (t % 2 == 0) {
                            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.0D, p.getZ(), 6, 0.4, 0.8, 0.4, 0.2D);
                        }
                        t++;
                        return false;
                    }
                });
            }
            default -> { }
        }
    }

    // ==================== HABILIDADES GENERALES ====================
    private static void reverseTechnique(ServerPlayer p, Technique t) {
        if (!t.usesCE()) {
            msg(p, "jujutsumod.msg.no_ce_user");
            return;
        }
        if (JJKData.cooldownRemaining(p, 4) > 0) return;
        float cost = 40.0F * JJKData.costMultiplier(p);
        if (JJKData.getCE(p) < cost) {
            msg(p, "jujutsumod.msg.no_ce");
            return;
        }
        JJKData.addCE(p, -cost);
        JJKData.setCooldown(p, 4, 60);
        p.heal(10.0F);
        p.removeEffect(MobEffects.POISON);
        p.removeEffect(MobEffects.WITHER);
        p.removeEffect(MobEffects.HUNGER);
        p.removeEffect(MobEffects.CONFUSION);
        ServerLevel level = p.serverLevel();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1.0D, p.getZ(), 25, 0.5, 0.8, 0.5, 0.1D);
        level.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.6D, p.getZ(), 5, 0.4, 0.3, 0.4, 0.0D);
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.6F);
        ModNetwork.sync(p);
    }

    private static void toggleReinforcement(ServerPlayer p, Technique t) {
        if (!t.usesCE()) {
            msg(p, "jujutsumod.msg.no_ce_user");
            return;
        }
        boolean on = !JJKData.isReinforce(p);
        if (on && JJKData.getCE(p) < 10.0F) {
            msg(p, "jujutsumod.msg.no_ce");
            return;
        }
        JJKData.setReinforce(p, on);
        msg(p, on ? "jujutsumod.msg.reinforce_on" : "jujutsumod.msg.reinforce_off");
        p.serverLevel().playSound(null, p.blockPosition(), on ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE,
                SoundSource.PLAYERS, 0.8F, 1.5F);
        ModNetwork.sync(p);
    }

    private static void toggleInfinity(ServerPlayer p, Technique t) {
        if (t != Technique.LIMITLESS) {
            msg(p, "jujutsumod.msg.no_passive");
            return;
        }
        boolean on = !JJKData.isInfinity(p);
        if (on && JJKData.getCE(p) < 10.0F) {
            msg(p, "jujutsumod.msg.no_ce");
            return;
        }
        JJKData.setInfinity(p, on);
        msg(p, on ? "jujutsumod.msg.infinity_on" : "jujutsumod.msg.infinity_off");
        p.serverLevel().playSound(null, p.blockPosition(), on ? SoundEvents.RESPAWN_ANCHOR_CHARGE : SoundEvents.RESPAWN_ANCHOR_DEPLETE,
                SoundSource.PLAYERS, 1.0F, 1.4F);
        ModNetwork.sync(p);
    }
}
