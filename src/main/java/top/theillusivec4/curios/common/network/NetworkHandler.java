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

package top.theillusivec4.curios.common.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import top.theillusivec4.curios.common.network.client.CPacketDestroy;
import top.theillusivec4.curios.common.network.client.CPacketOpenCurios;
import top.theillusivec4.curios.common.network.client.CPacketOpenVanilla;
import top.theillusivec4.curios.common.network.client.CPacketPage;
import top.theillusivec4.curios.common.network.client.CPacketToggleCosmetics;
import top.theillusivec4.curios.common.network.client.CPacketToggleRender;
import top.theillusivec4.curios.common.network.server.CuriosServerPayloadHandler;
import top.theillusivec4.curios.common.network.server.SPacketBreak;
import top.theillusivec4.curios.common.network.server.SPacketGrabbedItem;
import top.theillusivec4.curios.common.network.server.SPacketPage;
import top.theillusivec4.curios.common.network.server.SPacketQuickMove;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncActiveState;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncCurios;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncData;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncModifiers;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncRender;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncStack;
import top.theillusivec4.curios.common.network.server.sync.SPacketSyncConfig;

// Fabric port: payload types and server receivers are registered from the common initializer,
// the client receivers from the client initializer (CuriosClientPayloadHandler.register), in
// place of the NeoForge PayloadRegistrar.
public class NetworkHandler {

  public static void register() {
    PayloadTypeRegistry.serverboundPlay().register(CPacketDestroy.TYPE, CPacketDestroy.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay()
        .register(CPacketOpenCurios.TYPE, CPacketOpenCurios.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay()
        .register(CPacketOpenVanilla.TYPE, CPacketOpenVanilla.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketPage.TYPE, CPacketPage.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay()
        .register(CPacketToggleRender.TYPE, CPacketToggleRender.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay()
        .register(CPacketToggleCosmetics.TYPE, CPacketToggleCosmetics.STREAM_CODEC);

    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketSyncStack.TYPE, SPacketSyncStack.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketGrabbedItem.TYPE, SPacketGrabbedItem.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketSyncCurios.TYPE, SPacketSyncCurios.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketSyncData.TYPE, SPacketSyncData.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketSyncModifiers.TYPE, SPacketSyncModifiers.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketSyncRender.TYPE, SPacketSyncRender.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketSyncActiveState.TYPE, SPacketSyncActiveState.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketBreak.TYPE, SPacketBreak.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketPage.TYPE, SPacketPage.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketQuickMove.TYPE, SPacketQuickMove.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay()
        .register(SPacketSyncConfig.TYPE, SPacketSyncConfig.STREAM_CODEC);

    //Client Packets
    CuriosServerPayloadHandler handler = CuriosServerPayloadHandler.getInstance();
    ServerPlayNetworking.registerGlobalReceiver(CPacketDestroy.TYPE, handler::handleDestroyPacket);
    ServerPlayNetworking.registerGlobalReceiver(CPacketOpenCurios.TYPE, handler::handleOpenCurios);
    ServerPlayNetworking.registerGlobalReceiver(CPacketOpenVanilla.TYPE,
                                                handler::handleOpenVanilla);
    ServerPlayNetworking.registerGlobalReceiver(CPacketPage.TYPE, handler::handlePage);
    ServerPlayNetworking.registerGlobalReceiver(CPacketToggleRender.TYPE,
                                                handler::handlerToggleRender);
    ServerPlayNetworking.registerGlobalReceiver(CPacketToggleCosmetics.TYPE,
                                                handler::handlerToggleCosmetics);
  }
}
