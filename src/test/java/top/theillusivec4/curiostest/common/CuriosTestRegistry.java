/*
 * Copyright (c) 2018-2020 C4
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
 */

package top.theillusivec4.curiostest.common;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import top.theillusivec4.curiostest.CuriosTest;
import top.theillusivec4.curiostest.common.item.AmuletItem;
import top.theillusivec4.curiostest.common.item.CrownItem;
import top.theillusivec4.curiostest.common.item.KnucklesItem;
import top.theillusivec4.curiostest.common.item.RingItem;
import top.theillusivec4.curiostest.common.item.TestArmor;

// Fabric port: items registered directly in the vanilla registry (NeoForge DeferredRegister).
public class CuriosTestRegistry {

  private static Item ring;
  private static Item amulet;
  private static Item crown;
  private static Item knuckles;
  private static Item testArmor;

  public static final Supplier<Item> RING = () -> ring;
  public static final Supplier<Item> AMULET = () -> amulet;
  public static final Supplier<Item> CROWN = () -> crown;
  public static final Supplier<Item> KNUCKLES = () -> knuckles;
  public static final Supplier<Item> TEST_ARMOR = () -> testArmor;

  public static void init() {
    ring = register(CuriosTestIds.RING, RingItem::new,
                    new Item.Properties().stacksTo(1).durability(0));
    amulet = register(CuriosTestIds.AMULET, AmuletItem::new,
                      new Item.Properties().stacksTo(1).durability(0));
    crown = register(CuriosTestIds.CROWN, CrownItem::new,
                     new Item.Properties().stacksTo(1).durability(2000));
    knuckles = register(CuriosTestIds.KNUCKLES, KnucklesItem::new,
                        new Item.Properties().stacksTo(1));
    testArmor = register(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(
        CuriosTest.MODID, "test_armor")), TestArmor::new, new Item.Properties());
  }

  private static Item register(ResourceKey<Item> key, Function<Item.Properties, Item> factory,
                               Item.Properties properties) {
    return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
  }
}
