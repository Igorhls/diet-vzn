/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Holder
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package com.illusivesoulworks.diet.api;

import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.api.type.IDietResult;
import com.illusivesoulworks.diet.api.type.IDietSuite;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public abstract class DietApi {
    private static DietApi INSTANCE;

    public static void setInstance(DietApi instance) {
        INSTANCE = instance;
    }

    public static DietApi getInstance() {
        if (INSTANCE == null) {
            throw new IllegalArgumentException("Missing API implementation for Diet!");
        }
        return INSTANCE;
    }

    public Set<IDietGroup> getGroups(Player player, ItemStack stack) {
        return new HashSet<IDietGroup>();
    }

    public Set<IDietGroup> getGroups() {
        return new HashSet<IDietGroup>();
    }

    public IDietSuite getSuite(Player player) {
        return null;
    }

    public IDietSuite setSuite(Player player) {
        return null;
    }

    public Set<IDietSuite> getSuites() {
        return new HashSet<IDietSuite>();
    }

    public IDietResult get(Player player, ItemStack stack) {
        return HashMap::new;
    }

    public IDietResult get(Player player, ItemStack stack, int food, float saturation) {
        return HashMap::new;
    }

    public IDietResult get(Player player, List<ItemStack> stacks, int food, float saturation) {
        return HashMap::new;
    }

    public Holder<Attribute> getNaturalRegeneration() {
        return null;
    }
}

