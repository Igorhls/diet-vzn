/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.ImmutableMap
 *  com.google.common.collect.ImmutableSet
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  javax.annotation.Nonnull
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener
 *  net.minecraft.util.GsonHelper
 *  net.minecraft.util.profiling.ProfilerFiller
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.level.Level
 */
package com.illusivesoulworks.diet.common.data.group;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.illusivesoulworks.diet.DietConstants;
import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.api.util.DietColor;
import com.illusivesoulworks.diet.common.data.group.DietGroup;
import com.illusivesoulworks.diet.common.util.DietValueGenerator;
import com.illusivesoulworks.diet.platform.Services;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nonnull;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class DietGroups
extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    public static final DietGroups SERVER = Services.CAPABILITY.getGroupsListener();
    public static final DietGroups CLIENT = Services.CAPABILITY.getGroupsListener();
    private Map<String, IDietGroup> groups = new HashMap<String, IDietGroup>();

    public DietGroups() {
        super(GSON, "diet/groups");
    }

    public static Set<IDietGroup> getGroups(Level level) {
        DietGroups instance = level.isClientSide() ? CLIENT : SERVER;
        return ImmutableSet.copyOf(instance.groups.values());
    }

    public static Optional<IDietGroup> getGroup(Level level, String name) {
        DietGroups instance = level.isClientSide() ? CLIENT : SERVER;
        return Optional.ofNullable(instance.groups.get(name));
    }

    public Set<IDietGroup> getGroups() {
        return ImmutableSet.copyOf(this.groups.values());
    }

    public Optional<IDietGroup> getGroup(String name) {
        return Optional.ofNullable(this.groups.get(name));
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<String, IDietGroup> entry : this.groups.entrySet()) {
            tag.put(entry.getKey(), (Tag)entry.getValue().save());
        }
        return tag;
    }

    public void load(CompoundTag tag) {
        HashMap<String, IDietGroup> loaded = new HashMap<String, IDietGroup>();
        for (String key : tag.getAllKeys()) {
            loaded.put(key, DietGroup.load((CompoundTag)Objects.requireNonNull(tag.get(key))));
        }
        this.groups = loaded;
    }

    public void sync(ServerPlayer player) {
        HashMap<Item, Set<String>> items = new HashMap<Item, Set<String>>();
        for (Map.Entry<Item, Set<IDietGroup>> entry : DietValueGenerator.getAll().entrySet()) {
            HashSet<String> groups = new HashSet<String>();
            for (IDietGroup group : entry.getValue()) {
                groups.add(group.getName());
            }
            items.put(entry.getKey(), groups);
        }
        Services.NETWORK.sendDietGroupsS2C(player, this.save(), items);
    }

    protected void apply(@Nonnull Map<ResourceLocation, JsonElement> object, @Nonnull ResourceManager resourceManager, @Nonnull ProfilerFiller profilerFiller) {
        ResourceLocation resourcelocation;
        HashMap<String, DietGroup.Builder> map = new HashMap<String, DietGroup.Builder>();
        for (Map.Entry<ResourceLocation, JsonElement> entry2 : object.entrySet()) {
            resourcelocation = entry2.getKey();
            if (!resourcelocation.getNamespace().equals("diet")) continue;
            try {
                this.buildGroup(map.computeIfAbsent(resourcelocation.getPath(), DietGroup.Builder::new), GsonHelper.convertToJsonObject((JsonElement)entry2.getValue(), (String)"top element"));
            }
            catch (JsonParseException | IllegalArgumentException e) {
                DietConstants.LOG.error("Parsing error loading diet group {}", (Object)resourcelocation, (Object)e);
            }
        }
        for (Map.Entry<ResourceLocation, JsonElement> entry2 : object.entrySet()) {
            resourcelocation = entry2.getKey();
            if (resourcelocation.getPath().startsWith("_") || resourcelocation.getNamespace().equals("diet")) continue;
            try {
                this.buildGroup(map.computeIfAbsent(resourcelocation.getPath(), DietGroup.Builder::new), GsonHelper.convertToJsonObject((JsonElement)entry2.getValue(), (String)"top element"));
            }
            catch (JsonParseException | IllegalArgumentException e) {
                DietConstants.LOG.error("Parsing error loading diet group {}", (Object)resourcelocation, (Object)e);
            }
        }
        this.groups = (Map)map.entrySet().stream().collect(ImmutableMap.toImmutableMap(Map.Entry::getKey, entry -> ((DietGroup.Builder)entry.getValue()).build()));
        DietConstants.LOG.info("Loaded {} diet groups", (Object)map.size());
    }

    private void buildGroup(DietGroup.Builder builder, JsonObject topElement) {
        if (topElement.has("icon")) {
            String icon = GsonHelper.getAsString((JsonObject)topElement, (String)"icon");
            BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse((String)icon)).ifPresent(builder::icon);
        }
        if (topElement.has("color")) {
            String color = GsonHelper.getAsString((JsonObject)topElement, (String)"color");
            int col = color.startsWith("#") ? Integer.parseInt(color.substring(1), 16) : Integer.parseInt(color);
            int r = col >> 16 & 0xFF;
            int g = col >> 8 & 0xFF;
            int b = col & 0xFF;
            builder.color(new DietColor(r, g, b));
        }
        if (topElement.has("order")) {
            builder.order(GsonHelper.getAsInt((JsonObject)topElement, (String)"order"));
        }
        if (topElement.has("default_value")) {
            builder.defaultValue(GsonHelper.getAsFloat((JsonObject)topElement, (String)"default_value"));
        }
        if (topElement.has("gain_multiplier")) {
            builder.gainMultiplier(GsonHelper.getAsFloat((JsonObject)topElement, (String)"gain_multiplier"));
        }
        if (topElement.has("decay_multiplier")) {
            builder.decayMultiplier(GsonHelper.getAsFloat((JsonObject)topElement, (String)"decay_multiplier"));
        }
        if (topElement.has("beneficial")) {
            builder.beneficial(GsonHelper.getAsBoolean((JsonObject)topElement, (String)"beneficial"));
        }
    }
}

