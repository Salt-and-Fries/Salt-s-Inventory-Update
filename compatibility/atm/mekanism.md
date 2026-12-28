# Mekanism family

The NeoForge source fixtures use the ATM10 releases of Mekanism and Generators
10.7.19.85 and More Machine 1.4.2. The Forge fixtures use 10.4.16.80 with
More Machine 1.1.2. The latter has twelve registered menu types, even though it
includes assets for additional machines. The two CNC machines use Mekanism's
standard electric screen. The transmission station exists only on NeoForge.
[Fixtures and upstream pins](../../qa/atm/mekanism.py) distinguish these cases.

## Ownership and layout

* Bind only registered machine menu types. The server keeps Mekanism's inventory
  rules, access checks and opening data for each tile. Auxiliary menus replace
  the owning session. A handheld device also locks the matching inventory slot
  and must keep its original server stack. The module tweaker has no opening
  bytes and its equipped, hotbar and offhand selectors must remain visible.
* Keep the native gauges, progress, recipe areas and warning overlays. Use the
  actual first player slot row to separate the backpack, retaining the lower
  strip for machine actions. Armor side sockets remain usable below the body.
  The QIO viewer can change rows without moving the old player slots. Its own
  resized image determines its compact grid height. Native setup windows and
  side tabs are remapped from their own bounds, including child controls.
* Place the QIO viewer subscription on a live desktop session. Removing a
  viewer must leave other menus on the same frequency connected. A placed
  dashboard checks the current tile and distance. A portable dashboard checks
  the current hand and backing item. Keep ordered updates for hidden viewers
  and allow actions only on visible, authorized menus.
* `d8166668` shares viewer lifecycle and byte framing across the two versions.
  Forge and NeoForge still use their own packet types, registry buffers and
  transport. Every QIO fragment now carries both total length and byte offset.
  **Use matching Core and Compatibility builds on server and client.** A
  missing or out-of-order fragment must fail before the publisher's decoder
  runs. A single fragment uses a buffer view. Larger updates use one bounded
  reassembly buffer per receiving viewer and update the grid once. The
  [tests](../shared/src/test/java/com/salts_inventory_update/compat/OrderedFramesTest.java)
  ran in [51268397835](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268397835). These are correctness checks, not timings.
* The optional More Machine transmission station has its own packet to open
  settings and uses the ordinary Mekanism Back action. Validate the owner
  and route only that station's controls. The add-on clamps the five rate
  fields to configured limits. Its `PacketViewConnection` actually removes a
  connection, so require an existing connection on this tile before dispatch.
  The NeoForge compiler uses the pack's exact CurseForge file 9393169.
* QIO crafting joins the normal recipe browser only while a native grid
  is selected. Resolve the actual dashboard screen in its owning session,
  run the publisher's transfer simulation and send the native fill packet
  on that session's ordered action path. Leave a closed viewer ineligible.
  A viewer can become eligible after focus, when a tab selects the first
  grid. On first opening JEI, use the same remembered candidate and
  front-to-back fallback as transfer, then reserve its exterior controls
  and station tabs when fitting untouched windows.

## Hosted evidence

Original refers to the isolated no-SIU client. Forge tests use the
development namespace and record the original and derived JAR hashes. They
do not establish production remapping. Some More Machine recipes reference
items supplied only by other packs. The standalone Forge profile reports
missing optional recipe ingredients such as Immersive Engineering molds.
It does not alter those recipes.

* NeoForge originals [51225304140](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225304140) and [51225592722](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225592722) and SIU at `d02c0213`
  in [51267136321](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267136321) and [51267130693](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267130693) cover 95 stations and structures, reactor
  logic edits, dashboard and portable navigation, QIO pickup and return,
  handhelds, module editing and Robit pages. The two SIU runs passed 1,031
  and 141 checks with 129 and 19 frames. These precede the framing change.
