# Fabric port notes

This document lists what the Fabric port changes compared with the original Curios API
(NeoForge, branch `26.2`, commit `8c2110ce`, version 16.0.0+26.2), and every known limitation.
Modified source files carry a "Modified for the Fabric port" notice in their header; files written
for the port carry their own copyright line. All of it is under the original license (LGPL-3.0 or
later).

## Base

* Official repository <https://github.com/TheIllusiveC4/Curios>, branch `26.2`, commit
  `8c2110ce57619887342e0a2c6bb99013945ee8d4`, version 16.0.0+26.2. It is imported as one snapshot
  commit, the first commit of this repository; the original history, with all its authors, stays
  in the official repository.
* Fixes made after 16.0.0 on the official `26.x` branch, backported in one commit right after the
  import. They are the work of their original authors:
  * `0f53bed5` Copy ItemStack in SPacketSyncStack to fix async-serialization desync (Lynn Pye)
  * `0e573319` Fix slot modifiers not persisting upon reload (C4)
  * `a0e8a46d` Fix reload command failing to populate slot data, closes #659 (C4)
  * `79325894` Fix NPE crash on drops, closes #663 (C4)
  * `e35ae486` Fix crafting grid item loss when switching menus, closes #665 (C4)
  * `6cf6d5e8` Fix key category localization (C4), applied within the port: the category is
    registered as `curios:general`, lang key `key.category.curios.general`.
* Generic slot icon, backported in its own commit from the original Minecraft 26.4 update
  (`0590efa31800927a29afe7932ef457a5e627d095`, C4, 2026-12-08): `ISlotType.GENERIC_ICON`, used by
  slot types without an icon, was `curios:textures/gui/generic_icon.png`, a texture that does not
  exist and is not a GUI sprite, so their empty slot showed the missing texture in the original
  26.2. It is now the existing sprite `curios:slot/empty_curio_slot`, as in the original 26.4. Only
  that line is taken; no texture is added or changed.
* Not taken: `cee551ce` (Minecraft 26.3 only) and the rest of the Minecraft 26.3 and 26.4 updates.

## Toolchain

Fabric Loom 1.20, Fabric Loader 0.20.1, Fabric API 0.161.1+26.2, Java 25, Gradle 9.
Minecraft 26.2 is not obfuscated: no mappings, the code uses Mojang names like the original.
NeoForge access transformers are replaced by a class tweaker (`curios.classtweaker`).
Night Config (TOML) is bundled in the jar (jar-in-jar).

## Mapping of NeoForge systems

