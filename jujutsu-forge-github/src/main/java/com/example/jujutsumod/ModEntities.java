package com.example.jujutsumod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    private ModEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, JJKMod.MODID);

    public static final RegistryObject<EntityType<CursedSpiritEntity>> CURSED_SPIRIT = ENTITIES.register("cursed_spirit",
            () -> EntityType.Builder.of(CursedSpiritEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(new ResourceLocation(JJKMod.MODID, "cursed_spirit").toString()));
}
