# Curios API, Fabric port for Minecraft 26.2

> **Unofficial community port.** This repository is a native Fabric port of
> [Curios API](https://github.com/TheIllusiveC4/Curios) by C4 (TheIllusiveC4) and its contributors.
> It is not affiliated with or endorsed by the original author. Please report problems of this port
> here, not on the original issue tracker.

The port starts from the official Curios repository (branch `26.2`, version 16.0.0+26.2), imported
as a single snapshot commit; the original history and its authors stay in the
[official repository](https://github.com/TheIllusiveC4/Curios). It runs natively on Fabric Loader and Fabric API: no Trinkets, no Accessories,
no NeoForge compatibility layer. The mod id (`curios`), the Java packages, the public API, the slot
system, the data pack formats, the configuration keys, the GUI and the textures are those of the
original, so resource packs and data packs made for Curios keep working.

What changed for Fabric, and every known limitation, is listed in [PORTING.md](PORTING.md).

## Supported versions

| Minecraft | Loader | Status |
| --- | --- | --- |
| 26.2 | Fabric | Supported |

Other Minecraft versions and loaders are not supported by this port. The NeoForge versions, and
the Forge and Fabric versions of older Minecraft releases, come from the
[original project](https://github.com/TheIllusiveC4/Curios).

## Overview

Curios is a flexible and expandable accessory/equipment API for users and developers. The purpose is to provide functionality for developers to add extra accessory/equipment slots in a convenient and compatible manner, as well as to give users the ability to configure these slots to their preferences. By default, Curios does not add any content except for an inventory GUI. There are no slots and only two items, the latter only being available through the Creative menu and primarily serving as examples for developers to use when coding their own integration.

## Features

* **Expandable equipment slots through a central library.** New equipment slots can be made and managed easily through an identifier registry. Identical identifiers will be merged together to avoid functional redundancies and provide maximum compatibility to potential items, while unique identifiers can still be used to mark special types when appropriate.
* **Slots are only made on-demand.** There are no slots included by default, all slots are created only as needed. This reduces instances where one or more superfluous slots are present without any suitable items to go into the slot.
* **Slots are completely customizable and manipulable.** Slots can have custom backgrounds, different sizes, and can even be disabled or hidden by default. But how would a player even access disabled slots? Through the API, developers can access functions to enable/disable a player's slots or add/remove a certain number of slots of a given type.
* **Flexible item->curio relations using the vanilla tag system.** Potential curios are selected through the vanilla tag system, which means that categorizing items into curio types is as easy as creating a .json file in the data/curios/tags folder. Items can be categorized into as many curio types as you want as long as they're tagged in the appropriate files, and these settings can even be overridden entirely. For more information, see the vanilla tag system.
* **Complete integration with other inventory mechanics.** Mending and Curses will work with all applicable items equipped in the curio slots. There are also various minor features for developers that make it simpler to integrate their current items or mechanics into the curio system.
* **Accessible from a single GUI.** Curios comes with its own GUI accessible from the inventory that shows all of the available slots to a player. This allows players to see all of the extended equipment slots in a central location without needing to access different inventory GUIs. However, developers can still provide their own GUIs for their mod-specific slots if they want. The default keybinding for the GUI is 'g'.

## Installation

Requirements:

| Component    | Version                  |
|--------------|--------------------------|
| Minecraft    | 26.2                     |
| Fabric Loader| 0.20.1 or newer          |
| Fabric API   | 0.161.1+26.2 or newer    |
| Java         | 25                       |

Put `curios-<version>.jar` and Fabric API in the `mods` folder of the client and of the server.
Curios is required on both sides. Night Config, used for the configuration files, is bundled in
the jar.

Configuration files:

* `config/curios-common.toml` and `config/curios-client.toml`
* `<world>/serverconfig/curios-server.toml`, created from `defaultconfigs/curios-server.toml` when
  that file exists. The server sends its values to joining players.

## Documentation

* [Curios documentation](https://docs.illusivesoulworks.com/category/curios) (original, written for
  NeoForge; the Fabric differences are in [PORTING.md](PORTING.md))

## For developers

The API keeps the packages and types of the original. On Fabric:

* capabilities are Fabric API lookups: `CuriosCapability.ITEM` is an `ItemApiLookup`,
  `CuriosCapability.INVENTORY` and `CuriosCapability.ITEM_HANDLER` are `EntityApiLookup`s
  (query them with `find(object, null)`, or keep using the `CuriosApi` helpers);
* events are Fabric `Event`s: each Curios event class has a static `EVENT` field
  (`CurioChangeEvent.EVENT.register(event -> ...)`), with the priority phases of `CuriosEvents`;
* item storage uses the Fabric Transfer API (`SlottedStorage<ItemVariant>`);
* data pack conditions use `fabric:load_conditions`.

### Building from source

```
git clone https://github.com/uParis/Curios.git
cd Curios
./gradlew build
```

Outputs in `build/libs`: the mod jar, `-sources.jar` and `-api.jar` (API classes and sources).
Java 25 is required.

Development runs: `runClient` and `runServer` start the mod alone; `runTestClient` and
`runTestServer` add the test mod of `src/test` (example items and renderers, never part of the
release jar). Run `./gradlew runTestDatagen` once before them: it writes the test mod data
(slots, entities, tags) to `src/generated/test/resources`.

### Depending on this port

No Maven repository is published. Download the mod jar and the `-api.jar` from the
[releases](https://github.com/uParis/Curios/releases) (or build them), and depend on them locally,
for example with `./gradlew publishToMavenLocal` or a file dependency (Minecraft 26.2 is not
obfuscated, so no remapping is involved):

```
dependencies {
    compileOnly files("libs/curios-16.0.0+26.2-fabric.1-api.jar")
    runtimeOnly files("libs/curios-16.0.0+26.2-fabric.1.jar")
}
```

### In-game tests

`tools/ingame-test/run_ingame_test.py` runs scripted checks in a real client (singleplayer) and
against a real dedicated server, with the release jar, Fabric API and the test mod (which carries
the checks). An `extra` mode adds the vanilla hooks (Fortune, Looting, block XP, Mending, Piglins,
Endermen, powder snow), the cosmetic, page and render buttons, JEI and Legendary Tabs. The
`clicks` and `clicks-server` modes drive the Curios screen with real mouse input (clicks, drags,
double clicks, wheel), in singleplayer and on a dedicated server. See the header of the script for
its requirements.

## Differences from the NeoForge version

The slot system, the API, the data pack formats, the configuration keys, the GUI and the textures
are those of the original. The differences come from the loader: Fabric API lookups instead of
capabilities, Fabric events instead of NeoForge events, `fabric:load_conditions` instead of
`neoforge:conditions`, configuration files read at startup instead of watched, no
`GatherSkippedAttributeTooltipsEvent`. The REI integration stays inactive, as in the original 26.2.
The complete list, the fixes made while porting and the in-game test coverage are in
[PORTING.md](PORTING.md) and in the [changelog](CHANGELOG.md).

## Fabric Port Contributors

* **uParis**: author and maintainer of the Fabric port, that is every commit after the first two
  (the import of the original sources and the backport of upstream fixes, see
  [PORTING.md](PORTING.md#base)).

## Original Project Credits

* **Curios API** is created and maintained by **C4 (TheIllusiveC4)** with the
  [Curios contributors](https://github.com/TheIllusiveC4/Curios/graphs/contributors). Original
  repository and full history: <https://github.com/TheIllusiveC4/Curios>.
* The upstream fixes backported from the official `26.x` branch are the work of their authors
  (C4, Lynn Pye), listed with their upstream commits in [PORTING.md](PORTING.md#base).

## License

Curios is licensed under the GNU Lesser General Public License, version 3 or later
([COPYING.LESSER](COPYING.LESSER), [COPYING](COPYING)). The port is distributed under the same
license; the changes it makes to the original are described in [PORTING.md](PORTING.md) and in the
commits after the first two.
