/*
 * Modified for the Fabric port by uParis, 2026 (see PORTING.md)
 */

package top.theillusivec4.curios.api.internal.services;

import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

public interface ICuriosRegistry {

  DataComponentType<CurioAttributeModifiers> getAttributeModifierComponent();

  /**
   * Fabric port: the Curios inventory of an entity, as provided to
   * {@code CuriosCapability.INVENTORY}, or null if the entity has no slot types.
   */
  @Nullable
  ICuriosItemHandler createCuriosInventory(LivingEntity livingEntity);
}
