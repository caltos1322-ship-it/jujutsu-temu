package com.example.jujutsumod;

/** Estado del cliente (HUD y animaciones). Sin imports de cliente: es seguro cargarlo en el servidor. */
public final class ClientData {
    private ClientData() {}

    public static int technique;
    public static float ce;
    public static float maxCe;
    public static boolean reinforce;
    public static boolean infinity;
    public static int domain;
    public static int fingers;
    public static final int[] cooldowns = new int[4];

    // animaciones
    public static int shakeTicks;
    public static float shakeStrength;
    public static int flashTicks;
    public static int flashColor;
    public static float fovPunch;

    public static void apply(Packets.Sync s) {
        technique = s.technique;
        ce = s.ce;
        maxCe = s.maxCe;
        reinforce = s.reinforce;
        infinity = s.infinity;
        domain = s.domain;
        fingers = s.fingers;
        System.arraycopy(s.cooldowns, 0, cooldowns, 0, 4);
    }

    public static void trigger(int effect) {
        switch (effect) {
            case 1 -> { shakeTicks = 40; shakeStrength = 1.2F; }                               // carga del Púrpura
            case 2 -> { shakeTicks = 40; shakeStrength = 2.0F; flashTicks = 12; flashColor = 0xFFFFFF; fovPunch = 25.0F; } // dominio
            case 3 -> { shakeTicks = 10; shakeStrength = 3.0F; flashTicks = 8; flashColor = 0x300000; fovPunch = -14.0F; } // Black Flash
            case 4 -> { shakeTicks = 10; shakeStrength = 1.5F; }                               // golpe
            case 5 -> { shakeTicks = 30; shakeStrength = 3.0F; flashTicks = 10; flashColor = 0xAA33FF; fovPunch = 12.0F; } // disparo del Púrpura
            default -> { }
        }
    }

    public static void tickDown() {
        for (int i = 0; i < 4; i++) if (cooldowns[i] > 0) cooldowns[i]--;
        if (shakeTicks > 0) shakeTicks--;
        if (flashTicks > 0) flashTicks--;
        fovPunch *= 0.85F;
        if (Math.abs(fovPunch) < 0.1F) fovPunch = 0.0F;
    }
}
