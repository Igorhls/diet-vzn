/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package com.illusivesoulworks.diet.api;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class DietEvents {
    private static final List<ConsumeItemStack> CONSUME_LISTENERS = new ArrayList<ConsumeItemStack>();
    private static final List<ApplyDecay> DECAY_LISTENERS = new ArrayList<ApplyDecay>();
    private static final List<ApplyEffect> EFFECT_LISTENERS = new ArrayList<ApplyEffect>();

    public static void registerConsumeListener(ConsumeItemStack listener) {
        CONSUME_LISTENERS.add(listener);
    }

    public static void registerDecayListener(ApplyDecay listener) {
        DECAY_LISTENERS.add(listener);
    }

    public static void registerEffectListener(ApplyEffect listener) {
        EFFECT_LISTENERS.add(listener);
    }

    public static boolean fireConsumeStack(ItemStack stack, Player player) {
        for (ConsumeItemStack listener : CONSUME_LISTENERS) {
            if (listener.consumeItemStack(stack, player)) continue;
            return true;
        }
        return false;
    }

    public static boolean fireApplyDecay(Player player) {
        for (ApplyDecay listener : DECAY_LISTENERS) {
            if (listener.applyDecay(player)) continue;
            return true;
        }
        return false;
    }

    public static boolean fireApplyEffect(Player player) {
        for (ApplyEffect listener : EFFECT_LISTENERS) {
            if (listener.applyEffect(player)) continue;
            return true;
        }
        return false;
    }

    @FunctionalInterface
    public static interface ConsumeItemStack {
        public boolean consumeItemStack(ItemStack var1, Player var2);
    }

    @FunctionalInterface
    public static interface ApplyDecay {
        public boolean applyDecay(Player var1);
    }

    @FunctionalInterface
    public static interface ApplyEffect {
        public boolean applyEffect(Player var1);
    }
}

