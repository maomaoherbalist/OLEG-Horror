package dev.oleg.mod;

import net.minecraftforge.common.ForgeConfigSpec;

public final class OlegConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.IntValue FIRST_DELAY;
    public static final ForgeConfigSpec.IntValue MIN_INTERVAL;
    public static final ForgeConfigSpec.IntValue MAX_INTERVAL;

    public static final ForgeConfigSpec.IntValue FIRST_HUNT;
    public static final ForgeConfigSpec.IntValue HUNT_INTERVAL;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        ENABLED = b.comment("Enable horror events").define("enabled", true);
        FIRST_DELAY = b.comment("Quiet seconds before the first event").defineInRange("firstDelaySeconds", 300, 0, 3600);
        MIN_INTERVAL = b.defineInRange("minIntervalSeconds", 150, 10, 3600);
        MAX_INTERVAL = b.defineInRange("maxIntervalSeconds", 330, 10, 3600);
        FIRST_HUNT = b.comment("Seconds after first joining until the first attack")
                .defineInRange("firstHuntSeconds", 10, 1, 3600);
        HUNT_INTERVAL = b.comment("Seconds between attacks").defineInRange("huntIntervalSeconds", 180, 30, 3600);
        SPEC = b.build();
    }

    private OlegConfig() {}
}
