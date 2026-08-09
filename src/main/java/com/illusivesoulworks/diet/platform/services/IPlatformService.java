/*
 * Decompiled with CFR 0.152.
 */
package com.illusivesoulworks.diet.platform.services;

import java.nio.file.Path;

public interface IPlatformService {
    public String getPlatformName();

    public boolean isModLoaded(String var1);

    public boolean isDevelopmentEnvironment();

    public Path getGameDir();
}

