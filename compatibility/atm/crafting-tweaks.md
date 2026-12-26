# Crafting Tweaks

## Layout and input

The SIU-free [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892663655),
[NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171950447),
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51171956111)
and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892666623)
workbenches put three buttons beside the 3×3 grid. The desktop draws
the same 16×16 atlas regions at 18-pixel intervals outside the frame.
Rotate, balance and clear follow the input rows. Opening the recipe book
moves the column to the right edge. Closing the book returns it to the
left. The separate Inventory remains available for output and returns.

The 1.20.1 rotation pair shows the two five-brick stacks in the second
and third positions. The 26.3 balance pair shows the same totals in the
first and second positions. On the [26.3 Fabric book capture](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51893629319)
the tabs, recipe grid and opposite control column remain visible together.
Shift-clicking the relocated top button moves the two stacks back. On
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894183600)
the `table-buttons` and `table-hotkeys` frames show that switching modes
removes the column without moving the workbench or leaving active clicks.

Minecraft 26.3 uses SDL button values. The attachment now compares
against Minecraft's input constants for both primary buttons and
secondary output clicks. It also honors the publisher's option to
hide the standard recipe book button. The existing Core suppression
rules let other mods retain their own independent preference.

## Hosted checks

The [fixture pins](../../qa/atm/craftingtweaks.json) cover six releases
on Fabric and Forge or NeoForge. The two pack targets use the locked
Crafting Tweaks and Balm files. The other profiles use checked publisher
archives. Use `tweaks-<version>` or `tweaks-<version>-fabric` for the
desktop, with `reference-` prepended for the SIU-free screen.

* Begin with seven and three bricks. Check balance, rotation and clear
  on the client and server. Repeat with real Kuma mouse and keyboard
  bindings. The test restores each binding after delivery.
* Fill all 36 slots and spread ten bricks over nine cells. Ordinary
  clear must leave the inputs in place. Shift-clear must produce exactly
  ten dropped bricks before the fixture restores the original inventory.
* A brick on the cursor blocks crafting. Right-clicking the output with
  an empty cursor consumes 16 of 17 logs for 64 planks. Clicking again
  with the full stack preserves both cursor and input. Normal primary
  clicks and secondary clicks with stack crafting off each consume one.
* Clear the remaining logs after crafting planks. While a source lock
  protects the six logs, refill must leave the workbench empty. Once
  unlocked, restore one log and then all six logs. Crafting Tweaks 21.x
  and later use the publisher's server refill handler.
* Reopen the workbench in hotkey-only, button-only and disabled modes.
  Verify accepted controls and unchanged stacks for inactive controls.
  Check that the guide reappears after restoring the preference.

The initial [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892647655)
and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892650754)
checks uncovered a version difference in the test's cursor expectation.
Core 1.20.1 keeps a copy of the player's cursor in each session. The
fixture checks that copy against the authoritative stack, including count
and components. Later releases require the session's temporary cursor to
be empty after a mutation.

The workbench checks passed on `97b889e7c` with 120 checks and 13 captures
on 1.20.1 [51894177393](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894177393) and [51894174313](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894174313).
Versions with server refill recorded 129 checks and 14 captures on
1.21.1 [51894180480](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894180480), 26.1.2 [51894183600](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894183600) and
26.3 Fabric [51894186923](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894186923). These runs predate the Character,
two-table and Extended Crafting tests.

### The older workbench

Crafting Tweaks 18.2.9 provides two refill keys but replays clicks against
the original screen in `ClientProvider.refillLastCrafted`. This cannot
target a separate SIU session. For Minecraft 1.20.1 only, a server-side
result slot remembers up to nine single-item copies at the moment a
player takes a crafted result. A refill matches the items and their tags
against that player's unlocked inventory and uses normal slot insertion.
When replacing an unrelated input, full storage leaves the input in
place. There is no forced drop. The client cannot supply a recipe, an
item or a count.

The memory belongs to the particular result slot. This keeps two
simultaneous workbenches independent. Closing a workbench also releases
its memory, so a fresh table starts without a previous recipe. The
`table-refill-reopened` check requests that action on a newly opened
table with different ingredients and verifies that they stay put.

## Choosing a grid

