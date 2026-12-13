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

package top.theillusivec4.curiostest.ingame;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.TriState;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import top.theillusivec4.curios.api.event.CuriosEvents;
import top.theillusivec4.curios.api.event.SlotModifiersUpdatedEvent;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.client.screen.CuriosScreen;
import top.theillusivec4.curios.client.screen.button.CosmeticButton;
import top.theillusivec4.curios.client.screen.button.PageButton;
import top.theillusivec4.curios.client.screen.button.RenderButton;
import top.theillusivec4.curios.common.integration.CuriosExclusionAreas;
import top.theillusivec4.curios.common.inventory.CurioSlot;
import top.theillusivec4.curios.common.inventory.container.CuriosMenu;
import top.theillusivec4.curios.config.CuriosConfig;
import top.theillusivec4.curiostest.ingame.mixin.KeyboardInvoker;

/**
 * Scripted in-game checks for the Curios Fabric port, run in a real client. Development only:
 * part of the curiostest mod, never of the Curios jar, and inactive unless the JVM is started
 * with -Dcuriostest.ingame=true (see tools/ingame-test).
 *
 * <p>Modes ({@code -Dcuriostest.mode}): "singleplayer" (integrated server, server-side state is
 * checked on the server thread) and "server" (connects to a dedicated server, client-side checks
 * only, two connections to check persistence).
 */
public class InGameTest implements ClientModInitializer {

  private static final String MODE = System.getProperty("curiostest.mode", "singleplayer");
  private static final boolean SERVER_MODE = MODE.equals("server");
  private static final boolean EXTRA_MODE = MODE.equals("extra");
  private static final AtomicInteger XP_BEFORE = new AtomicInteger();
  private static final Identifier ARMOR_BONUS =
      Identifier.fromNamespaceAndPath("curiostest", "armor_bonus");

  // Third-party style listeners of the Curios events (server side in singleplayer).
  private static final AtomicInteger CHANGE_EVENTS = new AtomicInteger();
  private static final AtomicInteger CAN_EQUIP_EVENTS = new AtomicInteger();
  private static final AtomicInteger SLOT_MODIFIER_EVENTS = new AtomicInteger();
  private static final AtomicInteger PHASE_ORDER_ERRORS = new AtomicInteger();
  private static final AtomicInteger LAST_PHASE = new AtomicInteger();

  private final Deque<Step> steps = new ArrayDeque<>();
  private final Map<String, Integer> slotsBefore = new HashMap<>();
  private PrintWriter out;
  private Path outDir;
  private String worldName;
  private int passed;
  private int failed;
  private boolean worldStarted;

  interface Step {

    boolean tick(Minecraft mc);
  }