* Forge original [51266452207](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51266452207) at `31b192d1` opened the six devices, armor
  selector, tweaker options and Robit. The original's helmet selector
  and fusion cooling control are offset from the 1.21.1 artwork. Original
  [51268165184](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268165184) selected both reactor logic controls and opened the fusion
  tabs, then failed inside the original fission screen during rendering.
  The first Forge SIU compile [51267741767](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267741767) rejected interface mixin injectors.
  `da5bd229` overrides the two inherited caption methods on the owning
  machine screen to suppress only the duplicated native captions.
* The JEI-free Forge SIU machine run [51271846861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51271846861) exposed a second issue
  in 10.4.16. The first recipe category lookup consumes Mekanism's deferred
  set. A later category registration tries to read the new type's lazy ID
  before the record constructor assigns it. This affects the More Machine
  holder as well as the fission panel. `6bc14457` initializes installed
  category holders before opening menus, only on Forge without JEI.
  The matching original requires JEI to load addon categories first.
* In NeoForge, original [51270390701](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51270390701) and desktop [51273094725](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51273094725)
  compare the three charging station switches and five editable rate
  controls. Long rate labels scroll within their original green text fields.
  The latter passed 1,072 checks and saved 134 captures at `f82d08a3`.
* At the same revision, both original device runs [51273081572](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51273081572) and
  [51273088300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51273088300) captured the portable dashboard's first grid.
  NeoForge SIU [51273075214](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51273075214) passed 157 checks with 22 captures.
  It filled nine emeralds through JEI, crafted and stored a block, and
  confirmed the server balance. Its filled frame shows recipe tabs covering
  the right rail and player close button. This preceded `22697706`.
* Device reruns at `21924dd0` on NeoForge [51275801207](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275801207) and Forge
  [51275806797](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275806797) each passed 158 checks and captured 22 frames. In both
  `mek-portable-jei` captures the full crafting panel, dashboard rail,
  inventory controls and browser tabs are visible together. Fitting
  was also exercised in [51275408455](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275408455) and no-data menu opening in [51273447109](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51273447109).
* The Forge machine reference with JEI [51275796136](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275796136) reached 104 original
  frames. The JEI-free desktop [51275812671](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51275812671) rendered fission and More
  Machine, but failed dashboard transactions. In [51281322407](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51281322407), returning
  the stack was rejected because the previous pickup advanced the server
  revision while sending only a cursor update to the client. On 1.20.1
  SIU now sends the owning menu's new revision with cursor-only changes.
  [DesktopSessionResynchronizationTest](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284638524)
  covers this path and the next operation on the same session.
  Real stale operations are still rejected. Run [51284968605](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284968605) confirmed the
  pickup and return, then exposed the native search box losing its text
  during a dashboard rebuild.
* On `d96c8dd0` the NeoForge run [51287157545](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51287157545) passed 1,076 checks with
  134 captures and Forge [51287150186](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51287150186) passed 1,021 with 118 captures.
  The dashboard retains query `1000` and its matching stack through
  both resize directions. The action checks compare server balances,
  returned contents and the cursor. The captures show the resized grids,
  native sort controls and external side buttons in both versions.

## Follow-up

Verify multiplayer on a dedicated server, chunk unload,
shutdown and resumption of multiple dashboards, powered production lines,
occupied equipment and translated labels in a full pack. No isolated run
establishes sustained frame times or memory behavior under pack load.

## Placed personal storage

The Personal Chest and Personal Barrel share a counter on
`TileEntityPersonalStorage`. Its periodic ownership test compares the
menu's tile to this exact instance. `StorageOpenersMixin` runs that
publisher check against visible desktop sessions, so a nearby unrelated
storage window cannot keep the block open. The chest uses lid animation
and the barrel uses the block's open property.

At `8affcfad6` the 1.21.1 NeoForge [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030653365) captured 120 frames.
The [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030650263) passed 1,088 checks with 134 frames. Both personal
barrel captures show six complete rows, with the security tab on the
right edge and the desktop inventory in a separate window.
For each placed device the visual open state
survived multiple recounts and the authoritative count remained one.
After dismissal both devices closed with zero openers. These checks
are separate from the portable item versions.

