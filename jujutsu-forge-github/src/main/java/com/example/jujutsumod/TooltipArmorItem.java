package com.example.jujutsumod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class TooltipArmorItem extends ArmorItem {
    private final String tipKey;

    public TooltipArmorItem(ArmorMaterial material, Type type, Properties props, String tipKey) {
        super(material, type, props);
        this.tipKey = tipKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(tipKey).withStyle(ChatFormatting.GRAY));
    }
}
