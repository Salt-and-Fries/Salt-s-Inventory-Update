# AE2 wireless access and network instruments

## What runs

The [packaged profile](../../qa/atm/aenet.py) uses AE2, the booster add-on, its dependencies and the diagnostic items where published. It deliberately excludes the wireless terminal expansion. Both the original and desktop clients use the AE2 handheld, a powered access point and a stocked drive in an integrated world. The fixtures keep the grid chunks loaded during Nether travel and remove that ticket after the player comes back. A dimension upgrade alone does not load the grid.

* Install the Infinity and Dimension cards separately. With either card the server and client must agree on the booster and maximum range. Remove each and verify finite range again. The readouts go from 16 m and 8 AE/t to infinite range and 50 or 100 AE/t. The older gray panel has a separate framed linking column. Modern panels keep the connecting arrow inside the frame. The far side of the column and the status text remain visible with the detached inventory.
* With the Dimension card installed, open the linked handheld in the Nether, withdraw iron and put it back. Break the access point in the Overworld. The 1.20.1 clients close the terminal automatically. On later versions the red reason spans two lines inside the empty grid and leaves the full search row available. Verify that the physical cell still has its stock even after its drive watcher disappears, then close and return home.
* [PortableItemSource](../ae2/src/main/java/com/salts_inventory_update/compat/ae2/server/PortableItemSource.java) resolves the physical inventory slot. A charge update can replace the client copy. The client must see the replacement at that address and the server requires the actual originating stack. This protects the held item against a pickup while its menu is active without locking other identical terminals. The rejected pickup, continued protection while connected and unlock on close are explicit checks.

## Wireless results

Each row is a passing original and desktop run plus an aligned comparison. The check counts include other actions in the profile. These are isolated integrated clients. They do not measure dedicated-server latency.

| Target | Original | Desktop | Comparison | Desktop checks / frames |
| --- | --- | --- | --- | ---: |
| Forge 1.20.1 | [51942850128](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942850128) | [51942949563](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942949563) | [51943525991](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943525991) | 76 / 14 |
| Fabric 1.20.1 | [51943683244](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943683244) | [51943679930](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943679930) | [51944551224](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944551224) | 65 / 10 |
| NeoForge 1.21.1 | [51942837193](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942837193) | [51942943471](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51942943471) | [51943693407](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943693407) | 93 / 18 |
| NeoForge 26.1.2 | [51943662404](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943662404) | [51943658796](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51943658796) | [51944699325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944699325) | 92 / 18 |
| NeoForge 26.2 | [51944212973](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944212973) | [51944209846](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944209846) | [51945238176](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945238176) | 73 / 14 |
| NeoForge 26.3 | [51944218963](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944218963) | [51944215944](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944215944) | [51945242074](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945242074) | 62 / 10 |

## Analyser overlay

Crouch-use on the live access point before opening the hand tool. The client must receive all three node positions and at least two links, return to normal stance and keep the world visible with no desktop menu. The comparison shows the three blue markers, white counts and connecting line over the radio, drive and power cell. The hand tool opens its native configuration page. Both pack versions also open and cancel the color picker and provide the separate tick profiler. Neither legacy release includes the profiler.

| Target at `763546436` | Original | Desktop | Comparison | Desktop checks / frames |
| --- | --- | --- | --- | ---: |
| Forge 1.20.1 | [51944799537](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944799537) | [51944796274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944796274) | [51945761447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945761447) | 80 / 15 |
| Fabric 1.20.1 | [51944806547](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944806547) | [51944803098](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944803098) | [51945757814](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945757814) | 69 / 11 |
| NeoForge 1.21.1 | [51944786218](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944786218) | [51944782708](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944782708) | [51945622223](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945622223) | 97 / 19 |
| NeoForge 26.1.2 | [51944793084](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944793084) | [51944789607](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51944789607) | [51945625613](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51945625613) | 96 / 19 |

## Profiling on the two pack versions

At `c6220b314`, click **Start** and verify a job exists on the integrated server. Abort it and verify that no job or completed sample remains. Replace the duration using keyboard input, start a fresh two-second measurement and wait for a valid response from the publisher. The queue must be empty again. The comparison shows the same four time bands, duration field, Start and Abort buttons. The analyser retains the three normal nodes behind its color selector. The test checks the response and lifecycle, without making assumptions about how long a node should take on different runners.

