/*
 * Decompiled with CFR 0.152.
 */
package com.illusivesoulworks.diet.platform;

import com.illusivesoulworks.diet.platform.services.IClientService;
import com.illusivesoulworks.diet.platform.services.NeoForgeClientService;

public class ClientServices {
    public static final IClientService INSTANCE = new NeoForgeClientService();
}

