package com.example.jujutsumod;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Dedo maldito: cada uno consumido aumenta la energía maldita máxima en 25 (máximo 8). */
public class CursedFingerItem extends Item {
    public static final int MAX_FINGERS = 8;

    public CursedFingerItem(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            Technique t = JJKData.getTechnique(sp);
            if (!t.usesCE()) {
                sp.displayClientMessage(Component.translatable("jujutsumod.msg.finger_need_ce"), true);
                return InteractionResultHolder.fail(stack);
            }
            if (JJKData.getFingers(sp) >= MAX_FINGERS) {
                sp.displayClientMessage(Component.translatable("jujutsumod.msg.finger_max"), true);
                return InteractionResultHolder.fail(stack);
            }
            JJKData.addFinger(sp);
            JJKData.setCE(sp, JJKData.getMaxCE(sp));
            sp.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
            sp.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
            ServerLevel sl = (ServerLevel) level;
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 40, 0.4, 0.8, 0.4, 0.05D);
            sl.playSound(null, sp.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.5F, 1.8F);
            sp.displayClientMessage(Component.translatable("jujutsumod.msg.finger_ok", JJKData.getFingers(sp), MAX_FINGERS), true);
            if (!sp.getAbilities().instabuild) stack.shrink(1);
            ModNetwork.sync(sp);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean isFoil(ItemStack stack) { return true; }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("jujutsumod.tip.finger").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
