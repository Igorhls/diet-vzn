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

package com.illusivesoulworks.diet.common.util;

import com.google.common.base.Stopwatch;
import com.google.common.collect.ImmutableMap;
import com.illusivesoulworks.diet.DietConstants;
import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.common.config.DietConfig;
import com.illusivesoulworks.diet.common.data.group.DietGroups;
import com.illusivesoulworks.diet.platform.Services;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public class DietValueGenerator {
  private static final Map<Item, Set<IDietGroup>> GENERATED = new HashMap<>();
  private static final Map<Item, List<Item>> TRAILS = new HashMap<>();
  private static final Comparator<ItemStack> COMPARATOR = new IngredientComparator();
  private static final Set<Item> UNGROUPED = new HashSet<>();
  private static final Map<Item, List<Recipe<?>>> RECIPES = new HashMap<>();
  private static final Set<Item> PROCESSED = new HashSet<>();

  public static void reload(MinecraftServer server) {
    GENERATED.clear();
    TRAILS.clear();
    if (DietConfig.SERVER.generateGroupsForEmptyItems.get()) {
      DietConstants.LOG.info("Generating diet values...");
      Stopwatch stopwatch = Stopwatch.createUnstarted();
      stopwatch.start();
      Set<IDietGroup> groups = DietGroups.getGroups(server.overworld());
      DietValueGenerator.findUngroupedFoods(groups);
      RecipeManager recipeManager = server.getRecipeManager();
      DietValueGenerator.findAllRecipesForItems(recipeManager, SlotDisplayContext.fromLevel(server.overworld()));
      DietValueGenerator.processItems(groups);
      stopwatch.stop();
      DietConstants.LOG.info("Generating diet values took {}", stopwatch);
    }
  }

  private static void processItems(Set<IDietGroup> groups) {
    DietConstants.LOG.info("Processing items...");
    PROCESSED.clear();
    for (Item item : UNGROUPED) {
      if (PROCESSED.contains(item)) continue;
      List<Item> trail = new ArrayList<>();
      DietValueGenerator.findGroups(groups, item, trail);
    }
    DietValueGenerator.retryEmptyItems(groups);
  }

  /**
   * Items that can be crafted into each other, such as a pie and its slices, are left without groups
   * when the search reaches them through their own recipe. By now the other item has been resolved, so
   * search again until nothing else is found.
   */
  private static void retryEmptyItems(Set<IDietGroup> groups) {
    boolean changed;

    do {
      changed = false;
      List<Item> empty = GENERATED.entrySet().stream()
          .filter(entry -> entry.getValue().isEmpty() && RECIPES.containsKey(entry.getKey()))
          .map(Map.Entry::getKey).toList();

      for (Item item : empty) {
        GENERATED.remove(item);
        TRAILS.remove(item);

        if (!DietValueGenerator.findGroups(groups, item, new ArrayList<>()).isEmpty()) {
          changed = true;
        }
      }
    } while (changed);
  }

  private static Set<IDietGroup> findGroups(Set<IDietGroup> groups, Item targetItem, List<Item> trail) {
    List<Recipe<?>> list;
    PROCESSED.add(targetItem);
    Set<IDietGroup> result = new HashSet<>();
    ItemStack proxy = new ItemStack(targetItem);
    for (IDietGroup group : groups) {
      if (!group.contains(proxy)) continue;
      result.add(group);
    }
    if (result.isEmpty() && !Services.REGISTRY.isExcluded(proxy)
        && (list = RECIPES.get(targetItem)) != null) {
      Set<IDietGroup> found = new HashSet<>();
      for (Recipe<?> recipe : list) {
        Set<Item> keys = new HashSet<>();
        block2: for (Ingredient ingredient : recipe.placementInfo().ingredients()) {
          List<ItemStack> itemStacks =
              ingredient.items().map(ItemStack::new).sorted(COMPARATOR).toList();
          for (int i = 0; i < itemStacks.size(); i++) {
            List<Item> subTrail;
            ItemStack stack = itemStacks.get(i);
            Item item = stack.getItem();
            if (i == 0) {
              if (keys.contains(item)) continue block2;
              keys.add(item);
            }
            if (Services.REGISTRY.isIngredient(stack)) continue;
            Set<IDietGroup> fallback = GENERATED.get(item);
            boolean addTrail = false;
            if (fallback != null) {
              found.addAll(fallback);
              addTrail = !fallback.isEmpty();
            } else if (!PROCESSED.contains(item)) {
              subTrail = new ArrayList<>();
              Set<IDietGroup> pending = new HashSet<>(DietValueGenerator.findGroups(groups, item, subTrail));
              found.addAll(pending);
              GENERATED.putIfAbsent(item, pending);
              TRAILS.putIfAbsent(item, subTrail);
              addTrail = !pending.isEmpty();
            }
            if (addTrail && (subTrail = TRAILS.get(item)) != null) {
              trail.add(item);
              trail.addAll(subTrail);
            }
            if (!found.isEmpty()) continue block2;
          }
        }
        if (found.isEmpty()) continue;
        break;
      }
      result.addAll(found);
    }
    GENERATED.putIfAbsent(targetItem, result);
    TRAILS.putIfAbsent(targetItem, trail);
    return result;
  }

  private static void findAllRecipesForItems(RecipeManager recipeManager, ContextMap context) {
    RECIPES.clear();
    Map<Item, List<Recipe<?>>> result = new HashMap<>();
    for (RecipeHolder<?> holder : recipeManager.getRecipes()) {
      Recipe<?> recipe = holder.value();
      ItemStack output = ItemStack.EMPTY;
      try {
        List<RecipeDisplay> displays = recipe.display();

        if (!displays.isEmpty()) {
          output = displays.getFirst().result().resolveForFirstStack(context);
        }
      } catch (Exception ignored) {
      }
      if (output == null || output.isEmpty()) continue;
      Item item = output.getItem();
      result.computeIfAbsent(item, k -> new ArrayList<>()).add(recipe);
    }
    RECIPES.putAll(result);
  }

  private static void findUngroupedFoods(Set<IDietGroup> groups) {
    UNGROUPED.clear();
    Set<Item> result = new HashSet<>();
    block0: for (Item item : Services.REGISTRY.getItems()) {
      ItemStack stack = item.getDefaultInstance();
      FoodProperties food = Services.REGISTRY.getFoodProperties(stack, null);
      if (food == null && !Services.REGISTRY.isSpecialFood(stack)) continue;
      for (IDietGroup group : groups) {
        if (!group.contains(stack)) continue;
        continue block0;
      }
      result.add(item);
    }
    UNGROUPED.addAll(result);
  }

  public static Map<Item, Set<IDietGroup>> getAll() {
    return ImmutableMap.copyOf(GENERATED);
  }

  public static void load(Map<Item, Set<String>> generated) {
    GENERATED.clear();
    for (Map.Entry<Item, Set<String>> entry : generated.entrySet()) {
      Set<IDietGroup> groups = new HashSet<>();
      for (String s : entry.getValue()) {
        DietGroups.CLIENT.getGroup(s).ifPresent(groups::add);
      }
      GENERATED.put(entry.getKey(), groups);
    }
  }

  public static Optional<Set<IDietGroup>> get(Item item) {
    return Optional.ofNullable(GENERATED.get(item));
  }

  public static List<Item> getTrail(Item item) {
    return TRAILS.getOrDefault(item, Collections.emptyList());
  }

  private static class IngredientComparator implements Comparator<ItemStack> {
    @Override
    public int compare(ItemStack o1, ItemStack o2) {
      Identifier rl1 = Services.REGISTRY.getItemKey(o1.getItem());
      Identifier rl2 = Services.REGISTRY.getItemKey(o2.getItem());
      if (rl1 == null) {
        return 1;
      }
      if (rl2 == null) {
        return -1;
      }
      String n1 = rl1.getNamespace();
      String n2 = rl2.getNamespace();
      if (n1.equals("minecraft") && !n2.equals("minecraft")) {
        return -1;
      }
      if (n2.equals("minecraft") && !n1.equals("minecraft")) {
        return 1;
      }
      return rl1.compareTo(rl2);
    }
  }
}
