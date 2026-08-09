package com.illusivesoulworks.diet.common.capability;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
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
import com.illusivesoulworks.diet.platform.Services;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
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
    private final Player player;
    private final Map<String, Float> values = new HashMap<>();
    private final Map<Holder<Attribute>, Set<ResourceLocation>> activeModifiers = new HashMap<>();
    private final Set<Item> eatenFood = new HashSet<>();
    private boolean active = true;
    private String suite = "builtin";
    private int prevFood = 0;
    private ItemStack captured = ItemStack.EMPTY;
    private boolean firstTick = true;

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
            if (this.firstTick) {
                this.firstTick = false;
                this.sync();
                if (this.player instanceof ServerPlayer sp) {
                    DietGroups.SERVER.sync(sp);
                    DietSuites.SERVER.sync(sp);
                }
            }
            if (!this.player.isCreative() && this.active) {
                int currentFood = this.player.getFoodData().getFoodLevel();
                if (currentFood < this.prevFood && !Services.EVENT.fireApplyDecayEvent(this.player)) {
                    this.decay(this.prevFood - currentFood);
                }
                this.prevFood = currentFood;
            }
            if (this.player.tickCount % 80 == 0) {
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
                }
            }
        }
    }

    @Override
    public void consume(ItemStack stack, int healing, float saturationModifier) {
        IDietResult result;
        if (this.active && this.prevFood != this.player.getFoodData().getFoodLevel() && !Services.EVENT.fireConsumeStackEvent(stack, this.player) && (result = DietApi.getInstance().get(this.player, stack, healing, saturationModifier)) != DietResult.EMPTY) {
            this.addEaten(stack.getItem());
            this.apply(result);
        }
    }

    @Override
    public void consume(List<ItemStack> stacks, int healing, float saturationModifier) {
        IDietResult result;
        if (this.active && this.prevFood != this.player.getFoodData().getFoodLevel() && (result = DietApi.getInstance().get(this.player, stacks, healing, saturationModifier)) != DietResult.EMPTY) {
            this.apply(result);
        }
    }

    @Override
    public void consume(ItemStack stack) {
        IDietResult result;
        if (this.active && this.prevFood != this.player.getFoodData().getFoodLevel() && !Services.EVENT.fireConsumeStackEvent(stack, this.player) && (result = DietApi.getInstance().get(this.player, stack)) != DietResult.EMPTY) {
            this.addEaten(stack.getItem());
            this.apply(result);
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
        DietSuites.getSuite(this.player.level(), this.suite).ifPresent(suite -> {
            for (IDietEffect effect : suite.getEffects()) {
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
                    att.addPermanentModifier(mod);
                    this.activeModifiers.computeIfAbsent(attribute.getAttribute(), k -> new HashSet<>()).add(effect.getId());
                    info.addModifier(attribute.getAttribute().value(), mod);
                }
                for (IDietStatusEffect statusEffect : effect.getStatusEffects()) {
                    int duration = EFFECT_DURATION.getOrDefault(statusEffect.getEffect(), 100);
                    MobEffectInstance instance = new MobEffectInstance(statusEffect.getEffect(), duration, statusEffect.getBasePower() + (multiplier - 1) * statusEffect.getIncrement(), true, false);
                    this.player.addEffect(instance);
                    info.addEffect(instance);
                }
            }
        });
        if (this.player instanceof ServerPlayer sp) {
            Services.NETWORK.sendEffectsInfoS2C(sp, info);
        }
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

    private void apply(IDietResult result) {
        Map<IDietGroup, Float> entries = result.get();
        Map<String, Float> applied = new HashMap<>();
        for (Map.Entry<IDietGroup, Float> entry : entries.entrySet()) {
            String name = entry.getKey().getName();
            float value = Mth.clamp(entry.getValue() + this.values.get(name), 0.0f, 1.0f);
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
        ListTag list = new ListTag();
        for (Map.Entry<Holder<Attribute>, Set<ResourceLocation>> modifier : this.getModifiers().entrySet()) {
            CompoundTag attributeTag = new CompoundTag();
            attributeTag.putString("AttributeName", modifier.getKey().unwrapKey().map(k -> k.location().toString()).orElse(""));
            ListTag ids = new ListTag();
            for (ResourceLocation id : modifier.getValue()) {
                ids.add(StringTag.valueOf(id.toString()));
            }
            attributeTag.put("IDs", ids);
            list.add(attributeTag);
        }
        tag.put("Modifiers", list);
        list = new ListTag();
        for (Item item : this.getEaten()) {
            ResourceLocation rl = BuiltInRegistries.ITEM.getKey(item);
            list.add(StringTag.valueOf(Objects.requireNonNull(rl).toString()));
        }
        tag.put("Eaten", list);
        tag.putBoolean("Active", this.isActive());
    }

    @Override
    public void load(CompoundTag tag) {
        Map<String, Float> groups = new HashMap<>();
        DietSuites.getSuite(this.player.level(), this.suite).ifPresent(suite -> {
            for (IDietGroup group : suite.getGroups()) {
                String name = group.getName();
                float amount = tag.contains(name) ? tag.getFloat(name) : group.getDefaultValue();
                groups.put(name, Mth.clamp(amount, 0.0f, 1.0f));
            }
        });
        ListTag list = tag.getList("Modifiers", 10);
        Map<Holder<Attribute>, Set<ResourceLocation>> modifiers = new HashMap<>();
        for (int i = 0; i < list.size(); ++i) {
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
        for (int i = 0; i < list.size(); ++i) {
            BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(list.getString(i))).ifPresent(eaten::add);
        }
        this.setEaten(eaten);
        this.setModifiers(modifiers);
        this.setValues(groups);
        this.setActive(!tag.contains("Active") || tag.getBoolean("Active"));
    }

    @Override
    public void copy(Player oldPlayer, boolean wasDeath) {
        Services.CAPABILITY.get(this.player).ifPresent(diet -> Services.CAPABILITY.get(oldPlayer).ifPresent(originalDiet -> {
            Map<String, Float> originalValues = originalDiet.getValues();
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
