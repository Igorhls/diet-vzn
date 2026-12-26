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

import com.illusivesoulworks.diet.common.config.DietConfig;
import com.illusivesoulworks.diet.platform.ClientServices;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class DynamicButton extends Button {

  private final AbstractContainerScreen<?> containerScreen;
  private final Identifier texture;
  private final int xTexStart;
  private final int yTexStart;
  private final int yDiffTex;

  public DynamicButton(AbstractContainerScreen<?> screenIn, int xIn, int yIn, int widthIn,
                       int heightIn, int xTexStartIn, int yTexStartIn, int yDiffTexIn,
                       Identifier textureIn, OnPress onPressIn) {
    super(xIn, yIn, widthIn, heightIn, Component.empty(), onPressIn, DEFAULT_NARRATION);
    this.containerScreen = screenIn;
    this.texture = textureIn;
    this.xTexStart = xTexStartIn;
    this.yTexStart = yTexStartIn;
    this.yDiffTex = yDiffTexIn;
  }

  @Override
  protected void extractContents(@Nonnull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY,
                                 float partialTicks) {
    this.setX(
        ClientServices.INSTANCE.getGuiLeft(this.containerScreen) + DietConfig.CLIENT.buttonX.get());
    this.setY(
        ClientServices.INSTANCE.getGuiTop(this.containerScreen) + DietConfig.CLIENT.buttonY.get() +
            83);

    if (this.isHoveredOrFocused()) {
      List<Component> tooltips = DietTooltip.getEffects();

      if (!tooltips.isEmpty()) {
        guiGraphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font, tooltips, mouseX,
            mouseY);
      }
    }
    int yOffset = this.yTexStart;

    if (!this.active) {
      yOffset += this.yDiffTex * 2;
    } else if (this.isHoveredOrFocused()) {
      yOffset += this.yDiffTex;
    }
    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, this.getX(), this.getY(),
        this.xTexStart, yOffset, this.width, this.height, 256, 256);
  }
}
