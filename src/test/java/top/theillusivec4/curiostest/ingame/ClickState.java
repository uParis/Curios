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

package top.theillusivec4.curiostest.ingame;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import top.theillusivec4.curios.common.inventory.container.CuriosMenu;

/**
 * Where the stacks followed by the mouse click checks are, read on the server (development only,
 * see InGameTest, "clicks" modes). The integrated server is read on its thread; a dedicated
 * server answers the {@code /curiostest state <keys>} command.
 *
 * <p>A key is an item id, followed by {@code #<name>} for a stack with that custom name. For the
 * n-th key (a, b, c...) the answer gives {@code a.curios}, {@code a.cosmetic}, {@code a.cursor},
 * {@code a.inventory}, {@code a.ground}, {@code a.total} (item counts) and {@code a.at} (curio
 * slots holding it, {@code ring/0}, {@code ring/c0} for a cosmetic slot), then {@code modifiers}
 * (number of attribute modifiers on the player, effects aside, {@code modifierIds} lists them), {@code page} (Curios menu page, -1 for another menu) and
 * {@code cosmetics} (1 in the cosmetic view).
 */
public final class ClickState {

  public static final String PREFIX = "[curiostest state] ";

  private ClickState() {
  }

  public static void registerCommand() {
    CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
        dispatcher.register(Commands.literal("curiostest").then(Commands.literal("state").then(
            Commands.argument("keys", StringArgumentType.greedyString()).executes(context -> {
              ServerPlayer player = context.getSource().getPlayerOrException();
              String state = describe(player, Arrays.asList(
                  StringArgumentType.getString(context, "keys").split(" ")));
              context.getSource().sendSuccess(() -> Component.literal(PREFIX + state), false);
              return 1;
            })))));
  }

  public static String describe(ServerPlayer player, List<String> keys) {
    StringBuilder out = new StringBuilder();

    for (int k = 0; k < keys.size(); k++) {
      String key = keys.get(k);
      String prefix = (char) ('a' + k) + ".";
      int curios = 0;
      int cosmetic = 0;
      List<String> at = new ArrayList<>();
      Map<String, ICurioStacksHandler> handlers = CuriosApi.getCuriosInventory(player)
          .map(handler -> handler.getCurios()).orElse(Map.of());

      for (Map.Entry<String, ICurioStacksHandler> entry : handlers.entrySet()) {
        IDynamicStackHandler stacks = entry.getValue().getStacks();

        for (int i = 0; i < stacks.getSlots(); i++) {

          if (matches(stacks.getStackInSlot(i), key)) {
            curios += stacks.getStackInSlot(i).getCount();
            at.add(entry.getKey() + "/" + i);
          }
        }
        IDynamicStackHandler cosmetics = entry.getValue().getCosmeticStacks();

        for (int i = 0; i < cosmetics.getSlots(); i++) {

          if (matches(cosmetics.getStackInSlot(i), key)) {
            cosmetic += cosmetics.getStackInSlot(i).getCount();
            at.add(entry.getKey() + "/c" + i);
          }
        }
      }
      ItemStack carried = player.containerMenu.getCarried();
      int cursor = matches(carried, key) ? carried.getCount() : 0;
      int inventory = 0;

      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
        ItemStack stack = player.getInventory().getItem(i);

        if (matches(stack, key)) {
          inventory += stack.getCount();
        }
      }
      int ground = 0;

      for (ItemEntity entity : player.level().getEntitiesOfClass(ItemEntity.class,
          player.getBoundingBox().inflate(32))) {

        if (matches(entity.getItem(), key)) {
          ground += entity.getItem().getCount();
        }
      }
      out.append(prefix).append("curios=").append(curios).append(' ')
          .append(prefix).append("cosmetic=").append(cosmetic).append(' ')
          .append(prefix).append("cursor=").append(cursor).append(' ')
          .append(prefix).append("inventory=").append(inventory).append(' ')
          .append(prefix).append("ground=").append(ground).append(' ')
          .append(prefix).append("total=")
          .append(curios + cosmetic + cursor + inventory + ground).append(' ')
          .append(prefix).append("at=").append(at.isEmpty() ? "-" : String.join(",", at))
          .append(' ');
    }
    List<String> modifiers = new ArrayList<>();
    BuiltInRegistries.ATTRIBUTE.listElements().forEach(attribute -> {
      AttributeInstance instance = player.getAttribute(attribute);

      if (instance != null) {
        // Effect modifiers (the test ring's Haste, renewed every 19 ticks) come and go.
        instance.getModifiers().stream()
            .filter(modifier -> !modifier.id().getPath().startsWith("effect."))
            .forEach(modifier -> modifiers.add(
                attribute.key().identifier().getPath() + "|" + modifier.id()));
      }
    });
    modifiers.sort(null);
    AbstractContainerMenu menu = player.containerMenu;
    out.append("modifiers=").append(modifiers.size())
        .append(" modifierIds=").append(modifiers.isEmpty() ? "-" : String.join(",", modifiers))
        .append(" page=").append(menu instanceof CuriosMenu curiosMenu ? curiosMenu.currentPage : -1)
        .append(" cosmetics=")
        .append(menu instanceof CuriosMenu curiosMenu && curiosMenu.isViewingCosmetics ? 1 : 0);
    return out.toString();
  }

  public static boolean matches(ItemStack stack, String key) {

    if (stack.isEmpty()) {
      return false;
    }
    String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    Component name = stack.get(DataComponents.CUSTOM_NAME);
    return key.equals(name == null ? id : id + "#" + name.getString());
  }
}
