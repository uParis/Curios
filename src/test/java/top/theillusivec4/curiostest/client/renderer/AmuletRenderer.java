/*
 * Copyright (c) 2018-2020 C4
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
 */

package top.theillusivec4.curiostest.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curiostest.CuriosTest;
import top.theillusivec4.curiostest.client.CuriosLayerDefinitions;
import top.theillusivec4.curiostest.client.model.AmuletModel;

// Fabric port: the renderer of the amulet, implemented by AmuletItem itself in the original.
public class AmuletRenderer implements ICurioRenderer {

  private static final Identifier AMULET_TEXTURE =
      Identifier.fromNamespaceAndPath(CuriosTest.MODID,
                                      "textures/entity/amulet.png");
  private Object model;

  @Override
  public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
      ItemStack stack, SlotContext slotContext, PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector, int packedLight, S renderState,
      RenderLayerParent<S, M> renderLayerParent, EntityRendererProvider.Context context,
      float yRotation, float xRotation) {

    if (this.model == null) {
      this.model = new AmuletModel(
          Minecraft.getInstance().getEntityModels().bakeLayer(CuriosLayerDefinitions.AMULET));
    }

    if (this.model instanceof AmuletModel amuletModel) {

      if (renderState instanceof HumanoidRenderState humanoidRenderState) {
        amuletModel.setupAnim(humanoidRenderState);
        submitNodeCollector.submitModel(amuletModel, humanoidRenderState, poseStack,
                                        RenderTypes.armorCutoutNoCull(AMULET_TEXTURE), packedLight,
                                        OverlayTexture.NO_OVERLAY, 0, null);
      }
    }
  }
}
