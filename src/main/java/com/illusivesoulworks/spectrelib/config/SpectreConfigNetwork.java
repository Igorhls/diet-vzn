/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.Unpooled
 *  net.minecraft.client.Minecraft
 *  net.minecraft.network.FriendlyByteBuf
 */
package com.illusivesoulworks.spectrelib.config;

import com.illusivesoulworks.spectrelib.config.SpectreConfigPayload;
import com.illusivesoulworks.spectrelib.config.SpectreConfigTracker;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;

public class SpectreConfigNetwork {
    public static List<SpectreConfigPayload> getConfigSync() {
        Map<String, byte[]> configData = SpectreConfigTracker.INSTANCE.getConfigSync();
        if (configData.isEmpty()) {
            return new ArrayList<SpectreConfigPayload>();
        }
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeMap(configData, FriendlyByteBuf::writeUtf, (k, v) -> k.writeByteArray(v));
        return configData.entrySet().stream().map(e -> new SpectreConfigPayload((byte[])e.getValue(), (String)e.getKey())).toList();
    }

    public static void acceptSyncedConfigs(byte[] data, String fileName) {
        if (!Minecraft.getInstance().isLocalServer()) {
            SpectreConfigTracker.INSTANCE.acceptSyncedConfigs(fileName, data);
        }
    }
}

