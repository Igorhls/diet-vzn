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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SPacketGroups(CompoundTag groups, Map<Item, Set<String>> generated) implements CustomPacketPayload {
  public static final CustomPacketPayload.Type<SPacketGroups> TYPE = new CustomPacketPayload.Type<>(DietCommonMod.resource("groups"));
  public static final StreamCodec<RegistryFriendlyByteBuf, SPacketGroups> STREAM_CODEC = StreamCodec.ofMember(SPacketGroups::write, SPacketGroups::new);

  public SPacketGroups(RegistryFriendlyByteBuf buf) {
    this(buf.readNbt(), buf.readNbt());
  }

  private SPacketGroups(CompoundTag generatedNbt, CompoundTag groupsNbt) {
    this(groupsNbt, SPacketGroups.parseGenerated(generatedNbt));
  }

  private static Map<Item, Set<String>> parseGenerated(CompoundTag compoundNBT) {
    Map<Item, Set<String>> generated = new HashMap<>();
    if (compoundNBT != null) {
      for (String name : compoundNBT.getAllKeys()) {
        Item item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(name)).orElse(null);
        if (item == null) continue;
        ListTag listNBT = compoundNBT.getList(name, 8);
        Set<String> found = new HashSet<>();
        for (Tag nbt : listNBT) {
          found.add(nbt.getAsString());
        }
        generated.put(item, found);
      }
    }
    return generated;
  }

  public void write(RegistryFriendlyByteBuf buf) {
    CompoundTag compoundNBT = new CompoundTag();
    for (Map.Entry<Item, Set<String>> entry : this.generated.entrySet()) {
      ListTag listNBT = new ListTag();
      for (String s : entry.getValue()) {
        listNBT.add(StringTag.valueOf(s));
      }
      compoundNBT.put(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(entry.getKey())).toString(), listNBT);
    }
    buf.writeNbt(compoundNBT);
    buf.writeNbt(this.groups);
  }

  @Override
  public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(SPacketGroups msg, IPayloadContext ctx) {
    ctx.enqueueWork(() -> DietClientPacketReceiver.handleGroups(msg.groups(), msg.generated()));
  }
}
