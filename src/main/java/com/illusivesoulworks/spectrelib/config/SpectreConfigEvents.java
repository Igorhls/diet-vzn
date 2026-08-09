/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 */
package com.illusivesoulworks.spectrelib.config;

import com.illusivesoulworks.spectrelib.config.SpectreConfigTracker;
import net.minecraft.server.MinecraftServer;

public class SpectreConfigEvents {
    public static void onLoadGlobal() {
        SpectreConfigTracker.INSTANCE.loadGlobalConfigs();
    }

    public static void onLoadServer(MinecraftServer server) {
        SpectreConfigTracker.INSTANCE.loadServerConfigs(server);
    }

    public static void onUnloadServer() {
        SpectreConfigTracker.INSTANCE.unloadServerConfigs();
    }
}

