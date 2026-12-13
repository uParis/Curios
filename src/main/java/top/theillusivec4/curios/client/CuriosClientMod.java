/*
 * Modified for the Fabric port by uParis, 2026 (see PORTING.md)
 */

package top.theillusivec4.curios.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.CuriosCommonMod;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;
import top.theillusivec4.curios.client.screen.CuriosScreen;
import top.theillusivec4.curios.client.screen.CuriosScreenEvents;
import top.theillusivec4.curios.common.network.client.CuriosClientPayloadHandler;
import top.theillusivec4.curios.config.CuriosConfigFiles;
import top.theillusivec4.curios.impl.CuriosRegistry;

/**
 * Fabric port: the client initializer ({@code client} entrypoint), in place of the NeoForge
 * client {@code @Mod} class and its mod bus listeners.
 */
public class CuriosClientMod implements ClientModInitializer {

  // Fabric port: Fabric render state data keys (NeoForge ContextKey render data).
  public static final RenderStateDataKey<List<SlotResult>> CUSTOM_RENDER =
      RenderStateDataKey.create(() -> "curios:custom_render");
  public static final RenderStateDataKey<List<SlotResult>> ARMOR_RENDER =
      RenderStateDataKey.create(() -> "curios:armor_render");
  public static final RenderStateDataKey<List<SlotResult>> HANDHELD_RENDER =
      RenderStateDataKey.create(() -> "curios:handheld_render");

  @Override
  public void onInitializeClient() {
    CuriosConfigFiles.loadClient();
    KeyMappingHelper.registerKeyMapping(CuriosKeyMappings.OPEN_CURIOS_INVENTORY);
    CuriosClientPayloadHandler.register();
    MenuScreens.register(CuriosRegistry.CURIO_MENU.get(), CuriosScreen::new);
    CuriosClientEvents.register();
    CuriosScreenEvents.register();
    // NeoForge EntityRenderersEvent.AddLayers: every living entity renderer, players included.
    // The curio renderers are then built by MixinEntityRenderDispatcher.
    LivingEntityRenderLayerRegistrationCallback.EVENT.register(
        (entityType, entityRenderer, registrationHelper, context) -> addLayer(entityRenderer,
                                                                              registrationHelper,
                                                                              context));
    CuriosCommonMod.registerExtensions();
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static void addLayer(
      net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?, ?> entityRenderer,
      LivingEntityRenderLayerRegistrationCallback.RegistrationHelper registrationHelper,
      net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
    net.minecraft.client.renderer.entity.LivingEntityRenderer livingRenderer = entityRenderer;
    registrationHelper.register(new CuriosLayer<>(livingRenderer, context));
  }

  /**
   * Fills the Curios render data of a living entity render state (a NeoForge render state
   * modifier in the original). Called by MixinLivingEntityRenderer.
   *
   * @param entity      the rendered entity
   * @param renderState its render state
   */
  public static void extractRenderState(LivingEntity entity,
                                        LivingEntityRenderState renderState) {
    List<SlotResult> customSlots = new ArrayList<>();
    CuriosApi.getCuriosInventory(entity)
        .ifPresent(handler -> handler.getCurios().forEach((id, stacksHandler) -> {
          IDynamicStackHandler stackHandler = stacksHandler.getStacks();
          IDynamicStackHandler cosmeticStacksHandler = stacksHandler.getCosmeticStacks();

          for (int i = 0; i < stackHandler.getSlots(); i++) {
            ItemStack stack = cosmeticStacksHandler.getStackInSlot(i);
            boolean cosmetic = true;
            NonNullList<Boolean> renderStates = stacksHandler.getRenders();
            boolean renderable = renderStates.size() > i && renderStates.get(i);

            if (stack.isEmpty() && renderable) {
              stack = stackHandler.getStackInSlot(i);
              cosmetic = false;
            }

            if (!stack.isEmpty()) {
              SlotContext
                  slotContext = new SlotContext(id, entity, i, cosmetic, renderable);
              customSlots.add(new SlotResult(slotContext, stack));
            }
          }
        }));
    renderState.setData(CUSTOM_RENDER, customSlots);
  }
}
