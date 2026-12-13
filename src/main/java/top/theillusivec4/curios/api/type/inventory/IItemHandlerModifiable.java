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
 * An {@link IItemHandler} whose slots can be set directly.
 *
 * <p>Fabric port: same contract as {@code net.neoforged.neoforge.items.IItemHandlerModifiable}.
 */
public interface IItemHandlerModifiable extends IItemHandler {

  /**
   * Overrides the stack in a slot, without any validity check.
   *
   * @param slot  the slot index
   * @param stack the new stack
   */
  void setStackInSlot(int slot, @Nonnull ItemStack stack);
}
