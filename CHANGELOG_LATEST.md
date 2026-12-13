The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/) and this project adheres
to [Semantic Versioning](http://semver.org/spec/v2.0.0.html).

This is a copy of the changelog for the most recent version. For the full version history,
go [here](https://github.com/uParis/Curios/blob/26.2/CHANGELOG.md).

## [16.0.0+26.2-fabric.1] - Unreleased

Unofficial native Fabric port of Curios 16.0.0+26.2 (see PORTING.md).

### Added
- Fabric Loader / Fabric API support for Minecraft 26.2: capabilities as Fabric API lookups, events
  as Fabric events, storage on the Fabric Transfer API, Fabric networking, `fabric:load_conditions`
  in data packs, TOML configuration files on Night Config
- Server configuration values are sent to joining players
- Scripted in-game checks (test mod, `tools/ingame-test`) and a GitHub Actions build

### Changed
- Key mapping category registered as `curios:general` (lang key `key.category.curios.general`),
  as in the original after 16.0.0
- JEI plugin registered through the Fabric `jei_mod_plugin` entrypoint; the REI plugin stays
  inactive, as in the original 26.2 sources where it is commented out

### Fixed
- Upstream fixes made after 16.0.0, backported with their authors credited in PORTING.md: copied
  stack in `SPacketSyncStack`, slot modifiers persisting upon reload, reload command populating
  slot data (#659), NPE crash on drops (#663), crafting grid item loss when switching menus (#665)
- Slot types without an icon showing the missing texture: the generic icon is the existing
  `curios:slot/empty_curio_slot` sprite, backported from the original Minecraft 26.4 update (C4)
- Slot size changes (slot modifiers, `/curios add`) ignored for entities without saved Curios data
  until the next data pack sync
- Ender Man anger check caching the wrong value
- Entity selector option `curios=` always failing with "Unexpected trailing data"
- Attribute and slot modifiers declared with `ICurio#getAttributeModifiers(SlotContext, Identifier)`
  or `ICurioItem#getAttributeModifiers(SlotContext, Identifier, ItemStack)` not applied on
  dedicated servers
