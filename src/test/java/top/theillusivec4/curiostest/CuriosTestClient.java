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

package top.theillusivec4.curiostest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curiostest.client.CuriosLayerDefinitions;
import top.theillusivec4.curiostest.client.model.AmuletModel;
import top.theillusivec4.curiostest.client.model.CrownModel;
import top.theillusivec4.curiostest.client.model.KnucklesModel;
import top.theillusivec4.curiostest.client.renderer.AmuletRenderer;
import top.theillusivec4.curiostest.client.renderer.CrownRenderer;
import top.theillusivec4.curiostest.client.renderer.KnucklesRenderer;
import top.theillusivec4.curiostest.common.CuriosTestRegistry;

// Fabric port: the client setup and layer definitions of the original test mod.
public class CuriosTestClient implements ClientModInitializer {

  @Override
  public void onInitializeClient() {
    ModelLayerRegistry.registerModelLayer(CuriosLayerDefinitions.CROWN, CrownModel::createLayer);
    ModelLayerRegistry.registerModelLayer(CuriosLayerDefinitions.AMULET,
                                          AmuletModel::createLayer);
    ModelLayerRegistry.registerModelLayer(CuriosLayerDefinitions.KNUCKLES,
                                          KnucklesModel::createLayer);
    ICurioRenderer.register(CuriosTestRegistry.AMULET.get(), AmuletRenderer::new);
    ICurioRenderer.register(CuriosTestRegistry.CROWN.get(), CrownRenderer::new);
    ICurioRenderer.register(CuriosTestRegistry.KNUCKLES.get(), KnucklesRenderer::new);
  }
}
