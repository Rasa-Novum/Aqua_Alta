package net.rasanovum.aquaalta.config;

import eu.midnightdust.lib.config.MidnightConfig;
import java.util.Arrays;
import java.util.List;

public class AquaAltaConfig extends MidnightConfig {

    @Comment(category = "sinking")
    public static Comment sinkingSettings;

    @Entry(category = "sinking", min = 20)
    public static int ticksBeforeSinking = 100; // Default: 5 seconds

    @Entry(category = "sinking")
    public static List<String> deepOceanBiomes = Arrays.asList(
            "minecraft:deep_ocean",
            "minecraft:deep_lukewarm_ocean",
            "minecraft:deep_cold_ocean",
            "minecraft:deep_frozen_ocean"
    );

    @Comment(category = "tiers")
    public static Comment tierSettings;

    @Comment(category = "tiers")
    public static String info = "Add desired tier 2 boat IDs here. Small Ships boats are added automatically when installed.";

    @Entry(category = "tiers")
    public static List<String> tierTwoBoats = Arrays.asList(
            "some_modid:iron_boat",
            "another_modid:obsidian_boat",
            "smallships:cog",
            "smallships:brigg",
            "smallships:galley",
            "smallships:drakkar"
    );
}
