package com.example.jujutsumod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    private ModCreativeTabs() {}

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, JJKMod.MODID);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.jujutsumod.tab"))
                    .icon(() -> new ItemStack(ModItems.LIMITLESS_SCROLL.get()))
                    .displayItems((params, out) -> {
                        out.accept(ModItems.LIMITLESS_SCROLL.get());
                        out.accept(ModItems.SHRINE_SCROLL.get());
                        out.accept(ModItems.HEAVENLY_SCROLL.get());
                        out.accept(ModItems.CURSED_FINGER.get());
                        out.accept(ModItems.BLACK_FLASH_CHARM.get());
                        out.accept(ModItems.CURSED_BLINDFOLD.get());
                        out.accept(ModItems.UNIFORM_JACKET.get());
                        out.accept(ModItems.UNIFORM_PANTS.get());
                        out.accept(ModItems.UNIFORM_BOOTS.get());
                        out.accept(ModItems.INVERTED_SPEAR.get());
                        out.accept(ModItems.SPLIT_SOUL_KATANA.get());
                        out.accept(ModItems.PLAYFUL_CLOUD.get());
                        out.accept(ModItems.CURSED_SPIRIT_SPAWN_EGG.get());
                    })
                    .build());
}
