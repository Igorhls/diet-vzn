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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SPacketRecentFoods(List<Item> items) implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<SPacketRecentFoods> TYPE = new CustomPacketPayload.Type<>(DietCommonMod.resource("recent_foods"));
  public static final StreamCodec<RegistryFriendlyByteBuf, SPacketRecentFoods> STREAM_CODEC = StreamCodec.ofMember(SPacketRecentFoods::write, SPacketRecentFoods::new);

  public SPacketRecentFoods(RegistryFriendlyByteBuf buf) {
    this(SPacketRecentFoods.decodeItems(buf));
  }

  private static List<Item> decodeItems(RegistryFriendlyByteBuf buf) {
    List<Item> items = new ArrayList<>();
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

  public static void handle(SPacketRecentFoods msg, IPayloadContext ctx) {
    ctx.enqueueWork(() -> DietClientPacketReceiver.handleRecentFoods(msg));
  }
}
