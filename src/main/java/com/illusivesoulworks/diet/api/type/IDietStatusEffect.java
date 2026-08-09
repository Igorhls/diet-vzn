/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Holder
 *  net.minecraft.world.effect.MobEffect
 */
package com.illusivesoulworks.diet.api.type;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

public interface IDietStatusEffect {
    public Holder<MobEffect> getEffect();

    public int getBasePower();

    public int getIncrement();
}

