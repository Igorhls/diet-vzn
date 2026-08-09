/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 */
package com.illusivesoulworks.spectrelib.platform.services;

import java.nio.file.Path;
import net.minecraft.server.MinecraftServer;

public interface IConfigHelper {
    public Path getBackwardsCompatiblePath();

    public Path getGlobalConfigPath();

    public Path getServerConfigPath(MinecraftServer var1);

    public boolean isDedicatedServer();
}

