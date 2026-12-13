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

package top.theillusivec4.curios.common.inventory;

import javax.annotation.Nonnull;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.type.inventory.IItemHandlerModifiable;

/**
 * Fabric port: joins several item handlers into one, like the NeoForge
 * {@code CombinedInvWrapper} used by the original for the equipped curios.
 */
public class CombinedInvWrapper implements IItemHandlerModifiable {

  private final IItemHandlerModifiable[] itemHandler;
  private final int[] baseIndex;
  private final int slotCount;

  public CombinedInvWrapper(IItemHandlerModifiable... itemHandler) {
    this.itemHandler = itemHandler;
    this.baseIndex = new int[itemHandler.length];
    int index = 0;

    for (int i = 0; i < itemHandler.length; i++) {
      index += itemHandler[i].getSlots();
      this.baseIndex[i] = index;
    }
    this.slotCount = index;
  }

  private int getIndexForSlot(int slot) {

    if (slot < 0) {
      return -1;
    }

    for (int i = 0; i < this.baseIndex.length; i++) {

      if (slot - this.baseIndex[i] < 0) {
        return i;
      }
    }
    return -1;
  }

  private IItemHandlerModifiable getHandlerFromIndex(int index) {
    return index < 0 || index >= this.itemHandler.length ? null : this.itemHandler[index];
  }

  private int getSlotFromIndex(int slot, int index) {
    return index <= 0 || index >= this.baseIndex.length ? slot : slot - this.baseIndex[index - 1];
  }

  @Override
  public void setStackInSlot(int slot, @Nonnull ItemStack stack) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);

    if (handler != null) {
      handler.setStackInSlot(this.getSlotFromIndex(slot, index), stack);
    }
  }

  @Override
  public int getSlots() {
    return this.slotCount;
  }

  @Nonnull
  @Override
  public ItemStack getStackInSlot(int slot) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    return handler == null ? ItemStack.EMPTY
                           : handler.getStackInSlot(this.getSlotFromIndex(slot, index));
  }

  @Nonnull
  @Override
  public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    return handler == null ? stack
                           : handler.insertItem(this.getSlotFromIndex(slot, index), stack,
                                                simulate);
  }

  @Nonnull
  @Override
  public ItemStack extractItem(int slot, int amount, boolean simulate) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    return handler == null ? ItemStack.EMPTY
                           : handler.extractItem(this.getSlotFromIndex(slot, index), amount,
                                                 simulate);
  }

  @Override
  public int getSlotLimit(int slot) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    return handler == null ? 0 : handler.getSlotLimit(this.getSlotFromIndex(slot, index));
  }

  @Override
  public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    return handler != null && handler.isItemValid(this.getSlotFromIndex(slot, index), stack);
  }
}
