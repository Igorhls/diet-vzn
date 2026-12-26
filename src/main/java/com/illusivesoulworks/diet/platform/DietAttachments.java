package com.illusivesoulworks.diet.platform;

import com.illusivesoulworks.diet.DietConstants;
import com.illusivesoulworks.diet.common.capability.PlayerDietTracker;
import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class DietAttachments {

  public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
      DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DietConstants.MOD_ID);

  public static final Supplier<AttachmentType<PlayerDietTracker>> DIET_TRACKER =
      ATTACHMENT_TYPES.register("diet_tracker",
          () -> AttachmentType.builder(holder -> new PlayerDietTracker((Player) holder))
              .serialize(new Serializer())
              .copyOnDeath()
              .build());

  private static class Serializer implements IAttachmentSerializer<PlayerDietTracker> {

    // Stored as plain entries, the same layout that 1.21.1 worlds have
    private static final MapCodec<CompoundTag> CODEC = MapCodec.assumeMapUnsafe(CompoundTag.CODEC);

    @Override
    public PlayerDietTracker read(IAttachmentHolder holder, ValueInput input) {
      PlayerDietTracker tracker = new PlayerDietTracker((Player) holder);
      input.read(CODEC).ifPresent(tracker::load);
      return tracker;
    }

    @Override
    public boolean write(PlayerDietTracker tracker, ValueOutput output) {
      CompoundTag tag = new CompoundTag();
      tracker.save(tag);
      output.store(CODEC, tag);
      return true;
    }
  }
}
