package com.example.jujutsumod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class JJKUtil {
    private JJKUtil() {}

    public static boolean mobGriefing(ServerLevel level) {
        return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** Daño mágico atribuido al jugador, ignorando los fotogramas de invulnerabilidad. */
    public static void damage(ServerPlayer src, LivingEntity target, float amount) {
        target.invulnerableTime = 0;
        target.hurt(src.damageSources().indirectMagic(src, src), amount);
    }

    /** Punto al que apunta el jugador (bloque o entidad). Si out != null, guarda la entidad apuntada. */
    public static Vec3 target(ServerPlayer p, double range, Entity[] out) {
        ServerLevel level = p.serverLevel();
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        for (double d = 0.5D; d <= range; d += 0.5D) {
            Vec3 pos = eye.add(look.scale(d));
            BlockPos bp = BlockPos.containing(pos);
            if (!level.getBlockState(bp).getCollisionShape(level, bp).isEmpty()) {
                return pos.subtract(look.scale(0.5D));
            }
            List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class,
                    new AABB(pos, pos).inflate(0.8D), ent -> ent != p && ent.isAlive());
            if (!list.isEmpty()) {
                LivingEntity hit = list.get(0);
                if (out != null) out[0] = hit;
                return hit.position().add(0.0D, hit.getBbHeight() / 2.0D, 0.0D);
            }
        }
        return eye.add(look.scale(range));
    }

    /** Elimina bloques en una esfera (sin tocar bloques con inventario ni indestructibles). */
    public static void carve(ServerLevel level, Vec3 c, int r, float maxHardness) {
        BlockPos origin = BlockPos.containing(c);
        int r2 = r * r + 1;
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (x * x + y * y + z * z > r2) continue;
                    BlockPos bp = origin.offset(x, y, z);
                    BlockState st = level.getBlockState(bp);
                    if (st.isAir() || st.hasBlockEntity() || st.is(BlockTags.WITHER_IMMUNE)) continue;
                    float h = st.getDestroySpeed(level, bp);
                    if (h < 0.0F || h > maxHardness) continue;
                    level.removeBlock(bp, false);
                }
            }
        }
    }
}
