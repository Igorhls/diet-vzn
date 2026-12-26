/*
 * Copyright (C) 2021-2023 Illusive Soulworks
 *
 * Diet is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * Diet is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Diet.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.illusivesoulworks.diet.common.data.suite;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.illusivesoulworks.diet.api.type.IDietEffect;
import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.api.type.IDietSuite;
import com.illusivesoulworks.diet.common.data.effect.DietEffect;
import com.illusivesoulworks.diet.common.data.group.DietGroups;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public final class DietSuite implements IDietSuite {
  private static final Comparator<IDietGroup> ORDER =
      Comparator.comparingInt(IDietGroup::getOrder).thenComparing(IDietGroup::getName);

  private final String name;
  private final Set<String> groupNames;
  private final List<IDietEffect> effects;

  public DietSuite(String name, Set<String> groupNames, List<IDietEffect> effects) {
    this.name = name;
    this.groupNames = ImmutableSet.copyOf(groupNames);
    this.effects = ImmutableList.copyOf(effects);
  }

  public static IDietSuite load(CompoundTag tag) {
    Set<String> set = new HashSet<>();
    CompoundTag groups = (CompoundTag) tag.get("Groups");
    if (groups != null) {
      set.addAll(groups.keySet());
    }
    List<IDietEffect> effects = new ArrayList<>();
    ListTag list = tag.getListOrEmpty("Effects");
    for (int i = 0; i < list.size(); i++) {
      effects.add(DietEffect.load(list.getCompoundOrEmpty(i)));
    }
    return new DietSuite(tag.getStringOr("Name", ""), set, effects);
  }

  @Override
  public String getName() {
    return this.name;
  }

  @Override
  public Set<IDietGroup> getGroups() {
    Set<IDietGroup> resolved = new TreeSet<>(ORDER);

    for (String groupName : this.groupNames) {
      DietGroups.SERVER.getGroup(groupName).or(() -> DietGroups.CLIENT.getGroup(groupName))
          .ifPresent(resolved::add);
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
      groups.put(group.getName(), group.save());
    }
    tag.put("Groups", groups);
    ListTag effects = new ListTag();
    for (IDietEffect effect : this.effects) {
      effects.add(DietEffect.save(effect));
    }
    tag.put("Effects", effects);
    return tag;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || this.getClass() != o.getClass()) {
      return false;
    }
    DietSuite dietSuite = (DietSuite) o;
    return Objects.equals(this.name, dietSuite.name);
  }

  @Override
  public int hashCode() {
    return Objects.hash(this.name);
  }

  public static class Builder {
    private final String name;
    private final Set<String> groupNames;
    private final List<IDietEffect> effects;

    public Builder(String name) {
      this.name = name;
      this.groupNames = new LinkedHashSet<>();
      this.effects = new ArrayList<>();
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
