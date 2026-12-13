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
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.type.inventory.IItemHandler;
import top.theillusivec4.curios.api.type.inventory.IItemHandlerModifiable;

/**
 * Fabric port: a menu slot backed by an {@link IItemHandler}, with the behavior of the NeoForge
 * {@code SlotItemHandler} the original {@link CurioSlot} extends.
 */
public class SlotItemHandler extends Slot {

  private static final Container EMPTY_INVENTORY = new SimpleContainer(0);
  private final IItemHandler itemHandler;
  private final int slotIndex;

  public SlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
    super(EMPTY_INVENTORY, index, xPosition, yPosition);
    this.itemHandler = itemHandler;
    this.slotIndex = index;
  }

  @Override
  public boolean mayPlace(@Nonnull ItemStack stack) {

    if (stack.isEmpty()) {
      return false;
    }
    return this.itemHandler.isItemValid(this.slotIndex, stack);
  }

  @Nonnull
  @Override
  public ItemStack getItem() {
    return this.getItemHandler().getStackInSlot(this.slotIndex);
  }

  @Override
  public void set(@Nonnull ItemStack stack) {
    ((IItemHandlerModifiable) this.getItemHandler()).setStackInSlot(this.slotIndex, stack);
    this.setChanged();
  }

  @Override
  public void onQuickCraft(@Nonnull ItemStack oldStackIn, @Nonnull ItemStack newStackIn) {
  }

  @Override
  public int getMaxStackSize() {
    return this.itemHandler.getSlotLimit(this.slotIndex);
  }

  @Override
  public int getMaxStackSize(@Nonnull ItemStack stack) {
    ItemStack maxAdd = stack.copyWithCount(stack.getMaxStackSize());
    IItemHandler handler = this.getItemHandler();
    ItemStack currentStack = handler.getStackInSlot(this.slotIndex);

    if (handler instanceof IItemHandlerModifiable handlerModifiable) {
      handlerModifiable.setStackInSlot(this.slotIndex, ItemStack.EMPTY);
      ItemStack remainder = handlerModifiable.insertItem(this.slotIndex, maxAdd, true);
      handlerModifiable.setStackInSlot(this.slotIndex, currentStack);
      return maxAdd.getMaxStackSize() - remainder.getCount();
    } else {
      ItemStack remainder = handler.insertItem(this.slotIndex, maxAdd, true);
      int current = currentStack.getCount();
      int added = maxAdd.getMaxStackSize() - remainder.getCount();
      return current + added;
    }
  }

  @Override
  public boolean mayPickup(@Nonnull Player playerIn) {
    return !this.getItemHandler().extractItem(this.slotIndex, 1, true).isEmpty();
  }

  @Nonnull
  @Override
  public ItemStack remove(int amount) {
    return this.getItemHandler().extractItem(this.slotIndex, amount, false);
  }

  /**
   * @return the index of this slot in its item handler (NeoForge {@code Slot#getSlotIndex()})
   */
  public int getSlotIndex() {
    return this.slotIndex;
  }

  public IItemHandler getItemHandler() {
    return this.itemHandler;
  }
}