| NeoForge (original)                         | Fabric port                                                         |
|---------------------------------------------|---------------------------------------------------------------------|
| Capabilities (`EntityCapability`, `ItemCapability`) | Fabric API Lookup: `CuriosCapability.INVENTORY` / `ITEM_HANDLER` are `EntityApiLookup<?, Void>`, `CuriosCapability.ITEM` is `ItemApiLookup<ICurio, Void>` |
| Transfer `ResourceHandler<ItemResource>`    | Fabric Transfer API: `CuriosResourceHandler` and `CombinedCuriosResourceHandler` are `CombinedSlottedStorage<ItemVariant, ...>` |
| `IItemHandler`, `IItemHandlerModifiable`    | Same names, now interfaces of the Curios API (`top.theillusivec4.curios.api.type.capability`) with the same methods; internal `ItemStackHandler`, `SlotItemHandler`, `CombinedInvWrapper` |
| Event bus (`Event`, `ICancellableEvent`, `@SubscribeEvent`) | Fabric `Event` per event class (`XxxEvent.EVENT`), phases `CuriosEvents.HIGHEST` to `LOWEST` matching `EventPriority`; cancellation and results kept on the event objects |
| Attachment `curios:inventory` on entities   | Mixin on `LivingEntity` (`CurioInventory.Holder`), saved in the entity data under the same key `curios:inventory`; copied to the new player on respawn through `ServerPlayerEvents.COPY_FROM` |
| `neoforge:conditions` in data packs         | `fabric:load_conditions` (a single condition or a list, all must pass) |
| `AddServerReloadListenerEvent`              | `ResourceLoader` server data reload listener, ordered after recipes, functions and advancements |
| Payload registration                        | Fabric Networking: `PayloadTypeRegistry` and global receivers |
| `ModConfigSpec` (common, client, server)    | `CuriosConfigSpec` on Night Config, same keys, defaults, ranges and comments |
| `ModConfig.Type.SERVER` sync                | New packet `SPacketSyncConfig`: the server sends its server config values to each joining player |
| `RegisterMenuScreensEvent`, key mappings, layers | `MenuScreens.register`, `KeyMappingHelper`, `LivingEntityRenderLayerRegistrationCallback` |
| `ScreenEvent` (inventory button, creative tab) | Fabric `ScreenEvents` (`AFTER_INIT`, mouse callbacks) |
| NeoForge patch of `AbstractContainerScreen#mouseClicked` and `#mouseReleased`: a click on a slot is never outside the GUI | `CuriosScreen#hasClickedOutside` applies the same rule, for the Curios screen only, whose slots are left of the window (since 16.0.0+26.2-fabric.2; before, such a click threw the item) |
| `RenderHandEvent`, render state extensions  | Mixins on the avatar renderer and `LivingEntityRenderer` with Fabric render state data keys |
| Capability queries on a dying entity        | Fabric API entity lookups answer `null` for an entity that is no longer alive; `CuriosApi.getCuriosInventory` and `getCuriosInventoryOrNull` then use the Curios inventory directly, so death drops and drop rules work as with NeoForge capabilities |
| `ItemTooltipEvent`                          | `ItemTooltipCallback`, plus a mixin for the attribute section |
| Gameplay events used internally (`LivingDropsEvent`, `PlayerXpEvent.PickupXp`, `BlockDropsEvent`, `EnderManAngerEvent`, entity ticks, `LivingEquipmentChangeEvent`, `PlayerInteractEvent.RightClickItem`, `OnDatapackSyncEvent`) | Internal mixins (`LivingEntity#dropAllDeathLoot`, `ExperienceOrb#playerTouch`, `Block#dropResources`/`popExperience`, `EnderMan#isBeingStaredBy`, `ServerLevel` entity ticks, `PlayerList#reloadResources`) and Fabric events (`ServerEntityEvents.EQUIPMENT_CHANGE`, `UseItemCallback`, `ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS`) |
| `IItemExtension` hooks (`makesPiglinsNeutral`, `canWalkOnPowderedSnow`, `isEnderMask`, enchantment level) | Vanilla equivalents: `ItemTags.PIGLIN_SAFE_ARMOR`, leather boots, `ItemTags.GAZE_DISGUISE_EQUIPMENT`, `EnchantmentHelper` |
| Entity selector option registration         | Vanilla `EntitySelectorOptions.register` (made accessible), so the option keeps its name `curios` |
| `JarJar`, `neoforge.mods.toml`, ServiceLoader | `fabric.mod.json` (entrypoints, mixins), ServiceLoader files kept |
| Data generation run                         | Fabric data generation (`runTestDatagen`) |
| JEI plugin                                  | Same plugin, `jei_mod_plugin` entrypoint. The REI plugin is commented out in the original 26.2 sources, so it stays inactive here too |

## API notes for dependent mods

* `CuriosApi` methods keep their signatures and behaviour.
* Lookups: use `CuriosCapability.ITEM.find(stack, null)` and
  `CuriosCapability.INVENTORY.find(entity, null)` (or the `CuriosApi` helpers). Register an
  `ICurio` for your items with `CuriosCapability.ITEM.registerForItems(...)`, or implement
  `ICurioItem` on the item class as in the original.
* Events: `SomeEvent.EVENT.register(listener)` or `register(CuriosEvents.HIGH, listener)`.
  `CuriosEvents.post` and `CurioChangeEvent.post` fire them. The NeoForge `LivingEvent` base is
  replaced by `CuriosLivingEvent`.
* Serialization hooks that used NeoForge's `ValueIOSerializable` use the Curios interface of the
  same name.
* `SlotAttribute#toComponent` is no longer an override (vanilla `Attribute` has no such method);
  a mixin makes the vanilla tooltip use it for slot attributes.
* Data packs: replace `"neoforge:conditions"` with `"fabric:load_conditions"`. Slot, entity and
  tag formats are unchanged.
* The data generator helper `CuriosDataProvider` is kept; its item tags provider is a vanilla
  `TagsProvider<Item>`.

## Behaviour fixes made while porting

