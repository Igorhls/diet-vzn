/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.item.Item
 */
package com.illusivesoulworks.diet.platform.services;

import com.illusivesoulworks.diet.common.data.effect.DietEffectsInfo;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

public interface INetworkService {
    public void sendEffectsInfoS2C(ServerPlayer var1, DietEffectsInfo var2);

    public void sendDietS2C(ServerPlayer var1, String var2, Map<String, Float> var3);

    public void sendActivationS2C(ServerPlayer var1, boolean var2);

    public void sendEatenS2C(ServerPlayer var1, Set<Item> var2);

    public void sendDietGroupsS2C(ServerPlayer var1, CompoundTag var2, Map<Item, Set<String>> var3);

    public void sendDietSuitesS2C(ServerPlayer var1, CompoundTag var2);
}

