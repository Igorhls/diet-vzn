/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 */
package com.illusivesoulworks.diet.api.type;

import com.illusivesoulworks.diet.api.type.IDietAttribute;
import com.illusivesoulworks.diet.api.type.IDietCondition;
import com.illusivesoulworks.diet.api.type.IDietStatusEffect;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

public interface IDietEffect {
    public List<IDietCondition> getConditions();

    public List<IDietAttribute> getAttributes();

    public List<IDietStatusEffect> getStatusEffects();

    public ResourceLocation getId();
}

