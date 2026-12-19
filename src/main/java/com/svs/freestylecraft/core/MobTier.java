package com.svs.freestylecraft.core;

public enum MobTier {
    TIER_1_WEAK(1, 50, 3, 95),
    TIER_2_MEDIUM(2, 120, 2, 110),
    TIER_3_HARD(3, 250, 2, 125),
    TIER_4_BOSS(4, 500, 1, 138);

    public final int tierLevel;
    public final int targetScore;
    public final int maxAttempts;
    public final int bpm;

    MobTier(int tierLevel, int targetScore, int maxAttempts, int bpm) {
        this.tierLevel = tierLevel;
        this.targetScore = targetScore;
        this.maxAttempts = maxAttempts;
        this.bpm = bpm;
    }

    public static MobTier getTierForMob(String mobId) {
        String id = mobId.toLowerCase();
        if (id.contains("warden") || id.contains("ender_dragon") || (id.contains("wither") && !id.contains("skeleton"))) {
            return TIER_4_BOSS;
        }
        if (id.contains("piglin_brute") || id.contains("wither_skeleton") || id.contains("ravager")) {
            return TIER_3_HARD;
        }
        if (id.contains("creeper") || id.contains("enderman") || id.contains("blaze")) {
            return TIER_2_MEDIUM;
        }
        return TIER_1_WEAK;
    }
}
