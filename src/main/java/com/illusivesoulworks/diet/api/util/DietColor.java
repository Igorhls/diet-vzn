/*
 * Decompiled with CFR 0.152.
 */
package com.illusivesoulworks.diet.api.util;

public record DietColor(int red, int blue, int green) {
    public static final DietColor GRAY = new DietColor(128, 128, 128);

    public int getRGB() {
        return (this.red & 0xFF) << 16 | (this.green & 0xFF) << 8 | this.blue & 0xFF;
    }
}

