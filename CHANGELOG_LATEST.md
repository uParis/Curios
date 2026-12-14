The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/) and this project adheres
to [Semantic Versioning](http://semver.org/spec/v2.0.0.html).

This is a copy of the changelog for the most recent version. For the full version history,
go [here](https://github.com/uParis/Curios/blob/26.2/CHANGELOG.md).

## [16.0.0+26.2-fabric.2] - 2026.12.14

### Fixed
- A click on a curio slot threw an item on the ground (the slot's item, or the one on the cursor)
  instead of picking it up or placing it (left, right and shift click, drag, double click). The
  curio slots are left of the inventory window, and vanilla treats a click outside the window as
  a throw; NeoForge, which the original relies on, never treats a click on a slot as outside.
  `CuriosScreen` now applies the same rule, for the Curios screen only.

### Added
- In-game mouse checks of the Curios screen (`clicks` and `clicks-server` modes of
  `tools/ingame-test`)
