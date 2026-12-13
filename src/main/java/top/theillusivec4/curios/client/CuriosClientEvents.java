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

package top.theillusivec4.curios.client;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosResources;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.CuriosTags;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import top.theillusivec4.curios.common.network.client.CPacketOpenCurios;

// Fabric port: the NeoForge client event subscribers of the original, wired to Fabric API
// callbacks in register() and to client mixins where Fabric API has no event.
public class CuriosClientEvents {

  public static void register() {
    ClientTickEvents.END_CLIENT_TICK.register(client -> onClientTick());
    ItemTooltipCallback.EVENT.register(
        (stack, context, flag, lines) -> onTooltip(stack, context, lines));
  }

  // Fabric port: called before a first-person arm renders (NeoForge RenderArmEvent).
  public static void renderHand(HumanoidArm arm, PoseStack poseStack,
                                SubmitNodeCollector submitNodeCollector, int lightCoords) {
    Minecraft mc = Minecraft.getInstance();

    if (mc.player != null) {
      poseStack.pushPose();
      AbstractClientPlayer clientPlayer = mc.player;
      EntityRenderer<? super AbstractClientPlayer, ?>
          entityRenderer = mc.getEntityRenderDispatcher().getRenderer(clientPlayer);
      EntityRenderState renderState = entityRenderer.createRenderState();

      if (renderState instanceof AvatarRenderState avatarRenderState) {
        CuriosApi.getCuriosInventory(clientPlayer)
            .ifPresent(handler -> handler.getCurios().forEach((id, stacksHandler) -> {
              IDynamicStackHandler stackHandler = stacksHandler.getStacks();
              IDynamicStackHandler cosmeticStacksHandler = stacksHandler.getCosmeticStacks();

              for (int i = 0; i < stackHandler.getSlots(); i++) {
                ItemStack stack = cosmeticStacksHandler.getStackInSlot(i);
                boolean cosmetic = true;
                NonNullList<Boolean> renderStates = stacksHandler.getRenders();
                boolean renderable = renderStates.size() > i && renderStates.get(i);

                if (stack.isEmpty() && renderable) {
                  stack = stackHandler.getStackInSlot(i);
                  cosmetic = false;
                }

                if (!stack.isEmpty()) {
                  SlotContext
                      slotContext = new SlotContext(id, clientPlayer, i, cosmetic, renderable);
                  ICurioRenderer.get(stack).renderFirstPersonHand(
                      stack,
                      slotContext,
                      arm,
                      poseStack,
                      submitNodeCollector,
                      avatarRenderState,
                      clientPlayer,
                      lightCoords
                  );
                }
              }
            }));
      }
      poseStack.popPose();
    }
  }

  public static void onClientTick() {

    if (CuriosKeyMappings.OPEN_CURIOS_INVENTORY.consumeClick() && Minecraft.getInstance()
        .isWindowActive()) {
      ClientPlayNetworking.send(new CPacketOpenCurios(ItemStack.EMPTY));
    }
  }

  // Fabric port: called after the vanilla attribute modifiers of the tooltip (NeoForge
  // AddAttributeTooltipsEvent). NeoForge's GatherSkippedAttributeTooltipsEvent has no equivalent,
  // so no modifier is skipped, and each modifier uses the vanilla tooltip line.
  public static void onAttributeTooltip(final ItemStack stack, final Item.TooltipContext context,
                                        final TooltipDisplay display, final Player player,
                                        final TooltipFlag flag,
                                        final Consumer<Component> consumer) {

    if (!display.shows(DataComponents.ATTRIBUTE_MODIFIERS)) {
      return;
    }
    List<Component> attributesTooltip = new ArrayList<>();
    Set<String> slots = getItemStackSlots(stack, player).keySet();

    for (String identifier : slots) {
      SlotContext slotContext = new SlotContext(identifier, player, 0, false, true);
      Multimap<Holder<Attribute>, AttributeModifier> attributes = LinkedHashMultimap.create();
      ICurioItem.forEachModifier(stack, slotContext, attributes::put);

      if (attributes.isEmpty()) {
        continue;
      }
      attributesTooltip.add(Component.empty());
      attributesTooltip.add(
          Component.translatable("curios.modifiers." + identifier).withStyle(ChatFormatting.GOLD));

      if (player != null) {
        attributes.forEach(
            (attribute, modifier) -> ItemAttributeModifiers.Display.attributeModifiers()
                .apply(attributesTooltip::add, player, attribute, modifier));
      }
    }
    CuriosApi.getCurio(stack)
        .map(curio -> curio.getAttributesTooltip(attributesTooltip, context))
        .orElse(attributesTooltip)
        .forEach(consumer);
  }

  public static void onTooltip(final ItemStack stack, final Item.TooltipContext context,
                               final List<Component> lines) {
    Player player = Minecraft.getInstance().player;

    if (stack.isEmpty()) {
      return;
    }
    Map<String, ISlotType> slots = getItemStackSlots(stack, player);

    if (slots.isEmpty()) {
      return;
    }
    List<String> slotIds = slots.keySet().stream().toList();
    MutableComponent slotsTooltip =
        Component.translatable("curios.tooltip.slot").append(" ").withStyle(ChatFormatting.GOLD);

    for (int j = 0; j < slotIds.size(); j++) {
      String id = slotIds.get(j);
      String key = "curios.identifier." + id;
      MutableComponent type =
          Component.translatableWithFallback(
              key, id.substring(0, 1).toUpperCase(Locale.ROOT)
                  + id.substring(1).toLowerCase(Locale.ROOT));

      if (j < slotIds.size() - 1) {
        type = type.append(", ");
      }
      type = type.withStyle(ChatFormatting.YELLOW);
      slotsTooltip.append(type);
    }
    List<Component> toAdd = List.of(slotsTooltip);
    lines
        .addAll(
            Math.min(1, lines.size()),
            CuriosApi.getCurio(stack)
                .map(curio -> curio.getSlotsTooltip(toAdd, context))
                .orElse(toAdd));
  }

  private static Map<String, ISlotType> getItemStackSlots(ItemStack stack, Player player) {
    Map<String, ISlotType> result = new LinkedHashMap<>();
    Map<String, ISlotType> map =
        player != null
            ? CuriosSlotTypes.getItemSlotTypes(stack, player)
            : CuriosSlotTypes.getItemSlotTypes(stack,
                                              FabricLoader.getInstance().getEnvironmentType()
                                                  == EnvType.CLIENT);

    for (Map.Entry<String, ISlotType> entry : map.entrySet()) {
      ISlotType slotType = entry.getValue();

      // Avoid getting slots with "all" validators to solve tooltip bloat
      if (!slotType.getValidators().contains(CuriosResources.resource("all"))) {
        result.put(entry.getKey(), slotType);
      }
    }
    String curio = CuriosSlotTypes.Preset.CURIO.id();

    if (result.containsKey(curio)) {

      if (stack.is(CuriosTags.CURIO)) {
        return Map.of(curio, result.get(curio));
      } else {
        result.remove(curio);
      }
    }
    return result;
  }
}
