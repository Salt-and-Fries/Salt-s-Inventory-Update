# Refined Storage integration evidence

## Scope

ATM10 8.8 uses [Refined Storage 2.0.9](https://github.com/refinedmods/refinedstorage2/tree/v2.0.9).
ATM11 1.0.0 uses [3.2.1](https://github.com/refinedmods/refinedstorage2/tree/v3.2.1).
The isolated NeoForge profiles stage the exact pack lock entries in
[refined.py](../qa/atm/refined.py). [fabric.py](../qa/atm/fabric.py) pins the
publisher's Fabric [2.0.9](https://modrinth.com/mod/KDvYkUg3/version/PMoDGaFz)
and [3.2.1](https://modrinth.com/mod/KDvYkUg3/version/kRu67Bk2) builds and
checks the archives before staging. The original client loads no SIU mods.
The SIU profile checks the loaded packaged artifacts and opens through the
same block interactions or held items. Each run uses a new integrated world.

## Native window ownership

[RefinedLayout](refined-storage/src/main/java/com/salts_inventory_update/compat/refined/RefinedLayout.java)
keeps the publisher's resource rendering, card permissions, gauges, virtual
cells and search field. The first player row after `resized` determines the
vertical cut. The disk, battery and upgrade columns remain attached, with
original hover and input coordinates. The narrow machines wrap their side
buttons in reading order. The autocrafter name and its Edit control stay
together. The player's normal inventory stays separate. The wireless upgrade
editor is the exception because its marked player-shaped cells select
automation targets. A click toggles a target without transferring the item.

- `RefinedWindows` binds publisher codecs to specific menu types. A grid
  receives grid operations. A detector receives ghost resource edits. A
  monitor receives task controls. Session ownership, menu validity and the
  publisher's permissions remain in force. The client decodes responses for
  the originating menu even when another window is foregrounded.
- A grid may receive resources outside the menu tick. The watcher hooks keep
  its identity for that callback and restore the previous scope afterwards.
  Grid pin and task watcher APIs specific to RS 3 live in the 26.1.2 port.
- A priority edit writes two different properties over one channel. Both
  actions must reach the server in order while the local amount screen is
  active. The parent grid or storage window owns the dialog and resumes
  after confirmation. An unrelated native screen cannot claim that session.
- Security cards allocate their real player slots via the publisher's resize
  path before SIU validates the initial slot count. Pattern Grid slot
  visibility reads the block entity on the server. A client-side property
  cast used to fail there.
- The Flow Grid requests statistics only while it sees its own active
  menu. It checks again when its server work queue drains. The two short
  scopes verify the exact owner, including when applying the resulting graph
  to the requesting screen. A closed menu cannot inherit a later response.
- A wireless editor replaces its parent's menu. The Back control invokes
  the addon's own return action. The old menu must never commit a cursor
  after a replacement took ownership.

## Hosted checks

Each main profile on `9c672e84d14e32551efb56b9266efb0ed94e2dcb` recorded
214 passed checks and 29 PNGs. The 18 block routes are the controller,
item and fluid storage blocks, disk drive and disk interface, interface,
network and wireless transmitters, relay, detector, security manager,
autocrafter and its manager, autocrafting monitor and four grids
(regular, crafting, pattern and portable). The fixture powers a real
network. It deposits and extracts exactly 32 stone through the first
virtual cell and checks storage plus the cursor. It sets and clears a
detector ghost filter, changes a priority and checks both server values,
and selects processing, stonecutting, smithing and crafting in turn.
Each mode checks the active matrix on the client and server.

| Main profile | Original | Packaged SIU | Compared captures |
| --- | --- | --- | --- |
| 1.21.1 NeoForge | [51212096007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212096007) | [51212430091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212430091) | [51213740226](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213740226) |
| 26.1.2 NeoForge | [51212101183](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212101183) | [51212366797](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212366797) | [51213745137](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213745137) |
| 1.21.1 Fabric | [51214061996](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214061996) | [51212373454](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212373454) | [51216114909](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216114909) |
| 26.1.2 Fabric | [51214089336](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214089336) | [51212379060](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212379060) | [51216121258](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216121258) |

The separate `rsroutes` profiles open the importer, exporter, external
storage, constructor, destructor and storage monitor. The other six cases
use a security card, fallback security card, regulator upgrade, handheld
portable grid, wireless grid and wireless autocrafting monitor. Wireless
items are bound by crouch-using a working transmitter. Closing verifies
the item and its binding on the server. Each run below recorded 128
passed checks and 14 PNGs on `9c672e84` (NeoForge) or `5b91e234` (Fabric).

| Additional routes | Original | Packaged SIU | Compared captures |
| --- | --- | --- | --- |
| 1.21.1 NeoForge | [51206749035](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206749035) | [51212435905](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212435905) | [51213757354](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213757354) |
| 26.1.2 NeoForge | [51206755102](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206755102) | [51212384530](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212384530) | [51213764625](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51213764625) |
| 1.21.1 Fabric | [51212840616](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212840616) | [51212850002](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212850002) | [51214701145](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214701145) |
| 26.1.2 Fabric | [51212884645](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212884645) | [51212894682](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51212894682) | [51214706692](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214706692) |

The NeoForge and Fabric comparisons include the portable battery restored after
the first comparison, complete mode tabs and both scroll areas in the
monitor. The priority dialog retains its original buttons. The desktop
suppresses generic tooltips with a carried stack. The comparison also
identified edges belonging to the removed inventory on the crafting and
pattern grids and Security Manager, and a duplicated border around the
monitor task list. The subsequent trim includes geometry tests for the
scrollbar, final mode button, fallback card, task selectors and Cancel.

The next `rsroutes` revision at `0d8b0a462d050756210c668564ee328bcf917ffa`
adds a storage monitor linked to a real autocrafter. The monitor requests
oak planks with a known pattern but missing ingredients. This checks the
publisher's amount dialog, server-calculated preview and return to play
without a leftover desktop session. The NeoForge originals and SIU builds
passed on 1.21.1 ([51215141275](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215141275) and [51215147109](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215147109)) and
26.1.2 ([51215152115](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215152115) and [51215158377](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215158377)). Each SIU launch
recorded 134 passed checks and 15 PNGs. The focused layout checks also
passed at [51215135108](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51215135108).

## Limits

These profiles isolate the menu and its direct dependencies. They do not
establish full-pack playability, dedicated-server behavior, performance,
or visual acceptance at other GUI scales. Refined Storage 1.12.4 uses
a different menu and channel model and is outside the above evidence.
For manual follow-up, use a populated network and check grid search,
filter drag, recipe transfers and stack splitting. Bind and reopen a
wireless screen after changing dimensions. In two overlapping terminals,
change a storage priority and start and cancel a job. Resize while an
item is selected and inspect the narrowest view, scrollbar limits,
tooltips, task names and resource counts. Verify the original source item
and network state after closing and reopening.
