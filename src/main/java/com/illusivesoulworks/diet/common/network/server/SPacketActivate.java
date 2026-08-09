/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.codec.ByteBufCodecs
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.illusivesoulworks.diet.common.network.server;

import com.illusivesoulworks.diet.DietCommonMod;
import com.illusivesoulworks.diet.client.DietClientPacketReceiver;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SPacketActivate(boolean flag) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<SPacketActivate> TYPE = new CustomPacketPayload.Type(DietCommonMod.resource("activate"));
    public static final StreamCodec<FriendlyByteBuf, SPacketActivate> STREAM_CODEC = StreamCodec.composite((StreamCodec)ByteBufCodecs.BOOL, SPacketActivate::flag, SPacketActivate::new);

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SPacketActivate msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> DietClientPacketReceiver.handleActivate(msg));
    }
}