| NeoForge | Original | Desktop | Comparison | Desktop checks / frames |
| --- | --- | --- | --- | ---: |
| 1.21.1 | [51946536983](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946536983) | [51946533429](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946533429) | [51947300721](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947300721) | 108 / 20 |
| 26.1.2 | [51946544112](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946544112) | [51946540529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946540529) | [51947304223](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947304223) | 107 / 20 |

## Universal terminals in equipment slots

The crafting hotkey and right-click can open the same screen with different
sources of authority. In [51956026894](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51956026894) and [51956034088](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51956034088) the desktop lost the
equipped source. The opening stack must stay in its actual Curios slot or
Trinkets belt. Looking for an equal stack in the hotbar would let a player
replace the device, or make the wrong item unavailable.

- With WTLib 15, the equipped route has no vanilla slot index. Use the
  Curios or Trinkets source and keep the selected hand free.
- On newer versions the equipment provider owns the slot. Bind the live
  stack before accepting desktop actions. Exercise the real crafting hotkey
  with the terminal equipped, withdraw and redeposit iron, replace the
  device with a component-identical copy while connected, and reopen from
  the new source. Remove the access point without dropping a block into
  the player's empty hand. AE2 15 closes automatically. Later releases keep
  the red disconnected message and refuse another withdrawal. Count all
  17 ingots on the server and verify that the equipment slot unlocks.
- On 26.2 only, WTLib 26.2.0-beta searches vanilla slots and AE2
  26.2.1-alpha reconstructs a copy in its Curios locator. Both clients
  missed the equipped hotkey in [52025645553](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025645553) and [52025648989](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025648989).
  Keep a vanilla match first. For an equipped fallback, check WTLib's
  active cards and resolve AE2's flat index through Curios' functional
  slots, checking the item and components against the snapshot. Selection
  and charge must apply to the live device. The comparison client confirms
  the miss for 20 ticks before moving the device to the hand. Only its
  screen artwork and in-menu actions provide a baseline for that release.
  SIU must open from equipment. See also [52027632531](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027632531) without WTLib
  and [52027636033](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027636033) without Curios.

The 1.20.1 desktops recorded 33 checks and five captures each. The later
desktops recorded 37 checks and six captures each. The detached grid,
crafting area, selector and upgrade slots retain the native artwork.
On 26.2 the two-line red message fits above the crafting area and the
selector rail stays clear of the grid.

| Target | Original | Desktop | Comparison | Handheld modes |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [52027324047](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027324047) | [52027320632](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027320632) | [52028603168](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028603168) | [51206118755](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51206118755) |
| 1.20.1 Fabric | [52026760122](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026760122) | [52026757049](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026757049) | [52027639426](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027639426) | [51192993969](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51192993969) |
| 1.21.1 NeoForge | [52023806106](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023806106) | [52026790344](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026790344) | [52028607080](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028607080) | [51195544617](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51195544617) |
| 26.1.2 NeoForge | [52023813446](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52023813446) | [52026794030](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026794030) | [52028610805](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028610805) | [51205554692](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205554692) |
| 26.2 NeoForge | [52027593147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027593147) | [52027589053](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52027589053) | [52028599049](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028599049) | [51200148153](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200148153) |
| 26.3 NeoForge | [52025655940](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52025655940) | [52026797287](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52026797287) | [52028614874](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028614874) | [51200154286](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51200154286) |

WTLib 15 cycles modes with a button. Version 19 opens a selector and the
26 series exposes a permanent rail. The shipped 15 and 19 archives include
a WUTSelectScreen class with no callers in either archive. The 26 releases
omit it. The checks use the reachable controls in each release.

### Equipped mode changes

At `a136c7f9a` the player also changes modes through the real controls.
Open from the equipment slot, visit encoding and pattern access, then
return to crafting. Check the selected mode and the same bound device
after each switch. Retain the withdrawal, replacement and offline tests
above. The 26.2 original still needs its documented handheld comparison.

| Target | Original | Desktop | Paired frames | Desktop checks / captures |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [52029002843](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029002843) | [52028999176](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028999176) | [52031093611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031093611) | 45 / 8 |
| 1.20.1 Fabric | [52028995820](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028995820) | [52028992362](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028992362) | [52031097040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031097040) | 45 / 8 |
| 1.21.1 NeoForge | [52029009895](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029009895) | [52029006472](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029006472) | [52031100670](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031100670) | 55 / 12 |
| 26.1.2 NeoForge | [52029018294](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029018294) | [52029013819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029013819) | [52031104766](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031104766) | 55 / 9 |
| 26.2 NeoForge | [52029026670](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029026670) | [52029022637](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029022637) | [52031108320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031108320) | 55 / 9 |
| 26.3 NeoForge | [52029034632](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029034632) | [52029030410](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029030410) | [52031112083](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031112083) | 55 / 9 |