  @Override
  public void onInitializeClient() {

    if (!Boolean.getBoolean("curiostest.ingame")) {
      return;
    }
    outDir = Path.of(System.getProperty("curiostest.out", "curiostest-out"));
    worldName = System.getProperty("curiostest.world", "Curios Test");

    try {
      Files.createDirectories(outDir);
      out = new PrintWriter(Files.newBufferedWriter(outDir.resolve("results-" + MODE + ".txt"),
                                                    StandardCharsets.UTF_8), true);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
    if (EXTRA_MODE) {
      // Leather boots as a curio, the way a third-party mod would declare one: the default
      // ICurio#canWalkOnPowderedSnow then applies to them.
      CuriosCapability.ITEM.registerForItems((stack, ctx) -> new ICurio() {
        @Override
        public ItemStack getStack() {
          return stack;
        }
      }, Items.LEATHER_BOOTS);
    }
    CurioChangeEvent.EVENT.register(evt -> CHANGE_EVENTS.incrementAndGet());
    SlotModifiersUpdatedEvent.EVENT.register(evt -> SLOT_MODIFIER_EVENTS.incrementAndGet());
    // A listener in the lowest phase runs after one in the highest phase.
    CurioCanEquipEvent.EVENT.register(CuriosEvents.LOWEST, evt -> {
      CAN_EQUIP_EVENTS.incrementAndGet();

      if (LAST_PHASE.get() != 1) {
        PHASE_ORDER_ERRORS.incrementAndGet();
      }
      LAST_PHASE.set(2);
    });
    CurioCanEquipEvent.EVENT.register(CuriosEvents.HIGHEST, evt -> {
      LAST_PHASE.set(1);

      if (Component.literal("deny").equals(evt.getStack().get(DataComponents.CUSTOM_NAME))) {
        evt.setEquipResult(TriState.FALSE);
      }
    });
    ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
      log("INFO client started, mode " + MODE + ", window " + mc.getWindow().getWidth() + "x"
          + mc.getWindow().getHeight());

      if (Boolean.getBoolean("curiostest.hidden")) {
        GLFW.glfwHideWindow(mc.getWindow().handle());
      }
      mc.options.pauseOnLostFocus = false;
      mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0);
      mc.options.framerateLimit().set(30);
      mc.options.renderDistance().set(2);
      mc.options.simulationDistance().set(5);

      if (SERVER_MODE) {
        buildServerScript();
      } else if (EXTRA_MODE) {
        buildExtraScript();
      } else {
        buildSingleplayerScript();
      }
    });
    ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
  }

  // ------------------------------------------------------------------
  // Singleplayer script
  // ------------------------------------------------------------------

  private void buildSingleplayerScript() {
    waitTitle();
    check("Curios and the test mod are loaded", () ->
        FabricLoader.getInstance().isModLoaded("curios")
            && FabricLoader.getInstance().isModLoaded("curiostest"));
    run(this::openWorld);
    waitInWorld();
    checkSlotTypes();
    serverCheck("server: slot types of the player from the data packs", sp -> {
      Map<String, ICurioStacksHandler> curios = curios(sp);
      return curios.containsKey("ring") && curios.containsKey("slot_from_entities")
             && !curios.containsKey("never_slot") ? null : "slots " + curios.keySet();
    });

    // Slot types without an icon use the generic icon, a sprite of the GUI atlas
    check("slots without an icon use curios:slot/empty_curio_slot, found in the GUI atlas", () -> {
      TextureAtlas gui = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.GUI);
      Identifier expected = Identifier.parse("curios:slot/empty_curio_slot");
      boolean ok = gui.getSprite(Identifier.parse("curios:textures/gui/generic_icon.png"))
                   == gui.missingSprite();

      for (String id : List.of("inline_from_entities", "slot_from_entities", "head")) {
        Identifier icon = CuriosSlotTypes.getSlotType(id, true).getIcon();
        boolean found = gui.getSprite(icon) != gui.missingSprite();
        log("DETAIL " + id + " icon " + icon + (found ? " found" : " missing"));
        ok &= found && (id.equals("head") || icon.equals(expected));
      }
      return ok;
    });

    // Curios screen: key, GUI scales, inventory button
    key(GLFW.GLFW_KEY_G);
    waitUntil("Curios screen opened with the G key", 200,
              mc -> mc.gui.screen() instanceof CuriosScreen);
    screenshot("01_curios_screen_key");

    for (int scale = 1; scale <= 4; scale++) {
      final int s = scale;
      run(mc -> {
        mc.options.guiScale().set(s);
        mc.resizeGui();
      });
      waitTicks(5);
      checkCuriosLayout("gui scale " + s);
      screenshot("02_curios_screen_scale_" + s);
    }
    run(mc -> {
      mc.options.guiScale().set(0);
      mc.resizeGui();
    });
    closeScreen();
    key(GLFW.GLFW_KEY_E);
    waitUntil("inventory opened with the E key", 200,
              mc -> mc.gui.screen() instanceof InventoryScreen);
    waitTicks(5);
    check("Curios button in the inventory screen", () -> curiosButton() != null);
    screenshot("03_inventory_button");
    run(mc -> {
      AbstractWidget button = curiosButton();

      if (button != null) {
        click(mc, mc.gui.screen(), button.getX() + button.getWidth() / 2.0,
              button.getY() + button.getHeight() / 2.0);
      }
    });
    waitUntil("Curios screen opened from the inventory button", 200,
              mc -> mc.gui.screen() instanceof CuriosScreen);
    closeScreen();

    // Equip by use (right click), Fabric UseItemCallback path
    command("item replace entity @s weapon.mainhand with curiostest:amulet");
    waitTicks(10);
    run(mc -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
    waitTicks(20);
    checkEquipped("amulet equipped by right click", "curiostest:amulet", true);
    check("main hand emptied by the right click equip",
          () -> Minecraft.getInstance().player.getMainHandItem().isEmpty());
    serverCheck("server: amulet equipped", sp ->
        equippedIn(sp, "curiostest:amulet") != null ? null : "not equipped");
    command("curios replace necklace 0 @s with curiostest:amulet");
    waitTicks(10);
    checkClientCurio("amulet equipped in necklace 0 by command", "necklace", 0,
                     "curiostest:amulet");

    // Equip by command, attribute and slot modifiers, events
    run(mc -> rememberSlots(mc.player));
    command("curios replace ring 0 @s with curiostest:ring");
    waitTicks(20);
    checkClientCurio("ring equipped in ring 0 by command", "ring", 0, "curiostest:ring");
    serverCheck("server: ring armor modifier applied", sp ->
        hasModifier(sp, ARMOR_BONUS) ? null : "armor " + sp.getAttributeValue(Attributes.ARMOR));
    check("client: ring armor modifier synced",
          () -> hasModifier(Minecraft.getInstance().player, ARMOR_BONUS));
    checkSlotDelta("ring slot modifier (+1 ring)", "ring", 1);
    checkSlotDelta("ring slot modifier (-1 curio)", "curio", -1);
    check("CurioChangeEvent fired", () -> CHANGE_EVENTS.get() > 0);
    check("SlotModifiersUpdatedEvent fired", () -> SLOT_MODIFIER_EVENTS.get() > 0);

    // Equip restrictions and CurioCanEquipEvent
    serverCheck("server: restrictions (sword refused, ring accepted in ring, ring refused in "
                + "head, crown accepted in head)", sp -> {
      ICurioStacksHandler ring = curios(sp).get("ring");
      ICurioStacksHandler head = curios(sp).get("head");
      ItemStack ringStack = stack("curiostest:ring");
      boolean ok = !ring.getStacks().isItemValid(0, new ItemStack(Items.DIAMOND_SWORD))
                   && ring.getStacks().isItemValid(0, ringStack)
                   && !head.getStacks().isItemValid(0, ringStack)
                   && head.getStacks().isItemValid(0, stack("curiostest:crown"));
      return ok ? null : "unexpected validity";
    });
    serverCheck("server: a CurioCanEquipEvent listener can refuse an item", sp -> {
      ItemStack denied = stack("curiostest:ring");
      denied.set(DataComponents.CUSTOM_NAME, Component.literal("deny"));
      return !curios(sp).get("ring").getStacks().isItemValid(0, denied) ? null : "accepted";
    });
    check("CurioCanEquipEvent fired, phases in order (HIGHEST before LOWEST)",
          () -> CAN_EQUIP_EVENTS.get() > 0 && PHASE_ORDER_ERRORS.get() == 0);

    // Tooltips
    check("tooltip lists the slots and the curio modifiers", () -> {
      String text = tooltip(Minecraft.getInstance(), stack("curiostest:ring"));

      if (!text.contains(Component.translatable("curios.modifiers.ring").getString())) {
        log("DETAIL tooltip " + text.replace('\n', '|'));
      }
      return text.contains(Component.translatable("curios.tooltip.slot").getString())
             && text.contains(Component.translatable("curios.modifiers.ring").getString());
    });

    // Unequip through the Curios menu (shift click)
    key(GLFW.GLFW_KEY_G);
    waitUntil("Curios screen opened again", 200, mc -> mc.gui.screen() instanceof CuriosScreen);
    command("curios replace head 0 @s with curiostest:crown");
    waitTicks(20);
    screenshot("04_curios_screen_equipped");
    run(mc -> {
      Slot slot = curioSlot(mc, "ring", 0);

      if (slot == null) {
        fail("ring slot 0 not found in the Curios menu");
        return;
      }
      log("ACTION shift click ring slot (menu slot " + slot.index + ")");
      mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, slot.index, 0,
                                       ContainerInput.QUICK_MOVE, mc.player);
    });
    waitTicks(20);
    checkClientCurio("ring slot empty after shift click", "ring", 0, "minecraft:air");
    serverCheck("server: ring back in the player inventory, modifier removed", sp ->
        sp.getInventory().contains(stack("curiostest:ring")) && !hasModifier(sp, ARMOR_BONUS)
        ? null : "inventory/modifier state wrong");
    closeScreen();

    // Commands and selector
    run(mc -> rememberSlots(mc.player));
    command("curios add charm @s 2");
    waitTicks(10);
    checkSlotDelta("/curios add charm @s 2", "charm", 2);
    command("execute if entity @s[curios={slot:[\"necklace\"],item:{id:\"curiostest:amulet\"}}]"
            + " run curios add charm @s 1");
    command("execute if entity @s[curios={item:{id:\"minecraft:diamond\"}}] run "
            + "curios add charm @s 1");
    waitTicks(10);
    checkSlotDelta("curios selector option: matches the amulet, not a diamond", "charm", 3);
    command("curios remove charm @s 3");

    // Rendering
    command("curios replace hands 0 @s with curiostest:knuckles");
    run(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
    waitTicks(40);
    screenshot("05_render_third_person");
    run(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
    waitTicks(20);
    screenshot("06_render_first_person");

    // Persistence: save and quit, load again
    command("curios replace ring 0 @s with curiostest:ring");
    waitTicks(10);
    run(mc -> {
      log("ACTION save and quit to title");
      mc.disconnectWithSavingScreen();
      mc.gui.setScreen(new TitleScreen());
      worldStarted = false;
    });
    waitTitle();
    run(this::openWorld);
    waitInWorld();
    checkClientCurio("after reload: amulet still in necklace 0", "necklace", 0,
                     "curiostest:amulet");
    checkSlotCount("after reload: ring slots 4 (base 1, ring +1, knuckles +2)", "ring", 4);
    checkSlotCount("after reload: charm slots back to 1", "charm", 1);
    checkClientCurio("after reload: crown still in head 0", "head", 0, "curiostest:crown");
    checkClientCurio("after reload: ring still in ring 0", "ring", 0, "curiostest:ring");
    check("after reload: ring armor modifier active again",
          () -> hasModifier(Minecraft.getInstance().player, ARMOR_BONUS));

    // Death and respawn: the ring is ALWAYS_KEEP, the amulet drops
    run(mc -> {
      IntegratedServer server = mc.getSingleplayerServer();
      server.execute(() -> {
        ServerPlayer sp = server.getPlayerList().getPlayers().getFirst();
        sp.kill(sp.level());
      });
      log("ACTION kill the player");
    });
    waitUntil("death screen", 200, mc -> mc.gui.screen() instanceof DeathScreen);
    serverCheck("server: dead player's necklace emptied, ring kept", sp ->
        curioIs(sp, "necklace", 0, "minecraft:air") == null
        && curioIs(sp, "ring", 0, "curiostest:ring") == null ? null
        : curioIs(sp, "necklace", 0, "minecraft:air") + ", "
          + curioIs(sp, "ring", 0, "curiostest:ring"));
    // Two amulets: the one of the necklace slot and the one pushed out of the curio slot by the
    // ring's slot modifier (in the player inventory).
    serverCheck("server: amulets dropped as item entities (curio drop + inventory drop)", sp -> {
      int count = sp.level().getEntitiesOfClass(ItemEntity.class,
          sp.getBoundingBox().inflate(16), e -> e.getItem().is(item("curiostest:amulet"))).size();
      return count >= 2 ? null : count + " amulet item entities";
    });
    run(mc -> mc.player.respawn());
    waitInWorld();
    checkClientCurio("after respawn: ring kept (drop rule ALWAYS_KEEP)", "ring", 0,
                     "curiostest:ring");
    checkEquipped("after respawn: amulet no longer equipped (dropped)", "curiostest:amulet",
                  false);
    serverCheck("server: respawned player has no amulet equipped", sp ->
        equippedIn(sp, "curiostest:amulet") == null ? null
        : "amulet in " + equippedIn(sp, "curiostest:amulet"));
    serverCheck("server: respawned player keeps the ring and its modifiers", sp ->
        curioIs(sp, "ring", 0, "curiostest:ring") == null && hasModifier(sp, ARMOR_BONUS)
        ? null : "ring " + curioIs(sp, "ring", 0, "curiostest:ring"));

    // /curios reset, then equip again: the modifiers still apply
    command("curios reset @s");
    waitTicks(10);
    command("curios replace ring 0 @s with curiostest:ring");
    waitTicks(20);
    serverCheck("server: after /curios reset, the ring modifiers apply again", sp ->
        hasModifier(sp, ARMOR_BONUS) ? null
        : "armor " + sp.getAttributeValue(Attributes.ARMOR) + ", "
          + curioIs(sp, "ring", 0, "curiostest:ring"));
    finish();
  }

  // ------------------------------------------------------------------
  // Dedicated server script
  // ------------------------------------------------------------------

  private void buildServerScript() {
    String address = System.getProperty("curiostest.server", "localhost:25599");
    waitTitle();
    connect(address);
    waitInWorld();
    checkSlotTypes();
    check("server config synced (maxSlotsPerPage 20 from the server file)",
          () -> CuriosConfig.SERVER.maxSlotsPerPage.get() == 20);
    command("clear @s");
    command("curios reset @s");
    command("give @s curiostest:amulet");
    waitTicks(20);
    run(mc -> {
      int slot = mc.player.getInventory().findSlotMatchingItem(stack("curiostest:amulet"));
      log("ACTION select hotbar slot " + slot);
      mc.player.getInventory().setSelectedSlot(Math.max(slot, 0));
    });
    waitTicks(10);
    run(mc -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
    waitTicks(20);
    checkEquipped("dedicated: amulet equipped by right click", "curiostest:amulet", true);
    command("curios replace necklace 0 @s with curiostest:amulet");
    command("curios replace ring 0 @s with curiostest:ring");
    waitTicks(20);
    checkClientCurio("dedicated: ring equipped by command", "ring", 0, "curiostest:ring");
    waitTicks(20);
    check("dedicated: ring armor modifier synced", () -> {
      LivingEntity player = Minecraft.getInstance().player;

      if (!hasModifier(player, ARMOR_BONUS)) {
        log("DETAIL armor " + player.getAttributeValue(Attributes.ARMOR) + " modifiers "
            + player.getAttribute(Attributes.ARMOR).getModifiers());
      }
      return hasModifier(player, ARMOR_BONUS);
    });
    checkSlotCount("dedicated: ring slot modifier applied (2 ring slots)", "ring", 2);
    key(GLFW.GLFW_KEY_G);
    waitUntil("dedicated: Curios screen opened", 200,
              mc -> mc.gui.screen() instanceof CuriosScreen);
    waitTicks(10);
    checkCuriosLayout("dedicated");
    screenshot("10_dedicated_curios_screen");
    closeScreen();
    run(mc -> {
      log("ACTION disconnect");
      mc.disconnectFromWorld(Component.literal("test"));
      mc.gui.setScreen(new TitleScreen());
    });
    waitTitle();
    waitTicks(40);
    connect(address);
    waitInWorld();
    checkClientCurio("dedicated, after reconnect: amulet still in necklace 0", "necklace", 0,
                     "curiostest:amulet");
    checkSlotCount("dedicated, after reconnect: ring slot modifier kept", "ring", 2);
    checkClientCurio("dedicated, after reconnect: ring still equipped", "ring", 0,
                     "curiostest:ring");
    command("curios clear @s");
    waitTicks(10);
    run(mc -> mc.disconnectFromWorld(Component.literal("test")));
    finish();
  }

  // ------------------------------------------------------------------
  // Extra script: vanilla hooks, GUI buttons, JEI and Legendary Tabs
  // ------------------------------------------------------------------

  private void buildExtraScript() {
    waitTitle();
    check("mods loaded: Curios, test mod, Legendary Tabs, JEI", () -> {
      FabricLoader loader = FabricLoader.getInstance();
      return loader.isModLoaded("curios") && loader.isModLoaded("curiostest")
             && loader.isModLoaded("legendarytabs") && loader.isModLoaded("jei");
    });
    run(this::openWorld);
    waitInWorld();
    installPack("curiostest_extra");
    command("reload");
    waitTicks(80);
    command("clear @s");
    command("curios clear @s");
    waitTicks(10);
    check("test data pack: the ring slot type has cosmetic slots", () -> {
      ICurioStacksHandler ring = curios(Minecraft.getInstance().player).get("ring");
      return ring != null && ring.hasCosmetic();
    });

    // Vanilla behaviours hooked by Curios, without a curio, then with the test ring
    // (its ICurio: piglins neutral, ender mask, fortune 3, looting 3)
    serverCheck("no curio: piglins are not neutral", sp ->
        !PiglinAi.isWearingSafeArmor(sp) ? null : "neutral");
    serverCheck("no curio: an Enderman notices the stare", sp ->
        staredBy(sp) ? null : "not stared at");
    serverCheck("no curio: cannot walk on powder snow", sp ->
        !PowderSnowBlock.canEntityWalkOnPowderSnow(sp) ? null : "can walk");
    serverCheck("no curio: each coal ore drops 1 coal and 0 to 2 XP", sp -> {
      int[][] ores = mineCoal(sp, 30);
      return range(ores, 0, 1, 1) && range(ores, 1, 0, 2) ? null : describe(ores);
    });
    serverCheck("no curio: each cow drops 1 to 3 beef", sp -> {
      int[] cows = killCows(sp, 15);
      return range(cows, 1, 3) ? null : Arrays.toString(cows);
    });
    command("curios replace ring 0 @s with curiostest:ring");
    waitTicks(20);
    serverCheck("ring: piglins are neutral (makesPiglinsNeutral)", sp ->
        PiglinAi.isWearingSafeArmor(sp) ? null : "not neutral");
    serverCheck("ring: an Enderman ignores the stare (isEnderMask)", sp ->
        !staredBy(sp) ? null : "stared at");
    serverCheck("ring: Fortune 3 on coal ore (1 to 4 coal, more than 1 at least once)", sp -> {
      int[][] ores = mineCoal(sp, 30);
      return range(ores, 0, 1, 4) && max(ores, 0) > 1 ? null : describe(ores);
    });
    serverCheck("ring: block XP +3 whenever the ore drops XP (0, 4 or 5 per ore)", sp -> {
      int[][] ores = mineCoal(sp, 30);
      boolean ok = max(ores, 1) >= 4;

      for (int[] ore : ores) {
        ok &= ore[1] == 0 || ore[1] == 4 || ore[1] == 5;
      }
      return ok ? null : describe(ores);
    });
    serverCheck("ring: Looting 3 on cows (1 to 6 beef, more than 3 at least once)", sp -> {
      int[] cows = killCows(sp, 15);
      return range(cows, 1, 6) && Arrays.stream(cows).max().orElse(0) > 3 ? null
             : Arrays.toString(cows);
    });
    command("curios replace hands 0 @s with curiostest:knuckles");
    waitTicks(20);
    serverCheck("ring + knuckles: Looting 13 on cows (more than 6 beef at least once)", sp -> {
      int[] cows = killCows(sp, 15);
      return range(cows, 1, 16) && Arrays.stream(cows).max().orElse(0) > 6 ? null
             : Arrays.toString(cows);
    });
    command("curios replace feet 0 @s with minecraft:leather_boots");
    waitTicks(10);
    serverCheck("leather boots in the feet curio slot: can walk on powder snow", sp ->
        PowderSnowBlock.canEntityWalkOnPowderSnow(sp) ? null : "cannot walk");

    // Mending of a curio by XP orbs
    serverCheck("crown with Mending and 200 damage in head 0, XP orb of 10 spawned", sp -> {
      ItemStack crown = stack("curiostest:crown");
      crown.enchant(sp.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                        .getOrThrow(Enchantments.MENDING), 1);
      crown.setDamageValue(200);
      CuriosApi.getCuriosInventory(sp).ifPresent(inv -> inv.setEquippedCurio("head", 0, crown));
      XP_BEFORE.set(sp.totalExperience);
      sp.level().addFreshEntity(new ExperienceOrb(sp.level(), sp.getX(), sp.getY() + 0.5,
                                                  sp.getZ(), 10));
      return null;
    });
    waitTicks(60);
    serverCheck("the orb mends the curio (10 XP repair 20 damage) and gives no XP", sp -> {
      int damage = curioStack(sp, "head", 0).getDamageValue();
      return damage <= 186 && sp.totalExperience == XP_BEFORE.get() ? null
             : "damage " + damage + ", xp " + XP_BEFORE.get() + " -> " + sp.totalExperience;
    });

    // Render toggle button
    command("curios clear @s");
    command("curios replace head 0 @s with curiostest:crown");
    waitTicks(20);
    run(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
    waitTicks(20);
    screenshot("30_render_on");
    openCuriosScreen();
    run(mc -> clickRenderButton(mc, "head", 0));
    waitUntil("client: render of head 0 turned off by its button", 100,
              mc -> !renderOn(mc.player, "head", 0));
    serverCheck("server: render of head 0 off", sp ->
        !renderOn(sp, "head", 0) ? null : "still on");
    closeScreen();
    waitTicks(20);
    screenshot("31_render_off");
    openCuriosScreen();
    run(mc -> clickRenderButton(mc, "head", 0));
    waitUntil("client: render of head 0 turned on again", 100,
              mc -> renderOn(mc.player, "head", 0));
    closeScreen();
    run(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));

    // Cosmetic button
    command("curios clear @s");
    waitTicks(10);
    openCuriosScreen();
    check("cosmetic button shown", () -> widget(CosmeticButton.class) != null);
    run(mc -> clickWidget(mc, widget(CosmeticButton.class)));
    waitUntil("client: cosmetic view", 100, mc -> mc.gui.screen() instanceof CuriosScreen screen
                                                 && screen.getMenu().isViewingCosmetics);
    serverCheck("server: cosmetic view", sp ->
        sp.containerMenu instanceof CuriosMenu menu && menu.isViewingCosmetics ? null
        : "functional view");
    waitTicks(10);
    // As in the original menu: slot types with cosmetic slots switch to them, the others stay.
    check("the cosmetic view shows the cosmetic ring slot, other slot types unchanged", () -> {
      List<CurioSlot> active = activeCurioSlots();
      log("DETAIL " + active.stream().map(slot -> slot.getIdentifier() + " " + slot.getSlotIndex()
          + (slot.isCosmetic() ? " cosmetic" : "")).toList());
      return active.stream().anyMatch(slot -> slot.getIdentifier().equals("ring"))
             && active.stream().allMatch(
                 slot -> slot.isCosmetic() == slot.getIdentifier().equals("ring"));
    });
    screenshot("32_cosmetic_view");
    serverCheck("ring placed in cosmetic ring slot 0", sp -> {
      curios(sp).get("ring").getCosmeticStacks().setStackInSlot(0, stack("curiostest:ring"));
      return null;
    });
    waitTicks(20);
    check("client: cosmetic ring synced", () -> curios(Minecraft.getInstance().player)
        .get("ring").getCosmeticStacks().getStackInSlot(0).is(item("curiostest:ring")));
    serverCheck("server: a cosmetic ring gives no attribute modifier", sp ->
        !hasModifier(sp, ARMOR_BONUS) ? null : "armor bonus applied");
    run(mc -> clickWidget(mc, widget(CosmeticButton.class)));
    waitUntil("client: back to the functional view", 100,
              mc -> mc.gui.screen() instanceof CuriosScreen screen
                    && !screen.getMenu().isViewingCosmetics);
    closeScreen();
    command("curios clear @s");

    // Pages (maxSlotsPerPage 8 in this instance)
    openCuriosScreen();
    check("several pages with maxSlotsPerPage 8", () -> {
      CuriosMenu menu = ((CuriosScreen) Minecraft.getInstance().gui.screen()).getMenu();
      log("DETAIL " + menu.totalPages + " pages");
      return menu.totalPages > 1;
    });
    List<String> firstPage = new ArrayList<>();
    run(mc -> activeCurioSlots().forEach(
        slot -> firstPage.add(slot.getIdentifier() + " " + slot.getSlotIndex())));
    run(mc -> clickWidget(mc, pageButton(PageButton.Type.NEXT)));
    waitUntil("client: page 2 after the next page button", 100,
              mc -> mc.gui.screen() instanceof CuriosScreen screen
                    && screen.getMenu().currentPage == 1);
    serverCheck("server: page 2", sp ->
        sp.containerMenu instanceof CuriosMenu menu && menu.currentPage == 1 ? null
        : "not on page 2");
    waitTicks(10);
    check("page 2 shows other slots than page 1", () -> {
      List<String> second = new ArrayList<>();
      activeCurioSlots().forEach(
          slot -> second.add(slot.getIdentifier() + " " + slot.getSlotIndex()));
      log("DETAIL page 1 " + firstPage + ", page 2 " + second);
      return !firstPage.isEmpty() && !second.isEmpty()
             && second.stream().noneMatch(firstPage::contains);
    });
    screenshot("33_page_2");
    run(mc -> clickWidget(mc, pageButton(PageButton.Type.PREVIOUS)));
    waitUntil("client: page 1 after the previous page button", 100,
              mc -> mc.gui.screen() instanceof CuriosScreen screen
                    && screen.getMenu().currentPage == 0);
    closeScreen();

    // JEI: the Curios plugin gives JEI the areas of the slot panel
    waitUntil("JEI runtime available", 2400, mc -> jeiRuntime() != null);
    openCuriosScreen();
    waitTicks(20);
    check("JEI excludes the Curios panel areas (CuriosJeiPlugin)", () -> {
      CuriosScreen screen = (CuriosScreen) Minecraft.getInstance().gui.screen();
      List<String> expected = CuriosExclusionAreas.create(screen).stream()
          .map(InGameTest::rect).toList();
      List<String> jei = jeiExclusionAreas(screen);
      log("DETAIL Curios areas " + expected + ", JEI areas " + jei);
      return !expected.isEmpty() && jei.containsAll(expected);
    });
    screenshot("40_jei_curios_screen");
    closeScreen();

    // Legendary Tabs 2.0.1: inventory, Curios screen without and with a data pack tab JSON
    key(GLFW.GLFW_KEY_E);
    waitUntil("inventory opened", 200, mc -> mc.gui.screen() instanceof InventoryScreen);
    waitTicks(10);
    check("Legendary Tabs: tabs on the inventory screen", () -> {
      log("DETAIL inventory tabs " + tabIds());
      return !tabIds().isEmpty();
    });
    screenshot("41_lt_inventory");
    closeScreen();
    openCuriosScreen();
    check("Legendary Tabs without a tab JSON: no tab on the Curios screen (reported issue)",
          () -> {
            log("DETAIL Curios screen tabs " + tabIds());
            return tabIds().isEmpty();
          });
    screenshot("42_lt_curios_without_json");
    closeScreen();
    installPack("lt_curios_screen");
    command("reload");
    waitTicks(80);
    openCuriosScreen();
    check("Legendary Tabs with the data pack JSON: tabs on the Curios screen", () -> {
      log("DETAIL Curios screen tabs " + tabIds());
      return tabIds().contains("inventory");
    });
    screenshot("43_lt_curios_with_json");
    run(mc -> clickWidget(mc, tabButton("inventory")));
    waitUntil("Legendary Tabs inventory tab opens the inventory from the Curios screen", 200,
              mc -> mc.gui.screen() instanceof InventoryScreen);
    closeScreen();
    finish();
  }

  private void openCuriosScreen() {
    key(GLFW.GLFW_KEY_G);
    waitUntil("Curios screen opened", 200, mc -> mc.gui.screen() instanceof CuriosScreen);
    waitTicks(10);
  }

  private void installPack(String name) {
    run(mc -> {
      Path source = Path.of(System.getProperty("curiostest.packs")).resolve(name);
      Path target = mc.getSingleplayerServer().getWorldPath(LevelResource.DATAPACK_DIR)
          .resolve(name);
      log("ACTION install data pack " + name);

      try (Stream<Path> files = Files.walk(source)) {
        for (Path file : files.toList()) {
          Path copy = target.resolve(source.relativize(file).toString());

          if (Files.isDirectory(file)) {
            Files.createDirectories(copy);
          } else {
            Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);
          }
        }
      } catch (IOException e) {
        fail("install data pack " + name + ": " + e);
      }
    });
  }

  /** Breaks coal ores one by one with an iron pickaxe: {coal, XP} per ore. */
  private static int[][] mineCoal(ServerPlayer sp, int count) {
    ServerLevel level = sp.level();
    sp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_PICKAXE));
    BlockPos base = sp.blockPosition().offset(12, 0, -3);
    int[][] result = new int[count][2];

    for (int i = 0; i < count; i++) {
      BlockPos pos = base.offset(i % 6, 0, i / 6);
      level.setBlock(pos, Blocks.COAL_ORE.defaultBlockState(), 3);
      sp.gameMode.destroyBlock(pos);
      AABB box = new AABB(pos).inflate(1.5);

      for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, box)) {

        if (entity.getItem().is(Items.COAL)) {
          result[i][0] += entity.getItem().getCount();
        }
        entity.discard();
      }

      for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, box)) {
        result[i][1] += orb.getValue() * orbCount(orb);
        orb.discard();
      }
    }
    sp.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
    return result;
  }

  /** Kills cows one by one as the player: beef dropped by each. */
  private static int[] killCows(ServerPlayer sp, int count) {
    ServerLevel level = sp.level();
    BlockPos pos = sp.blockPosition().offset(-12, 0, 0);
    int[] beef = new int[count];

    for (int i = 0; i < count; i++) {
      LivingEntity cow = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
      cow.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
      level.addFreshEntity(cow);
      cow.hurtServer(level, sp.damageSources().playerAttack(sp), 1000.0F);
      AABB box = new AABB(pos).inflate(2.5);

      for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, box)) {

        if (entity.getItem().is(Items.BEEF)) {
          beef[i] += entity.getItem().getCount();
        }
        entity.discard();
      }
      level.getEntitiesOfClass(ExperienceOrb.class, box).forEach(ExperienceOrb::discard);
      cow.discard();
    }
    return beef;
  }

  private static int orbCount(ExperienceOrb orb) {
    try {
      Field field = ExperienceOrb.class.getDeclaredField("count");
      field.setAccessible(true);
      return field.getInt(orb);
    } catch (ReflectiveOperationException e) {
      return 1;
    }
  }

  /** EnderMan#isBeingStaredBy for an Enderman 6 blocks in front of the player's eyes. */
  private static boolean staredBy(ServerPlayer sp) {
    sp.setXRot(0.0F);
    // Spawn checks ignored: the test world is peaceful.
    EnderMan enderMan = EntityTypes.ENDERMAN.create(sp.level(),
        new EntitySpawnRequest(EntitySpawnReason.COMMAND, true));
    Vec3 eyes = sp.getEyePosition().add(sp.getViewVector(1.0F).scale(6.0));
    enderMan.snapTo(eyes.x, eyes.y - enderMan.getEyeHeight(), eyes.z, 0, 0);

    try {
      Method method = EnderMan.class.getDeclaredMethod("isBeingStaredBy", Player.class);
      method.setAccessible(true);
      return (boolean) method.invoke(enderMan, sp);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    } finally {
      enderMan.discard();
    }
  }

  private static boolean range(int[][] values, int column, int min, int max) {
    return Arrays.stream(values).allMatch(row -> row[column] >= min && row[column] <= max);
  }

  private static boolean range(int[] values, int min, int max) {
    return Arrays.stream(values).allMatch(value -> value >= min && value <= max);
  }

  private static int max(int[][] values, int column) {
    return Arrays.stream(values).mapToInt(row -> row[column]).max().orElse(0);
  }

  private static String describe(int[][] values) {
    return Arrays.stream(values).map(Arrays::toString).toList().toString();
  }

  private static boolean renderOn(LivingEntity entity, String id, int index) {
    ICurioStacksHandler handler = curios(entity).get(id);
    return handler != null && handler.getRenders().get(index);
  }

  private void clickRenderButton(Minecraft mc, String id, int index) {
    CuriosScreen screen = (CuriosScreen) mc.gui.screen();
    Slot slot = curioSlot(mc, id, index);

    if (slot == null || !slot.isActive()) {
      fail("no visible slot " + id + " " + index);
      return;
    }
    int x = screen.leftPos + slot.x + 12;
    int y = screen.topPos + slot.y - 1;

    for (GuiEventListener child : screen.children()) {

      if (child instanceof RenderButton button && button.getX() == x && button.getY() == y) {
        clickWidget(mc, button);
        return;
      }
    }
    fail("no render button for " + id + " " + index);
  }

  private static void clickWidget(Minecraft mc, AbstractWidget widget) {

    if (widget != null) {
      click(mc, mc.gui.screen(), widget.getX() + widget.getWidth() / 2.0,
            widget.getY() + widget.getHeight() / 2.0);
    }
  }

  private static AbstractWidget widget(Class<? extends AbstractWidget> type) {
    Screen screen = Minecraft.getInstance().gui.screen();

    if (screen != null) {

      for (GuiEventListener child : screen.children()) {

        if (type.isInstance(child)) {
          return (AbstractWidget) child;
        }
      }
    }
    return null;
  }

  private static AbstractWidget pageButton(PageButton.Type type) {
    Screen screen = Minecraft.getInstance().gui.screen();

    for (GuiEventListener child : screen.children()) {

      if (child instanceof PageButton button) {

        try {
          Field field = PageButton.class.getDeclaredField("type");
          field.setAccessible(true);

          if (field.get(button) == type) {
            return button;
          }
        } catch (ReflectiveOperationException e) {
          return null;
        }
      }
    }
    return null;
  }

  private static List<CurioSlot> activeCurioSlots() {
    List<CurioSlot> result = new ArrayList<>();

    if (Minecraft.getInstance().gui.screen() instanceof CuriosScreen screen) {

      for (Slot slot : screen.getMenu().slots) {

        if (slot instanceof CurioSlot curioSlot && slot.isActive()) {
          result.add(curioSlot);
        }
      }
    }
    return result;
  }

  private static Object jeiRuntime() {
    try {
      Optional<?> runtime = (Optional<?>) Class.forName("mezz.jei.common.Internal")
          .getMethod("getOptionalJeiRuntime").invoke(null);
      return runtime.orElse(null);
    } catch (ReflectiveOperationException | RuntimeException e) {
      return null;
    }
  }

  private static List<String> jeiExclusionAreas(Screen screen) {
    try {
      Object runtime = jeiRuntime();
      Object helper = Class.forName("mezz.jei.api.runtime.IJeiRuntime")
          .getMethod("getScreenHelper").invoke(runtime);
      Stream<?> areas = (Stream<?>) Class.forName("mezz.jei.api.runtime.IScreenHelper")
          .getMethod("getGuiExclusionAreas", Screen.class).invoke(helper, screen);
      return areas.map(area -> rect((Rect2i) area)).toList();
    } catch (ReflectiveOperationException e) {
      return List.of("error " + e);
    }
  }

  private static String rect(Rect2i rect) {
    return rect.getX() + "," + rect.getY() + " " + rect.getWidth() + "x" + rect.getHeight();
  }

  /** Ids of the Legendary Tabs tabs on the current screen (read by reflection). */
  private static List<String> tabIds() {
    List<String> ids = new ArrayList<>();
    Screen screen = Minecraft.getInstance().gui.screen();

    if (screen != null) {

      for (GuiEventListener child : screen.children()) {
        String id = tabId(child);

        if (id != null) {
          ids.add(id);
        }
      }
    }
    return ids;
  }

  private static AbstractWidget tabButton(String id) {
    Screen screen = Minecraft.getInstance().gui.screen();

    for (GuiEventListener child : screen.children()) {

      if (id.equals(tabId(child))) {
        return (AbstractWidget) child;
      }
    }
    return null;
  }

  private static String tabId(Object child) {

    if (!child.getClass().getSimpleName().equals("TabButton")) {
      return null;
    }

    try {
      Object tab = child.getClass().getField("tabBase").get(child);
      return String.valueOf(tab.getClass().getMethod("getId").invoke(tab));
    } catch (ReflectiveOperationException e) {
      return "?";
    }
  }

  // ------------------------------------------------------------------
  // Checks
  // ------------------------------------------------------------------

  private void checkSlotTypes() {
    check("client: slot types synced (presets, data pack slots, no never_slot)", () -> {
      Map<String, ICurioStacksHandler> curios = curios(Minecraft.getInstance().player);
      boolean ok = curios.keySet().containsAll(
          List.of("back", "belt", "body", "bracelet", "charm", "curio", "feet", "hands", "head",
                  "necklace", "ring", "inline_from_entities", "slot_from_entities"))
                   && !curios.containsKey("never_slot")
                   && curios.get("slot_from_entities").getSlots() == 3;

      if (!ok) {
        log("DETAIL slots " + curios.keySet());
      }
      return ok;
    });
  }

  private void checkCuriosLayout(String label) {
    run(mc -> {
      Screen screen = mc.gui.screen();

      if (!(screen instanceof CuriosScreen curiosScreen)) {
        fail("layout " + label + ": no Curios screen");
        return;
      }
      int count = 0;
      boolean inside = true;

      for (Slot slot : curiosScreen.getMenu().slots) {

        if (slot instanceof CurioSlot && slot.isActive()) {
          count++;
          int x = curiosScreen.leftPos + slot.x;
          int y = curiosScreen.topPos + slot.y;
          inside &= x >= 0 && y >= 0 && x + 16 <= screen.width && y + 16 <= screen.height;
        }
      }
      String detail = "layout " + label + ": " + count + " curio slots, screen " + screen.width
                      + "x" + screen.height + ", panel at " + curiosScreen.leftPos + ","
                      + curiosScreen.topPos;

      if (count > 0 && inside) {
        pass(detail);
      } else {
        fail(detail);
      }
    });
  }

  private void checkClientCurio(String description, String id, int index, String itemId) {
    check(description, () -> {
      ItemStack stack = curioStack(Minecraft.getInstance().player, id, index);
      String actual = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();

      if (!actual.equals(itemId)) {
        log("DETAIL " + id + " " + index + " holds " + actual);
      }
      return actual.equals(itemId);
    });
  }

  private void checkEquipped(String description, String itemId, boolean expected) {
    check(description, () -> {
      String slot = equippedIn(Minecraft.getInstance().player, itemId);
      log("DETAIL " + itemId + " equipped in " + slot);
      return (slot != null) == expected;
    });
  }

  private void checkSlotCount(String description, String id, int count) {
    check(description, () -> {
      ICurioStacksHandler handler = curios(Minecraft.getInstance().player).get(id);
      int now = handler == null ? -1 : handler.getSlots();

      if (now != count) {
        log("DETAIL " + id + " has " + now + " slots");
      }
      return now == count;
    });
  }

  private static String equippedIn(LivingEntity entity, String itemId) {
    return CuriosApi.getCuriosInventory(entity).flatMap(inv -> inv.findFirstCurio(item(itemId)))
        .map(result -> result.slotContext().identifier() + " " + result.slotContext().index())
        .orElse(null);
  }

  private void checkSlotDelta(String description, String id, int delta) {
    check(description, () -> {
      ICurioStacksHandler handler = curios(Minecraft.getInstance().player).get(id);
      int now = handler == null ? -1 : handler.getSlots();
      int before = this.slotsBefore.getOrDefault(id, -1);

      if (now - before != delta) {
        log("DETAIL " + id + " slots " + before + " -> " + now);
      }
      return now - before == delta;
    });
  }

  private void rememberSlots(Player player) {
    this.slotsBefore.clear();
    curios(player).forEach((id, handler) -> this.slotsBefore.put(id, handler.getSlots()));
  }

  private static Map<String, ICurioStacksHandler> curios(LivingEntity entity) {
    return CuriosApi.getCuriosInventory(entity).map(ICuriosItemHandler::getCurios)
        .orElse(Map.of());
  }

  private static ItemStack curioStack(LivingEntity entity, String id, int index) {
    return CuriosApi.getCuriosInventory(entity).flatMap(inv -> inv.findCurio(id, index))
        .map(SlotResult::stack).orElse(ItemStack.EMPTY);
  }

  private static String curioIs(LivingEntity entity, String id, int index, String itemId) {
    String actual =
        BuiltInRegistries.ITEM.getKey(curioStack(entity, id, index).getItem()).toString();
    return actual.equals(itemId) ? null : id + " " + index + " holds " + actual;
  }

  // Curios applies item modifiers with a "/<slot>/<index>" suffix on their id.
  private static boolean hasModifier(LivingEntity entity, Identifier id) {
    AttributeInstance armor = entity.getAttribute(Attributes.ARMOR);
    return armor != null && armor.getModifiers().stream().anyMatch(
        modifier -> modifier.id().getNamespace().equals(id.getNamespace())
                    && modifier.id().getPath().startsWith(id.getPath() + "/"));
  }

  private static Item item(String id) {
    return BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
  }

  private static ItemStack stack(String id) {
    return new ItemStack(item(id));
  }

  private static String tooltip(Minecraft mc, ItemStack stack) {
    StringBuilder text = new StringBuilder();

    for (Component line : stack.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player,
                                                TooltipFlag.Default.NORMAL)) {
      text.append(line.getString()).append('\n');
    }
    return text.toString();
  }

  private static AbstractWidget curiosButton() {
    Screen screen = Minecraft.getInstance().gui.screen();

    if (screen == null) {
      return null;
    }

    for (GuiEventListener child : screen.children()) {

      if (child.getClass().getSimpleName().equals("CuriosButton")
          && child instanceof AbstractWidget widget) {
        return widget;
      }
    }
    return null;
  }

  private static Slot curioSlot(Minecraft mc, String id, int index) {

    for (Slot slot : mc.player.containerMenu.slots) {

      if (slot instanceof CurioSlot curioSlot && !curioSlot.isCosmetic()
          && curioSlot.getIdentifier().equals(id) && curioSlot.getSlotIndex() == index) {
        return slot;
      }
    }
    return null;
  }

  // ------------------------------------------------------------------
  // Steps
  // ------------------------------------------------------------------

  private void waitTitle() {
    waitUntil("title screen reached", 2400, mc -> mc.gui.overlay() == null
        && (mc.gui.screen() instanceof TitleScreen
            || mc.gui.screen() instanceof AccessibilityOnboardingScreen));
    run(mc -> {
      // First start of a fresh game folder: skip the accessibility onboarding.
      if (mc.gui.screen() instanceof AccessibilityOnboardingScreen) {
        mc.gui.setScreen(new TitleScreen());
      }
    });
  }

  private void waitInWorld() {
    waitUntil("player in world", 6000,
              mc -> mc.level != null && mc.player != null && mc.gui.screen() == null);
    waitTicks(60);
  }

  private void openWorld(Minecraft mc) {

    if (worldStarted) {
      return;
    }
    worldStarted = true;
    File worldDir = mc.gameDirectory.toPath().resolve("saves").resolve(worldName).toFile();

    if (worldDir.isDirectory()) {
      log("ACTION load test world '" + worldName + "'");
      mc.createWorldOpenFlows().openWorld(worldName, () -> mc.gui.setScreen(new TitleScreen()));
    } else {
      log("ACTION create test world '" + worldName + "' (survival, flat, peaceful, cheats)");
      LevelSettings settings = new LevelSettings(worldName, GameType.SURVIVAL,
          new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true,
          WorldDataConfiguration.DEFAULT);
      WorldOptions options = new WorldOptions(20261213L, false, false);
      mc.createWorldOpenFlows().createFreshLevel(worldName, settings, options,
          registries -> registries.lookupOrThrow(Registries.WORLD_PRESET)
              .getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), mc.gui.screen());
    }
  }

  private void connect(String address) {
    run(mc -> {
      log("ACTION connect to " + address);
      ConnectScreen.startConnecting(new TitleScreen(), mc, ServerAddress.parseString(address),
                                    new ServerData("Curios Test", address,
                                                   ServerData.Type.OTHER), false, null);
    });
  }

  private void command(String command) {
    run(mc -> {
      log("ACTION /" + command);

      if (SERVER_MODE) {
        mc.player.connection.sendCommand(command);
        return;
      }
      IntegratedServer server = mc.getSingleplayerServer();
      server.execute(() -> {
        ServerPlayer sp = server.getPlayerList().getPlayers().getFirst();
        CommandSourceStack source = server.createCommandSourceStack().withEntity(sp)
            .withPosition(sp.position()).withLevel(sp.level());
        server.getCommands().performPrefixedCommand(source, command);
      });
    });
  }

  /** Runs on the integrated server thread; the function returns null on success. */
  private void serverCheck(String description, Function<ServerPlayer, String> check) {
    AtomicReference<Optional<String>> result = new AtomicReference<>();
    run(mc -> {
      IntegratedServer server = mc.getSingleplayerServer();
      server.execute(() -> {
        try {
          result.set(Optional.ofNullable(
              check.apply(server.getPlayerList().getPlayers().getFirst())));
        } catch (Exception e) {
          result.set(Optional.of("exception " + e));
        }
      });
    });
    int[] waited = {0};
    steps.add(mc -> {

      if (result.get() == null) {
        return ++waited[0] > 200 && failNow(description + ": no answer from the server");
      }

      if (result.get().isEmpty()) {
        pass(description);
      } else {
        fail(description + ": " + result.get().get());
      }
      return true;
    });
  }

  private boolean failNow(String message) {
    fail(message);
    return true;
  }

  private void key(int glfwKey) {
    run(mc -> {
      int scancode = GLFW.glfwGetKeyScancode(glfwKey);
      KeyEvent event = new KeyEvent(glfwKey, scancode, 0);
      KeyboardInvoker keyboard = (KeyboardInvoker) mc.keyboardHandler;
      keyboard.curiostest$keyPress(mc.getWindow().handle(), GLFW.GLFW_PRESS, event);
      keyboard.curiostest$keyPress(mc.getWindow().handle(), GLFW.GLFW_RELEASE, event);
    });
    waitTicks(2);
  }

  private static void click(Minecraft mc, Screen screen, double x, double y) {
    MouseButtonEvent event =
        new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
    screen.mouseClicked(event, false);

    if (mc.gui.screen() == screen) {
      screen.mouseReleased(event);
    }
  }

  private void closeScreen() {
    run(mc -> {
      if (mc.player != null) {
        mc.player.closeContainer();
      }
    });
    waitTicks(5);
  }

  private void screenshot(String name) {
    run(mc -> Screenshot.grab(outDir.toFile(), name + ".png", mc.gameRenderer.mainRenderTarget(),
                              1, message -> {
                              }));
  }

  private void check(String description, BooleanSupplier condition) {
    run(mc -> {
      boolean ok;

      try {
        ok = condition.getAsBoolean();
      } catch (Exception e) {
        log("DETAIL " + e);
        ok = false;
      }

      if (ok) {
        pass(description);
      } else {
        fail(description);
      }
    });
  }

  private void run(Consumer<Minecraft> action) {
    steps.add(mc -> {
      action.accept(mc);
      return true;
    });
  }

  private void waitTicks(int ticks) {
    int[] left = {ticks};
    steps.add(mc -> --left[0] <= 0);
  }

  private void waitUntil(String description, int timeout, Predicate<Minecraft> condition) {
    int[] waited = {0};
    steps.add(mc -> {

      if (condition.test(mc)) {
        pass(description + " (" + waited[0] + " ticks)");
        return true;
      }

      if (++waited[0] > timeout) {
        Screen screen = mc.gui.screen();
        fail(description + ": timed out (screen "
             + (screen == null ? "none" : screen.getClass().getSimpleName()) + ")");
        return true;
      }
      return false;
    });
  }

  private void finish() {
    run(mc -> {
      log("SUMMARY " + passed + " passed, " + failed + " failed");
      out.close();
      out = null;
      mc.stop();
    });
  }

  private void onTick(Minecraft mc) {

    if (out == null) {
      return;
    }

    for (int i = 0; i < 4 && !steps.isEmpty(); i++) {
      Step step = steps.peek();
      boolean done;

      try {
        done = step.tick(mc);
      } catch (Exception e) {
        fail("step crashed: " + e);
        e.printStackTrace(out);
        done = true;
      }

      if (!done) {
        break;
      }
      steps.poll();
    }
  }

  private void pass(String message) {
    passed++;
    log("PASS " + message);
  }

  private void fail(String message) {
    failed++;
    log("FAIL " + message);
  }

  private void log(String message) {

    if (out != null) {
      out.println(message);
    }
  }
}
