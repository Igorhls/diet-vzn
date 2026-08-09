/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.illusivesoulworks.spectrelib.network;

import com.illusivesoulworks.spectrelib.config.SpectreConfigNetwork;
import com.illusivesoulworks.spectrelib.config.SpectreConfigPayload;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class SpectreClientPayloadHandler {
    private static final SpectreClientPayloadHandler INSTANCE = new SpectreClientPayloadHandler();

    public static SpectreClientPayloadHandler getInstance() {
        return INSTANCE;
    }

    public void handleData(SpectreConfigPayload packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> SpectreConfigNetwork.acceptSyncedConfigs(packet.contents, packet.fileName)).exceptionally(e -> {
            ctx.disconnect((Component)Component.translatable((String)"spectrelib.networking.failed", (Object[])new Object[]{e.getMessage()}));
            return null;
        });
    }
}

