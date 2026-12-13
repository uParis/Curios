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
import javax.annotation.Nonnull;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import top.theillusivec4.curios.api.SlotContext;

/**
 * {@link CurioChangeEvent} is fired when the curio item of a LivingEntity changes.
 *
 * <p>This event is fired whenever changes in curios are detected in
 * the entity tick (Fabric port: the NeoForge EntityTickEvent in the original).
 *
 * <p>This also includes entities joining the level, as well as being cloned.
 *
 * <p>This event is fired on server-side only.
 *
 * <br>{@link #slotContext} contains the {@link SlotContext} for the affected slot.
 * <br>{@link #from} contains the {@link ItemStack} that was equipped previously.
 * <br>{@link #to} contains the {@link ItemStack} that is equipped now.
 *
 * <p>This event is fired on {@link #EVENT}.
 **/
public abstract class CurioChangeEvent extends CuriosLivingEvent {
  /**
   * Fabric port: the event to register listeners on (the NeoForge event bus in the original).
   * It receives both {@link Item} and {@link State} changes, after the listeners of
   * {@link Item#EVENT} and {@link State#EVENT}.
   */
  public static final Event<CuriosEventListener<CurioChangeEvent>> EVENT = CuriosEvents.create();

  /**
   * Fabric port: fires the event on its subtype event, then on {@link #EVENT}.
   *
   * @param event the change event
   * @return the same event
   */
  public static CurioChangeEvent post(CurioChangeEvent event) {
    if (event instanceof Item item) {
      Item.EVENT.invoker().onEvent(item);
    } else if (event instanceof State state) {
      State.EVENT.invoker().onEvent(state);
    }
    EVENT.invoker().onEvent(event);
    return event;
  }


  private final SlotContext slotContext;
  private final ItemStack from;
  private final ItemStack to;

  /**
   * A constructor that takes a LivingEntity, SlotContext, and the previous/current ItemStacks.
   *
   * @param livingEntity  The {@link LivingEntity} equipping the ItemStacks.
   * @param slotContext   The {@link SlotContext} of the slot that has its contents changed.
   * @param from          The previous {@link ItemStack}.
   * @param to            The current/new {@link ItemStack}.
   */
  @ApiStatus.Internal
  public CurioChangeEvent(LivingEntity livingEntity, @Nonnull SlotContext slotContext,
                          @Nonnull ItemStack from, @Nonnull ItemStack to) {
    super(livingEntity);
    this.slotContext = slotContext;
    this.from = from;
    this.to = to;
  }

  /**
   * A constructor that takes a LivingEntity, a slot's identifier and index, and the
   * previous/current ItemStacks.
   *
   * @param living  The {@link LivingEntity} equipping the ItemStacks.
   * @param type    The String identifier of the slot that has its contents changed.
   * @param index   The index of the slot that has its contents changed.
   * @param from    The previous {@link ItemStack}.
   * @param to      The current/new {@link ItemStack}.
   * @see #CurioChangeEvent(LivingEntity, SlotContext, ItemStack, ItemStack)
   * @deprecated Since 12.0.0, use
   *        {@link #CurioChangeEvent(LivingEntity, SlotContext, ItemStack, ItemStack)} instead to
   *        access more slot information through the SlotContext parameter.
   */
  @Deprecated(forRemoval = true, since = "12.0.0")
  public CurioChangeEvent(LivingEntity living, String type, int index, @Nonnull ItemStack from,
                          @Nonnull ItemStack to) {
    super(living);
    this.from = from;
    this.to = to;
    this.slotContext = new SlotContext(type, living, index, false, true);
  }

  public SlotContext getSlotContext() {
    return this.slotContext;
  }

  /**
   * Gets the identifier for the slot's type.
   *
   * @see #getSlotContext()
   * @deprecated Since 12.0.0, use {@link #getSlotContext()} for accessing all slot information.
   */
  @Deprecated(forRemoval = true, since = "12.0.0")
  public String getIdentifier() {
    return this.slotContext.identifier();
  }

  /**
   * Gets the index for the slot.
   *
   * @see #getSlotContext()
   * @deprecated Since 12.0.0, use {@link #getSlotContext()} for accessing all slot information.
   */
  @Deprecated(forRemoval = true, since = "12.0.0")
  public int getSlotIndex() {
    return this.slotContext.index();
  }

