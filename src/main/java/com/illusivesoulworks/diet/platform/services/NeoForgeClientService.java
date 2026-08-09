/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
 */
package com.illusivesoulworks.diet.platform.services;

import com.illusivesoulworks.diet.platform.services.IClientService;
import java.lang.reflect.Field;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class NeoForgeClientService
implements IClientService {
    @Override
    public int getGuiLeft(AbstractContainerScreen<?> containerScreen) {
        try {
            Field field = AbstractContainerScreen.class.getDeclaredField("leftPos");
            field.setAccessible(true);
            return field.getInt(containerScreen);
        }
        catch (Exception e) {
            try {
                Field field = AbstractContainerScreen.class.getDeclaredField("f_97733_");
                field.setAccessible(true);
                return field.getInt(containerScreen);
            }
            catch (Exception ex) {
                return 0;
            }
        }
    }

    @Override
    public int getGuiTop(AbstractContainerScreen<?> containerScreen) {
        try {
            Field field = AbstractContainerScreen.class.getDeclaredField("topPos");
            field.setAccessible(true);
            return field.getInt(containerScreen);
        }
        catch (Exception e) {
            try {
                Field field = AbstractContainerScreen.class.getDeclaredField("f_97734_");
                field.setAccessible(true);
                return field.getInt(containerScreen);
            }
            catch (Exception ex) {
                return 0;
            }
        }
    }
}

