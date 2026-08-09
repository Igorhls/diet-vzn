package com.illusivesoulworks.spectrelib;

import com.illusivesoulworks.spectrelib.config.SpectreConfig;
import com.illusivesoulworks.spectrelib.config.SpectreConfigEvents;
import com.illusivesoulworks.spectrelib.config.SpectreConfigTracker;
import com.illusivesoulworks.spectrelib.config.client.screen.ModConfigSelectScreen;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

public class SpectreClientNeoForgeMod {
    public static void setup() {
        NeoForge.EVENT_BUS.addListener(SpectreClientNeoForgeMod::onPlayerLoggedOut);
        ModList.get().forEachModContainer((modId, modContainer) -> {
            Map<String, Map<SpectreConfig.Type, Set<SpectreConfig>>> configs = SpectreConfigTracker.INSTANCE.getConfigsByMod();
            final Map<SpectreConfig.Type, Set<SpectreConfig>> modConfigs = configs.get(modId);
            if (modConfigs != null && !modConfigs.isEmpty()) {
                int count = modConfigs.values().stream().mapToInt(Set::size).sum();
                SpectreConstants.LOG.info("Registering config screens for mod {} with {} config(s)", modId, count);
                final String displayName = modContainer.getModInfo().getDisplayName();
                modContainer.registerExtensionPoint(IConfigScreenFactory.class, (ModContainer container, Screen screen) -> 
                    new ModConfigSelectScreen(modConfigs, screen, Component.literal(displayName))
                );
            }
        });
    }

    private static void onPlayerLoggedOut(ClientPlayerNetworkEvent.LoggingOut evt) {
        if (!Minecraft.getInstance().isLocalServer()) {
            SpectreConfigEvents.onUnloadServer();
        }
    }
}
