/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.RegistryFriendlyByteBuf
 *  net.minecraft.network.codec.StreamCodec
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type
 *  net.neoforged.neoforge.network.handling.IPayloadContext
 */
package com.illusivesoulworks.diet.common.network.server;

import com.illusivesoulworks.diet.DietCommonMod;
import com.illusivesoulworks.diet.client.DietClientPacketReceiver;
import com.illusivesoulworks.diet.common.data.effect.DietEffectsInfo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SPacketEffectsInfo(DietEffectsInfo info) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<SPacketEffectsInfo> TYPE = new CustomPacketPayload.Type(DietCommonMod.resource("effects_info"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SPacketEffectsInfo> STREAM_CODEC = StreamCodec.ofMember(SPacketEffectsInfo::write, SPacketEffectsInfo::new);

    public SPacketEffectsInfo(RegistryFriendlyByteBuf buf) {
        this(DietEffectsInfo.read(buf.readNbt()));
    }

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeNbt((Tag)this.info.write());
    }

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SPacketEffectsInfo msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> DietClientPacketReceiver.handleEffectsInfo(msg.info));
    }
}

