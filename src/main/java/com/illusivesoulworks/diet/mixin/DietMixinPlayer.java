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

import com.illusivesoulworks.diet.common.util.PlayerSensitive;
import com.illusivesoulworks.diet.platform.DietAttachments;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class DietMixinPlayer {
  @Shadow
  protected FoodData foodData;

  @Inject(at = @At("RETURN"), method = "<init>*")
  public void diet$constructPlayer(CallbackInfo ci) {
    ((PlayerSensitive) this.foodData).setPlayer((Player) (Object) this);
  }

  @Inject(at = @At("HEAD"), method = "eat")
  public void diet$startEating(Level level, ItemStack stack, FoodProperties food,
                               CallbackInfoReturnable<ItemStack> cir) {
    if (!level.isClientSide()) {
      ((Player) (Object) this).getData(DietAttachments.DIET_TRACKER).startEating(stack);
    }
  }
}
