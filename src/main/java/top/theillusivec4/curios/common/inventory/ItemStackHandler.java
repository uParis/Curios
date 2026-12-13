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
import net.minecraft.core.NonNullList;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import top.theillusivec4.curios.api.common.ValueIOSerializable;
import top.theillusivec4.curios.api.type.inventory.IItemHandlerModifiable;

/**
 * Fabric port: a list of item stacks behind the {@link IItemHandlerModifiable} contract, with the
 * same behavior and save format as the NeoForge {@code ItemStackHandler} the original Curios
 * stack handlers extend ("Items" list of slotted stacks plus "Size").
 */
public class ItemStackHandler implements IItemHandlerModifiable, ValueIOSerializable {

  protected NonNullList<ItemStack> stacks;

  public ItemStackHandler() {
    this(1);
  }

  public ItemStackHandler(int size) {
    this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
  }

  public ItemStackHandler(NonNullList<ItemStack> stacks) {
    this.stacks = stacks;
  }

  public void setSize(int size) {
    this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
  }

  @Override
  public void setStackInSlot(int slot, @Nonnull ItemStack stack) {
    this.validateSlotIndex(slot);
    this.stacks.set(slot, stack);
    this.onContentsChanged(slot);
  }

  @Override
  public int getSlots() {
    return this.stacks.size();
  }

  @Nonnull
  @Override
  public ItemStack getStackInSlot(int slot) {
    this.validateSlotIndex(slot);
    return this.stacks.get(slot);
  }

  @Nonnull
  @Override
  public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {

    if (stack.isEmpty()) {
      return ItemStack.EMPTY;
    }

    if (!this.isItemValid(slot, stack)) {
      return stack;
    }
    this.validateSlotIndex(slot);
    ItemStack existing = this.stacks.get(slot);
    int limit = this.getStackLimit(slot, stack);

    if (!existing.isEmpty()) {

      if (!ItemStack.isSameItemSameComponents(stack, existing)) {
        return stack;
      }
      limit -= existing.getCount();
    }

    if (limit <= 0) {
      return stack;
    }
    boolean reachedLimit = stack.getCount() > limit;

    if (!simulate) {

      if (existing.isEmpty()) {
        this.stacks.set(slot, reachedLimit ? stack.copyWithCount(limit) : stack);
      } else {
        existing.grow(reachedLimit ? limit : stack.getCount());
      }
      this.onContentsChanged(slot);
    }
    return reachedLimit ? stack.copyWithCount(stack.getCount() - limit) : ItemStack.EMPTY;
  }

  @Nonnull
  @Override
  public ItemStack extractItem(int slot, int amount, boolean simulate) {

    if (amount == 0) {
      return ItemStack.EMPTY;
    }
    this.validateSlotIndex(slot);
    ItemStack existing = this.stacks.get(slot);

    if (existing.isEmpty()) {
      return ItemStack.EMPTY;
    }
    int toExtract = Math.min(amount, existing.getMaxStackSize());

    if (existing.getCount() <= toExtract) {

      if (!simulate) {
        this.stacks.set(slot, ItemStack.EMPTY);
        this.onContentsChanged(slot);
        return existing;
      } else {
        return existing.copy();
      }
    } else {

      if (!simulate) {
        this.stacks.set(slot, existing.copyWithCount(existing.getCount() - toExtract));
        this.onContentsChanged(slot);
      }
      return existing.copyWithCount(toExtract);
    }
  }

  @Override
  public int getSlotLimit(int slot) {
    return Item.ABSOLUTE_MAX_STACK_SIZE;
  }

  protected int getStackLimit(int slot, @Nonnull ItemStack stack) {
    return Math.min(this.getSlotLimit(slot), stack.getMaxStackSize());
  }

  @Override
  public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
    return true;
  }

  @Override
  public void serialize(@Nonnull ValueOutput output) {
    ValueOutput.TypedOutputList<ItemStackWithSlot> list =
        output.list("Items", ItemStackWithSlot.CODEC);

    for (int i = 0; i < this.stacks.size(); i++) {
      ItemStack stack = this.stacks.get(i);

      if (!stack.isEmpty()) {
        list.add(new ItemStackWithSlot(i, stack));
      }
    }
    output.putInt("Size", this.stacks.size());
  }

  @Override
  public void deserialize(@Nonnull ValueInput input) {
    this.setSize(input.getIntOr("Size", this.stacks.size()));

    for (ItemStackWithSlot slot : input.listOrEmpty("Items", ItemStackWithSlot.CODEC)) {

      if (slot.isValidInContainer(this.stacks.size())) {
        this.stacks.set(slot.slot(), slot.stack());
      }
    }
    this.onLoad();
  }

  protected void validateSlotIndex(int slot) {

    if (slot < 0 || slot >= this.stacks.size()) {
      throw new RuntimeException(
          "Slot " + slot + " not in valid range - [0," + this.stacks.size() + ")");
    }
  }

  protected void onLoad() {
  }

  protected void onContentsChanged(int slot) {
  }
}
