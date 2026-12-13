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

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.resources.Identifier;
import top.theillusivec4.curios.api.CuriosResources;

/**
 * Fabric port: creates and fires the Curios events, which were NeoForge bus events in the
 * original mod.
 *
 * <p>Each event class exposes a static {@code EVENT} field. Listeners run in registration
 * order inside a phase; the phases mirror the NeoForge event priorities and run in this order:
 * {@link #HIGHEST}, {@link #HIGH}, {@link Event#DEFAULT_PHASE} (NORMAL), {@link #LOW},
 * {@link #LOWEST}. Example: {@code CurioDropsEvent.EVENT.register(CuriosEvents.LOWEST, l)}.
 */
public final class CuriosEvents {

  public static final Identifier HIGHEST = CuriosResources.resource("highest");
  public static final Identifier HIGH = CuriosResources.resource("high");
  public static final Identifier LOW = CuriosResources.resource("low");
  public static final Identifier LOWEST = CuriosResources.resource("lowest");

  private CuriosEvents() {
  }

  /**
   * Creates an event whose listeners all receive the event.
   *
   * @param <E> the event type
   * @return a new Fabric event
   */
  @SuppressWarnings("unchecked")
  public static <E> Event<CuriosEventListener<E>> create() {
    return EventFactory.createWithPhases(
        (Class<CuriosEventListener<E>>) (Class<?>) CuriosEventListener.class,
        listeners -> event -> {
          for (CuriosEventListener<E> listener : listeners) {
            listener.onEvent(event);
          }
        }, HIGHEST, HIGH, Event.DEFAULT_PHASE, LOW, LOWEST);
  }

  /**
   * Creates a cancellable event: once a listener cancels it, the following listeners are skipped,
   * like NeoForge listeners that do not receive canceled events.
   *
   * @param <E> the event type
   * @return a new Fabric event
   */
  @SuppressWarnings("unchecked")
  public static <E extends Cancellable> Event<CuriosEventListener<E>> createCancellable() {
    return EventFactory.createWithPhases(
        (Class<CuriosEventListener<E>>) (Class<?>) CuriosEventListener.class,
        listeners -> event -> {
          for (CuriosEventListener<E> listener : listeners) {
            if (event.isCanceled()) {
              return;
            }
            listener.onEvent(event);
          }
        }, HIGHEST, HIGH, Event.DEFAULT_PHASE, LOW, LOWEST);
  }

  /**
   * Fires an event and returns it, like {@code NeoForge.EVENT_BUS.post(event)}.
   *
   * @param event    the Fabric event
   * @param instance the event instance
   * @param <E>      the event type
   * @return the same event instance, after every listener ran
   */
  public static <E> E post(Event<CuriosEventListener<E>> event, E instance) {
    event.invoker().onEvent(instance);
    return instance;
  }

  /**
   * An event that listeners can cancel.
   */
  public interface Cancellable {

    boolean isCanceled();

    void setCanceled(boolean canceled);
  }
}
