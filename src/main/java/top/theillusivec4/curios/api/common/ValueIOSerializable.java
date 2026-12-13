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

package top.theillusivec4.curios.api.common;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * An object saved to and loaded from the value input/output system of Minecraft.
 *
 * <p>Fabric port: same contract as {@code net.neoforged.neoforge.common.util.ValueIOSerializable},
 * which the Curios interfaces extended in the original.
 */
public interface ValueIOSerializable {

  /**
   * Writes this object to the given output.
   *
   * @param output the value output
   */
  void serialize(ValueOutput output);

  /**
   * Reads this object from the given input.
   *
   * @param input the value input
   */
  void deserialize(ValueInput input);
}
