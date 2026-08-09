/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.tags.TagKey
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 */
package com.illusivesoulworks.diet.api.type;

import com.illusivesoulworks.diet.api.util.DietColor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public interface IDietGroup {
    public String getName();

    public Item getIcon();

    public DietColor getColor();

    public float getDefaultValue();

    public int getOrder();

    public double getGainMultiplier();

    public double getDecayMultiplier();

    public boolean isBeneficial();

    public TagKey<Item> getTag();

    public boolean contains(ItemStack var1);

    public CompoundTag save();
}

