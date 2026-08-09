/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 */
package com.illusivesoulworks.diet.api.type;

import com.illusivesoulworks.diet.api.type.IDietEffect;
import com.illusivesoulworks.diet.api.type.IDietGroup;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;

public interface IDietSuite {
    public String getName();

    public Set<IDietGroup> getGroups();

    public List<IDietEffect> getEffects();

    public CompoundTag save();
}

