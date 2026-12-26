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
import com.illusivesoulworks.diet.common.data.effect.DietEffectsInfo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SPacketEffectsInfo(DietEffectsInfo info) implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<SPacketEffectsInfo> TYPE = new CustomPacketPayload.Type<>(DietCommonMod.resource("effects_info"));
  public static final StreamCodec<RegistryFriendlyByteBuf, SPacketEffectsInfo> STREAM_CODEC = StreamCodec.ofMember(SPacketEffectsInfo::write, SPacketEffectsInfo::new);

  public SPacketEffectsInfo(RegistryFriendlyByteBuf buf) {
    this(DietEffectsInfo.read(buf.readNbt()));
  }

  public void write(RegistryFriendlyByteBuf buf) {
    buf.writeNbt(this.info.write());
  }

  @Override
  public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(SPacketEffectsInfo msg, IPayloadContext ctx) {
    ctx.enqueueWork(() -> DietClientPacketReceiver.handleEffectsInfo(msg.info));
  }
}
