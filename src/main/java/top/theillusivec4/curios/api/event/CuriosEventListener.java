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

/**
 * Listener of a Curios event, registered on the {@code EVENT} field of the event class.
 *
 * <p>Fabric port: replaces the NeoForge event bus subscription ({@code @SubscribeEvent}).
 * Example: {@code CurioCanEquipEvent.EVENT.register(event -> event.setEquipResult(false));}
 *
 * @param <E> the event type
 */
@FunctionalInterface
public interface CuriosEventListener<E> {

  /**
   * Called when the event is fired.
   *
   * @param event the event instance, mutable when the event exposes setters
   */
  void onEvent(E event);
}
