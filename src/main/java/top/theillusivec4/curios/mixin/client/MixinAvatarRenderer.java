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

package top.theillusivec4.curios.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.client.CuriosClientEvents;

// Fabric port: first-person arms, where NeoForge fires RenderArmEvent (the arm transformations
// are already applied to the pose stack).
@Mixin(AvatarRenderer.class)
public class MixinAvatarRenderer {

  @Inject(method = "renderRightHand", at = @At("HEAD"))
  private void curios$renderRightHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                      int lightCoords, Identifier skinTexture, boolean sleeve,
                                      CallbackInfo ci) {
    CuriosClientEvents.renderHand(HumanoidArm.RIGHT, poseStack, submitNodeCollector,
                                  lightCoords);
  }

  @Inject(method = "renderLeftHand", at = @At("HEAD"))
  private void curios$renderLeftHand(PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                     int lightCoords, Identifier skinTexture, boolean sleeve,
                                     CallbackInfo ci) {
    CuriosClientEvents.renderHand(HumanoidArm.LEFT, poseStack, submitNodeCollector, lightCoords);
  }
}
