package com.example.jujutsumod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

/** Teclas del mod (solo cliente). */
public final class ModKeys {
    private ModKeys() {}

    public static final String CATEGORY = "key.categories.jujutsumod";

    public static final KeyMapping[] ABILITIES = {
            new KeyMapping("key.jujutsumod.ability1", InputConstants.KEY_Z, CATEGORY),
            new KeyMapping("key.jujutsumod.ability2", InputConstants.KEY_X, CATEGORY),
            new KeyMapping("key.jujutsumod.ability3", InputConstants.KEY_C, CATEGORY),
            new KeyMapping("key.jujutsumod.ability4", InputConstants.KEY_V, CATEGORY)
    };
    public static final KeyMapping REVERSE = new KeyMapping("key.jujutsumod.reverse", InputConstants.KEY_R, CATEGORY);
    public static final KeyMapping REINFORCE = new KeyMapping("key.jujutsumod.reinforce", InputConstants.KEY_G, CATEGORY);
    public static final KeyMapping PASSIVE = new KeyMapping("key.jujutsumod.passive", InputConstants.KEY_B, CATEGORY);
}