On Forge 1.20.1, the no-JEI control [52034475276](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034475276) and the original with
JEI [52034478444](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034478444) used different dependencies. The comparison [52036540267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036540267)
correctly rejected them. Keep `mekanism-1.20.1` for the absent dependency
check. Use `mekjei-1.20.1` for matching dependency sets in both clients.

At `94b9437d7` the matching original [52037154727](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037154727) and desktop [52037151258](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037151258)
passed. SIU recorded 1,033 checks and 118 frames. Review [52038252207](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038252207)
paired 104 frames and listed 14 desktop-only captures. Overview 21 shows
both placed storage blocks. All 54 slots and the security control are
visible on both sides. On the desktop the security control attaches to
the title end of the right edge. The neighboring Painting Machine and
Pigment Extractor retain the colored tanks and both control rails.

## Tools, Covers and Gravitational Modulating Additional Unit

These add-ons use the existing JEI, crafting and Module Tweaker paths. Each `mekgear` run checks the following sequence with 60 desktop checks and 13 frames.

* Follow the Osmium Paxel from inventory to its crafting recipe and anvil uses. Keep the tab rail, tool statistics and repair costs readable beside the player window. Close without changing the stack.
* Pick up the blank cover and stone separately. Put both in Character's 2×2 grid. The result and the stored cover now identify stone instead of empty. Taking it consumes both ingredients. Compare the exact stored stack with the server and require the cursor and grid to be clear.
* Use the module key and select the MekaSuit bodyarmor. The module list, Fix FOV toggles and vertical speed scale stay in the original tweaker. Click the additional unit, change Fix FOV and restore it. Verify the installed value on both client and server after each edit. The extra key's translated label is checked, not flight physics.

The Forge capture in [52359380079](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52359380079) placed the additional unit above the base one. The original run had them reversed. The Forge observer now locates the module data in the displayed list before dispatching a real mouse click. The visual pairs below cover both installations. Forge ran at `3c5681677`, NeoForge at `2246d7333`. Tools 10.7.20.86 requires its matching Mekanism release. The separate `mekgearpack` pair keeps ATM10's 10.7.19.85.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52361287508](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52361287508) | [52361281533](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52361281533) | [52362399138](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52362399138) |
| 1.21.1 | NeoForge | [52359374399](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52359374399) | [52359368501](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52359368501) | [52360321277](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52360321277) |

ATM10 file pair

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52359362791](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52359362791) | [52359356654](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52359356654) | [52360165601](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52360165601) |


## Installed Forge and pack-version comparisons

The 1.20.1 runs below use installed Forge 47.4.0. The observer is remapped and the installed mods retain their shipping bytes. The 1.21.1 runs use ATM10 releases. Each row pairs matching machine states, with separate player inventory and independent side controls on the desktop.

### Storage, generators and machine extensions

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52375642878](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375642878) | [52375637936](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375637936) | [52377810805](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52377810805) |
| 1.21.1 | NeoForge | [52374698422](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52374698422) | [52374692286](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52374692286) | [52376120534](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52376120534) |

The Forge desktop passed 1,033 checks with 118 frames at `56bd2f528`. The [same profile without JEI](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375632141) also passed. NeoForge passed 1,088 checks with 134 frames at `35cd8893b`. Compare the Energized Smelter's expanded upgrade panel and redstone controls, the visible selected row of the fission logic adapter, the heat page's exterior tabs and the CNC Lathe's input and output wells. The QIO display retains the four-digit copper count after shrinking. The machine body and the detached player window have separate boundaries.

### Portable devices and Robit

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52375654278](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375654278) | [52377218874](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52377218874) | [52378973462](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52378973462) |
| 1.21.1 | NeoForge | [52374686507](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52374686507) | [52374680867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52374680867) | [52375938425](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375938425) |

Both desktops passed 158 checks with 22 frames. The first Forge observer [52375648523](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52375648523) could not place the real cursor using development field names. The rerun at `a9f6fabc3` used the mapped mouse fields. NeoForge used `35cd8893b`. The portable crafting panel shows the nine emeralds, the JEI transfer stays accessible and the attached controls clear on close. The Robit repair panel retains its two wells, right-facing arrow, result and vertical tab strip. These captures cover UI state and transfer under an integrated server.