Crafting Tweaks normally gets the active menu from the player. SIU can
keep several tables open and a separate player inventory. The hovered
player stack identifies a source, but it cannot tell the server which
table should receive it.

* Character's own input and result cells use its 2×2 grid. The publisher
  provides shortcuts there and hides the three workbench buttons.
* From a bag or hotbar stack, a focused eligible table receives the
  command. Without one, an open Character provides its own grid. A
  closed Character never receives commands from inventory shortcuts.
* The client sends a session and an inventory index. On the server the
  selected menu must still be available. The publisher's registered
  grid must match the expected size and first slot for that menu.
  Workbenches and Character start at slot 1. A transfer or
  compression resolves that index to the actual player's slot in this
  menu and checks pickup permission and item locks. Shift-transfer
  considers only additional unlocked stacks with matching components.
  The upstream message handlers run with this menu selected temporarily.
  The previous selection is restored even if a handler fails.

The fixture exercises all four Character cells with balance, rotation
and clear. Its log recipe checks the 64-plank cursor and one remaining
log. A second scenario uses two adjacent workbenches. It requests three
bricks for the first and Shift-transfers the remaining seven to the
second, then compresses one iron block and decompresses the entire
stack. Both tables, the player's 2×2 cells, cursor, storage totals and
the server's selected menu are checked after each operation. A separate
check issues Transfer Stack with only Inventory open. In the protected
source scenario a fourth stack of four bricks stays in its leased slot
through both direct and bulk transfer.

The [1.20.1 Forge Character frame](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896859187)
shows the 64-plank cursor and a single log left in the top-left cell.
The [26.3 Fabric paired frame](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896855968)
shows three and seven bricks in separate workbenches. The lower table
has the green focus indicator, with its buttons clear of Inventory.
[1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896849693)
also passed this sequence on `62fac8578`. These three captures predate
the additional protected sources and the 1.20.1 refill path.

The more demanding workbench checks on `af861e320` passed on 1.20.1
[Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897801774)
and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897804958)
with 189 checks and 19 captures each. The refill frame shows six logs in
the upper-left corner, four planks ready to take and the previous stack
of 64 stored. [1.21.1 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897808245)
and [26.3 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897811371)
also passed on that revision. [26.1.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897930769)
passed on `a8a05c7fa`. These three runs recorded 186 checks and 19 frames
each. The 26.1.2 paired view shows the four protected bricks still in
the first storage row after transferring the other seven.

The remaining seven workbench profiles recorded 186 checks and 19
captures apiece. On `06f091100` these were
[1.21.1 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899562214),
[1.21.11 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899566275)
and [1.21.11 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899570054).
On `9a1e5ede8` these were
[26.1.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901669043),
[26.2 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901655097),
[26.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901664715)
and [26.3 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901660533).
The 1.21.11 Fabric transfer view shows both clear columns, with the
second between the Inventory and its workbench. The 26.2 NeoForge
refill view shows the six logs, pending four planks and stored 64.
These runs predate the opted-in AE2 implementation.

## Extended Crafting

[The expanded checks](extended-crafting.md) include the Crystaltine recipe, live automation and Quantum Compressor ejection alongside the eight provider layouts below.

The [1.20.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896750681)
and [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894875559)
have eight provider layouts. Both Basic variants and manual Advanced
place their controls on the left. Basic Auto and manual Advanced use
the 10-pixel-wide artwork. Advanced Auto starts two rows lower on the
right. Both Elite and Ultimate variants align with the first row on
the right. Preserve the actual publisher widgets, including the narrow
column that extends into the left edge of the Advanced texture. A hosted
press routes the chosen action to the screen's session. The original
handler remains responsible for presses outside SIU.

The [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894878963)
and [initial desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894882487)
both lost six columns. Crafting Tweaks 26.1.2.4 supplied 25, 49 or 81
cells in the corresponding JSON but omitted dimensions. The loader
kept the 3×3 defaults and rejected all six records. Compatibility fills
the dimensions only on this release, only for those named publisher
records with the expected cell counts and both defaults intact.
The provider still handles registration, mode and disable preferences.