  @Nonnull
  public ItemStack getFrom() {
    return this.from;
  }

  @Nonnull
  public ItemStack getTo() {
    return this.to;
  }

  /**
   * {@link CurioChangeEvent.Item} is fired when the curio change is due to a difference in items
   * between the previous state and the current state, as returned by
   * {@link ItemStack#isSameItem(ItemStack, ItemStack)}.
   */
  public static class Item extends CurioChangeEvent {

    /**
     * Fabric port: fired for item changes only, before {@link CurioChangeEvent#EVENT}.
     */
    public static final Event<CuriosEventListener<CurioChangeEvent.Item>> EVENT =
        CuriosEvents.create();

    /**
     * A constructor that takes a LivingEntity, SlotContext, and the previous/current ItemStacks.
     *
     * @param livingEntity  The {@link LivingEntity} equipping the ItemStacks.
     * @param slotContext   The {@link SlotContext} of the slot that has its items changed.
     * @param from          The previous {@link ItemStack}.
     * @param to            The current/new {@link ItemStack}.
     */
    public Item(LivingEntity livingEntity, @Nonnull SlotContext slotContext,
                @Nonnull ItemStack from, @Nonnull ItemStack to) {
      super(livingEntity, slotContext, from, to);
    }

    /**
     * A constructor that takes a LivingEntity, a slot's identifier and index, and the
     * previous/current ItemStacks.
     *
     * @param living  The {@link LivingEntity} equipping the ItemStacks.
     * @param type    The String identifier of the slot that has its items changed.
     * @param index   The index of the slot that has its items changed.
     * @param from    The previous {@link ItemStack}.
     * @param to      The current/new {@link ItemStack}.
     * @see CurioChangeEvent.Item#Item(LivingEntity, SlotContext, ItemStack, ItemStack)
     * @deprecated Since 12.0.0, use {@link #Item(LivingEntity, SlotContext, ItemStack, ItemStack)}
     *      instead to access more slot information through the SlotContext parameter.
     */
    @Deprecated(forRemoval = true, since = "12.0.0")
    public Item(LivingEntity living, String type, int index, @Nonnull ItemStack from,
                @Nonnull ItemStack to) {
      super(living, type, index, from, to);
    }
  }

  /**
   * {@link CurioChangeEvent.State} is fired when the curio change is due to a difference in count
   * or components but not items, as returned by {@link ItemStack#matches(ItemStack, ItemStack)}.
   */
  public static class State extends CurioChangeEvent {

    /**
     * Fabric port: fired for state changes only, before {@link CurioChangeEvent#EVENT}.
     */
    public static final Event<CuriosEventListener<CurioChangeEvent.State>> EVENT =
        CuriosEvents.create();

    /**
     * A constructor that takes a LivingEntity, SlotContext, and the previous/current ItemStacks.
     *
     * @param livingEntity  The {@link LivingEntity} equipping the ItemStacks.
     * @param slotContext   The {@link SlotContext} of the slot that has its items changed.
     * @param from          The previous {@link ItemStack}.
     * @param to            The current/new {@link ItemStack}.
     *
     */
    public State(LivingEntity livingEntity, @Nonnull SlotContext slotContext,
                 @Nonnull ItemStack from, @Nonnull ItemStack to) {
      super(livingEntity, slotContext, from, to);
    }

    /**
     * A constructor that takes a LivingEntity, a slot's identifier and index, and the
     * previous/current ItemStacks.
     *
     * @param living  The {@link LivingEntity} equipping the ItemStacks.
     * @param type    The String identifier of the slot that has its stack changed.
     * @param index   The index of the slot that has its stack changed.
     * @param from    The previous {@link ItemStack}.
     * @param to      The current/new {@link ItemStack}.
     * @see CurioChangeEvent.State#State(LivingEntity, SlotContext, ItemStack, ItemStack)
     * @deprecated Since 12.0.0, use {@link #State(LivingEntity, SlotContext, ItemStack, ItemStack)}
     *      instead to access more slot information through the SlotContext parameter.
     */
    @Deprecated(forRemoval = true, since = "12.0.0")
    public State(LivingEntity living, String type, int index, @Nonnull ItemStack from,
                 @Nonnull ItemStack to) {
      super(living, type, index, from, to);
    }
  }
}
