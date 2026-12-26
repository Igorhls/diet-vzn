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

package com.illusivesoulworks.diet.common.capability;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.illusivesoulworks.diet.DietConstants;
import com.illusivesoulworks.diet.api.DietApi;
import com.illusivesoulworks.diet.api.type.IDietAttribute;
import com.illusivesoulworks.diet.api.type.IDietCondition;
import com.illusivesoulworks.diet.api.type.IDietEffect;
import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.api.type.IDietResult;
import com.illusivesoulworks.diet.api.type.IDietStatusEffect;
import com.illusivesoulworks.diet.api.type.IDietTracker;
import com.illusivesoulworks.diet.common.config.DietConfig;
import com.illusivesoulworks.diet.common.data.effect.DietEffect;
import com.illusivesoulworks.diet.common.data.effect.DietEffectsInfo;
import com.illusivesoulworks.diet.common.data.group.DietGroups;
import com.illusivesoulworks.diet.common.data.suite.DietSuites;
import com.illusivesoulworks.diet.common.util.DietResult;
import com.illusivesoulworks.diet.common.util.PlayerSensitive;
import com.illusivesoulworks.diet.platform.Services;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class PlayerDietTracker implements IDietTracker {
  private static final Map<Holder<MobEffect>, Integer> EFFECT_DURATION = new HashMap<>();
  private static final TagKey<MobEffect> TAINT = TagKey.create(Registries.MOB_EFFECT,
      ResourceLocation.fromNamespaceAndPath(DietConstants.MOD_ID, "taint"));
  private static final int TAINT_INTERVAL = 40;
  private static final int TAINT_WARNING_COOLDOWN = 1200;
  private final Player player;
  private final Map<String, Float> values = new HashMap<>();
  private final Map<Holder<Attribute>, Set<ResourceLocation>> activeModifiers = new HashMap<>();
  private final Set<Item> eatenFood = new HashSet<>();
  private boolean active = true;
  private String suite = "builtin";
  private int prevFood = 0;
  private ItemStack captured = ItemStack.EMPTY;
  private boolean firstTick = true;
  private float savedHealth = 0.0f;
  private ItemStack eating = ItemStack.EMPTY;
  private Item countedItem = null;
  private int countedTick = -1;
  private Set<Holder<MobEffect>> harmfulEffects = new HashSet<>();
  private final List<Item> recentFoods = new ArrayList<>();
  private int taintTicks = 0;
  private int taintWarningCooldown = 0;

  public PlayerDietTracker(Player player) {
    this.player = player;
    if (player != null) {
      this.initSuite();
    }
  }

  @Override
  public void initSuite() {
    Map<String, Float> oldValues = new HashMap<>(this.values);
    this.values.clear();
    DietSuites.getSuite(this.player.level(), this.suite).ifPresent(suite -> {
      for (IDietGroup group : suite.getGroups()) {
        String name = group.getName();
        float amount = oldValues.containsKey(name) ? oldValues.get(name) : group.getDefaultValue();
        this.values.put(name, Mth.clamp(amount, 0.0f, 1.0f));
      }
    });
  }

  @Override
  public void tick() {
    if (!this.player.level().isClientSide()) {
      // The game reuses the food data of the old player after leaving the End
      ((PlayerSensitive) this.player.getFoodData()).setPlayer(this.player);
      boolean refresh = this.firstTick || this.player.tickCount % 80 == 0;
      float healthToRestore = 0.0f;
      if (this.firstTick) {
        this.firstTick = false;
        // The bonus health is not saved, so the game cut the health to the maximum without it
        if (this.player.isAlive() && this.player.getHealth() >= this.player.getMaxHealth()) {
          healthToRestore = this.savedHealth;
        }
        this.sync();
        if (this.player instanceof ServerPlayer sp) {
          DietGroups.SERVER.sync(sp);
          DietSuites.SERVER.sync(sp);
        }
      }
      int currentFood = this.player.getFoodData().getFoodLevel();
      if (!this.player.isCreative() && this.active && currentFood < this.prevFood
          && !Services.EVENT.fireApplyDecayEvent(this.player)) {
        this.decay(this.prevFood - currentFood);
      }
      this.prevFood = currentFood;
      this.tickTaint();
      if (refresh) {
        for (Map.Entry<Holder<Attribute>, Set<ResourceLocation>> entry : this.activeModifiers.entrySet()) {
          AttributeInstance att = this.player.getAttribute(entry.getKey());
          if (att == null) continue;
          for (ResourceLocation id : entry.getValue()) {
            att.removeModifier(id);
          }
        }
        this.activeModifiers.clear();
        if (this.active) {
          this.applyEffects();
        } else {
          this.harmfulEffects.clear();
        }
        if (healthToRestore > this.player.getHealth()) {
          this.player.setHealth(healthToRestore);
        }
      }
    }
  }

  private MobEffectInstance getTaint() {
    for (MobEffectInstance effect : this.player.getActiveEffects()) {
      if (effect.getEffect().is(TAINT)) {
        return effect;
      }
    }
    return null;
  }

  private float getTaintScale() {
    return this.getTaint() == null ? 1.0f
        : 1.0f - DietConfig.SERVER.taintGainPenalty.get() / 100.0f;
  }

  @Override
  public float getGainScale(ItemStack stack) {
    float penalty = DietConfig.SERVER.repeatedFoodPenalty.get() / 100.0f;
    long repeats = penalty == 0.0f ? 0
        : this.recentFoods.stream().filter(item -> item == stack.getItem()).count();
    return this.getTaintScale() * (float) Math.pow(1.0f - penalty, repeats);
  }

  private void addRecentFood(Item item) {
    if (DietConfig.SERVER.repeatedFoodPenalty.get() == 0) {
      return;
    }
    this.recentFoods.add(item);
    while (this.recentFoods.size() > DietConfig.SERVER.repeatedFoodHistory.get()) {
      this.recentFoods.removeFirst();
    }
    this.syncRecentFoods();
  }

  private void syncRecentFoods() {
    if (this.player instanceof ServerPlayer sp) {
      Services.NETWORK.sendRecentFoodsS2C(sp, this.getRecentFoods());
    }
  }

  @Override
  public List<Item> getRecentFoods() {
    return List.copyOf(this.recentFoods);
  }

  @Override
  public void setRecentFoods(List<Item> foods) {
    this.recentFoods.clear();
    this.recentFoods.addAll(foods);
  }

  private void tickTaint() {
    if (this.taintWarningCooldown > 0) {
      this.taintWarningCooldown--;
    }
    int loss = DietConfig.SERVER.taintDietLoss.get();
    int penalty = DietConfig.SERVER.taintGainPenalty.get();
    if (!this.active || this.player.isCreative() || (loss == 0 && penalty == 0)) {
      return;
    }
    MobEffectInstance taint = this.getTaint();
    if (taint == null) {
      return;
    }
    if (this.taintWarningCooldown == 0 && DietConfig.SERVER.warnHarmfulEffects.get()
        && this.player instanceof ServerPlayer sp) {
      Component message = Component.translatable("message.diet.taint",
          Component.translatable(taint.getDescriptionId()));
      sp.displayClientMessage(message, true);
    }
    this.taintWarningCooldown = TAINT_WARNING_COOLDOWN;
    // Short exposures add up, so the count is kept when the effect ends
    if (++this.taintTicks < TAINT_INTERVAL) {
      return;
    }
    this.taintTicks = 0;
    if (loss == 0 || Services.EVENT.fireApplyDecayEvent(this.player)) {
      return;
    }
    float amount = loss / 100.0f * TAINT_INTERVAL / 1200.0f;
    Map<String, Float> updated = new HashMap<>();
    for (String name : DietSuites.getGroupNames(this.player.level(), this.suite)) {
      float value = this.getValue(name);
      if (value > 0.0f) {
        updated.put(name, Math.max(0.0f, value - amount));
      }
    }
    if (!updated.isEmpty()) {
      this.values.putAll(updated);
      this.sync(this.suite, updated);
    }
  }

  /**
   * Shortens a taint effect that is about to be added to a player with a balanced diet.
   */
  public MobEffectInstance resistTaint(MobEffectInstance effect) {
    int reduction = DietConfig.SERVER.taintDurationReduction.get();
    if (reduction == 0 || !this.active || !effect.getEffect().is(TAINT)
        || effect.isInfiniteDuration() || !this.isBalanced()) {
      return effect;
    }
    int duration = Math.max(1, Math.round(effect.getDuration() * (100 - reduction) / 100.0f));
    return new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier(),
        effect.isAmbient(), effect.isVisible(), effect.showIcon());
  }

  private boolean isBalanced() {
    float minimum = DietConfig.SERVER.balancedDietMinimum.get() / 100.0f;
    Set<String> groups =
        new HashSet<>(DietSuites.getGroupNames(this.player.level(), this.suite));
    groups.retainAll(new HashSet<>(DietConfig.SERVER.balancedDietGroups.get()));
    return !groups.isEmpty()
        && groups.stream().allMatch(name -> this.getValue(name) >= minimum);
  }

  private boolean canGainFromFood() {
    return DietConfig.SERVER.allowOvereating.get()
        || this.prevFood != this.player.getFoodData().getFoodLevel();
  }

  @Override
  public void consume(ItemStack stack, int healing, float saturationModifier) {
    IDietResult result;
    if (this.active && this.canGainFromFood() && !Services.EVENT.fireConsumeStackEvent(stack, this.player) && (result = DietApi.getInstance().get(this.player, stack, healing, saturationModifier)) != DietResult.EMPTY) {
      this.addEaten(stack.getItem());
      this.apply(result, this.getGainScale(stack));
      this.addRecentFood(stack.getItem());
    }
  }

  @Override
  public void consume(List<ItemStack> stacks, int healing, float saturationModifier) {
    IDietResult result;
    if (this.active && this.canGainFromFood() && (result = DietApi.getInstance().get(this.player, stacks, healing, saturationModifier)) != DietResult.EMPTY) {
      this.apply(result, this.getTaintScale());
    }
  }

  @Override
  public void consume(ItemStack stack) {
    IDietResult result;
    if (this.active && this.canGainFromFood() && !Services.EVENT.fireConsumeStackEvent(stack, this.player) && (result = DietApi.getInstance().get(this.player, stack)) != DietResult.EMPTY) {
      this.addEaten(stack.getItem());
      this.apply(result, this.getGainScale(stack));
      this.addRecentFood(stack.getItem());
    }
  }

  @Override
  public float getValue(String group) {
    return this.values.getOrDefault(group, 0.0f);
  }

  @Override
  public void setValue(String group, float amount) {
    this.values.put(group, Mth.clamp(amount, 0.0f, 1.0f));
  }

  @Override
  public Map<String, Float> getValues() {
    return ImmutableMap.copyOf(this.values);
  }

  @Override
  public void setValues(Map<String, Float> entries) {
    for (Map.Entry<String, Float> entry : entries.entrySet()) {
      this.values.put(entry.getKey(), entry.getValue());
    }
  }

  @Override
  public String getSuite() {
    return this.suite;
  }

  @Override
  public void setSuite(String name) {
    if (!this.suite.equals(name)) {
      this.suite = name;
      this.initSuite();
    }
  }

  @Override
  public Map<Holder<Attribute>, Set<ResourceLocation>> getModifiers() {
    return ImmutableMap.copyOf(this.activeModifiers);
  }

  @Override
  public void setModifiers(Map<Holder<Attribute>, Set<ResourceLocation>> modifiers) {
    this.activeModifiers.clear();
    this.activeModifiers.putAll(modifiers);
  }

  @Override
  public boolean isActive() {
    return this.active;
  }

  @Override
  public void setActive(boolean active) {
    this.active = active;
  }

  @Override
  public Player getPlayer() {
    return this.player;
  }

  private void applyEffects() {
    if (Services.EVENT.fireApplyEffectEvent(this.player)) {
      return;
    }
    DietEffectsInfo info = new DietEffectsInfo();
    Set<Holder<MobEffect>> harmful = new HashSet<>();
    DietSuites.getSuite(this.player.level(), this.suite).ifPresent(suite -> {
      int source = -1;
      for (IDietEffect effect : suite.getEffects()) {
        source++;
        boolean match = true;
        int multiplier = 0;
        for (IDietCondition condition : effect.getConditions()) {
          int matches = condition.getMatches(this.player, this.values);
          if (matches == 0) {
            match = false;
            break;
          }
          if (condition.getMatchMethod() != DietEffect.MatchMethod.EVERY) continue;
          multiplier += matches;
        }
        if (!match) continue;
        multiplier = Math.max(1, multiplier);
        for (IDietAttribute attribute : effect.getAttributes()) {
          AttributeInstance att = this.player.getAttribute(attribute.getAttribute());
          AttributeModifier mod = new AttributeModifier(effect.getId(), attribute.getBaseAmount() + (double) (multiplier - 1) * attribute.getIncrement(), attribute.getOperation());
          if (att == null || att.hasModifier(effect.getId())) continue;
          att.addTransientModifier(mod);
          this.activeModifiers.computeIfAbsent(attribute.getAttribute(), k -> new HashSet<>()).add(effect.getId());
          info.addModifier(attribute.getAttribute().value(), mod, source);
        }
        for (IDietStatusEffect statusEffect : effect.getStatusEffects()) {
          int duration = EFFECT_DURATION.getOrDefault(statusEffect.getEffect(), 100);
          MobEffectInstance instance = new MobEffectInstance(statusEffect.getEffect(), duration, statusEffect.getBasePower() + (multiplier - 1) * statusEffect.getIncrement(), true, false, true);
          this.player.addEffect(instance);
          info.addEffect(instance, source);
          if (statusEffect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
            harmful.add(statusEffect.getEffect());
            if (!this.harmfulEffects.contains(statusEffect.getEffect())) {
              this.warn(instance, effect.getConditions());
            }
          }
        }
      }
    });
    this.harmfulEffects = harmful;
    if (this.player instanceof ServerPlayer sp) {
      Services.NETWORK.sendEffectsInfoS2C(sp, info);
    }
  }

  private void warn(MobEffectInstance effect, List<IDietCondition> conditions) {
    if (!DietConfig.SERVER.warnHarmfulEffects.get() || !(this.player instanceof ServerPlayer sp)) {
      return;
    }
    MutableComponent name = Component.translatable(effect.getDescriptionId());
    if (effect.getAmplifier() > 0) {
      name.append(" ").append(Component.translatable("potion.potency." + effect.getAmplifier()));
    }
    MutableComponent groups = Component.empty();
    List<String> names = conditions.stream().flatMap(condition -> condition.getGroups().stream())
        .distinct().sorted().toList();
    for (int i = 0; i < names.size(); i++) {
      groups.append(i > 0 ? ", " : "")
          .append(Component.translatable("groups.diet." + names.get(i) + ".name"));
    }
    Component message = Component.translatable("message.diet.harmful_effect", name, groups);
    sp.displayClientMessage(message, true);
  }

  private void decay(int foodDiff) {
    Map<String, Float> updated = new HashMap<>();
    long size = this.values.values().stream().filter(val -> val > 0.0f).count();
    if (size <= 0L) {
      return;
    }
    float scale = (float) foodDiff / (float) size;
    float finalScale = (float) ((double) scale * Math.pow(1.0f - (float) DietConfig.SERVER.decayPenaltyPerGroup.get().intValue() / 100.0f, size - 1L));
    DietSuites.getSuite(this.player.level(), this.suite).ifPresent(suite -> {
      for (IDietGroup group : suite.getGroups()) {
        String name = group.getName();
        float value = this.getValue(name);
        float decay = (float) (Math.exp(value) * (double) finalScale * group.getDecayMultiplier() / 100.0);
        if (!(decay > 0.0f)) continue;
        value = Mth.clamp(value - decay, 0.0f, 1.0f);
        this.values.put(name, value);
        updated.put(name, value);
      }
    });
    if (!updated.isEmpty()) {
      this.sync(this.suite, updated);
    }
  }

  private void apply(IDietResult result, float scale) {
    Map<IDietGroup, Float> entries = result.get();
    Map<String, Float> applied = new HashMap<>();
    Set<String> suiteGroups = DietSuites.getGroupNames(this.player.level(), this.suite);
    for (Map.Entry<IDietGroup, Float> entry : entries.entrySet()) {
      IDietGroup group = entry.getKey();
      String name = group.getName();
      if (!suiteGroups.contains(name)) {
        continue;
      }
      // Groups added by a datapack reload have no value yet
      float current = this.values.getOrDefault(name, group.getDefaultValue());
      float value = Mth.clamp(entry.getValue() * scale + current, 0.0f, 1.0f);
      this.values.put(name, value);
      applied.put(name, value);
    }
    if (!applied.isEmpty()) {
      this.sync(this.suite, applied);
    }
  }

  @Override
  public void sync() {
    this.sync(this.suite, this.values);
    this.sync(this.active);
    this.sync(this.eatenFood);
    this.syncRecentFoods();
  }

  private void sync(Set<Item> values) {
    if (this.player instanceof ServerPlayer sp) {
      Services.NETWORK.sendEatenS2C(sp, values);
    }
  }

  private void sync(String suite, Map<String, Float> values) {
    if (this.player instanceof ServerPlayer sp) {
      Services.NETWORK.sendDietS2C(sp, suite, values);
    }
  }

  private void sync(boolean flag) {
    if (this.player instanceof ServerPlayer sp) {
      Services.NETWORK.sendActivationS2C(sp, flag);
    }
  }

  @Override
  public void captureStack(ItemStack stack) {
    this.captured = stack;
  }

  @Override
  public ItemStack getCapturedStack() {
    return this.captured;
  }

  /**
   * Remembers the food that is about to be eaten, so that it counts even when another mod feeds the
   * player without finishing the use of the item.
   */
  public void startEating(ItemStack stack) {
    this.eating = this.captured.isEmpty() ? stack.copy() : ItemStack.EMPTY;
  }

  public void finishEating() {
    if (!this.eating.isEmpty()) {
      ItemStack stack = this.eating;
      this.eating = ItemStack.EMPTY;
      this.countedItem = stack.getItem();
      this.countedTick = this.player.tickCount;
      this.consume(stack);
    }
  }

  /**
   * Counts a food whose use has finished, unless it was already counted when it was eaten.
   */
  public void finishUsing(ItemStack stack) {
    boolean counted =
        this.countedItem == stack.getItem() && this.countedTick == this.player.tickCount;
    this.countedItem = null;
    if (!counted) {
      this.consume(stack);
    }
  }

  @Override
  public void addEaten(Item item) {
    this.eatenFood.add(item);
    this.sync(Sets.newHashSet(item));
  }

  @Override
  public Set<Item> getEaten() {
    return this.eatenFood;
  }

  @Override
  public void setEaten(Set<Item> foods) {
    this.eatenFood.clear();
    this.eatenFood.addAll(foods);
  }

  @Override
  public void save(CompoundTag tag) {
    for (Map.Entry<String, Float> group : this.getValues().entrySet()) {
      tag.putFloat(group.getKey(), group.getValue());
    }
    tag.putString("Suite", this.suite);
    tag.putFloat("Health", this.player.getHealth());
    ListTag list = new ListTag();
    for (Item item : this.getEaten()) {
      ResourceLocation rl = BuiltInRegistries.ITEM.getKey(item);
      list.add(StringTag.valueOf(Objects.requireNonNull(rl).toString()));
    }
    tag.put("Eaten", list);
    ListTag recent = new ListTag();
    for (Item item : this.recentFoods) {
      recent.add(StringTag.valueOf(BuiltInRegistries.ITEM.getKey(item).toString()));
    }
    tag.put("Recent", recent);
    tag.putBoolean("Active", this.isActive());
  }

  @Override
  public void load(CompoundTag tag) {
    String savedSuite = tag.getString("Suite");
    // The datapack with the suite may have been removed
    if (DietSuites.getSuite(this.player.level(), savedSuite).isPresent()) {
      this.setSuite(savedSuite);
    }
    this.savedHealth = tag.getFloat("Health");
    Map<String, Float> groups = new HashMap<>();
    DietSuites.getSuite(this.player.level(), this.suite).ifPresent(suite -> {
      for (IDietGroup group : suite.getGroups()) {
        String name = group.getName();
        float amount = tag.contains(name) ? tag.getFloat(name) : group.getDefaultValue();
        groups.put(name, Mth.clamp(amount, 0.0f, 1.0f));
      }
    });
    // Until 1.0.3 the bonuses were saved with the player, this list is needed to remove them
    ListTag list = tag.getList("Modifiers", 10);
    Map<Holder<Attribute>, Set<ResourceLocation>> modifiers = new HashMap<>();
    for (int i = 0; i < list.size(); i++) {
      CompoundTag attributeTag = list.getCompound(i);
      BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(attributeTag.getString("AttributeName"))).ifPresent(att -> {
        Set<ResourceLocation> ids = new HashSet<>();
        ListTag idList = attributeTag.getList("IDs", 8);
        if (idList.isEmpty()) {
          idList = attributeTag.getList("UUIDs", 8);
        }
        for (int j = 0; j < idList.size(); ++j) {
          ids.add(ResourceLocation.parse(idList.getString(j).replace("-", "_")));
        }
        modifiers.put(att, ids);
      });
    }
    list = tag.getList("Eaten", 8);
    Set<Item> eaten = new HashSet<>();
    for (int i = 0; i < list.size(); i++) {
      BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(list.getString(i))).ifPresent(eaten::add);
    }
    this.setEaten(eaten);
    list = tag.getList("Recent", 8);
    List<Item> recent = new ArrayList<>();
    for (int i = 0; i < list.size(); i++) {
      BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(list.getString(i))).ifPresent(recent::add);
    }
    this.setRecentFoods(recent);
    this.setModifiers(modifiers);
    this.setValues(groups);
    this.setActive(!tag.contains("Active") || tag.getBoolean("Active"));
  }

  @Override
  public void copy(Player oldPlayer, boolean wasDeath) {
    Services.CAPABILITY.get(this.player).ifPresent(diet -> Services.CAPABILITY.get(oldPlayer).ifPresent(originalDiet -> {
      Map<String, Float> originalValues = originalDiet.getValues();
      diet.setSuite(originalDiet.getSuite());
      DietSuites.getSuite(this.player.level(), this.suite).ifPresent(suite -> {
        for (IDietGroup group : suite.getGroups()) {
          String id = group.getName();
          float originalValue = originalValues.getOrDefault(id, group.getDefaultValue());
          float newValue = originalValue;
          if (wasDeath) {
            if (DietConfig.SERVER.deathPenaltyMethod.get() == DietConfig.DeathPenaltyMethod.RESET) {
              newValue = group.getDefaultValue();
            } else {
              float loss = (float) DietConfig.SERVER.deathPenaltyLoss.get().intValue() / 100.0f;
              newValue = DietConfig.SERVER.deathPenaltyMethod.get() == DietConfig.DeathPenaltyMethod.AMOUNT ? (newValue - loss) : (newValue * (1.0f - loss));
              newValue = Math.min(originalValue, Math.max(newValue, (float) DietConfig.SERVER.deathPenaltyMin.get().intValue() / 100.0f));
            }
          }
          diet.setValue(id, newValue);
        }
      });
      diet.setActive(originalDiet.isActive());
      diet.setRecentFoods(originalDiet.getRecentFoods());
      if (!wasDeath) {
        diet.setModifiers(originalDiet.getModifiers());
      }
    }));
  }

  static {
    EFFECT_DURATION.put(MobEffects.NIGHT_VISION, 300);
    EFFECT_DURATION.put(MobEffects.CONFUSION, 300);
  }
}
