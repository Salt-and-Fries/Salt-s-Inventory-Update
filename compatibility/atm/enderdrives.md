# EnderDrives

EnderDrives 1.5.23 opens a standalone frequency selector on right
click. It has no container menu or player slots. Core leaves the
publisher's screen, animated star field, color arrows, number entry,
scope and transfer controls intact. The [shared observer](../../functional-tests/src/main/java/org/siu/fixture/AeFluxFixture.java)
opens both item and fluid disks, changes the settings, closes the
screen, checks the held item on the server and reopens the same disk.

The original `aeflux` checks covered Global 256 with bidirectional
transfer, then Private 2567 with input only. FTB Teams was absent.
The [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229947108) and [SIU run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229952418),
[ATM10 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229936744) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229941532),
and [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228704211) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51228710632)
established that baseline.

## Team scope and ownership changes

The isolated `enderdrives` profiles load the matching AE2 and FTB Teams
releases without Applied Flux. [EnderTeam](../../functional-tests/src/main/java/org/siu/fixture/EnderTeam.java)
creates a party with an offline owner and joins the live player.
The member sets the item disk to Global, then Private, then Team
2567 with output only. FTB transfers leadership to that player.
The same disk reopens with the Team settings. The new owner repeats
the three scope changes on a fluid disk.

Seven server checks cover the frequency, transfer mode, scope and
storage prefix, including the private player's UUID and the team
name, UUID and owner. The Forge and ATM10 releases use the leader's
UUID for Team storage. The 26.1.2 release uses the party's UUID
across the handoff. The fixture checks each version's own behavior.

| Version and loader | FTB Teams | Original | SIU | Paired comparison |
|---|---|---|---|---|
| 1.20.1 Forge | 2001.3.2 | [52058011290](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058011290) | [52058007638](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058007638) | [52058917555](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058917555) |
| 1.21.1 NeoForge | 2101.1.12 | [52057740837](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057740837) | [52057738177](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057738177) | [52058270402](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058270402) |
| 26.1.2 NeoForge | 26.1.2.5 | [52058018475](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058018475) | [52058014777](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058014777) | [52058920812](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058920812) |

Each SIU run passed 54 checks. The 1.21.1 pair used `0c515d67e`.
The other two used `bed2fc7e3`, which also corrected duplicate
Architectury staging for Forge after [52057734964](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057734964). The dependency
and profile checks passed in [52057987281](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057987281). Forge ran named
derivatives of the publisher jars. The reviewers at `a2c17d3ce`
and `8bc8762c8` found zero changed selector pixels in the measured
regions across 15 states per pair. These include the title, all six
arrow glyphs, three swatches, transfer and scope controls and the
full number field on reopen. The animated background is excluded.

These checks cover the selector and stored disk metadata in an
integrated world. They do not measure network storage contents across
a leadership transfer, simultaneous edits by connected teammates
or a dedicated server.
