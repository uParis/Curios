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

package top.theillusivec4.curios.impl;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosResources;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.internal.services.ICuriosRegistry;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.common.capability.CurioInventoryCapability;
import top.theillusivec4.curios.common.inventory.container.CuriosMenu;
import top.theillusivec4.curios.common.util.EquipCurioTrigger;
import top.theillusivec4.curios.server.command.CurioArgumentType;

// Fabric port: entries are registered directly in the vanilla registries (NeoForge
// DeferredRegister in the original). The entity inventory, a NeoForge attachment named
// "curios:inventory" in the original, is held by a LivingEntity mixin (see CurioInventory#get).
public class CuriosRegistry implements ICuriosRegistry {

  private static MenuType<CuriosMenu> curioMenu;
  private static DataComponentType<CurioAttributeModifiers> attributeModifiers;

  public static final Supplier<MenuType<CuriosMenu>> CURIO_MENU = () -> curioMenu;
  public static final Supplier<EquipCurioTrigger> EQUIP_TRIGGER = () -> EquipCurioTrigger.INSTANCE;
  public static final Supplier<DataComponentType<CurioAttributeModifiers>> ATTRIBUTE_MODIFIERS =
      () -> attributeModifiers;

  public static void init() {
    ArgumentTypeRegistry.registerArgumentType(CuriosResources.resource("slot_type"),
                                              CurioArgumentType.class,
                                              SingletonArgumentInfo.contextFree(
                                                  CurioArgumentType::slot));
    curioMenu = Registry.register(BuiltInRegistries.MENU,
                                  CuriosResources.resource("curios_container"),
                                  new MenuType<>(CuriosMenu::new, FeatureFlags.VANILLA_SET));
    Registry.register(BuiltInRegistries.TRIGGER_TYPES, CuriosResources.resource("equip_curio"),
                      EquipCurioTrigger.INSTANCE);
    attributeModifiers = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                                           CuriosResources.resource("attribute_modifiers"),
                                           DataComponentType.<CurioAttributeModifiers>builder()
                                               .persistent(CurioAttributeModifiers.CODEC)
                                               .networkSynchronized(
                                                   CurioAttributeModifiers.STREAM_CODEC)
                                               .cacheEncoding()
                                               .build());
  }

  @Override
  public DataComponentType<CurioAttributeModifiers> getAttributeModifierComponent() {
    return ATTRIBUTE_MODIFIERS.get();
  }

  @Override
  public ICuriosItemHandler createCuriosInventory(LivingEntity livingEntity) {

    if (!CuriosSlotTypes.getDefaultEntitySlotTypes(livingEntity).isEmpty()) {
      return new CurioInventoryCapability(livingEntity);
    }
    return null;
  }
}
