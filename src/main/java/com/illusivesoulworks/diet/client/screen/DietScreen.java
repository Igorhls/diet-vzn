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

package com.illusivesoulworks.diet.client.screen;

import com.illusivesoulworks.diet.api.type.IDietGroup;
import com.illusivesoulworks.diet.api.type.IDietSuite;
import com.illusivesoulworks.diet.api.util.DietColor;
import com.illusivesoulworks.diet.client.DietKeys;
import com.illusivesoulworks.diet.common.config.DietConfig;
import com.illusivesoulworks.diet.common.data.effect.DietEffectsInfo;
import com.illusivesoulworks.diet.common.data.suite.DietSuites;
import com.illusivesoulworks.diet.platform.Services;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nonnull;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public class DietScreen extends Screen {
  private static final ResourceLocation BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/demo_background.png");
  private static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath("diet", "textures/gui/icons.png");
  public static DietEffectsInfo tooltip = new DietEffectsInfo();
  private final Set<IDietGroup> groups = new HashSet<>();
  private final int xSize;
  private int ySize;
  private final boolean fromInventory;

  public DietScreen(boolean fromInventory) {
    super(Component.translatable("gui.diet.title"));
    this.xSize = 248;
    this.fromInventory = fromInventory;
  }

  @Override
  protected void init() {
    super.init();
    if (this.minecraft != null && this.minecraft.player != null && this.minecraft.level != null) {
      this.groups.addAll(Services.CAPABILITY.get(this.minecraft.player).map(tracker -> DietSuites.getSuite(this.minecraft.level, tracker.getSuite()).map(IDietSuite::getGroups).orElse(Set.of())).orElse(Set.of()));
    }
    this.ySize = this.groups.size() * 20 + 60;
    this.addRenderableWidget(Button.builder(Component.translatable("gui.diet.close"), button -> {
      if (this.minecraft != null && this.minecraft.player != null) {
        if (this.fromInventory) {
          this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
        } else {
          this.onClose();
        }
      }
    }).size(100, 20).pos(this.width / 2 - 50, (this.height + this.ySize) / 2 - 30).build());
  }

  @Override
  public void render(@Nonnull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
    super.render(guiGraphics, mouseX, mouseY, partialTicks);
    this.renderForeground(guiGraphics, mouseX, mouseY);
    this.renderTitle(guiGraphics, mouseX, mouseY);
  }

  public void renderTitle(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    int titleWidth = this.font.width(this.title.getString());
    guiGraphics.drawString(this.font, this.title, this.width / 2 - titleWidth / 2, this.height / 2 - this.ySize / 2 + 10, this.getTextColor(), false);
    List<DietEffectsInfo.AttributeModifier> modifiers = tooltip.getModifiers();
    List<DietEffectsInfo.StatusEffect> effects = tooltip.getEffects();
    if (!(this.minecraft == null || (modifiers.isEmpty() && effects.isEmpty()))) {
      int lowerX = this.width / 2 + titleWidth / 2 + 5;
      int lowerY = this.height / 2 - this.ySize / 2 + 7;
      int upperX = lowerX + 16;
      int upperY = lowerY + 16;
      guiGraphics.blit(ICONS, lowerX, lowerY, 16, 16, 0.0f, 37.0f, 16, 16, 256, 256);
      if (mouseX >= lowerX && mouseX <= upperX && mouseY >= lowerY && mouseY <= upperY) {
        List<Component> tooltips = DietTooltip.getEffects();
        guiGraphics.renderComponentTooltip(this.font, tooltips, mouseX, mouseY);
      }
    }
  }

  private int getTextColor() {
    String config = DietConfig.CLIENT.textColor.get();
    int color = config.startsWith("#") ? Integer.parseInt(config.substring(1), 16) : Integer.parseInt(config);
    if ((color & 0xFF000000) == 0) {
      color |= 0xFF000000;
    }
    return color;
  }

  public void renderForeground(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    LocalPlayer player;
    if (this.minecraft != null && this.minecraft.level != null && (player = this.minecraft.player) != null) {
      Services.CAPABILITY.get(player).ifPresent(diet -> DietSuites.getSuite(this.minecraft.level, diet.getSuite()).ifPresent(suite -> {
        int y = this.height / 2 - this.ySize / 2 + 25;
        int x = this.width / 2 - this.xSize / 2 + 10;
        List<Component> tooltips = List.of();
        for (IDietGroup group : suite.getGroups()) {
          guiGraphics.renderItem(group.getIcon().getDefaultInstance(), x, y - 5);
          MutableComponent text = Component.translatable("groups.diet." + group.getName() + ".name");
          guiGraphics.drawString(this.font, text, x + 20, y, this.getTextColor(), false);
          RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
          guiGraphics.blit(ICONS, x + 90, y + 2, 102, 5, 20.0f, 0.0f, 102, 5, 256, 256);
          DietColor color = diet.isActive() ? group.getColor() : DietColor.GRAY;
          float red = (float) color.red() / 255.0f;
          float green = (float) color.green() / 255.0f;
          float blue = (float) color.blue() / 255.0f;
          RenderSystem.setShaderColor(red, green, blue, 1.0f);
          int percent = (int) Math.floor(diet.getValue(group.getName()) * 100.0f);
          String percentText = percent + "%";
          if (percent > 0) {
            int texWidth = percent + 1;
            guiGraphics.blit(ICONS, x + 90, y + 2, texWidth, 5, 20.0f, 5.0f, texWidth, 5, 256, 256);
          }
          RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
          for (float mark : DietTooltip.getMarks(suite, group.getName())) {
            int markX = x + 90 + Math.round(mark * 100.0f);
            guiGraphics.fill(markX, y + 1, markX + 1, y + 8, 0xFF202020);
          }
          if (mouseX >= x + 90 && mouseX < x + 192 && mouseY >= y && mouseY < y + 9) {
            tooltips = DietTooltip.getGroupEffects(suite, group.getName());
          }
          int xPos = x + 200;
          int yPos = y + 1;
          guiGraphics.drawString(this.font, percentText, xPos + 1, yPos, -16777216, false);
          guiGraphics.drawString(this.font, percentText, xPos - 1, yPos, -16777216, false);
          guiGraphics.drawString(this.font, percentText, xPos, yPos + 1, -16777216, false);
          guiGraphics.drawString(this.font, percentText, xPos, yPos - 1, -16777216, false);
          guiGraphics.drawString(this.font, percentText, xPos, yPos, color.getRGB() | 0xFF000000, false);
          int lowerY = y - 5;
          int upperX = x + 16;
          int upperY = lowerY + 16;
          if (mouseX >= x && mouseX <= upperX && mouseY >= lowerY && mouseY <= upperY) {
            String key = "groups.diet." + group.getName() + ".tooltip";
            if (Language.getInstance().has(key)) {
              tooltips = List.of(Component.translatable(key));
            }
          }
          y += 20;
        }
        if (!tooltips.isEmpty()) {
          guiGraphics.renderComponentTooltip(this.font, tooltips, mouseX, mouseY);
        }
      }));
    }
  }

  @Override
  public void renderBackground(@Nonnull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
    super.renderBackground(guiGraphics, mouseX, mouseY, partialTicks);
    if (this.minecraft != null) {
      int i = (this.width - this.xSize) / 2;
      int j = (this.height - this.ySize) / 2;
      guiGraphics.blit(BACKGROUND, i, j, this.xSize, 4, 0.0f, 0.0f, 248, 4, 256, 256);
      guiGraphics.blit(BACKGROUND, i, j + 4, this.xSize, this.ySize - 8, 0.0f, 4.0f, 248, 24, 256, 256);
      guiGraphics.blit(BACKGROUND, i, j + this.ySize - 4, this.xSize, 4, 0.0f, 162.0f, 248, 4, 256, 256);
    }
  }

  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    if (this.minecraft != null && this.minecraft.player != null) {
      if (this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
        this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
        return true;
      }
      if (DietKeys.OPEN_GUI.matches(keyCode, scanCode)) {
        if (this.fromInventory) {
          this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
        } else {
          this.onClose();
        }
        return true;
      }
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }

  @Override
  public boolean isPauseScreen() {
    return false;
  }
}
