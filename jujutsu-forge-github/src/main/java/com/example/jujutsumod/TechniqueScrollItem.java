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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Pergamino que otorga una técnica innata al usarlo. */
public class TechniqueScrollItem extends Item {
    private final Technique technique;

    public TechniqueScrollItem(Technique technique, Properties props) {
        super(props);
        this.technique = technique;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            if (JJKData.getTechnique(sp) == technique) {
                sp.displayClientMessage(Component.translatable("jujutsumod.msg.already"), true);
                return InteractionResultHolder.fail(stack);
            }
            JJKData.setTechnique(sp, technique);
            ServerLevel sl = (ServerLevel) level;
            sl.sendParticles(ParticleTypes.ENCHANT, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 80, 0.6, 1.0, 0.6, 0.8D);
            sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 30, 0.4, 0.9, 0.4, 0.1D);
            sl.playSound(null, sp.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.2F, 0.8F);
            ModNetwork.effect(sp, 2);
            sp.displayClientMessage(Component.translatable("jujutsumod.msg.learned",
                    Component.translatable("jujutsumod.technique." + technique.key)), true);
            if (!sp.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("jujutsumod.technique." + technique.key).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("jujutsumod.tip.scroll").withStyle(ChatFormatting.GRAY));
    }
}
