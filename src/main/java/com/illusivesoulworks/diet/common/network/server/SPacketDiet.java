/*
 * Copyright (C) 2021-2023 Illusive Soulworks
 *
 * Diet is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * Diet is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Diet.  If not, see <https://www.gnu.org/licenses/>.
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

public record SPacketDiet(String suite, Map<String, Float> groups) implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<SPacketDiet> TYPE = new CustomPacketPayload.Type<>(DietCommonMod.resource("diet"));
  public static final StreamCodec<FriendlyByteBuf, SPacketDiet> STREAM_CODEC = StreamCodec.ofMember(SPacketDiet::write, SPacketDiet::new);

  public SPacketDiet(FriendlyByteBuf buf) {
    this(buf.readUtf(), SPacketDiet.decodeGroups(buf));
  }

  private static Map<String, Float> decodeGroups(FriendlyByteBuf buf) {
    Map<String, Float> groups = new TreeMap<>();
    int size = buf.readVarInt();
    for (int i = 0; i < size; i++) {
      groups.put(buf.readUtf(), buf.readFloat());
    }
    return groups;
  }

  public void write(FriendlyByteBuf buf) {
    buf.writeUtf(this.suite);
    buf.writeVarInt(this.groups.size());
    for (Map.Entry<String, Float> entry : this.groups.entrySet()) {
      buf.writeUtf(entry.getKey());
      buf.writeFloat(entry.getValue());
    }
  }

  @Override
  public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(SPacketDiet msg, IPayloadContext ctx) {
    ctx.enqueueWork(() -> DietClientPacketReceiver.handleDiet(msg));
  }
}
