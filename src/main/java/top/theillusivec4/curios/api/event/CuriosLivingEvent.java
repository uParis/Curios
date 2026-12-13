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

package top.theillusivec4.curios.api.event;

import net.minecraft.world.entity.LivingEntity;

/**
 * Base class of the Curios events about a living entity.
 *
 * <p>Fabric port: replaces {@code net.neoforged.neoforge.event.entity.living.LivingEvent} and
 * keeps its {@link #getEntity()} accessor.
 */
public abstract class CuriosLivingEvent {

  private final LivingEntity livingEntity;

  protected CuriosLivingEvent(LivingEntity livingEntity) {
    this.livingEntity = livingEntity;
  }

  /**
   * @return the living entity this event is about
   */
  public LivingEntity getEntity() {
    return this.livingEntity;
  }
}
