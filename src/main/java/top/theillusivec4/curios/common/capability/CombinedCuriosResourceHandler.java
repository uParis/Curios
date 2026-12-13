/*
 * Modified for the Fabric port by uParis, 2026 (see PORTING.md)
 */

package top.theillusivec4.curios.common.capability;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;

import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.common.inventory.CuriosResourceHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

// Fabric port: built on the Fabric Transfer API (the NeoForge CombinedResourceHandler in the
// original).
public class CombinedCuriosResourceHandler
    extends CombinedSlottedStorage<ItemVariant, SlottedStorage<ItemVariant>> {

  public static CombinedCuriosResourceHandler from(final LivingEntity livingEntity) {
    CurioInventory inv = CurioInventory.get(livingEntity);
    Map<String, ICurioStacksHandler> curios = inv.curios;
    List<SlottedStorage<ItemVariant>> wrappers = new ArrayList<>(curios.size());

    for (ICurioStacksHandler stacksHandler : curios.values()) {
      wrappers.add(new CuriosResourceHandler(stacksHandler.getStacks()));
    }
    return new CombinedCuriosResourceHandler(wrappers);
  }

  public CombinedCuriosResourceHandler(List<SlottedStorage<ItemVariant>> handlers) {
    super(handlers);
  }
}
