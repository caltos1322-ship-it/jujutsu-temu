package com.example.jujutsumod;

public enum Technique {
    NONE(0, "none", new int[]{0, 0, 0, 0}, new int[]{0, 0, 0, 0}),
    LIMITLESS(1, "limitless", new int[]{25, 35, 70, 140}, new int[]{160, 200, 600, 1800}),
    SHRINE(2, "shrine", new int[]{12, 30, 75, 140}, new int[]{40, 120, 500, 1800}),
    HEAVENLY(3, "heavenly", new int[]{0, 0, 0, 0}, new int[]{60, 160, 400, 1200});

    public final int id;
    public final String key;
    private final int[] costs;
    private final int[] cooldowns;

    Technique(int id, String key, int[] costs, int[] cooldowns) {
        this.id = id;
        this.key = key;
        this.costs = costs;
        this.cooldowns = cooldowns;
    }

    public int cost(int slot) { return costs[slot]; }
    public int cooldown(int slot) { return cooldowns[slot]; }
    public boolean usesCE() { return this == LIMITLESS || this == SHRINE; }
    public String abilityKey(int slot) { return "jujutsumod.ability." + key + "." + (slot + 1); }

    public static Technique byId(int id) {
        for (Technique t : values()) if (t.id == id) return t;
        return NONE;
    }

    public static Technique byKey(String key) {
        for (Technique t : values()) if (t.key.equalsIgnoreCase(key)) return t;
        return null;
    }
}
