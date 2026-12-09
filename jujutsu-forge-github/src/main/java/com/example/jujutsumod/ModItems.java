package com.example.jujutsumod;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, JJKMod.MODID);

    // Pergaminos de técnica innata
    public static final RegistryObject<Item> LIMITLESS_SCROLL = ITEMS.register("limitless_scroll",
            () -> new TechniqueScrollItem(Technique.LIMITLESS, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SHRINE_SCROLL = ITEMS.register("shrine_scroll",
            () -> new TechniqueScrollItem(Technique.SHRINE, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> HEAVENLY_SCROLL = ITEMS.register("heavenly_scroll",
            () -> new TechniqueScrollItem(Technique.HEAVENLY, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // Accesorios
    public static final RegistryObject<Item> CURSED_FINGER = ITEMS.register("cursed_finger",
            () -> new CursedFingerItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> BLACK_FLASH_CHARM = ITEMS.register("black_flash_charm",
            () -> new TooltipItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), "jujutsumod.tip.charm"));
    public static final RegistryObject<Item> CURSED_BLINDFOLD = ITEMS.register("cursed_blindfold",
            () -> new TooltipArmorItem(ModArmorMaterials.BLINDFOLD, ArmorItem.Type.HELMET,
                    new Item.Properties().rarity(Rarity.RARE), "jujutsumod.tip.blindfold"));

    // Uniforme de la escuela
    public static final RegistryObject<Item> UNIFORM_JACKET = ITEMS.register("uniform_jacket",
            () -> new TooltipArmorItem(ModArmorMaterials.UNIFORM, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties(), "jujutsumod.tip.uniform"));
    public static final RegistryObject<Item> UNIFORM_PANTS = ITEMS.register("uniform_pants",
            () -> new TooltipArmorItem(ModArmorMaterials.UNIFORM, ArmorItem.Type.LEGGINGS,
                    new Item.Properties(), "jujutsumod.tip.uniform"));
    public static final RegistryObject<Item> UNIFORM_BOOTS = ITEMS.register("uniform_boots",
            () -> new TooltipArmorItem(ModArmorMaterials.UNIFORM, ArmorItem.Type.BOOTS,
                    new Item.Properties(), "jujutsumod.tip.uniform"));

    // Armas hechizadas
    public static final RegistryObject<Item> INVERTED_SPEAR = ITEMS.register("inverted_spear",
            () -> new CursedWeaponItem(CursedWeaponItem.Kind.SPEAR, 4, -2.6F, new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SPLIT_SOUL_KATANA = ITEMS.register("split_soul_katana",
            () -> new CursedWeaponItem(CursedWeaponItem.Kind.KATANA, 3, -1.8F, new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> PLAYFUL_CLOUD = ITEMS.register("playful_cloud",
            () -> new CursedWeaponItem(CursedWeaponItem.Kind.CLOUD, 5, -3.0F, new Item.Properties().rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> CURSED_SPIRIT_SPAWN_EGG = ITEMS.register("cursed_spirit_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CURSED_SPIRIT, 0x1B1230, 0x9B30FF, new Item.Properties()));
}
