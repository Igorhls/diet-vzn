/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Holder
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.player.Player
 */
package com.illusivesoulworks.diet.common.data.effect;

import com.illusivesoulworks.diet.DietConstants;
import com.illusivesoulworks.diet.api.type.IDietAttribute;
import com.illusivesoulworks.diet.api.type.IDietCondition;
import com.illusivesoulworks.diet.api.type.IDietEffect;
import com.illusivesoulworks.diet.api.type.IDietStatusEffect;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

public class DietEffect
implements IDietEffect {
    public final List<IDietAttribute> attributes;
    public final List<IDietStatusEffect> statusEffects;
    public final List<IDietCondition> conditions;
    public final ResourceLocation id;

    public DietEffect(ResourceLocation id, List<IDietAttribute> attributes, List<IDietStatusEffect> statusEffects, List<IDietCondition> conditions) {
        this.attributes = attributes;
        this.statusEffects = statusEffects;
        this.conditions = conditions;
        this.id = id;
    }

    @Override
    public List<IDietCondition> getConditions() {
        return this.conditions;
    }

    @Override
    public List<IDietAttribute> getAttributes() {
        return this.attributes;
    }

    @Override
    public List<IDietStatusEffect> getStatusEffects() {
        return this.statusEffects;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    public static enum MatchMethod {
        EVERY{

            @Override
            int getMatches(Set<String> groups, Map<String, Float> values, float above, float below) {
                int count = 0;
                for (String group : groups) {
                    Float value = values.get(group);
                    if (value == null || !MatchMethod.inRange(value.floatValue(), above, below)) continue;
                    ++count;
                }
                return count;
            }
        }
        ,
        ANY{

            @Override
            int getMatches(Set<String> groups, Map<String, Float> values, float above, float below) {
                for (String group : groups) {
                    Float value = values.get(group);
                    if (value == null || !MatchMethod.inRange(value.floatValue(), above, below)) continue;
                    return 1;
                }
                return 0;
            }
        }
        ,
        AVERAGE{

            @Override
            int getMatches(Set<String> groups, Map<String, Float> values, float above, float below) {
                float sum = 0.0f;
                for (String group : groups) {
                    Float value = values.get(group);
                    if (value == null) continue;
                    sum += value.floatValue();
                }
                return MatchMethod.inRange(sum / (float)groups.size(), above, below) ? 1 : 0;
            }
        }
        ,
        ALL{

            @Override
            int getMatches(Set<String> groups, Map<String, Float> values, float above, float below) {
                for (String group : groups) {
                    Float value = values.get(group);
                    if (value != null && MatchMethod.inRange(value.floatValue(), above, below)) continue;
                    return 0;
                }
                return 1;
            }
        }
        ,
        NONE{

            @Override
            int getMatches(Set<String> groups, Map<String, Float> values, float above, float below) {
                for (String group : groups) {
                    Float value = values.get(group);
                    if (value == null || !MatchMethod.inRange(value.floatValue(), above, below)) continue;
                    return 0;
                }
                return 1;
            }
        };


        abstract int getMatches(Set<String> var1, Map<String, Float> var2, float var3, float var4);

        public static MatchMethod findOrDefault(String val, MatchMethod def) {
            try {
                return MatchMethod.valueOf(val.toUpperCase(Locale.ROOT));
            }
            catch (IllegalArgumentException e) {
                DietConstants.LOG.error("No such match method " + val);
                return def;
            }
        }

        private static boolean inRange(float value, float above, float below) {
            return value >= above && value <= below;
        }
    }

    public static class DietCondition
    implements IDietCondition {
        public final Set<String> groups;
        public final MatchMethod match;
        public final double above;
        public final double below;

        public DietCondition(Set<String> groups, MatchMethod match, double above, double below) {
            this.groups = groups;
            this.match = match;
            this.above = above;
            this.below = below;
        }

        @Override
        public MatchMethod getMatchMethod() {
            return this.match;
        }

        @Override
        public int getMatches(Player player, Map<String, Float> values) {
            return this.match.getMatches(this.groups, values, (float)this.above, (float)this.below);
        }
    }

    public static class DietStatusEffect
    implements IDietStatusEffect {
        public final Holder<MobEffect> effect;
        public final int power;
        public final int increment;

        public DietStatusEffect(Holder<MobEffect> effect, int power) {
            this(effect, power, power);
        }

        public DietStatusEffect(Holder<MobEffect> effect, int power, int increment) {
            this.effect = effect;
            this.power = power;
            this.increment = increment;
        }

        @Override
        public Holder<MobEffect> getEffect() {
            return this.effect;
        }

        @Override
        public int getBasePower() {
            return this.power;
        }

        @Override
        public int getIncrement() {
            return this.increment;
        }
    }

    public static class DietAttribute
    implements IDietAttribute {
        public final Holder<Attribute> attribute;
        public final AttributeModifier.Operation operation;
        public final double amount;
        public final double increment;

        public DietAttribute(Holder<Attribute> attribute, AttributeModifier.Operation operation, double amount) {
            this(attribute, operation, amount, amount);
        }

        public DietAttribute(Holder<Attribute> attribute, AttributeModifier.Operation operation, double amount, double increment) {
            this.attribute = attribute;
            this.operation = operation;
            this.amount = amount;
            this.increment = increment;
        }

        @Override
        public Holder<Attribute> getAttribute() {
            return this.attribute;
        }

        @Override
        public AttributeModifier.Operation getOperation() {
            return this.operation;
        }

        @Override
        public double getBaseAmount() {
            return this.amount;
        }

        @Override
        public double getIncrement() {
            return this.increment;
        }
    }
}

