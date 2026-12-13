/*
 * Modified for the Fabric port by uParis, 2026 (see PORTING.md)
 */

package top.theillusivec4.curios.api.extensions;

import javax.annotation.Nonnull;
import net.fabricmc.fabric.api.event.Event;
import top.theillusivec4.curios.api.event.CuriosEventListener;
import top.theillusivec4.curios.api.event.CuriosEvents;
import top.theillusivec4.curios.api.internal.CuriosServices;

/**
 * Allows registration of new behavior to various game objects used by Curios.
 *
 * <p>Fabric port: fired once on {@link #EVENT}, after every {@code main} entrypoint ran (from the
 * Curios {@code client} or {@code server} entrypoint), which matches the NeoForge
 * {@code FMLCommonSetupEvent} timing of the original. Register the listener in your
 * {@code ModInitializer}.
 */
public class RegisterCuriosExtensionsEvent {

  /**
   * Fabric port: the event to register listeners on (the mod event bus in the original).
   */
  public static final Event<CuriosEventListener<RegisterCuriosExtensionsEvent>> EVENT =
      CuriosEvents.create();

  /**
   * Registers an {@link ICurioSlotExtension} instance to a list of slot identifiers.
   *
   * <p>A slot identifier cannot be associated with more than one slot extension instance.
   * Attempting to register duplicates will throw an error.
   *
   * @param extension The slot extension instance
   * @param slotIds The list of slot identifiers to be associated with the specified slot extension
   */
  public void registerSlotExtension(@Nonnull ICurioSlotExtension extension, String... slotIds) {
    CuriosServices.EXTENSIONS.registerSlotExtension(extension, slotIds);
  }

  /**
   * Checks if the slot identifier already has a registered slot extension.
   *
   * @param slotId The slot identifier
   * @return True if the slot identifier has a registered slot extension, otherwise false
   */
  public boolean isSlotExtensionRegistered(String slotId) {
    return CuriosServices.EXTENSIONS.getSlotExtension(slotId) != null;
  }
}
