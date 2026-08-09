/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.item.Item
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.illusivesoulworks.diet.platform.services;

import com.illusivesoulworks.diet.common.data.effect.DietEffectsInfo;
import com.illusivesoulworks.diet.common.network.server.SPacketActivate;
import com.illusivesoulworks.diet.common.network.server.SPacketDiet;
import com.illusivesoulworks.diet.common.network.server.SPacketEaten;
import com.illusivesoulworks.diet.common.network.server.SPacketEffectsInfo;
import com.illusivesoulworks.diet.common.network.server.SPacketGroups;
import com.illusivesoulworks.diet.common.network.server.SPacketSuites;
import com.illusivesoulworks.diet.platform.services.INetworkService;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.PacketDistributor;

public class NeoForgeNetworkService
implements INetworkService {
    @Override
    public void sendEffectsInfoS2C(ServerPlayer player, DietEffectsInfo info) {
        PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new SPacketEffectsInfo(info), (CustomPacketPayload[])new CustomPacketPayload[0]);
    }

    @Override
    public void sendDietS2C(ServerPlayer player, String suite, Map<String, Float> groups) {
        PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new SPacketDiet(suite, groups), (CustomPacketPayload[])new CustomPacketPayload[0]);
    }

    @Override
    public void sendActivationS2C(ServerPlayer player, boolean flag) {
        PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new SPacketActivate(flag), (CustomPacketPayload[])new CustomPacketPayload[0]);
    }

    @Override
    public void sendEatenS2C(ServerPlayer player, Set<Item> items) {
        PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new SPacketEaten(items), (CustomPacketPayload[])new CustomPacketPayload[0]);
    }

    @Override
    public void sendDietGroupsS2C(ServerPlayer player, CompoundTag groups, Map<Item, Set<String>> generated) {
        PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new SPacketGroups(groups, generated), (CustomPacketPayload[])new CustomPacketPayload[0]);
    }

    @Override
    public void sendDietSuitesS2C(ServerPlayer player, CompoundTag suites) {
        PacketDistributor.sendToPlayer((ServerPlayer)player, (CustomPacketPayload)new SPacketSuites(suites), (CustomPacketPayload[])new CustomPacketPayload[0]);
    }
}

