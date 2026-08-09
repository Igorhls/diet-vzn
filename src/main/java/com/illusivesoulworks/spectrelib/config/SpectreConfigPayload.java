package com.illusivesoulworks.spectrelib.config;

import javax.annotation.Nonnull;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public class SpectreConfigPayload implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SpectreConfigPayload> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("spectrelib", "sync"));
    public static final StreamCodec<FriendlyByteBuf, SpectreConfigPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BYTE_ARRAY, SpectreConfigPayload::contents,
        ByteBufCodecs.STRING_UTF8, SpectreConfigPayload::fileName,
        SpectreConfigPayload::new
    );
    public final String fileName;
    public final byte[] contents;

    public SpectreConfigPayload(byte[] contents, String fileName) {
        this.contents = contents;
        this.fileName = fileName;
    }

    public SpectreConfigPayload(FriendlyByteBuf buf) {
        this(buf.readByteArray(), buf.readUtf());
    }

    public byte[] contents() {
        return this.contents;
    }

    public String fileName() {
        return this.fileName;
    }

    @Nonnull
    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
