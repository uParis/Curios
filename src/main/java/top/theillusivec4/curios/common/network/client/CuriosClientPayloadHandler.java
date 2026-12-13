/*
 * Copyright (c) 2018-2024 C4
 * Modified for the Fabric port by uParis, 2026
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

package top.theillusivec4.curios.common.network.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.chat.Component;
import top.theillusivec4.curios.CuriosConstants;
import top.theillusivec4.curios.common.network.server.SPacketBreak;
import top.theillusivec4.curios.common.network.server.SPacketGrabbedItem;
import top.theillusivec4.curios.common.network.server.SPacketPage;
import top.theillusivec4.curios.common.network.server.SPacketQuickMove;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncActiveState;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncConfig;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncCurios;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncData;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncModifiers;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncRender;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncStack;

public class CuriosClientPayloadHandler {

  private static final CuriosClientPayloadHandler INSTANCE = new CuriosClientPayloadHandler();

  public static CuriosClientPayloadHandler getInstance() {
    return INSTANCE;
  }

  // Fabric port: Fabric runs the receivers on the client thread, so the work runs directly; a
  // failure still disconnects with the original message.
  private static void handle(final ClientPlayNetworking.Context ctx, Runnable handler) {
    try {
      handler.run();
    } catch (RuntimeException e) {
      CuriosConstants.LOG.error("Failed to handle a Curios packet", e);

      if (ctx.client().getConnection() != null) {
        ctx.client().getConnection().getConnection()
            .disconnect(Component.translatable("curios.networking.failed"));
      }
    }
  }

  public static void register() {
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncStack.TYPE, INSTANCE::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketGrabbedItem.TYPE, INSTANCE::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncCurios.TYPE, INSTANCE::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncData.TYPE, INSTANCE::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncModifiers.TYPE, INSTANCE::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncRender.TYPE, INSTANCE::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncActiveState.TYPE, INSTANCE::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketBreak.TYPE, INSTANCE::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketPage.TYPE, INSTANCE::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketQuickMove.TYPE, INSTANCE::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncConfig.TYPE, INSTANCE::handle);
  }

  public void handle(final SPacketSyncConfig data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }

  public void handle(final SPacketQuickMove data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }

  public void handle(final SPacketPage data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }

  public void handle(final SPacketBreak data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }

  public void handle(final SPacketSyncRender data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }

  public void handle(final SPacketSyncModifiers data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }

  public void handle(final SPacketSyncData data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }

  public void handle(final SPacketSyncActiveState data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }

  public void handle(final SPacketSyncCurios data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }

  public void handle(final SPacketGrabbedItem data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }

  public void handle(final SPacketSyncStack data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> CuriosClientPackets.handle(data));
  }
}
