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

package top.theillusivec4.curiostest.ingame.mixin;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// In-game test runs only: the game window is created hidden and never shown.
@Mixin(Minecraft.class)
public class HiddenWindow {

  @Redirect(method = "<init>", at = @At(value = "INVOKE",
      target = "Lorg/lwjgl/glfw/GLFW;glfwShowWindow(J)V", remap = false))
  private void curiostest$keepHidden(long handle) {

    if (!(Boolean.getBoolean("curiostest.ingame") && Boolean.getBoolean("curiostest.hidden"))) {
      GLFW.glfwShowWindow(handle);
    }
  }
}
