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

package top.theillusivec4.curios.api.type.inventory;

import javax.annotation.Nonnull;
import net.minecraft.world.item.ItemStack;

/**
 * A slot-based view of item stacks, such as the equipped curios of an entity.
 *
 * <p>Fabric port: same contract as {@code net.neoforged.neoforge.items.IItemHandler}, the type
 * the original Curios API exposed. Code written for the original keeps working once the import
 * points to this interface.
 */
public interface IItemHandler {

  /**
   * @return the number of slots
   */
  int getSlots();

  /**
   * Returns the stack in a slot. The result must not be modified.
   *
   * @param slot the slot index
   * @return the stack in the slot, {@link ItemStack#EMPTY} if empty
   */
  @Nonnull
  ItemStack getStackInSlot(int slot);

  /**
   * Inserts a stack into a slot and returns the remainder.
   *
   * @param slot     the slot index
   * @param stack    the stack to insert, not modified
   * @param simulate true to only simulate the insertion
   * @return the part of the stack that was not inserted
   */
  @Nonnull
  ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate);

  /**
   * Extracts items from a slot.
   *
   * @param slot     the slot index
   * @param amount   the maximum amount to extract
   * @param simulate true to only simulate the extraction
   * @return the extracted stack, {@link ItemStack#EMPTY} if nothing was extracted
   */
  @Nonnull
  ItemStack extractItem(int slot, int amount, boolean simulate);

  /**
   * @param slot the slot index
   * @return the maximum stack size allowed in the slot
   */
  int getSlotLimit(int slot);

  /**
   * @param slot  the slot index
   * @param stack the stack to test
   * @return true if the stack is allowed in the slot
   */
  boolean isItemValid(int slot, @Nonnull ItemStack stack);
}