* Ender Man anger check: the original cached the result of the curio check and then overwrote the
  cache; the port stores the computed value.
* Slot handlers built from the slot data are marked as loaded (`CurioInventory`). Since upstream
  commit `0e573319` only handlers that replace saved data were, so for an entity with no saved
  Curios data (a new player, a new mob, after `/curios reset`) every size change (slot modifiers
  of equipped items, `/curios add`) was ignored until the next data pack sync. Found by the
  in-game tests.
* Entity selector option `curios=`: the original parsed its value with `TagParser#parseFully`,
  which takes the rest of the command as part of the tag, so every use failed with "Unexpected
  trailing data". The port reads one tag (`parseAsArgument`), like the vanilla `nbt=` option.
  Found by the in-game tests.
* Default attribute modifiers of a curio declared with the classic
  `ICurio#getAttributeModifiers(SlotContext, Identifier)` /
  `ICurioItem#getAttributeModifiers(SlotContext, Identifier, ItemStack)` methods: the original
  always looked the item's slot types up in the client slot data, which a dedicated server never
  has, so on a dedicated server those modifiers (attributes and slot modifiers) were never
  applied. The port uses the slot data of the physical side. Found by the in-game tests.

## Kept as in the original

* No in-game configuration screen: the original registers no `IConfigScreenFactory`, and NeoForge
  only shows a configuration screen for mods that register one.
* Right click equipping puts the item in the first valid slot in slot order, which may be a
  generic slot such as `curio` rather than the item's own slot type.
* A click on the background of the curio slot panel (beside the slots, not on one) with an item
  on the cursor throws the item, like any click outside the window: NeoForge only keeps clicks on
  a slot inside.

## Limitations

* **Configuration files are not watched.** NeoForge reloads a configuration file when it changes
  on disk. Here, edits take effect at the next game start (common, client) or the next server
  start (server file, sent to each player when they join).
* **`neoforge:conditions` is not read.** Data packs written for the NeoForge version need
  `fabric:load_conditions` instead.
* **`GatherSkippedAttributeTooltipsEvent` does not exist on Fabric.** The curio attribute section
  of tooltips uses the vanilla attribute line format.
* **NeoForge gameplay events are not fired.** Third-party code that listened to NeoForge
  `LivingDropsEvent`, `PlayerXpEvent.PickupXp`, `BlockDropsEvent` or `EnderManAngerEvent` to see
  Curios effects should use the Curios events (`DropRulesEvent`, `CurioDropsEvent`, and so on).
* **`CuriosCapability.INVENTORY.find` and `ITEM_HANDLER.find` return `null` for a dead
  entity** (a Fabric API rule). Use `CuriosApi.getCuriosInventory`, which handles that case.
* **Experience bonus from curios on block break** is applied when the block pops its experience
  (`Block#popExperience`), the closest vanilla point to NeoForge's `BlockDropsEvent`.
* **Test mod**: the example amulet renderer is a separate class (`AmuletRenderer`), because a
  dedicated server cannot load client model classes from the item class. This only concerns the
  test mod, which is not part of the release jar.

## Known issues

Two problems of the `/curios` commands, seen in singleplayer while testing 16.0.0+26.2-fabric.2.
They are not fixed yet and their origin (port or original) is not determined.

* **The success message of `/curios set` is not delivered.** It has a slot type object as a
  translation argument, which the chat packet fails to encode: the client shows "Can't deliver
  chat message; check server logs" instead. The command itself is applied.
* **A stack can reach the client before its slot.** With `/curios set ring @s 60` then
  `/curios replace ring 59 @s with <item>` sent right after it, the client received the stack of
  slot 59 before the new slot count, rejected it ("Slot 59 not in valid range") and was
  disconnected ("Curios Networking Failure"). Sent a second later, the second command works.

## Files of the port

* Build: `build.gradle`, `settings.gradle`, `gradle.properties`, Gradle wrapper.
* Metadata: `src/main/resources/fabric.mod.json`, `curios.mixins.json`,
  `curios.client.mixins.json`, `curios.classtweaker`.
* Removed: `META-INF/accesstransformer.cfg`, `neoforge.mods.toml` (main and test).
* Test mod (`src/test`, never in the release jar): Fabric entrypoints, data generator, and the
  scripted in-game checks (`curiostest.ingame`), run by `tools/ingame-test/run_ingame_test.py`.
