/*
 * Modified for the Fabric port by uParis, 2026 (see PORTING.md)
 */

package top.theillusivec4.curios.api.common.inventory;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * A Fabric Transfer API view of an {@link IDynamicStackHandler}, one storage slot per curio slot.
 *
 * <p>Fabric port: the original extends the NeoForge {@code ItemStacksResourceHandler}. Insertion
 * follows {@link IDynamicStackHandler#isItemValid(int, ItemStack)} and
 * {@link IDynamicStackHandler#getSlotLimit(int)}, and every change is written to the stack
 * handler, like the original.
 */
@NullMarked
public class CuriosResourceHandler
    extends CombinedSlottedStorage<ItemVariant, SingleSlotStorage<ItemVariant>> {

  final IDynamicStackHandler curioStacks;

  public CuriosResourceHandler(IDynamicStackHandler curioStacks) {
    super(createSlots(curioStacks));
    this.curioStacks = curioStacks;
  }

  private static List<SingleSlotStorage<ItemVariant>> createSlots(IDynamicStackHandler stacks) {
    List<SingleSlotStorage<ItemVariant>> slots = new ArrayList<>();

    for (int i = 0; i < stacks.getSlots(); i++) {
      slots.add(new SlotStorage(stacks, i));
    }
    return slots;
  }

  private static class SlotStorage extends SingleStackStorage {

    private final IDynamicStackHandler stacks;
    private final int index;

    SlotStorage(IDynamicStackHandler stacks, int index) {
      this.stacks = stacks;
      this.index = index;
    }

    @Override
    protected ItemStack getStack() {
      return this.index < this.stacks.getSlots() ? this.stacks.getStackInSlot(this.index)
                                                 : ItemStack.EMPTY;
    }

    @Override
    protected void setStack(ItemStack stack) {

      if (this.index < this.stacks.getSlots()) {
        this.stacks.setStackInSlot(this.index, stack);
      }
    }

    @Override
    protected boolean canInsert(ItemVariant itemVariant) {
      return this.index < this.stacks.getSlots()
          && this.stacks.isItemValid(this.index, itemVariant.toStack());
    }

    @Override
    protected int getCapacity(ItemVariant itemVariant) {
      return Math.min(this.stacks.getSlotLimit(this.index), super.getCapacity(itemVariant));
    }
  }
}
