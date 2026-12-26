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

package com.illusivesoulworks.diet.client.screen;

import com.illusivesoulworks.diet.api.DietApi;
import com.illusivesoulworks.diet.api.type.IDietAttribute;
import com.illusivesoulworks.diet.api.type.IDietCondition;
import com.illusivesoulworks.diet.api.type.IDietEffect;
import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.api.type.IDietStatusEffect;
import com.illusivesoulworks.diet.api.type.IDietSuite;
import com.illusivesoulworks.diet.api.type.IDietTracker;
import com.illusivesoulworks.diet.common.data.effect.DietEffect;
import com.illusivesoulworks.diet.common.data.effect.DietEffectsInfo;
import com.illusivesoulworks.diet.common.data.suite.DietSuites;
import com.illusivesoulworks.diet.platform.Services;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class DietTooltip {
  private static final DecimalFormat ATTRIBUTE_FORMAT = Util.make(new DecimalFormat("#.##"), num -> num.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT)));

  /**
   * The effects that are active now, under the condition that causes each of them.
   */
  public static List<Component> getEffects() {
    List<Component> tooltips = new ArrayList<>();
    Player player = Minecraft.getInstance().player;
    if (player == null) {
      return tooltips;
    }
    Map<Integer, DietEffectsInfo> sources = new TreeMap<>();
    for (DietEffectsInfo.AttributeModifier modifier : DietScreen.tooltip.getModifiers()) {
      sources.computeIfAbsent(modifier.getSource(), k -> new DietEffectsInfo()).getModifiers().add(modifier);
    }
    for (DietEffectsInfo.StatusEffect effect : DietScreen.tooltip.getEffects()) {
      sources.computeIfAbsent(effect.getSource(), k -> new DietEffectsInfo()).getEffects().add(effect);
    }
    IDietTracker tracker = Services.CAPABILITY.get(player).orElse(null);
    IDietSuite suite = tracker == null ? null
        : DietSuites.getSuite(player.level(), tracker.getSuite()).orElse(null);
    for (Map.Entry<Integer, DietEffectsInfo> entry : sources.entrySet()) {
      List<Component> lines = DietTooltip.getLines(entry.getValue());
      if (lines.isEmpty()) {
        continue;
      }
      if (tooltips.isEmpty()) {
        tooltips.add(Component.translatable("tooltip.diet.effects"));
      }
      tooltips.add(Component.empty());
      if (suite != null && entry.getKey() < suite.getEffects().size()) {
        DietTooltip.addConditions(tooltips, suite, suite.getEffects().get(entry.getKey()),
            tracker.getValues());
      }
      tooltips.addAll(lines);
    }
    return tooltips;
  }

  /**
   * Every effect that depends on the group, active or not.
   */
  public static List<Component> getGroupEffects(IDietSuite suite, String group) {
    List<Component> tooltips = new ArrayList<>();
    for (IDietEffect effect : suite.getEffects()) {
      if (effect.getConditions().stream().noneMatch(condition -> condition.getGroups().contains(group))) {
        continue;
      }
      DietEffectsInfo info = new DietEffectsInfo();
      for (IDietAttribute attribute : effect.getAttributes()) {
        info.addModifier(attribute.getAttribute().value(), attribute.getOperation(), (float) attribute.getBaseAmount(), 0);
      }
      for (IDietStatusEffect statusEffect : effect.getStatusEffects()) {
        info.addEffect(statusEffect.getEffect().value(), statusEffect.getBasePower(), 0);
      }
      tooltips.add(tooltips.isEmpty()
          ? Component.translatable("groups.diet." + group + ".name") : Component.empty());
      DietTooltip.addConditions(tooltips, suite, effect, null);
      tooltips.addAll(DietTooltip.getLines(info));
    }
    return tooltips;
  }

  /**
   * The values of the group where an effect starts or ends.
   */
  public static Set<Float> getMarks(IDietSuite suite, String group) {
    Set<Float> marks = new TreeSet<>();
    for (IDietEffect effect : suite.getEffects()) {
      for (IDietCondition condition : effect.getConditions()) {
        if (condition instanceof DietEffect.DietCondition range && range.groups.contains(group)
            && range.match != DietEffect.MatchMethod.AVERAGE) {
          if (range.above > 0.0) {
            marks.add((float) range.above);
          }
          if (range.below < 1.0) {
            marks.add((float) range.below);
          }
        }
      }
    }
    return marks;
  }

  private static void addConditions(List<Component> tooltips, IDietSuite suite, IDietEffect effect,
                                    Map<String, Float> values) {
    for (IDietCondition condition : effect.getConditions()) {
      if (condition instanceof DietEffect.DietCondition range) {
        tooltips.add(DietTooltip.getCondition(suite, range, values).withStyle(ChatFormatting.GRAY));
      }
    }
  }

  private static MutableComponent getCondition(IDietSuite suite, DietEffect.DietCondition condition,
                                               Map<String, Float> values) {
    List<String> names = suite.getGroups().stream().map(IDietGroup::getName)
        .filter(condition.groups::contains).toList();
    DietEffect.MatchMethod match = condition.match;
    boolean anyGroup = match == DietEffect.MatchMethod.EVERY || match == DietEffect.MatchMethod.ANY;
    // For an active effect, only name the groups that count
    if (values != null && anyGroup) {
      List<String> matched = names.stream().filter(name -> {
        float value = values.getOrDefault(name, 0.0f);
        return value >= (float) condition.above && value <= (float) condition.below;
      }).toList();
      if (!matched.isEmpty()) {
        names = matched;
        match = DietEffect.MatchMethod.ALL;
      }
    }
    MutableComponent groups = Component.empty();
    for (int i = 0; i < names.size(); i++) {
      groups.append(i > 0 ? ", " : "")
          .append(Component.translatable("groups.diet." + names.get(i) + ".name"));
    }
    if (match == DietEffect.MatchMethod.NONE
        || names.size() > 1 && match != DietEffect.MatchMethod.ALL) {
      groups = Component.translatable("tooltip.diet.match." + match.name().toLowerCase(Locale.ROOT), groups);
    }
    String above = ATTRIBUTE_FORMAT.format(condition.above * 100.0);
    String below = ATTRIBUTE_FORMAT.format(condition.below * 100.0);
    if (condition.above > 0.0) {
      return condition.below < 1.0
          ? Component.translatable("tooltip.diet.between", groups, above, below)
          : Component.translatable("tooltip.diet.above", groups, above);
    }
    return condition.below < 1.0 ? Component.translatable("tooltip.diet.below", groups, below) : groups;
  }

  private static List<Component> getLines(DietEffectsInfo info) {
    List<Component> tooltips = new ArrayList<>();
    List<DietEffectsInfo.AttributeModifier> modifiers = info.getModifiers();
    List<DietEffectsInfo.StatusEffect> effects = info.getEffects();
    Map<Attribute, AttributeTooltip> mergedAttributes = new LinkedHashMap<>();
    for (DietEffectsInfo.AttributeModifier attributeModifier : modifiers) {
      mergedAttributes.computeIfAbsent(attributeModifier.getAttribute(), k -> new AttributeTooltip()).merge(attributeModifier);
    }
    for (Map.Entry<Attribute, AttributeTooltip> entry : mergedAttributes.entrySet()) {
      AttributeTooltip attributeTooltip = entry.getValue();
      Attribute key = entry.getKey();
      if (key == DietApi.getInstance().getNaturalRegeneration().value()) {
        float val = (attributeTooltip.added + attributeTooltip.added * attributeTooltip.baseMultiplier) * attributeTooltip.totalMultiplier;
        if (!(val < 1.0f)) continue;
        tooltips.add(Component.translatable("attribute.diet.modifier.disabled", Component.translatable(key.getDescriptionId())).withStyle(ChatFormatting.RED));
        continue;
      }
      DietTooltip.addAttributeTooltip(tooltips, attributeTooltip.added, AttributeModifier.Operation.ADD_VALUE, key);
      DietTooltip.addAttributeTooltip(tooltips, attributeTooltip.baseMultiplier, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, key);
      DietTooltip.addAttributeTooltip(tooltips, attributeTooltip.totalMultiplier - 1.0f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, key);
    }
    Map<MobEffect, Integer> mergedEffects = new LinkedHashMap<>();
    for (DietEffectsInfo.StatusEffect statusEffect : effects) {
      mergedEffects.compute(statusEffect.getEffect(), (k, v) -> v == null ? statusEffect.getAmplifier() : Math.max(v, statusEffect.getAmplifier()));
    }
    for (Map.Entry<MobEffect, Integer> entry : mergedEffects.entrySet()) {
      MobEffect effect1 = entry.getKey();
      MutableComponent text = Component.translatable(effect1.getDescriptionId());
      if (entry.getValue() > 0) {
        text = Component.translatable("potion.withAmplifier", text, Component.translatable("potion.potency." + entry.getValue()));
      }
      tooltips.add(text.withStyle(effect1.getCategory().getTooltipFormatting()));
    }
    return tooltips;
  }

  private static void addAttributeTooltip(List<Component> tooltips, float amount, AttributeModifier.Operation operation, Attribute attribute) {
    int opId = switch (operation) {
      case ADD_VALUE -> 0;
      case ADD_MULTIPLIED_BASE -> 1;
      case ADD_MULTIPLIED_TOTAL -> 2;
    };
    double formattedAmount = operation == AttributeModifier.Operation.ADD_VALUE ? (attribute.equals(Attributes.KNOCKBACK_RESISTANCE.value()) ? (double) amount * 10.0 : (double) amount) : (double) amount * 100.0;
    if ((double) amount > 0.0) {
      tooltips.add(Component.translatable("attribute.modifier.plus." + opId, ATTRIBUTE_FORMAT.format(formattedAmount), Component.translatable(attribute.getDescriptionId())).withStyle(ChatFormatting.BLUE));
    } else if ((double) amount < 0.0) {
      tooltips.add(Component.translatable("attribute.modifier.take." + opId, ATTRIBUTE_FORMAT.format(formattedAmount * -1.0), Component.translatable(attribute.getDescriptionId())).withStyle(ChatFormatting.RED));
    }
  }

  private static class AttributeTooltip {
    float added = 0.0f;
    float baseMultiplier = 0.0f;
    float totalMultiplier = 1.0f;

    private AttributeTooltip() {
    }

    void merge(DietEffectsInfo.AttributeModifier modifier) {
      float amount = modifier.getAmount();
      if (modifier.getOperation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE) {
        this.baseMultiplier += amount;
      } else if (modifier.getOperation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
        this.totalMultiplier *= 1.0f + amount;
      } else {
        this.added += amount;
      }
    }
  }
}
