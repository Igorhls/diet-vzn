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

package com.illusivesoulworks.diet.common.data.effect;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class DietEffectsInfo {
  private final List<AttributeModifier> modifiers = new ArrayList<>();
  private final List<StatusEffect> effects = new ArrayList<>();

  public void addModifier(Attribute attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation operation, float amount) {
    this.modifiers.add(new AttributeModifier(attribute, operation, amount));
  }

  public void addModifier(Attribute attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier modifier) {
    this.modifiers.add(new AttributeModifier(attribute, modifier));
  }

  public void addEffect(MobEffect effect, int amplifier) {
    this.effects.add(new StatusEffect(effect, amplifier));
  }

  public void addEffect(MobEffectInstance effectInstance) {
    this.effects.add(new StatusEffect(effectInstance));
  }

  public List<AttributeModifier> getModifiers() {
    return this.modifiers;
  }

  public List<StatusEffect> getEffects() {
    return this.effects;
  }

  public CompoundTag write() {
    CompoundTag tag = new CompoundTag();
    ListTag modifiersList = new ListTag();
    for (AttributeModifier modifier : this.modifiers) {
      CompoundTag modifierTag = new CompoundTag();
      modifierTag.putString("AttributeName", Objects.requireNonNull(BuiltInRegistries.ATTRIBUTE.getKey(modifier.attribute)).toString());
      modifierTag.putFloat("Amount", modifier.amount);
      modifierTag.putInt("Operation", modifier.operation.ordinal());
      modifiersList.add(modifierTag);
    }
    ListTag effectsList = new ListTag();
    for (StatusEffect effect : this.effects) {
      CompoundTag effectTag = new CompoundTag();
      effectTag.putString("EffectName", Objects.requireNonNull(BuiltInRegistries.MOB_EFFECT.getKey(effect.effect)).toString());
      effectTag.putInt("Amplifier", effect.amplifier);
      effectsList.add(effectTag);
    }
    tag.put("Modifiers", modifiersList);
    tag.put("Effects", effectsList);
    return tag;
  }

  public static DietEffectsInfo read(CompoundTag tag) {
    DietEffectsInfo info = new DietEffectsInfo();
    ListTag modifiersList = tag.getListOrEmpty("Modifiers");
    for (int i = 0; i < modifiersList.size(); i++) {
      CompoundTag modifierTag = modifiersList.getCompoundOrEmpty(i);
      String name = modifierTag.getStringOr("AttributeName", "");
      Attribute attribute = BuiltInRegistries.ATTRIBUTE.getOptional(Identifier.parse(name)).orElse(null);
      if (attribute == null) continue;
      float amount = modifierTag.getFloatOr("Amount", 0.0f);
      int opVal = modifierTag.getIntOr("Operation", 0);
      net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation operation = net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.values()[opVal];
      info.addModifier(attribute, operation, amount);
    }
    ListTag effectsList = tag.getListOrEmpty("Effects");
    for (int i = 0; i < effectsList.size(); i++) {
      CompoundTag effectTag = effectsList.getCompoundOrEmpty(i);
      String name = effectTag.getStringOr("EffectName", "");
      MobEffect effect = BuiltInRegistries.MOB_EFFECT.getOptional(Identifier.parse(name)).orElse(null);
      if (effect == null) continue;
      int amplifier = effectTag.getIntOr("Amplifier", 0);
      info.addEffect(effect, amplifier);
    }
    return info;
  }

  public static final class AttributeModifier {
    private final Attribute attribute;
    private final net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation operation;
    private final float amount;

    private AttributeModifier(Attribute attributeIn, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation operationIn, float amountIn) {
      this.attribute = attributeIn;
      this.operation = operationIn;
      this.amount = amountIn;
    }

    private AttributeModifier(Attribute attributeIn, net.minecraft.world.entity.ai.attributes.AttributeModifier modifier) {
      this.attribute = attributeIn;
      this.operation = modifier.operation();
      this.amount = (float) modifier.amount();
    }

    public Attribute getAttribute() {
      return this.attribute;
    }

    public net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation getOperation() {
      return this.operation;
    }

    public float getAmount() {
      return this.amount;
    }
  }

  public static final class StatusEffect {
    private final MobEffect effect;
    private final int amplifier;

    private StatusEffect(MobEffect effectIn, int amplifierIn) {
      this.effect = effectIn;
      this.amplifier = amplifierIn;
    }

    private StatusEffect(MobEffectInstance effectInstance) {
      this.effect = effectInstance.getEffect().value();
      this.amplifier = effectInstance.getAmplifier();
    }

    public MobEffect getEffect() {
      return this.effect;
    }

    public int getAmplifier() {
      return this.amplifier;
    }
  }
}
