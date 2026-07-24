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

package com.illusivesoulworks.diet.common.network;

import com.illusivesoulworks.diet.DietConstants;
import com.illusivesoulworks.diet.common.network.server.SPacketActivate;
import com.illusivesoulworks.diet.common.network.server.SPacketDiet;
import com.illusivesoulworks.diet.common.network.server.SPacketEaten;
import com.illusivesoulworks.diet.common.network.server.SPacketEffectsInfo;
import com.illusivesoulworks.diet.common.network.server.SPacketGroups;
import com.illusivesoulworks.diet.common.network.server.SPacketSuites;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class DietForgeNetwork {

  private static final String PROTOCOL_VERSION = "1";

  public static void register(final RegisterPayloadHandlersEvent event) {
    final PayloadRegistrar registrar = event.registrar(DietConstants.MOD_ID).versioned(PROTOCOL_VERSION);

    registrar.playToClient(
        SPacketDiet.TYPE,
        SPacketDiet.STREAM_CODEC,
        (payload, context) -> context.enqueueWork(() -> SPacketDiet.handle(payload))
    );

    registrar.playToClient(
        SPacketEffectsInfo.TYPE,
        SPacketEffectsInfo.STREAM_CODEC,
        (payload, context) -> context.enqueueWork(() -> SPacketEffectsInfo.handle(payload))
    );

    registrar.playToClient(
        SPacketActivate.TYPE,
        SPacketActivate.STREAM_CODEC,
        (payload, context) -> context.enqueueWork(() -> SPacketActivate.handle(payload))
    );

    registrar.playToClient(
        SPacketEaten.TYPE,
        SPacketEaten.STREAM_CODEC,
        (payload, context) -> context.enqueueWork(() -> SPacketEaten.handle(payload))
    );

    registrar.playToClient(
        SPacketGroups.TYPE,
        SPacketGroups.STREAM_CODEC,
        (payload, context) -> context.enqueueWork(() -> SPacketGroups.handle(payload))
    );

    registrar.playToClient(
        SPacketSuites.TYPE,
        SPacketSuites.STREAM_CODEC,
        (payload, context) -> context.enqueueWork(() -> SPacketSuites.handle(payload))
    );
  }
}
