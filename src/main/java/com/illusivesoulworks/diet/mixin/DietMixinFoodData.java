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

package com.illusivesoulworks.diet.mixin;

import com.illusivesoulworks.diet.common.util.DietRegeneration;
import com.illusivesoulworks.diet.common.util.PlayerSensitive;
import com.illusivesoulworks.diet.platform.DietAttachments;
import com.illusivesoulworks.diet.platform.Services;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public class DietMixinFoodData implements PlayerSensitive {

  @Unique
  private Player diet_player;

  @Inject(at = @At("TAIL"), method = "eat(IF)V")
  public void diet$eat(int healing, float saturationModifier, CallbackInfo ci) {
    this.diet$consumeCaptured(healing, saturationModifier);
  }

  @Inject(at = @At("TAIL"), method = "eat(Lnet/minecraft/world/food/FoodProperties;)V")
  public void diet$eat(FoodProperties food, CallbackInfo ci) {

    if (food.nutrition() > 0) {
      // Absolute saturation back to the modifier that the diet values are based on
      this.diet$consumeCaptured(food.nutrition(), food.saturation() / (food.nutrition() * 2.0f));
    }

    if (this.diet_player != null && !this.diet_player.level().isClientSide()) {
      this.diet_player.getData(DietAttachments.DIET_TRACKER).finishEating();
    }
  }

  @Unique
  private void diet$consumeCaptured(int healing, float saturationModifier) {

    if (this.diet_player == null) {
      return;
    }
    Services.CAPABILITY.get(this.diet_player).ifPresent(tracker -> {
      ItemStack captured = tracker.getCapturedStack();

      if (!captured.isEmpty()) {
        tracker.consume(captured, healing, saturationModifier);
        tracker.captureStack(ItemStack.EMPTY);
      }
    });
  }

  @ModifyVariable(
      at = @At(
          value = "INVOKE_ASSIGN",
          target = "net/minecraft/world/level/GameRules.getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"),
      method = "tick(Lnet/minecraft/world/entity/player/Player;)V")
  public boolean diet$tick(boolean flag) {
    return this.diet_player != null ? DietRegeneration.hasRegen(this.diet_player, flag) : flag;
  }

  @Override
  public void setPlayer(Player playerIn) {
    this.diet_player = playerIn;
  }
}
