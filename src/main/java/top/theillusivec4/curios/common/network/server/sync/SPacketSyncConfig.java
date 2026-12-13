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

package top.theillusivec4.curios.common.network.server.sync;

import javax.annotation.Nonnull;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import top.theillusivec4.curios.api.CuriosResources;
import top.theillusivec4.curios.common.network.CuriosPacketDistributor;
import top.theillusivec4.curios.config.CuriosConfig;

/**
 * Fabric port: sends the server config values to a joining player, as NeoForge does for every
 * SERVER config. The Curios menu layout of the client depends on them.
 *
 * @param keepCurios      the ordinal of {@link CuriosConfig.KeepCurios}
 * @param minimumColumns  the minimum number of columns of the Curios menu
 * @param maxSlotsPerPage the maximum number of slots per page of the Curios menu
 */
public record SPacketSyncConfig(int keepCurios, int minimumColumns, int maxSlotsPerPage)
    implements CustomPacketPayload {

  public static final Type<SPacketSyncConfig> TYPE =
      new Type<>(CuriosResources.resource("sync_config"));

  public static final StreamCodec<RegistryFriendlyByteBuf, SPacketSyncConfig> STREAM_CODEC =
      StreamCodec.composite(
          ByteBufCodecs.VAR_INT,
          SPacketSyncConfig::keepCurios,
          ByteBufCodecs.VAR_INT,
          SPacketSyncConfig::minimumColumns,
          ByteBufCodecs.VAR_INT,
          SPacketSyncConfig::maxSlotsPerPage,
          SPacketSyncConfig::new);

  public static void send(ServerPlayer player) {
    CuriosConfig.Server server = CuriosConfig.SERVER;
    CuriosPacketDistributor.sendToPlayer(player,
        new SPacketSyncConfig(server.keepCurios.get().ordinal(), server.minimumColumns.get(),
                              server.maxSlotsPerPage.get()));
  }

  public void apply() {
    CuriosConfig.Server server = CuriosConfig.SERVER;
    CuriosConfig.KeepCurios[] values = CuriosConfig.KeepCurios.values();

    if (this.keepCurios >= 0 && this.keepCurios < values.length) {
      server.keepCurios.set(values[this.keepCurios]);
    }
    server.minimumColumns.set(Math.clamp(this.minimumColumns, 1, 8));
    server.maxSlotsPerPage.set(Math.clamp(this.maxSlotsPerPage, 1, 48));
  }

  @Nonnull
  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
