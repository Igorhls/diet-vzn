package com.illusivesoulworks.diet.client;

import com.illusivesoulworks.diet.DietConstants;
import com.illusivesoulworks.diet.client.screen.DynamicButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public class DietNeoForgeClient {

  @EventBusSubscriber(modid = DietConstants.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
  public static class GameBusEvents {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
      DietClientEvents.tick();
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {

      if (event.getScreen() instanceof InventoryScreen || isCuriosScreen(event.getScreen())) {
        DynamicButton button = DietClientEvents.getButton(event.getScreen());

        if (button != null) {
          event.addListener(button);
        }
      }
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
      DietClientEvents.renderEffectsTooltip(event.getScreen(), event.getGuiGraphics());
    }

    // Compared by name because Curios is optional, its package depends on the version
    private static boolean isCuriosScreen(Screen screen) {
      String name = screen.getClass().getName();
      return name.startsWith("top.theillusivec4.curios.") && name.endsWith(".CuriosScreen");
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
      DietClientEvents.renderItemTooltip(event.getEntity(), event.getItemStack(),
          event.getToolTip());
    }
  }

  @EventBusSubscriber(modid = DietConstants.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
  public static class ModBusEvents {

    @SubscribeEvent
    public static void onKeyRegister(RegisterKeyMappingsEvent event) {
      event.register(DietKeys.get());
    }
  }
}
