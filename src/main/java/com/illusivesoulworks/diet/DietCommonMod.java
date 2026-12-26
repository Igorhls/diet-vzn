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

package com.illusivesoulworks.diet;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class DietCommonMod {

  /**
   * Finds an attribute, also by the name that it had in 1.21.1. Saved players and datapacks may still
   * say minecraft:generic.max_health instead of minecraft:max_health.
   */
  public static Optional<Holder.Reference<Attribute>> getAttribute(String name) {
    return BuiltInRegistries.ATTRIBUTE.get(
        Identifier.parse(name.replaceFirst("^minecraft:(generic|player)\\.", "minecraft:")));
  }

  public static Identifier resource(String path) {
    return Identifier.fromNamespaceAndPath(DietConstants.MOD_ID, path);
  }
}