On 1.21.1 the three popups open beside the new left edge. Their buttons
remain outside the encoding inputs and the highlighted choice follows
the active terminal. On 26.2 the mode rail remains available with the
network disconnected. The two-line warning stays inside the storage
area and the crafting controls retain their space below it.

## ME Requester networks

The narrow `aerequests` launches select the same published requester
and AE2 versions as the broad addon profiles. They avoid an unrelated
timeout opening the original Forge 1.20.1 Omni Cells screen ([52047452544](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047452544)).
That failure remains part of the full addon suite. The [portable cell comparison](../../functional-tests/atm-reference/README.md#portable-omni-cells)
documents the missing client inventory, the exact publisher files and the successful
SIU transfers. A timeout with no screen supplies no original frame.

Start with four adjacent requesters powered by a creative energy cell.
The direct block receives an oak log template and a disabled request
for 37 with a batch of eight. The terminal changes the amount to 41
with Enter and enables it. Scroll to the fourth owner, toggle its last
row twice and return to the first. After every edit the fixture reads
each request on the server and checks all three real logs remain in
the inventory. When available, the wireless terminal then disables the
original request without losing the target or batch.

On NeoForge 1.21.1 ([52046320527](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046320527)) and Fabric 1.20.1 ([52046327575](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046327575))
the old desktop cleared the list after a single edit. That reset
the scroll position to zero. A snapshot now identifies each owner by
the native tracker ID, sort key, name and request count. Only changed
owners are sent while those identities remain valid. Removing or
redefining a tracker rebuilds the list. The payload bound applies to
each owner separately. Comparing the three rows, status strips and
scroll rail as one projection passed on these initial pairs.

| Release | Original | Desktop | Pixel comparison |
| --- | --- | --- | --- |
| 1.20.1 Fabric 1.1.4 | [52046330658](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046330658) | [52047440623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047440623) | [52048406496](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048406496) |
| 1.21.1 NeoForge 1.5.1 | [52046324099](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046324099) | [52047437767](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047437767) | [52048403234](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048403234) |
| 26.1.2 NeoForge 1.5.2 | [52047446652](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047446652) | [52047443731](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047443731) | [52048410175](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048410175) |

The interruption sequence renames Warehouse 3 to Annex, filters for
it, removes it while filtered, clears the search, replaces the owner,
cuts power and restores it. Both original clients at `7bbe35614`
([52050749469](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050749469) and [52050743267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050743267)) logged that the terminal still held
cached owners with no power. The corresponding desktops ([52050746311](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050746311)
and [52050740012](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050740012)) cleared the old rows, then restored all four owners
and the initial 41/8 request. The direct block remains editable.
Terminal actions also check live grid membership at the moment of
the edit. These are integrated-server cases, without simultaneous
edits from a second connected player.

Those two desktop captures exposed another issue. Moving the search
field via the AE2 style changed its position but preserved the old
widget width. With the rail hidden it extended beyond the panel.
The follow-up layout resizes the live field with its native insets
and checks its outer hit bounds against the controls and the short
edge of the panel.

### Requester verification after the width correction

| Game and loader | Original | Desktop at `c149dc129` | Paired frames | Desktop checks / captures |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [52051701286](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051701286) | [52051688739](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051688739) | [52052714932](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052714932) | 74 / 19 |
| 1.20.1 Fabric | [52050749469](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050749469) | [52051691865](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051691865) | [52052556118](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052556118) | 74 / 19 |
| 1.21.1 NeoForge | [52050743267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050743267) | [52051694795](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051694795) | [52052552757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052552757) | 90 / 21 |
| 26.1.2 NeoForge | [52051704650](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051704650) | [52051697713](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051697713) | [52052559086](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052559086) | 90 / 21 |

Both original 1.20.1 screens retain a fixed gutter. The NeoForge
desktop now fits the field between the header controls and the
narrow right edge when no track is present. Filtering to Annex leaves
room for the caret. All four originals logged
`Native requester cleared while offline=false`. SIU deliberately
clears offline rows so stale requests cannot be selected. These runs
test four machines and one player, including removal and replacement
of a machine. They do not simulate competing players.

## Applied Flow Analytics

The Flow Terminal controls time buckets through its granularity button.
The publisher uses the wheel for list scrolling. Inspect the real
terminal on a powered network with a drive and cell. Open the copper
entry for a 37-ingot injection, hover the estimate, use Back and
Forward around a second item, and inject another 37 copper. Change the
time bucket from seconds to minutes without reopening the part.

On `4a70863fa` the button hit succeeded, and both SIU screens changed
locally, but the server host retained the previous setting
([52074067594](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074067594) and [52074074053](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074074053)). The publisher sends an AE2 config packet
directly. Only the monitor and emitter were forwarding this packet
through their session. `e35fdf37c` includes the exact terminal menu in
the same dispatch and keeps the original server checks. No new message
type or client-owned setting is needed.

| NeoForge | AE2 / Flow | Original on `4a70863fa` | Desktop on `07a899bb0` | Paired captures |
| --- | --- | --- | --- | --- |
| 1.21.1 | 19.2.20 / 1.21.1-1.0.2 | [52074070822](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074070822) | [52074750353](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074750353) | [52075424164](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075424164) |
| 26.1.2 | 26.1.16-beta / 26.1.2-2.0.1 | [52074077283](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074077283) | [52074753429](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074753429) | [52075427506](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075427506) |

Both desktop clients passed 41 checks and captured ten frames. The
server part must report the new bucket, the details must retain all 74
ingots and the list must resume within one session. Compare
`ae2-flow-restock` and `ae2-flow-longer` for the two refreshes. The
side strip, graph scale and lower summary retain the original layout.
Window controls fit above the graph outside the item banner. Estimates
vary with the elapsed sample time. These short histories exercise real
updates and aggregation without simulating hours of offline storage.

The emitter amount and monitor interval and curve have separate coverage
in `aeaddons` (1.21.1 original [51209170560](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209170560), desktop [52066702166](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066702166),
26.1.2 original [51209176723](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51209176723), desktop [52066708124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52066708124)).

## Resize in another dimension and build from the network

The player takes a wireless terminal into the Nether, changes GUI scale from 2 to 3 and back, and deposits iron. The tests keep the live menu and its address across both changes, check the protected handheld slot and the 17 iron on the server, cut the radio link, exercise the offline state and return home. The desktop inventory stays separate at scale 3. The first 1.21.1 comparison is [52079652721](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52079652721) and [52079649105](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52079649105) at `5af238ac7`. These are the installed AE2 releases for the network tests. The [desktop atlas](ae-atlas.md) exercises a separate distribution.

| Target | AE2 | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | 15.4.12 | [52082098803](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082098803) | [52082095730](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082095730) | 102 / 19 |
| Fabric 1.20.1 | 15.4.12 | [52082105157](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082105157) | [52082102055](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082102055) | 91 / 15 |
| NeoForge 1.21.1 | 19.2.20 | [52081633823](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081633823) | [52081630645](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081630645) | 140 / 27 |
| NeoForge 26.1.2 | 26.1.16-beta | [52080581579](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080581579) | [52080577667](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080577667) | 139 / 27 |
| NeoForge 26.2 | 26.2.1-alpha | [52082112167](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082112167) | [52082108611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082108611) | 95 / 18 |
| NeoForge 26.3 | 26.3.3-alpha | [52082119682](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082119682) | [52082115915](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082115915) | 84 / 14 |

The 1.21.1 pair ran at `7388e48ce` with Applied Construction Sticks 1.2.1 and Construction Sticks 1.5.1. The 26.1.2 pair ran at `fc4895d9e` with 2.0.4 and 3.2.2. The others ran at `39d7b78a4`. The two pack-version comparisons passed in [52082665151](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082665151) and [52081636968](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081636968).

The player links a Diamond Stick to a powered access point and checks the Shift tooltip, changes the options to Left/Right and reopens them. With three cobblestone in the ME grid and none loose, the preview covers both lateral positions. The test checks two actual placements, no vertical expansion and one remaining cobblestone on the grid. Undo with a temporarily bound key restores the world and returns two cobblestone to the player. The grid keeps one and all 17 iron. The fixture restores the key binding. The same interaction driver runs against Refined Storage with separate storage checks ([52080589289](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080589289) and [52080585510](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080585510), 222 desktop checks and 39 captures). This covers network placement and undo. Standalone replacement mode is tracked separately.

Additional original and desktop comparison sheets at `5f0994e50` cover Forge 1.20.1 ([52083540321](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083540321)), Fabric 1.20.1 ([52083543779](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083543779)), 26.2 ([52083547231](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083547231)) and 26.3 ([52083550545](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083550545)). The Forge test uses named copies of the publisher archives on the development runtime. See the [Forge mapping notes](../../functional-tests/atm-reference/README.md) for the QA-only selector translations.

## Applied Flux

Test a charged portable cell, a Pattern Provider with its induction slot, the toolbox, the Accessor where present, and the import, export and storage buses. The [isolated profile](../../qa/atm/aeflux.py) enables the optional import strategy via `enable_FE_pull` on Forge or `misc.enable` on NeoForge. It leaves player and pack settings alone. Earlier [default configuration captures](../../functional-tests/atm-reference/README.md#applied-flux-and-enderdrives) cover the original card and cell path.

| Target | Applied Flux | Original | SIU | Review | Checks / frames |
| --- | --- | --- | --- | --- | --- |
| Forge 1.20.1 | 1.4.1 | [52081295017](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081295017) | [52081291457](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081291457) | [52082133688](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082133688) | 117 / 25 |
| NeoForge 1.21.1 | 2.2.1 | [52083512951](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083512951) | [52083509459](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083509459) | [52084117655](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084117655) | 126 / 28 |
| NeoForge 26.1.2 | 1.1.1 | [52083519847](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083519847) | [52083516075](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083516075) | [52084120906](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084120906) | 126 / 28 |

The named Forge pair ran at `672c5b9f8` and the NeoForge pairs at `5f0994e50`. A configured FE filter is a ghost stack. Earlier tests [52078312436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078312436), [52078318969](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078318969) and [52078325048](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078325048) tried to find a player inventory slot. The fixture now addresses the real bus grid, inspects the energy key, captures the FE tooltip and clears it through the screen. The server checks the installed part and cursor. After [52079642568](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52079642568) exposed a carried upgrade during teardown, the player explicitly takes the induction card out and stows it before dismantling the provider. These checks verify the bindings and card return. They do not measure sustained FE throughput.

## Chemical, Source and Soul keys

| Target | Original | SIU | Review | Desktop checks / frames |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | [52082618646](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082618646) | [52082615535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082615535) | [52083533455](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083533455) | 59 / 10 |
| NeoForge 1.21.1 | [52083493039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083493039) | [52083489705](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083489705) | [52084114357](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084114357) | 81 / 14 |
| NeoForge 26.1.2 | [52082624878](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082624878) | [52082621741](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082621741) | [52083537021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083537021) | 35 / 6 |

The outer rows ran at `d39ebce8a`, the middle at `5f0994e50`. [Carrier checks](../../functional-tests/src/main/java/org/siu/fixture/AeKeyFixture.java) pick up a real item from the inventory, click the catalog and check both the server cursor and physical store before returning the item. The [pinned inputs](../../qa/atm/aekeys.py) differ across releases.

* Applied Mekanistics uses a basic chemical tank. Both versions withdraw 17 units of hydrogen and return them. JEI recipe transfer is a separate check.
* Ars Énergistique 1.2.0 fills a Source Jar with all 17 units. On 2.1.1-beta the original and SIU first timed out in [52082612359](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082612359) and [52082609306](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082609306). AE2 19 caps a normal click at one key unit. The checks require one in the jar and 16 in the cell, then zero and 17 after draining. The localized Source tooltip and correct cell title remain covered.
* Soulplied Energistics 1.0.3 reads 57 Warden Souls through a storage bus on a powered network. Both releases of `SoulContainerStrategy` advertise a nominal five for items from Industrial Foregoing Souls but return no extractable content and transfer zero in either direction. Using a Soul Laser Base item therefore has to leave both item and world storage unchanged. No fillable soul item is available on these pins.

## Construction Sticks replacement

| NeoForge | Revision | Original | SIU | Review | Desktop checks / frames |
| --- | --- | --- | --- | --- | --- |
| 1.21.1 | `d0765fffc` | [52085015759](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085015759) | [52085011462](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085011462) | [52085900286](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085900286) | 149 / 31 |
| 26.1.2 | `a365d218f` | [52084222239](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084222239) | [52084218857](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084218857) | [52085020108](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085020108) | 148 / 31 |

After undoing the linked job, the player equips a fresh, unlinked Diamond Stick with the replacement component produced by the smithing recipe. The options select Replacement and Left/Right. With three spruce planks in the offhand, the preview must pick the two lateral supports and leave the upper one alone. Both supports change, the offhand retains one plank and the two recovered cobblestone join the two from undo, counting drops and inventory together. One cobblestone stays in ME storage. Both releases disable undo for a replacement snapshot.

On 1.21.1 Applied Sticks 1.2.1 intercepts even the unlinked highlight. The first attempts ([52084212341](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084212341) and [52084215626](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084215626)) timed out waiting for the base preview. The checks now read the active job from Applied Sticks on this release and the base preview on 26.1.2.

## Chemical and mixed processing patterns

| Target on `7de58fe19` | Original | Desktop | Comparison | Desktop checks / frames |
| --- | --- | --- | --- | --- |
| Forge 1.20.1 | [52096770468](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096770468) | [52096766905](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096766905) | [52098796444](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098796444) | 93 / 19 |
| NeoForge 1.21.1 | [52096776770](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096776770) | [52096773605](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096773605) | [52098039273](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098039273) | 115 / 23 |

Use JEI at the powered Pattern Encoding Terminal. In Processing mode the crystallizer recipe puts 200 units of clean osmium slurry in the first input and one osmium crystal in the first output. Reopen the same terminal to inspect the saved pattern. The pressurized reaction recipes exercise different arrangements of the slots. One substrate, 50 units of liquid ethene and 10 of oxygen yield HDPE. Two biofuel, 10 water and 100 hydrogen yield one substrate and 100 ethene. The checks inspect the key types, identities and amounts in the server menu as well as the client preview. These are pattern transfers, not a timed processing job.

The Forge desktop originally retained the first assignment and dropped the output ([52091454665](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091454665)). Sending the whole sequence against the same menu revision made the later messages stale. The shared native payload queue in `f19820658` sends one action per tick, retains the head on refusal, prevents close while pending and discards work on rebinding or disposal. Longer action sequences take more ticks. Queue tests are in [52093260995](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093260995). Desktop runs without JEI are [52093275464](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52093275464) and [52095856198](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095856198). The first single-recipe comparisons were [52094384982](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52094384982) and [52092687693](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092687693). Forge also needed the AE2 integration mixin enabled and a recipe category selection that respects JEI's initial Tags page.

## JEI in the wireless desktop

The JEI transfer path now uses the active network menu and its registered recipe handler. Crafting and encoding keep different feedback and packet behavior. A missing recipe must show one publisher tooltip and locate the affected ingredients. The original duplicate appeared in [52092255069](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092255069). The 26.x helper also requires its title flag ([52095838511](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095838511)). The 1.20.1 Fabric builds of JEI lack the newer key usage component. The version-specific tooltip adapter uses the API supplied by each installed JEI.

| Target | Desktop run | Passed checks / frames across the profile |
| --- | --- | --- |
| Forge 1.20.1 | [52098323382](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52098323382) | 1054 / 163 |
| Fabric 1.20.1 | [52095835078](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095835078) | 621 / 83 |
| NeoForge 1.21.1 | [52095940023](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095940023) | 1323 / 200 |
| NeoForge 26.1.2 | [52096454564](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096454564) | 1119 / 170 |
| NeoForge 26.2 | [52096447376](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096447376) | 170 / 35 |
| NeoForge 26.3 | [52096450849](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096450849) | 170 / 35 |

With a powered grid, try a missing diamond block, a compass with four iron and no redstone, then an iron block with all nine ingots available. Clear between transfers. The encoding test requests nine ghost ingredients without spending stock. For ExpandedAE on Forge, a stack of three named raw iron stays at three for processing. Switching to crafting invokes AE2's `PatternEncodingLogic.fixCraftingRecipes`, which keeps the name but normalizes each occupied cell to one. Run [52096280781](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52096280781) exposed the mistaken three-count expectation after changing modes. The revised check verifies both quantities at their respective stages. The Refined Storage transfer checks also passed with the shared network handler on 1.21.1 ([52095842010](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095842010)) and 26.1.2 ([52095845813](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52095845813)), 400 checks and 55 frames each.

These results cover the actions in the installed desktop profiles. They do not establish every addon combination or supply a working original Forge Omni Cells comparison.
