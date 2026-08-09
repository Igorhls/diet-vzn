/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.arguments.ArgumentType
 *  net.minecraft.core.BlockPos
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.tags.TagKey
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.food.FoodProperties
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.BlockHitResult
 *  org.apache.commons.lang3.tuple.Triple
 */
package com.illusivesoulworks.diet.platform.services;

import com.mojang.brigadier.arguments.ArgumentType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.apache.commons.lang3.tuple.Triple;

public interface IRegistryService {
    public Optional<Item> getItem(ResourceLocation var1);

    public ResourceLocation getItemKey(Item var1);

    public Optional<Attribute> getAttribute(ResourceLocation var1);

    public ResourceLocation getAttributeKey(Attribute var1);

    public Optional<MobEffect> getStatusEffect(ResourceLocation var1);

    public ResourceLocation getStatusEffectKey(MobEffect var1);

    public FoodProperties getFoodProperties(ItemStack var1, Player var2);

    public BiFunction<Player, ItemStack, Triple<List<ItemStack>, Integer, Float>> getOverride(Item var1);

    public boolean isIngredient(ItemStack var1);

    public boolean isSpecialFood(ItemStack var1);

    public Collection<Item> getItems();

    public Collection<Item> getTagItems(TagKey<Item> var1);

    public ItemStack getPickStack(BlockState var1, BlockHitResult var2, Level var3, BlockPos var4, ServerPlayer var5);

    public ArgumentType<String> getModIdArgument();
}

