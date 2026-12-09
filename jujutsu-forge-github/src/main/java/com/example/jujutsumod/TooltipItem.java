package com.example.jujutsumod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Objeto sencillo con una línea de descripción (amuletos). */
public class TooltipItem extends Item {
    private final String tipKey;

    public TooltipItem(Properties props, String tipKey) {
        super(props);
        this.tipKey = tipKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tipKey).withStyle(ChatFormatting.GRAY));
    }
}
