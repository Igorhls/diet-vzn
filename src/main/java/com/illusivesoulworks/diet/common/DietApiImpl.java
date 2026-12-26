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

package com.illusivesoulworks.diet.common;

import com.illusivesoulworks.diet.api.DietApi;
import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.api.type.IDietResult;
import com.illusivesoulworks.diet.common.config.DietConfig;
import com.illusivesoulworks.diet.common.data.food.DietFoods;
import com.illusivesoulworks.diet.common.data.group.DietGroups;
import com.illusivesoulworks.diet.common.util.DietResult;
import com.illusivesoulworks.diet.common.util.DietValueGenerator;
import com.illusivesoulworks.diet.platform.Services;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.Triple;
import com.illusivesoulworks.diet.platform.DietNeoForgeMod;

public class DietApiImpl extends DietApi {

  @Override
  public Set<IDietGroup> getGroups(Player player, ItemStack input) {
    Map<IDietGroup, Float> values = DietApiImpl.getValues(player, input);
    if (values != null) {
      return values.keySet();
    }
    Set<IDietGroup> groups = new HashSet<>();
    Set<ItemStack> processed = new HashSet<>();
    List<ItemStack> stacks = new ArrayList<>();
    ArrayDeque<ItemStack> queue = new ArrayDeque<>();
    queue.add(input);
    while (!queue.isEmpty()) {
      ItemStack next = queue.poll();
      BiFunction<Player, ItemStack, Triple<List<ItemStack>, Integer, Float>> func = Services.REGISTRY.getOverride(next.getItem());
      if (func != null) {
        List<ItemStack> candidates = func.apply(player, next).getLeft();
        if (candidates.isEmpty()) {
          stacks.add(next);
          continue;
        }
        for (ItemStack candidate : candidates) {
          if (processed.add(candidate)) {
            queue.add(candidate);
            continue;
          }
          stacks.add(candidate);
        }
        continue;
      }
      stacks.add(next);
    }
    for (ItemStack stack : stacks) {
      Set<IDietGroup> found = new HashSet<>();
      for (IDietGroup group : DietGroups.getGroups(player.level())) {
        if (!group.contains(stack)) continue;
        found.add(group);
      }
      if (found.isEmpty()) {
        groups.addAll(DietValueGenerator.get(stack.getItem()).orElse(new HashSet<>()));
        continue;
      }
      groups.addAll(found);
    }
    return groups.isEmpty() ? DietValueGenerator.get(input.getItem()).orElse(new HashSet<>()) : groups;
  }

  @Override
  public IDietResult get(Player player, ItemStack input) {
    Map<IDietGroup, Float> values = DietApiImpl.getValues(player, input);
    if (values != null) {
      return values.isEmpty() ? DietResult.EMPTY : new DietResult(values);
    }
    float saturation;
    float healing;
    Set<IDietGroup> groups = this.getGroups(player, input);
    if (groups.isEmpty()) {
      return DietResult.EMPTY;
    }
    Item item = input.getItem();
    FoodProperties food = Services.REGISTRY.getFoodProperties(input, player);
    BiFunction<Player, ItemStack, Triple<List<ItemStack>, Integer, Float>> func = Services.REGISTRY.getOverride(item);
    Float override = DietConfig.SERVER.getFoodOverride(item);
    if (override != null) {
      healing = override;
      saturation = 0.0f;
    } else if (func != null) {
      Triple<List<ItemStack>, Integer, Float> apply = func.apply(player, input);
      healing = apply.getMiddle();
      saturation = apply.getRight();
    } else if (food != null) {
      healing = food.nutrition();
      if (healing == 0.0f) {
        return DietResult.EMPTY;
      }
      // Since 1.20.5 this is the absolute saturation (nutrition * modifier * 2), not the modifier
      saturation = food.saturation() / (healing * 2.0f);
    } else {
      Map<IDietGroup, Float> result = new HashMap<>();
      for (IDietGroup group : groups) {
        result.put(group, 0.0f);
      }
      return new DietResult(result);
    }
    return new DietResult(DietApiImpl.calculate(healing, saturation, groups));
  }

  @Override
  public IDietResult get(Player player, ItemStack input, int healing, float saturation) {
    return this.get(player, Collections.singletonList(input), healing, saturation);
  }

  @Override
  public IDietResult get(Player player, List<ItemStack> stacks, int food, float saturation) {
    Set<IDietGroup> groups = new HashSet<>();
    Map<IDietGroup, Float> result = new HashMap<>();
    for (ItemStack stack : stacks) {
      Map<IDietGroup, Float> values = DietApiImpl.getValues(player, stack);
      if (values != null) {
        values.forEach((group, value) -> result.merge(group, value, Float::sum));
      } else {
        groups.addAll(this.getGroups(player, stack));
      }
    }
    if (!groups.isEmpty()) {
      DietApiImpl.calculate(food, saturation, groups)
          .forEach((group, value) -> result.merge(group, value, Float::sum));
    }
    return result.isEmpty() ? DietResult.EMPTY : new DietResult(result);
  }

  /**
   * The exact gains set for the food by a datapack, or null if it has none.
   */
  private static Map<IDietGroup, Float> getValues(Player player, ItemStack stack) {
    Map<String, Float> values = DietFoods.get(player.level(), stack).orElse(null);
    if (values == null) {
      return null;
    }
    Map<IDietGroup, Float> result = new HashMap<>();
    values.forEach((name, value) -> DietGroups.getGroup(player.level(), name)
        .filter(group -> value > 0.0f).ifPresent(group -> result.put(group, value)));
    return result;
  }

  private static Map<IDietGroup, Float> calculate(float healing, float saturation, Set<IDietGroup> groups) {
    float quality = (healing + healing * saturation) / (float) groups.size();
    float gain = quality * 0.25f / (quality + 15.0f);
    gain = (float) ((double) gain * Math.pow(1.0f - (float) DietConfig.SERVER.gainPenaltyPerGroup.get().intValue() / 100.0f, groups.size() - 1));
    Map<IDietGroup, Float> result = new HashMap<>();
    for (IDietGroup group : groups) {
      float value = (float) ((double) gain * group.getGainMultiplier());
      value = Math.max(0.005f, (float) Math.round(value * 200.0f) / 200.0f);
      result.put(group, value);
    }
    return result;
  }

  @Override
  public Holder<Attribute> getNaturalRegeneration() {
    return DietNeoForgeMod.NATURAL_REGENERATION;
  }
}
