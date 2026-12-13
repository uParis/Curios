/*
 * Copyright (c) 2026 uParis (Fabric port of Curios API)
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Curios is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package top.theillusivec4.curios.common.network;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Fabric port: sends the Curios payloads, in place of the NeoForge {@code PacketDistributor}.
 */
public final class CuriosPacketDistributor {

  private CuriosPacketDistributor() {
  }

  public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {

    if (ServerPlayNetworking.canSend(player, payload.type())) {
      ServerPlayNetworking.send(player, payload);
    }
  }

  public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload) {

    if (entity == null || entity.level().isClientSide()) {
      return;
    }

    for (ServerPlayer player : PlayerLookup.tracking(entity)) {

      if (player != entity) {
        sendToPlayer(player, payload);
      }
    }
  }

  public static void sendToPlayersTrackingEntityAndSelf(Entity entity,
                                                        CustomPacketPayload payload) {

    if (entity == null || entity.level().isClientSide()) {
      return;
    }
    sendToPlayersTrackingEntity(entity, payload);

    if (entity instanceof ServerPlayer player) {
      sendToPlayer(player, payload);
    }
  }
}
