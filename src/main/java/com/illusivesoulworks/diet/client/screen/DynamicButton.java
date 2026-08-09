/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nonnull
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.Button$OnPress
 *  net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 */
package com.illusivesoulworks.diet.client.screen;

import com.illusivesoulworks.diet.client.DietClientEvents;
import com.illusivesoulworks.diet.client.screen.DietTooltip;
import com.illusivesoulworks.diet.common.config.DietConfig;
import com.illusivesoulworks.diet.platform.ClientServices;
import java.util.List;
import javax.annotation.Nonnull;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class DynamicButton
extends Button {
    private final AbstractContainerScreen<?> containerScreen;
    private final ResourceLocation texture;
    private final int xTexStart;
    private final int yTexStart;
    private final int yDiffText;

    public DynamicButton(AbstractContainerScreen<?> screenIn, int xIn, int yIn, int widthIn, int heightIn, int xTexStartIn, int yTexStartIn, int yDiffTextIn, ResourceLocation resourceLocationIn, Button.OnPress onPressIn) {
        super(xIn, yIn, widthIn, heightIn, (Component)Component.empty(), onPressIn, DEFAULT_NARRATION);
        this.containerScreen = screenIn;
        this.texture = resourceLocationIn;
        this.xTexStart = xTexStartIn;
        this.yTexStart = yTexStartIn;
        this.yDiffText = yDiffTextIn;
    }

    public void renderWidget(@Nonnull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        List<Component> tooltips;
        this.setX(ClientServices.INSTANCE.getGuiLeft(this.containerScreen) + (Integer)DietConfig.CLIENT.buttonX.get());
        this.setY(ClientServices.INSTANCE.getGuiTop(this.containerScreen) + (Integer)DietConfig.CLIENT.buttonY.get() + 83);
        if (this.isHoveredOrFocused() && !(tooltips = DietTooltip.getEffects()).isEmpty()) {
            DietClientEvents.tooltip = tooltips;
            DietClientEvents.tooltipX = mouseX;
            DietClientEvents.tooltipY = mouseY;
        }
        int yOffset = this.yTexStart;
        if (!this.active) {
            yOffset += this.yDiffText * 2;
        } else if (this.isHoveredOrFocused()) {
            yOffset += this.yDiffText;
        }
        guiGraphics.blit(this.texture, this.getX(), this.getY(), this.width, this.height, (float)this.xTexStart, (float)yOffset, this.width, this.height, 256, 256);
    }
}

