/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 */
package com.illusivesoulworks.diet.platform.services;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface IEventService {
    public boolean fireApplyDecayEvent(Player var1);

    public boolean fireApplyEffectEvent(Player var1);

    public boolean fireConsumeStackEvent(ItemStack var1, Player var2);
}

