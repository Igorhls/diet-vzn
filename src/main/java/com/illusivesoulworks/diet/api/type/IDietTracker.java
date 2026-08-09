/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Holder
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 */
package com.illusivesoulworks.diet.api.type;

import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public interface IDietTracker {
    public void tick();

    public void initSuite();

    public void consume(ItemStack var1);

    public void consume(ItemStack var1, int var2, float var3);

    public void consume(List<ItemStack> var1, int var2, float var3);

    public float getValue(String var1);

    public void setValue(String var1, float var2);

    public Map<String, Float> getValues();

    public void setValues(Map<String, Float> var1);

    public String getSuite();

    public void setSuite(String var1);

    public Map<Holder<Attribute>, Set<ResourceLocation>> getModifiers();

    public void setModifiers(Map<Holder<Attribute>, Set<ResourceLocation>> var1);

    public boolean isActive();

    public void setActive(boolean var1);

    public Player getPlayer();

    public void sync();

    public void captureStack(ItemStack var1);

    public ItemStack getCapturedStack();

    public void addEaten(Item var1);

    public Set<Item> getEaten();

    public void setEaten(Set<Item> var1);

    public void save(CompoundTag var1);

    public void load(CompoundTag var1);

    public void copy(Player var1, boolean var2);
}