The joint `extcraft` profiles retain the fifteen original menu checks
and require balance, rotate and clear through the projected widgets
on all eight tables. Each starts with stacks of seven and three bricks
at opposite corners. Checks require five per corner, then five in the
adjacent perimeter cells, then ten returned to inventory. The fixture
checks every other cell, cursor and server state after each press.

Registering these actions as ordinary desktop payloads incorrectly
substituted an empty opening buffer for the publisher's block-position
data. The [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896740612)
and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51896744319)
clients disconnected opening the first table. Adding the handler to
the native transport instead preserved the original opening data.
All 267 checks and 25 frames passed on [1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897434772)
and [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897437856)
at `448f4c5a3` and on [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897151564)
at `ee58345ec`. The 26.1.2 log no longer reported invalid grid sizes.
The rotated Advanced frame still exposed a thin strip of the original
white bevel below the third icon. The revised layout separates the
three widget rectangles from the adjacent machine body.

The follow-ups passed the same 267 checks and 25 captures on
[Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898324500)
at `04f760fc5` and [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898154725)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898151573)
at `df03ab561`. All three `ec-advanced_table-rotate` frames now show the
buttons fully inside the desktop frame, with a continuous gray area
below the column. The Advanced Auto frame keeps its vertical offset
and the Ultimate Auto frame leaves the gauge, memory selectors and
two outputs clear of the new column.

## Applied Energistics 2

Crafting Tweaks ships two disabled provider definitions for AE2.
`craftingtweaks/grids/ae2.json` and `ae2_wireless.json` each set
`enabled` to false. The [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898548179)
and [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51898551797)
therefore retain the two small native arrows and no extra column.
The mounted terminal has nine crafting slots starting at index 41,
the charged wireless item at index 2. Both match the provider files.
The separate Wireless Terminals add-on opens its own WCTMenu, outside
the publisher's exact class-name matches.

Neither pack override enables these providers. To compare the optional
configuration, the hosted fixture copies both installed records into
`config/craftingtweaks/grids/` with only `enabled` changed to true.
It invokes the publisher's config loader, removes its temporary copies
and reloads the untouched directory after the second round. The actual
mod never writes player configuration.

The original [1.21.1 trial](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899915506)
stalled on Balance. Crafting Tweaks 21.1.11 reads the vanilla
`Slot.container`, which AE2 19.2.20 sets to a zero-slot placeholder.
At `299a419b6` the [1.21.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900857640)
confirmed that all nine slots have that empty backing container,
each button exists at its published hit target, and the actual 7 and 3
brick stacks stay unchanged on both client and server after Balance,
Rotate and Clear. The [26.1.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900861219)
uses the real slots. The same presses redistribute the stacks to 5 and
5, rotate one position and return all 10 bricks to the player.
Both desktop tests require the working behavior.

The [initial desktop trial](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900523519)
had no Crafting Tweaks widgets after loading the providers. AE2 rebuilds
its embedded widget list separately. The desktop now reads visibility,
alignment, offsets, dimensions and both sets of icon states from the
enabled provider. It anchors the controls to the live first slot.
When no provider matches the exact menu type and nine matrix slots,
the window has no Crafting Tweaks attachment. The server validates
the same provider and indices again. On older releases it exposes the
terminal's own inventory adapter to the grid handler only for the
duration of an authorized command. No ordinary AE2 menus are changed.

The hosted client requests Unlock before dragging a locked title and
restores the lock on close. The default case splits
four ingots into two stacks and uses the native return arrows. In the
wireless case the second return increases the drive stock from 17 to
21. With the provider enabled, clearing ten bricks must return them
to the player. Inventory shortcuts must respect the locked terminal
and the add-on opt-out. A positive transfer must move six ingots from
Inventory to the matrix without modifying the drive.

The first 1.21.1 desktop run showed that some Balance operations can
mutate a stack count without notifying the wireless host. The legacy
bridge now writes changed stack counts through the real inventory and
the test closes and reopens the wireless terminal before Rotate.
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902821438)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51902826114)
at `0de0b8ca5` each passed 300 checks with 29 captures. Both preserve
the 5 + 5 split on reopen and return the bricks to Inventory. The
detached player inventory leaves room for AE2's original toolbar,
search, matrix, two arrows and the three optional buttons beside the
first column. Dragging preserves their relative positions and click
targets. The 1.21.1 desktop visibly clipped the wireless heading,
while the mounted terminal repeated the crafting panel caption.
The original screens both use AE2's localized “Terminal” above
the search results and “Crafting Terminal” above the matrix.

