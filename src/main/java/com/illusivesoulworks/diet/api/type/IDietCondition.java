/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.player.Player
 */
package com.illusivesoulworks.diet.api.type;

import com.illusivesoulworks.diet.common.data.effect.DietEffect;
import java.util.Map;
import net.minecraft.world.entity.player.Player;

public interface IDietCondition {
    public DietEffect.MatchMethod getMatchMethod();

    public int getMatches(Player var1, Map<String, Float> var2);
}

