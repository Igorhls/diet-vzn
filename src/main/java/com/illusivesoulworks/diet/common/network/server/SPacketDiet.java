/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.illusivesoulworks.diet.common.network.server;

import com.illusivesoulworks.diet.DietCommonMod;
import com.illusivesoulworks.diet.client.DietClientPacketReceiver;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SPacketDiet(String suite, Map<String, Float> groups) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<SPacketDiet> TYPE = new CustomPacketPayload.Type(DietCommonMod.resource("diet"));
    public static final StreamCodec<FriendlyByteBuf, SPacketDiet> STREAM_CODEC = StreamCodec.ofMember(SPacketDiet::write, SPacketDiet::new);

    public SPacketDiet(FriendlyByteBuf buf) {
        this(buf.readUtf(), SPacketDiet.decodeGroups(buf));
    }

    private static Map<String, Float> decodeGroups(FriendlyByteBuf buf) {
        TreeMap<String, Float> groups = new TreeMap<String, Float>();
        int size = buf.readVarInt();
        for (int i = 0; i < size; ++i) {
            groups.put(buf.readUtf(), Float.valueOf(buf.readFloat()));
        }
        return groups;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.suite);
        buf.writeVarInt(this.groups.size());
        for (Map.Entry<String, Float> entry : this.groups.entrySet()) {
            buf.writeUtf(entry.getKey());
            buf.writeFloat(entry.getValue().floatValue());
        }
    }

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SPacketDiet msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> DietClientPacketReceiver.handleDiet(msg));
    }
}

