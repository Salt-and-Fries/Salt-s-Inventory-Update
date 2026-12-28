# Carried items and stateful tooltips

These items act on the targeted block. Keep the publisher's world rendering and item tooltip. In the original inventory the pointer targets slot 0 of the player inventory. SIU targets the same stack on the HUD hotbar or the inventory window hotbar, depending on configuration. Both paths open and close inventory around each hover.

- **Packing Tape** on Forge and NeoForge. Pack a barrel containing seven emeralds in slot 4 by sneaking with tape and paper. Break the packed block on the server, require one packaged drop and pick it up. Verify “Contains: Barrel” on the acquired item, place it, unpack empty-handed and require all seven emeralds in their original slot on the server. The test replaces the barrel with a furnace for the next interaction, so the emeralds can appear in the later hotbar.
- **Time in a Bottle** on all listed targets except 1.21.11. Seed 3,661 seconds using the publisher's command. Check the stored and total lines, crouch to bypass the furnace menu and use the real item. Require exactly one accelerator on both sides, capture the countdown and reopen the inventory to check the lower balance. A normal right click had correctly opened the vanilla furnace in [52243673377](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52243673377) and its SIU window in [52243668181](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52243668181). The test now performs the survival interaction with Shift held.
- The actual ATM11 bottle is 8.0.1. The standalone NeoForge 26.x profile uses the audited 8.0.2 update. The results below describe the standalone profiles. The shared hover path was also checked against the Entangled binder in [52243707583](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52243707583) and [52243703497](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52243703497).

## Hosted runs

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52244488568](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244488568) | [52244483811](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244483811) | [52245348264](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245348264) |
| 1.21.1 | NeoForge | [52244468954](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244468954) | [52244464092](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244464092) | [52245117519](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245117519) |
| 1.21.11 | NeoForge | [52244507201](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244507201) | [52244502760](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244502760) | [52245352848](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245352848) |
| 26.1.2 | NeoForge | [52244478851](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244478851) | [52244473973](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244473973) | [52245357236](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245357236) |
| 26.2 | NeoForge | [52245095299](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245095299) | [52245090706](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245090706) | [52245894930](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245894930) |
| 26.3 | NeoForge | [52244515594](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244515594) | [52244511397](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244511397) | [52245361546](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245361546) |
| 1.21.1 | Fabric | [52244524601](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244524601) | [52244519914](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244519914) | [52245366156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245366156) |
| 26.1.2 | Fabric | [52245104160](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245104160) | [52245099778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245099778) | [52245974557](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245974557) |
| 26.2 | Fabric | [52245113036](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245113036) | [52245108342](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245108342) | [52245979099](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245979099) |
| 26.3 | Fabric | [52244498340](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244498340) | [52244493691](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52244493691) | [52245370324](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52245370324) |

## Exact ATM11 files

The isolated `carrypack-26.1.2` pair at `072d9244a` runs NeoForge
26.1.2.130 with Time in a Bottle 8.0.1 (10462303) and Packing Tape
(8258694). Original [52246910535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246910535), packaged SIU [52246905566](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52246905566) and paired
frames [52248416475](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52248416475) passed. The SIU client produced 32 passing assertions
and eight captures, including the recovered barrel contents and lower time
balance. This complements the full-pack run with targeted actions.

## Roots Classic

Use a single Runic Tablet in the main hand. The native six-column
index switches from Natural Arts to Spellcraft and back with its
edge arrows. Select the second icon and turn the page from Roots of
Magic to Old Roots and back. The page frame remains centered, with
the item, text and both page arrows inside its stone border. Escape
returns to the index, then the world. Reopen and dismiss again.
The server still has a single tablet, the inventory menu and an
empty cursor. Neither book screen owns slots or opens a desktop
session. Each packaged client recorded 32 passes and nine captures.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52278783484](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278783484) | [52278778264](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278778264) | [52280234163](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52280234163) |
| 1.21.1 | NeoForge | [52278793705](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278793705) | [52278788411](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278788411) | [52279805996](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279805996) |
| 26.1.2 | NeoForge | [52278804211](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278804211) | [52278799034](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278799034) | [52279810775](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279810775) |
| 26.3 | NeoForge | [52278814557](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278814557) | [52278809235](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278809235) | [52279816042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279816042) |

## Pipe Connector

Crouch and use the tool in air. With no endpoints selected the
publisher disables Reset Positions and Place Pipes. Click the
Manhattan button, verify the translated A* label and stack setting,
close with Escape and check the server copy. Open again and switch
back. The tool stays in the main hand and the cursor stays empty.
On Forge the title spans the small depth and guard panel. ATM10
adds preview, visibility and avoidance controls. ATM11 separates the
two columns and hides Mirror Path for A*. These are native tool
settings without a container or a second SIU session. The checks
exercise the pathfinder setting, leaving actual network construction
outside this scenario. Each desktop run recorded 27 passes and six
captures.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52279347982](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279347982) | [52279342707](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279342707) | [52280658425](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52280658425) |
| 1.21.1 | NeoForge | [52279358159](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279358159) | [52279353013](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279353013) | [52281005872](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52281005872) |
| 26.1.2 | NeoForge | [52279370765](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279370765) | [52279363819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279363819) | [52280238889](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52280238889) |


The 26.1.2 row uses ATM11 file 9731547 (0.6.12). The audited 0.6.13
file 10474487 ran separately in [52279381757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279381757) and [52279376137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279376137) with
paired frames in [52280243975](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52280243975). The profile test in [52279336388](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279336388) flagged
the new alias. Run [52279788522](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279788522) also checks both release pins and
requires the alias to reach the same in-game steps in both clients.

## Construction Sticks without a network

Use the native options key with a diamond stick. Click Restriction,
dismiss and reopen. Both six-button grids retain Left/Right in green.
The preview outlines two horizontal positions, excluding the upper
support. Placement uses exactly two cobblestone. Hold the configured
Undo key through the next use. Both blocks return to inventory and
all three supports remain. Check the client and server after each
step in survival, including the empty cursor. The outline returns
after Undo. The desktop runs recorded eight captures and 30 checks
each, with a separate key press step in the 26.3 run.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52278851121](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278851121) | [52278845794](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278845794) | [52280778362](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52280778362) |
| 1.21.11 | NeoForge | [52277911380](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277911380) | [52277906134](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277906134) | [52278819536](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278819536) |
| 26.1.2 | NeoForge | [52277922312](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277922312) | [52277917052](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277917052) | [52278824560](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278824560) |
| 26.2 | NeoForge | [52277932589](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277932589) | [52277927311](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277927311) | [52278830176](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278830176) |
| 26.3 | NeoForge | [52279798123](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279798123) | [52279793375](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279793375) | [52280653673](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52280653673) |


The Forge release reports its actual 1.2.7 version in [52277901272](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277901272).
The SDL driver originally lacked the F7 symbol in [52277943209](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277943209) and
[52277937685](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52277937685). After adding the mapping, [52278840861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278840861) and [52278835377](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52278835377)
showed that SDL processes its events on a later turn. The driver now
waits for Minecraft to report both press and release before restoring
the original mapping. The same sequence passed with an ME supply
on 1.21.1 ([52279825965](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279825965), [52279821218](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279821218), comparison [52280782937](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52280782937))
and Refined Storage on 26.1.2 ([52279836303](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279836303), [52279830957](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52279830957), comparison
[52281011713](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52281011713)). See [linked sticks](ae-network.md) for the pack
releases. The standalone 26.1.2 run covers the alternate 3.2.0 file.