The release endpoints at `99bd592ac` also exercised both providers.
The [Forge original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903218744)
retains 7 + 3 after Rotate. The [1.20.1 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903228440)
rotates 5 + 5 to the second and third cells, preserves the two wireless
upgrades, and keeps both native return arrows visible. It passed 303
checks and recorded 29 frames. The [26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903214088)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903223816)
both rotate those five-brick stacks to the same cells. The desktop
passed 300 checks and recorded 29 frames. The Forge remap receipt now
includes the two AE2 dependencies alongside both Crafting Tweaks
inputs, and 26.3 uses the NeoForge minimum required by this AE2 build.

At `2a890f5e9` the [1.21.1 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903864447)
and [26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903868199)
each passed 316 checks with 29 frames. Both the mounted and wireless
windows show the short, localized “Terminal” above Search, without an
ellipsis. All five desktop controls fit before the native hammer. Both
provider modes check the rendered width, the heading and control
clearance after dragging. The replacement applies only to unnamed
base crafting terminals. Add-on subclasses and custom names retain
their own titles.

At `493a7879d` both additional releases exercised mounted and wireless terminals
with each provider disabled and enabled. The [Fabric 1.20.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938450267)
keeps the 7 + 3 split in the wireless Rotate frame. The [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938446998)
moves the two balanced stacks to cells two and three and retains the upgrade
column. The [NeoForge 26.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938457032) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938453643)
show the same 5 + 5 result after rotating the mounted grid. The return arrows,
hammer and tooltip remain distinct from the desktop controls.

## Desktop evidence by release

Each linked run includes the workbench, Character, two open tables,
protected inventory, cursor handling and keyboard and mouse bindings.
Counts are passed checks followed by captured frames. The six entries
marked AE2 also exercise the mounted and wireless providers, first at
the published default and then with the provider explicitly enabled.
The other six exercise the same core actions without AE2 installed.

| Minecraft | Crafting Tweaks / Balm | Fabric | Forge or NeoForge |
| --- | --- | --- | --- |
| 1.20.1 | 18.2.9 / 7.3.44 | [51938446998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938446998) 319 / 29, AE2 | [51903228440](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903228440) 303 / 29, AE2 |
| 1.21.1 | 21.1.11 / 21.0.68 | [51899562214](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899562214) 186 / 19 | [51903864447](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903864447) 316 / 29, AE2 |
| 1.21.11 | 21.11.5 / 21.11.9.1 | [51899566275](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899566275) 186 / 19 | [51899570054](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899570054) 186 / 19 |
| 26.1.2 | 26.1.2.4 / 26.1.2.16 | [51901669043](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901669043) 186 / 19 | [51903868199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903868199) 316 / 29, AE2 |
| 26.2 | 26.2.0.4 / 26.2.0.10 | [51901655097](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901655097) 186 / 19 | [51938453643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51938453643) 316 / 29, AE2 |
| 26.3 | 26.3.0.2 / 26.3.0.4 | [51897811371](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51897811371) 186 / 19 | [51903223816](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51903223816) 300 / 29, AE2 |

On 1.21.11, the Fabric `table-hotkeys` and NeoForge `table-buttons`
frames show the same grid bounds and book control, with the three
buttons present only in button mode. The NeoForge 26.2
`table-transfer-all` frame shows the 3 + 7 split, four protected
bricks left in Inventory and the second table focused.

The Forge and NeoForge endpoints exercised the earlier terminal title
code. The stricter title and control bounds checks ran on the two pack
releases. These focused runs predate [station integration](crafting-stations.md).
That provider uses the publisher's own widgets and has separate evidence.

After the station routing change at `3863002a4`,
[Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907935793)
and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907940992)
Extended Crafting each passed 267 checks with 25 frames.
The [NeoForge 26.3 workbench and AE2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51907945530)
repeat passed 316 checks with 29 frames, including the stricter title
checks and both provider settings.
