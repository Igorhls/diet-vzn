/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants
 *  net.minecraft.client.KeyMapping
 */
package com.illusivesoulworks.diet.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public class DietKeys {
    public static final KeyMapping OPEN_GUI = new KeyMapping("key.diet.open.desc", InputConstants.UNKNOWN.getValue(), "key.diet.category");

    public static KeyMapping get() {
        return OPEN_GUI;
    }
}

