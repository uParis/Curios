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

package top.theillusivec4.curios.config;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import top.theillusivec4.curios.CuriosConstants;

/**
 * Fabric port: loads the three Curios config files at the times NeoForge loads them.
 *
 * <ul>
 *   <li>{@code config/curios-common.toml}: when the mod initializes</li>
 *   <li>{@code config/curios-client.toml}: when the client initializes</li>
 *   <li>{@code <world>/serverconfig/curios-server.toml}: when a server starts, copied from
 *   {@code defaultconfigs/curios-server.toml} when the world has none</li>
 * </ul>
 *
 * <p>Unlike NeoForge, the files are not watched: changes apply on the next load.
 */
public final class CuriosConfigFiles {

  private CuriosConfigFiles() {
  }

  private static Path configDir() {
    return FabricLoader.getInstance().getConfigDir();
  }

  public static void loadCommon() {
    CuriosConfig.COMMON_SPEC.load(
        configDir().resolve(CuriosConstants.MOD_ID + "-common.toml"), null);
  }

  public static void loadClient() {
    CuriosClientConfig.CLIENT_SPEC.load(
        configDir().resolve(CuriosConstants.MOD_ID + "-client.toml"), null);
  }

  public static void loadServer(MinecraftServer server) {
    String name = CuriosConstants.MOD_ID + "-server.toml";
    Path file = server.getWorldPath(LevelResource.ROOT).resolve("serverconfig").resolve(name);
    Path template = FabricLoader.getInstance().getGameDir().resolve("defaultconfigs").resolve(name);
    CuriosConfig.SERVER_SPEC.load(file.normalize(), template);
  }
}
