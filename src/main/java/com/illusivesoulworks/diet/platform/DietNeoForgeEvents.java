package com.illusivesoulworks.diet.platform;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class DietNeoForgeEvents {

  public static void register() {
    NeoForge.EVENT_BUS.addListener(DietNeoForgeEvents::onItemConsumed);
    NeoForge.EVENT_BUS.addListener(DietNeoForgeEvents::onPlayerJoin);
    NeoForge.EVENT_BUS.addListener(DietNeoForgeEvents::onPlayerTick);
    NeoForge.EVENT_BUS.addListener(DietNeoForgeEvents::onPlayerClone);
  }

  private static void onItemConsumed(LivingEntityUseItemEvent.Finish event) {

    if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
      ItemStack stack = event.getItem();

      if (stack.has(DataComponents.FOOD)) {
        player.getData(DietAttachments.DIET_TRACKER).finishUsing(stack);
      }
    }
  }

  private static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
    event.getEntity().getData(DietAttachments.DIET_TRACKER).sync();
  }

  private static void onPlayerClone(PlayerEvent.Clone event) {
    event.getEntity().getData(DietAttachments.DIET_TRACKER)
        .copy(event.getOriginal(), event.isWasDeath());
  }

  private static void onPlayerTick(PlayerTickEvent.Post event) {
    event.getEntity().getData(DietAttachments.DIET_TRACKER).tick();
  }
}
