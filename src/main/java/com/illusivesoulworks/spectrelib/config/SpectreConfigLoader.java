/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.slf4j.Marker
 *  org.slf4j.MarkerFactory
 */
package com.illusivesoulworks.spectrelib.config;

import com.illusivesoulworks.spectrelib.config.SpectreConfig;
import com.illusivesoulworks.spectrelib.config.SpectreConfigSpec;
import com.illusivesoulworks.spectrelib.config.SpectreConfigTracker;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

public class SpectreConfigLoader {
    public static final Marker CONFIG = MarkerFactory.getMarker((String)"CONFIG");

    public static SpectreConfig add(SpectreConfig.Type type, SpectreConfigSpec spec, String modId, String fileName) {
        SpectreConfig config = new SpectreConfig(type, spec, modId, fileName);
        SpectreConfigTracker.INSTANCE.track(config);
        return config;
    }

    public static SpectreConfig add(SpectreConfig.Type type, SpectreConfigSpec spec, String modId) {
        SpectreConfig config = new SpectreConfig(type, spec, modId);
        SpectreConfigTracker.INSTANCE.track(config);
        return config;
    }
}

