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

package top.theillusivec4.curios;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.event.CuriosEvents;
import top.theillusivec4.curios.api.extensions.RegisterCuriosExtensionsEvent;
import top.theillusivec4.curios.api.internal.CuriosServices;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.common.CuriosCommonEvents;
import top.theillusivec4.curios.common.capability.CombinedCuriosResourceHandler;
import top.theillusivec4.curios.common.capability.CurioInventory;
import top.theillusivec4.curios.common.capability.ItemizedCurioCapability;
import top.theillusivec4.curios.common.data.CuriosSlotResources;
import top.theillusivec4.curios.common.integration.CuriosIntegrations;
import top.theillusivec4.curios.common.network.NetworkHandler;
import top.theillusivec4.curios.config.CuriosConfigFiles;
import top.theillusivec4.curios.impl.CuriosRegistry;
import top.theillusivec4.curios.server.command.CuriosCommand;
import top.theillusivec4.curios.server.command.CuriosSelectorOptions;

/**
 * Fabric port: the common initializer ({@code main} entrypoint) and the dedicated server
 * initializer ({@code server} entrypoint), in place of the NeoForge {@code @Mod} class and its
 * mod bus listeners.
 */
public class CuriosCommonMod implements ModInitializer, DedicatedServerModInitializer {

  private static boolean extensionsRegistered;

  @Override
  public void onInitialize() {
    CuriosConfigFiles.loadCommon();
    CuriosRegistry.init();
    CuriosIntegrations.setup();
    NetworkHandler.register();
    registerCaps();
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, buildContext, selection) -> CuriosCommand.register(dispatcher,
                                                                        buildContext));
    reload();
    CuriosCommonEvents.register();
    // NeoForge copies the attachment to the new player on respawn (copyOnDeath) and on return
    // from the End.
    ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
      CurioInventory old = ((CurioInventory.Holder) oldPlayer).curios$getInventory();

      if (old != null) {

        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(
            oldPlayer.problemPath(), CuriosConstants.LOG)) {
          TagValueOutput output =
              TagValueOutput.createWithContext(reporter, oldPlayer.registryAccess());
          old.serialize(output);
          CompoundTag tag = output.buildResult();
          CurioInventory.get(newPlayer)
              .deserialize(TagValueInput.create(reporter, newPlayer.registryAccess(), tag));
        }
      }
    });
    CuriosSelectorOptions.register();
  }

  @Override
  public void onInitializeServer() {
    registerExtensions();
  }

  /**
   * Fires {@link RegisterCuriosExtensionsEvent} once, after every mod initializer ran (the
   * NeoForge common setup in the original). Called by the client and dedicated server
   * initializers.
   */
  public static void registerExtensions() {

    if (!extensionsRegistered) {
      extensionsRegistered = true;
      CuriosEvents.post(RegisterCuriosExtensionsEvent.EVENT, new RegisterCuriosExtensionsEvent());
    }
  }

  // Fabric port: Fabric API lookups, with fallback providers so that every entity type and item
  // is covered, including those registered after Curios (NeoForge RegisterCapabilitiesEvent).
  private static void registerCaps() {
    CuriosCapability.ITEM_HANDLER.registerFallback((entity, ctx) -> {

      if (entity instanceof LivingEntity livingEntity
          && !CuriosSlotTypes.getDefaultEntitySlotTypes(livingEntity).isEmpty()) {
        return CombinedCuriosResourceHandler.from(livingEntity);
      }
      return null;
    });
    CuriosCapability.INVENTORY.registerFallback(
        (entity, ctx) -> entity instanceof LivingEntity livingEntity
                         ? CuriosServices.REGISTRY.createCuriosInventory(livingEntity) : null);
    CuriosCapability.ITEM.registerFallback((stack, ctx) -> {
      Item item = stack.getItem();
      ICurioItem curioItem = CuriosServices.EXTENSIONS.getCurioItem(item);

      if (curioItem == null && item instanceof ICurioItem itemCurio) {
        curioItem = itemCurio;
      }

      if (curioItem != null && curioItem.hasCurioCapability(stack)) {
        return new ItemizedCurioCapability(curioItem, stack);
      }
      return null;
    });
  }

  private static void reload() {
    CuriosSlotResources.SERVER = new CuriosSlotResources(null);
    ResourceLoader loader = ResourceLoader.get(PackType.SERVER_DATA);
    loader.registerReloadListener(CuriosSlotResources.ID, CuriosSlotResources.SERVER);
    // NeoForge: after the last vanilla listener
    loader.addListenerOrdering(ResourceReloaderKeys.Server.RECIPES, CuriosSlotResources.ID);
    loader.addListenerOrdering(ResourceReloaderKeys.Server.FUNCTIONS, CuriosSlotResources.ID);
    loader.addListenerOrdering(ResourceReloaderKeys.Server.ADVANCEMENTS, CuriosSlotResources.ID);
  }

  public static String itemCacheKey(ItemStack stack) {
    return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString() +
        (!stack.getComponents().isEmpty() ?
         stack.getComponents().stream().map(TypedDataComponent::toString)
             .reduce((s, s2) -> s + s2) : "");
  }
}
