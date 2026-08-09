/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.player.Player
 */
package com.illusivesoulworks.diet.common.util;

import com.illusivesoulworks.diet.api.DietApi;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;

public class DietRegeneration {
    public static boolean hasRegen(Player player, boolean flag) {
        if (DietApi.getInstance().getNaturalRegeneration() == null) {
            return flag;
        }
        AttributeInstance attributeInstance = player.getAttribute(DietApi.getInstance().getNaturalRegeneration());
        return flag && (attributeInstance == null || attributeInstance.getValue() >= 1.0);
    }
}

