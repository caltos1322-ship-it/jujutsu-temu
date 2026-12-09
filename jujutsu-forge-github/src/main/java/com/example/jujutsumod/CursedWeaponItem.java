package com.example.jujutsumod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

/** Armas hechizadas: la Lanza Invertida, la Katana de Alma Dividida y la Nube Juguetona. */
public class CursedWeaponItem extends SwordItem {
    public enum Kind { SPEAR, KATANA, CLOUD }

    private final Kind kind;

    public CursedWeaponItem(Kind kind, int damage, float speed, Properties props) {
        super(ModTiers.CURSED, damage, speed, props);
        this.kind = kind;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        switch (kind) {
            case SPEAR -> {
                // anula técnicas: quita todos los efectos y drena energía maldita
                target.removeAllEffects();
                if (target instanceof ServerPlayer sp) JJKData.addCE(sp, -40.0F);
            }
            case KATANA -> {
                // daño extra que ignora la armadura
                target.invulnerableTime = 0;
                target.hurt(attacker.damageSources().magic(), 4.0F);
            }
            case CLOUD -> {
                float yaw = attacker.getYRot() * ((float) Math.PI / 180.0F);
                target.knockback(1.4D, Mth.sin(yaw), -Mth.cos(yaw));
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("jujutsumod.tip." + kind.name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.GRAY));
    }
}
