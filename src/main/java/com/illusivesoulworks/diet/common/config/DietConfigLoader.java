/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.illusivesoulworks.spectrelib.config.SpectreConfig
 *  com.illusivesoulworks.spectrelib.config.SpectreConfig$Type
 *  com.illusivesoulworks.spectrelib.config.SpectreConfigLoader
 *  com.illusivesoulworks.spectrelib.config.SpectreConfigSpec
 */
package com.illusivesoulworks.diet.common.config;

import com.illusivesoulworks.diet.common.config.DietConfig;
import com.illusivesoulworks.spectrelib.config.SpectreConfig;
import com.illusivesoulworks.spectrelib.config.SpectreConfigLoader;
import com.illusivesoulworks.spectrelib.config.SpectreConfigSpec;

public class DietConfigLoader {
    public static void setup() {
        SpectreConfigLoader.add((SpectreConfig.Type)SpectreConfig.Type.CLIENT, (SpectreConfigSpec)DietConfig.CLIENT_SPEC, (String)"diet");
        SpectreConfig cfg = SpectreConfigLoader.add((SpectreConfig.Type)SpectreConfig.Type.SERVER, (SpectreConfigSpec)DietConfig.SERVER_SPEC, (String)"diet");
        cfg.addLoadListener((config, flag) -> {
            DietConfig.SERVER.initializedFoodOverrides = false;
        });
    }
}

