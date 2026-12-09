package com.example.jujutsumod;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

public enum ModArmorMaterials implements ArmorMaterial {
    // el nombre decide la textura: assets/jujutsumod/textures/models/armor/<nombre>_layer_1.png
    UNIFORM(JJKMod.MODID + ":uniform", 28, new int[]{2, 6, 5, 2}, 14, 1.0F,
            () -> Ingredient.of(Items.IRON_INGOT)),
    BLINDFOLD(JJKMod.MODID + ":blindfold", 18, new int[]{1, 1, 1, 1}, 20, 0.0F,
            () -> Ingredient.of(Items.BLACK_WOOL));

    private final String name;
    private final int durabilityMultiplier;
    private final int[] defense; // casco, peto, pantalones, botas
    private final int enchantability;
    private final float toughness;
    private final Supplier<Ingredient> repair;

    ModArmorMaterials(String name, int durabilityMultiplier, int[] defense, int enchantability, float toughness,
                      Supplier<Ingredient> repair) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.defense = defense;
        this.enchantability = enchantability;
        this.toughness = toughness;
        this.repair = repair;
    }

    private static int idx(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> 0;
            case CHESTPLATE -> 1;
            case LEGGINGS -> 2;
            case BOOTS -> 3;
        };
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        int[] base = {11, 16, 15, 13};
        return base[idx(type)] * durabilityMultiplier;
    }

    @Override public int getDefenseForType(ArmorItem.Type type) { return defense[idx(type)]; }
    @Override public int getEnchantmentValue() { return enchantability; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
    @Override public Ingredient getRepairIngredient() { return repair.get(); }
    @Override public String getName() { return name; }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return 0.0F; }
}
