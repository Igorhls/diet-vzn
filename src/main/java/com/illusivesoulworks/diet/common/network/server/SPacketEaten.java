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
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SPacketEaten(Set<Item> items) implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<SPacketEaten> TYPE = new CustomPacketPayload.Type<>(DietCommonMod.resource("eaten"));
  public static final StreamCodec<RegistryFriendlyByteBuf, SPacketEaten> STREAM_CODEC = StreamCodec.ofMember(SPacketEaten::write, SPacketEaten::new);

  public SPacketEaten(RegistryFriendlyByteBuf buf) {
    this(SPacketEaten.decodeItems(buf));
  }

  private static Set<Item> decodeItems(RegistryFriendlyByteBuf buf) {
    Set<Item> items = new HashSet<>();
    int size = buf.readVarInt();
    for (int i = 0; i < size; i++) {
      ResourceLocation rl = buf.readResourceLocation();
      BuiltInRegistries.ITEM.getOptional(rl).ifPresent(items::add);
    }
    return items;
  }

  public void write(RegistryFriendlyByteBuf buf) {
    buf.writeVarInt(this.items.size());
    for (Item item : this.items) {
      ResourceLocation rl = BuiltInRegistries.ITEM.getKey(item);
      buf.writeResourceLocation(rl);
    }
  }

  @Override
  public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(SPacketEaten msg, IPayloadContext ctx) {
    ctx.enqueueWork(() -> DietClientPacketReceiver.handleEaten(msg));
  }
}
