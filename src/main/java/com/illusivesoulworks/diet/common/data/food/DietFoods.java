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

package com.illusivesoulworks.diet.common.data.food;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.illusivesoulworks.diet.DietConstants;
import com.illusivesoulworks.diet.platform.Services;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import javax.annotation.Nonnull;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Foods with exact gains for each group, from the files in <code>data/namespace/diet/foods</code>.
 */
public class DietFoods extends SimpleJsonResourceReloadListener<JsonElement> {
  public static final DietFoods SERVER = new DietFoods();
  public static final DietFoods CLIENT = new DietFoods();

  private Map<Item, Map<String, Float>> items = new HashMap<>();
  private Map<TagKey<Item>, Map<String, Float>> tags = new LinkedHashMap<>();

  public DietFoods() {
    super(ExtraCodecs.JSON, FileToIdConverter.json("diet/foods"));
  }

  public static Optional<Map<String, Float>> get(Level level, ItemStack stack) {
    DietFoods instance = level.isClientSide() ? CLIENT : SERVER;
    Map<String, Float> values = instance.items.get(stack.getItem());
    if (values == null) {
      for (Map.Entry<TagKey<Item>, Map<String, Float>> entry : instance.tags.entrySet()) {
        if (stack.is(entry.getKey())) {
          return Optional.of(entry.getValue());
        }
      }
    }
    return Optional.ofNullable(values);
  }

  public CompoundTag save() {
    CompoundTag tag = new CompoundTag();
    this.items.forEach((item, values) ->
        tag.put(String.valueOf(Services.REGISTRY.getItemKey(item)), saveValues(values)));
    this.tags.forEach((key, values) -> tag.put("#" + key.location(), saveValues(values)));
    return tag;
  }

  private static CompoundTag saveValues(Map<String, Float> values) {
    CompoundTag tag = new CompoundTag();
    values.forEach(tag::putFloat);
    return tag;
  }

  public void load(CompoundTag tag) {
    Map<String, Map<String, Float>> loaded = new LinkedHashMap<>();
    for (String key : tag.keySet()) {
      CompoundTag entry = tag.getCompoundOrEmpty(key);
      Map<String, Float> values = new HashMap<>();
      for (String group : entry.keySet()) {
        values.put(group, entry.getFloatOr(group, 0.0f));
      }
      loaded.put(key, values);
    }
    this.setValues(loaded);
  }

  public void sync(ServerPlayer player) {
    Services.NETWORK.sendDietFoodsS2C(player, this.save());
  }

  @Override
  protected void apply(@Nonnull Map<Identifier, JsonElement> object,
                       @Nonnull ResourceManager resourceManager,
                       @Nonnull ProfilerFiller profilerFiller) {
    Map<String, Map<String, Float>> loaded = new TreeMap<>();
    for (Map.Entry<Identifier, JsonElement> entry : new TreeMap<>(object).entrySet()) {
      try {
        loaded.putAll(this.readValues(entry.getValue()));
      } catch (RuntimeException e) {
        DietConstants.LOG.error("Skipping diet foods {} because it has errors", entry.getKey(), e);
      }
    }
    this.setValues(loaded);
    DietConstants.LOG.info("Loaded diet values for {} foods and tags", loaded.size());
  }

  private Map<String, Map<String, Float>> readValues(JsonElement json) {
    Map<String, Map<String, Float>> loaded = new HashMap<>();
    JsonObject foods = GsonHelper.getAsJsonObject(
        GsonHelper.convertToJsonObject(json, "top element"), "values");
    for (String key : foods.keySet()) {
      Identifier.parse(key.startsWith("#") ? key.substring(1) : key);
      JsonObject groups = GsonHelper.getAsJsonObject(foods, key);
      Map<String, Float> values = new HashMap<>();
      for (String group : groups.keySet()) {
        float value = GsonHelper.getAsFloat(groups, group);
        if (!(value >= 0.0f && value <= 1.0f)) {
          throw new IllegalArgumentException(
              "The value of " + group + " for " + key + " must be from 0 to 1");
        }
        values.put(group, value);
      }
      loaded.put(key, values);
    }
    return loaded;
  }

  private void setValues(Map<String, Map<String, Float>> loaded) {
    Map<Item, Map<String, Float>> newItems = new HashMap<>();
    Map<TagKey<Item>, Map<String, Float>> newTags = new LinkedHashMap<>();
    loaded.forEach((key, values) -> {
      if (key.startsWith("#")) {
        newTags.put(TagKey.create(Registries.ITEM, Identifier.parse(key.substring(1))), values);
      } else {
        // Foods from mods that are not installed are ignored
        Services.REGISTRY.getItem(Identifier.parse(key)).ifPresent(item -> newItems.put(item, values));
      }
    });
    this.items = newItems;
    this.tags = newTags;
  }
}
