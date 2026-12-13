/*
 * Copyright (c) 2018-2024 C4
 * Modified for the Fabric port by uParis, 2026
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

import net.fabricmc.fabric.api.event.Event;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

/**
 * This event is fired when the slot size is dynamically changed during gameplay through slot
 * modifiers.
 *
 * <p>This event is fired on both the client and the server.
 *
 * <br>{@link #types} contains the affected {@link top.theillusivec4.curios.api.type.ISlotType}.
 *
 * <p>This event is fired on {@link #EVENT}.
 **/
public class SlotModifiersUpdatedEvent extends CuriosLivingEvent {
  /**
   * Fabric port: the event to register listeners on (the NeoForge event bus in the original).
   */
  public static final Event<CuriosEventListener<SlotModifiersUpdatedEvent>> EVENT = CuriosEvents.create();


  private final Set<String> types;

  public SlotModifiersUpdatedEvent(LivingEntity livingEntity, Set<String> types) {
    super(livingEntity);
    this.types = types;
  }

  public Set<String> getTypes() {
    return ImmutableSet.copyOf(this.types);
  }
}
