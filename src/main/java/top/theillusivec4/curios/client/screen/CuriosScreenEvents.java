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

package top.theillusivec4.curios.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;
import top.theillusivec4.curios.client.screen.button.CuriosButton;
import top.theillusivec4.curios.common.network.client.CPacketDestroy;
import top.theillusivec4.curios.config.CuriosClientConfig;

// Fabric port: NeoForge ScreenEvent.Init.Post and ScreenEvent.MouseButtonPressed.Pre are Fabric
// ScreenEvents.AFTER_INIT and ScreenMouseEvents.beforeMouseClick.
public class CuriosScreenEvents {

  public static void register() {
    ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
      postScreenInit(screen);

      if (screen instanceof CreativeModeInventoryScreen) {
        ScreenMouseEvents.beforeMouseClick(screen).register(CuriosScreenEvents::preMouseClick);
      }
    });
  }

  public static void postScreenInit(final Screen screen) {

    if (!CuriosClientConfig.CLIENT.enableButton.get()) {
      return;
    }

    if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
      AbstractContainerScreen<?> gui = (AbstractContainerScreen<?>) screen;
      boolean isCreative = screen instanceof CreativeModeInventoryScreen;
      Pair<Integer, Integer> offsets = CuriosScreen.getButtonOffset(isCreative);
      int x = offsets.getFirst();
      int y = offsets.getSecond();
      int size = isCreative ? 8 : 10;
      int yOffset = isCreative ? 67 : 81;
      Screens.getWidgets(screen).add(
          new CuriosButton(gui, gui.leftPos + x - 2, gui.topPos + y + yOffset, size, size,
                           isCreative ? CuriosButton.SMALL : CuriosButton.BIG));
    }
  }

  public static void preMouseClick(final Screen screen, final MouseButtonEvent event) {
    Window window = Minecraft.getInstance().getWindow();
    boolean isLeftShiftDown = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT);
    boolean isRightShiftDown = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
    boolean isShiftDown = isLeftShiftDown || isRightShiftDown;

    if (!(screen instanceof CreativeModeInventoryScreen gui) || !isShiftDown
        || !gui.isInventoryOpen()) {
      return;
    }
    Slot destroyItemSlot = gui.destroyItemSlot;
    Slot slot = gui.hoveredSlot;

    if (destroyItemSlot != null && slot == destroyItemSlot) {
      ClientPlayNetworking.send(new CPacketDestroy());
    }
  }
}