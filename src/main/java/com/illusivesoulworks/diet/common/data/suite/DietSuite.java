/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.ImmutableList
 *  com.google.common.collect.ImmutableSet
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 */
package com.illusivesoulworks.diet.common.data.suite;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.illusivesoulworks.diet.api.type.IDietEffect;
import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.api.type.IDietSuite;
import com.illusivesoulworks.diet.common.data.group.DietGroups;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

public final class DietSuite
implements IDietSuite {
    private final String name;
    private final Set<String> groupNames;
    private final List<IDietEffect> effects;

    public DietSuite(String name, Set<String> groupNames, List<IDietEffect> effects) {
        this.name = name;
        this.groupNames = ImmutableSet.copyOf(groupNames);
        this.effects = ImmutableList.copyOf(effects);
    }

    public static IDietSuite load(CompoundTag tag) {
        HashSet<String> set = new HashSet<String>();
        CompoundTag groups = (CompoundTag)tag.get("Groups");
        if (groups != null) {
            set.addAll(groups.getAllKeys());
        }
        return new DietSuite(tag.getString("Name"), set, new ArrayList<IDietEffect>());
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public Set<IDietGroup> getGroups() {
        LinkedHashSet<IDietGroup> resolved = new LinkedHashSet<IDietGroup>();
        for (String groupName : this.groupNames) {
            DietGroups.SERVER.getGroup(groupName).ifPresent(resolved::add);
            DietGroups.CLIENT.getGroup(groupName).ifPresent(resolved::add);
        }
        return resolved;
    }

    @Override
    public List<IDietEffect> getEffects() {
        return this.effects;
    }

    @Override
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Name", this.name);
        CompoundTag groups = new CompoundTag();
        for (IDietGroup group : this.getGroups()) {
            groups.put(group.getName(), (Tag)group.save());
        }
        tag.put("Groups", (Tag)groups);
        return tag;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        DietSuite dietSuite = (DietSuite)o;
        return Objects.equals(this.name, dietSuite.name);
    }

    public int hashCode() {
        return Objects.hash(this.name);
    }

    public static class Builder {
        private final String name;
        private final Set<String> groupNames;
        private final List<IDietEffect> effects;

        public Builder(String name) {
            this.name = name;
            this.groupNames = new LinkedHashSet<String>();
            this.effects = new ArrayList<IDietEffect>();
        }

        public Builder groupName(String groupName) {
            this.groupNames.add(groupName);
            return this;
        }

        public Builder effect(IDietEffect effect) {
            this.effects.add(effect);
            return this;
        }

        public Builder effects(List<IDietEffect> effects) {
            this.effects.addAll(effects);
            return this;
        }

        public Builder clear() {
            this.groupNames.clear();
            this.effects.clear();
            return this;
        }

        public IDietSuite build() {
            return new DietSuite(this.name, this.groupNames, this.effects);
        }
    }
}

