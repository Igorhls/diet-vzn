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

package com.illusivesoulworks.diet.common.capability;

import com.illusivesoulworks.diet.DietConstants;
import com.illusivesoulworks.diet.DietForgeMod;
import com.illusivesoulworks.diet.api.type.IDietTracker;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class DietCapability {

  public static final ResourceLocation DIET_TRACKER_ID =
      ResourceLocation.fromNamespaceAndPath(DietConstants.MOD_ID, "diet_tracker");

  public static Optional<IDietTracker> get(final Player player) {
    if (player == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(player.getData(DietForgeMod.DIET_TRACKER));
  }
}
