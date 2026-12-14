package com.ryu.minecraft.mod.neoforge.neostorage;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Client settings of the block front. */
public class NeoStorageConfig {
    
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    
    public static final ModConfigSpec.BooleanValue SHOW_COUNT;
    public static final ModConfigSpec.IntValue MAX_RENDER_DISTANCE;
    static final ModConfigSpec SPEC_CLIENT;
    
    static {
        NeoStorageConfig.BUILDER.push("storage");
        SHOW_COUNT = NeoStorageConfig.BUILDER.translation("neostorage.configuration.storage.show_count")
                .define("show_count", true);
        MAX_RENDER_DISTANCE = NeoStorageConfig.BUILDER
                .translation("neostorage.configuration.storage.max_render_distance")
                .defineInRange("max_render_distance", 32, 1, 64);
        NeoStorageConfig.BUILDER.pop();
        SPEC_CLIENT = NeoStorageConfig.BUILDER.build();
    }
    
    private NeoStorageConfig() {
    }
    
}
