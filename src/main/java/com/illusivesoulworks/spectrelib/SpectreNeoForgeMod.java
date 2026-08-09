/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.player.Player
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.fml.common.Mod
 *  net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
 *  net.neoforged.neoforge.common.NeoForge
 *  net.neoforged.neoforge.event.entity.player.PlayerEvent$PlayerLoggedInEvent
 *  net.neoforged.neoforge.event.server.ServerAboutToStartEvent
 *  net.neoforged.neoforge.event.server.ServerStoppedEvent
 *  net.neoforged.neoforge.network.PacketDistributor
 *  net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
 *  net.neoforged.neoforge.registries.NewRegistryEvent
 */
package com.illusivesoulworks.spectrelib;

import com.illusivesoulworks.spectrelib.SpectreClientNeoForgeMod;
import com.illusivesoulworks.spectrelib.config.SpectreConfigEvents;
import com.illusivesoulworks.spectrelib.config.SpectreConfigNetwork;
import com.illusivesoulworks.spectrelib.config.SpectreConfigPayload;
import com.illusivesoulworks.spectrelib.network.SpectreClientPayloadHandler;
import java.util.List;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;

@Mod(value="spectrelib")
public class SpectreNeoForgeMod {
    public SpectreNeoForgeMod(IEventBus eventBus) {
        NeoForge.EVENT_BUS.addListener(this::onServerAboutToStart);
        NeoForge.EVENT_BUS.addListener(this::onServerStopped);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
        eventBus.addListener(this::loadConfigs);
        eventBus.addListener(this::clientSetup);
        eventBus.addListener(this::registerPayloadHandler);
    }

    private void registerPayloadHandler(RegisterPayloadHandlersEvent evt) {
        evt.registrar("spectrelib").playToClient(SpectreConfigPayload.TYPE, SpectreConfigPayload.STREAM_CODEC, SpectreClientPayloadHandler.getInstance()::handleData);
    }

    private void loadConfigs(NewRegistryEvent evt) {
        SpectreConfigEvents.onLoadGlobal();
    }

    private void clientSetup(FMLClientSetupEvent evt) {
        SpectreClientNeoForgeMod.setup();
    }

    private void onServerAboutToStart(ServerAboutToStartEvent evt) {
        SpectreConfigEvents.onLoadServer(evt.getServer());
    }

    private void onServerStopped(ServerStoppedEvent evt) {
        SpectreConfigEvents.onUnloadServer();
    }

    private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent evt) {
        Player player = evt.getEntity();
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            List<SpectreConfigPayload> configData = SpectreConfigNetwork.getConfigSync();
            if (!configData.isEmpty()) {
                for (SpectreConfigPayload configDatum : configData) {
                    PacketDistributor.sendToPlayer((ServerPlayer)serverPlayer, (CustomPacketPayload)new SpectreConfigPayload(configDatum.contents, configDatum.fileName), (CustomPacketPayload[])new CustomPacketPayload[0]);
                }
            }
        }
    }
}

