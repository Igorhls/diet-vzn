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
import com.illusivesoulworks.diet.common.data.effect.DietEffectsInfo;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.util.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class DietTooltip {
  private static final DecimalFormat ATTRIBUTE_FORMAT = Util.make(new DecimalFormat("#.##"), num -> num.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT)));

  public static List<Component> getEffects() {
    List<DietEffectsInfo.AttributeModifier> modifiers = DietScreen.tooltip.getModifiers();
    List<DietEffectsInfo.StatusEffect> effects = DietScreen.tooltip.getEffects();
    if (modifiers.isEmpty() && effects.isEmpty()) {
      return new ArrayList<>();
    }
    List<Component> tooltips = new ArrayList<>();
    tooltips.add(Component.translatable("tooltip.diet.effects"));
    tooltips.add(Component.empty());
    Map<Attribute, AttributeTooltip> mergedAttributes = new HashMap<>();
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
    Map<MobEffect, Integer> mergedEffects = new HashMap<>();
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
