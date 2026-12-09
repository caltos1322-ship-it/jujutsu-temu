package com.example.jujutsumod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

/** Datos del jugador guardados en su NBT persistente. */
public final class JJKData {
    private JJKData() {}

    public static final String ROOT = "jujutsumod";
    private static final UUID ID_ATK = UUID.fromString("5d1b0a51-7b60-4a77-9d0e-2f3c1a000001");
    private static final UUID ID_SPD = UUID.fromString("5d1b0a51-7b60-4a77-9d0e-2f3c1a000002");
    private static final UUID ID_HP = UUID.fromString("5d1b0a51-7b60-4a77-9d0e-2f3c1a000003");
    private static final UUID ID_KB = UUID.fromString("5d1b0a51-7b60-4a77-9d0e-2f3c1a000004");

    public static CompoundTag tag(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(ROOT, Tag.TAG_COMPOUND)) root.put(ROOT, new CompoundTag());
        return root.getCompound(ROOT);
    }

    // ---- técnica ----
    public static Technique getTechnique(Player p) { return Technique.byId(tag(p).getInt("technique")); }

    public static void setTechnique(ServerPlayer p, Technique t) {
        CompoundTag d = tag(p);
        d.putInt("technique", t.id);
        d.putBoolean("reinforce", false);
        d.putBoolean("infinity", false);
        for (int i = 0; i < 5; i++) d.putLong("cd" + i, 0L);
        applyAttributes(p);
        d.putFloat("ce", getMaxCE(p));
        if (t == Technique.HEAVENLY) p.setHealth(p.getMaxHealth());
        ModNetwork.sync(p);
    }

    // ---- energía maldita ----
    public static float getMaxCE(Player p) {
        if (!getTechnique(p).usesCE()) return 0.0F;
        float max = 150.0F + 25.0F * getFingers(p);
        if (hasFullUniform(p)) max += 30.0F;
        return max;
    }

    public static float getCE(Player p) { return tag(p).getFloat("ce"); }

    public static void setCERaw(Player p, float v) { tag(p).putFloat("ce", v); }

    public static void setCE(Player p, float v) { setCERaw(p, Mth.clamp(v, 0.0F, getMaxCE(p))); }

    public static void addCE(Player p, float delta) { setCE(p, getCE(p) + delta); }

    public static int getFingers(Player p) { return tag(p).getInt("fingers"); }

    public static void addFinger(Player p) { tag(p).putInt("fingers", getFingers(p) + 1); }

    // ---- toggles ----
    public static boolean isReinforce(Player p) { return tag(p).getBoolean("reinforce"); }
    public static void setReinforce(Player p, boolean v) { tag(p).putBoolean("reinforce", v); }
    public static boolean isInfinity(Player p) { return tag(p).getBoolean("infinity"); }
    public static void setInfinity(Player p, boolean v) { tag(p).putBoolean("infinity", v); }

    // ---- enfriamientos ----
    public static int cooldownRemaining(Player p, int slot) {
        long end = tag(p).getLong("cd" + slot);
        return (int) Math.max(0L, end - p.level().getGameTime());
    }

    public static void setCooldown(Player p, int slot, int ticks) {
        tag(p).putLong("cd" + slot, p.level().getGameTime() + ticks);
    }

    // ---- accesorios ----
    public static boolean hasBlindfold(Player p) {
        return p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CURSED_BLINDFOLD.get());
    }

    public static boolean hasFullUniform(Player p) {
        return p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.UNIFORM_JACKET.get())
                && p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.UNIFORM_PANTS.get())
                && p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.UNIFORM_BOOTS.get());
    }

    /** El amuleto funciona en la barra rápida o en la mano secundaria. */
    public static boolean hasCharm(Player p) {
        for (int i = 0; i < 9; i++) {
            if (p.getInventory().getItem(i).is(ModItems.BLACK_FLASH_CHARM.get())) return true;
        }
        return p.getOffhandItem().is(ModItems.BLACK_FLASH_CHARM.get());
    }

    public static float costMultiplier(Player p) { return hasBlindfold(p) ? 0.8F : 1.0F; }

    // ---- atributos de la Restricción Celestial ----
    public static void applyAttributes(ServerPlayer p) {
        boolean on = getTechnique(p) == Technique.HEAVENLY;
        setMod(p, Attributes.ATTACK_DAMAGE, ID_ATK, "jjk_heavenly_atk", 5.0D, AttributeModifier.Operation.ADDITION, on);
        setMod(p, Attributes.MOVEMENT_SPEED, ID_SPD, "jjk_heavenly_spd", 0.30D, AttributeModifier.Operation.MULTIPLY_BASE, on);
        setMod(p, Attributes.MAX_HEALTH, ID_HP, "jjk_heavenly_hp", 10.0D, AttributeModifier.Operation.ADDITION, on);
        setMod(p, Attributes.KNOCKBACK_RESISTANCE, ID_KB, "jjk_heavenly_kb", 0.3D, AttributeModifier.Operation.ADDITION, on);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static void setMod(Player p, Attribute attr, UUID id, String name, double amount,
                               AttributeModifier.Operation op, boolean enable) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        inst.removeModifier(id);
        if (enable) inst.addPermanentModifier(new AttributeModifier(id, name, amount, op));
    }
}
