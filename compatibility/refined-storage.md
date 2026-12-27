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

The same preview sequence passed with Fabric at
`603b02b3dbda55cc681785b5b2ff9a920c93938e` on 1.21.1
([51216858186](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216858186) and [51216863904](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216863904)) and
26.1.2 ([51216869569](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216869569) and [51216875263](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51216875263)).

### Nested Grid autocrafting previews

The Grid opens a local amount dialog with its own menu ID of zero.
Its network owner remains the live Grid. Opening the full-screen tree
adds another child. Escape from the tree must return to the same
request, and Cancel from the dialog must restore the same Grid.
By contrast, the Storage Monitor starts a complete native session.
Its preview menu is excluded from desktop block restoration.

The `rsroutes` client attaches an Autocrafter with an oak log recipe
to a Grid and leaves its storage empty. Clicking the craftable output
requests one plank. Both publisher views showed the batch of four
planks and one missing log, and Start stayed disabled. The client
switched to the tree, zoomed in using the wheel, pressed Escape,
restored list mode and canceled. The Grid was still live, both
cursors were empty and the server found nothing in network storage.
This check exercises preview navigation and cancellation. It does
not submit a successful crafting job.

The NeoForge originals ran at `0ba2eff3bdbc3c5e364f37ed38b1f6c8079ffed0`.
The first SIU probe retained a null client while scheduling the case
before startup. At `f8036de823077b4ef6971cf77b8614e1226f2b71` it
resolved the active client at action time.

| Minecraft | Original | SIU | SIU checks | SIU frames |
|---|---|---|---:|---:|
| 1.21.1 | [52051307681](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051307681) | [52051965782](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051965782) | 177 | 27 |
| 26.1.2 | [52051294227](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051294227) | [52051968882](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051968882) | 176 | 27 |

Side-by-side reviews [52052718213](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052718213) and
[52052721365](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052721365) show the matching list and tree,
the disabled Start control and the restored list. These reviews
paired images for inspection before the pixel checks were added.

### Completing a Grid order

The expanded case supplies exactly one oak log to that same network.
Start becomes available. Both clients submitted a request for one
plank, observed the whole recipe batch of four in storage and moved
all four to inventory. The server checked storage before and after
withdrawal, both empty cursors and all 32 unrelated stone. In the
first original-client probes [52053581671](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053581671) and
[52053587719](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053587719), the client sent a click to the
destination while the publisher still considered the craftable
resource hovered. The original reopened its preview. The probe
now moves to the slot and waits for its actual hover first.

| NeoForge at `eafdbf3949b31bee80cc6ed563dab55fa36009ea` | Original | SIU | SIU checks | Paired review |
|---|---|---|---:|---|
| 1.21.1 | [52054212988](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054212988) | [52054209230](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054209230) | 221 | [52055044860](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055044860) |
| 26.1.2 | [52054220312](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054220312) | [52054216762](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054216762) | 220 | [52055048130](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055048130) |

Each run captured 37 original and 38 SIU frames. The reviewer at
`f365ad2af7dc05c5e37d2af5cca29332d7efd4e1` measured zero different
pixels in the preview body (116,644), action strip (19,200) and
output (2,704) for the list, tree, return from the full-screen
tree, restored list and ready state. It also required visible
wood artwork at both recipe nodes. The separate 26.1.2 Grid
output frame revealed a missing automatic pin on SIU despite the
matching preview and confirmed delivery.

### Player and fallback security cards

The first two consecutive permission edits arrived on the same
channel before the first acknowledgment. The desktop deselected
both checkboxes but only saved one. Compare [52052702124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052702124)
and [52052708094](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052708094) with their original controls
[52052705155](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052705155) and [52052711553](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052711553).
The card now queues independent changes, resets and player assignments
in order on its own live session.

The expanded runs above changed Insert and Extract together, checked
the stored permission sets and dirty flags on the held item, reopened
the card, reset both changes and repeated the server and reopen checks.
All other permissions retained their initial values. The ordinary
card also started bound to an offline visitor. Selecting the connected
player changed the stored UUID and kept the permissions. The fallback
card has no player selector. These results established that the stale
italic change markers after editing and resetting were a separate
rendering issue.

RS draws a separate scrolling label created with the checkbox. The
message changed immediately, but that label kept the text captured
when the card opened. SIU now refreshes the scrolling label after
an edit or reset on a hosted card and bounds long localized captions
before the adjacent Reset button. The visual check uses the original
reopened state as its reference for both the immediate change and
the next opening. This catches both stale labels and lost edits.

The first comparison [52056923814](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056923814) found exact captions
but differences inside the checkboxes. The coordinate report
[52057171393](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057171393) placed them at the vanilla sprite's sampling
boundaries. RS draws a 20 by 20 texture over 34 physical pixels.
The samples at offsets 8 and 25 land exactly between source texels.
The reviewer accepts either adjacent source color at these ties only.
It still requires the exact labels, markers, untouched permissions
and every other sampled pixel outside the pointer focus border.

### Picking the right Grid resource

The UI draws the Grid's hover once per frame. On a fast move and
click, RS reused the previous cell. In [52055015641](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055015641)
and [52055018946](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055018946) the probe hovered the log, moved
to the adjacent craftable planks and clicked before another render.
It picked up the log instead of opening the planks preview.

Hosted Grids now refresh the selection from the incoming event.
RS 2 acts on press. RS 3 needs the press for dragging and the
release for extraction. Both use the event position for scrolling.
The hit calculation matches the publisher's nine columns and
one-pixel gaps. It includes partial-row scrolling for storage and
keeps pinned cells stationary. RS still decides the operation,
requested resource and quantity, and its server handles each request.

On 26.1.2 a Grid stayed open behind the crafting preview. The
publisher normally recreates it on return. That left the hosted
Grid with one stored pin and no visible pin row in [52056092445](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056092445).
The adapter now checks the size of the shared pin list during
the publisher's own subscription tick. The list is a retained view.
After a count change the adapter clears the stale hover and asks
RS to update its rows and scrollbar. The desktop tests now require
the automatic pin, drag it out of the pin area, drag the resource
back into the pin row, then remove the manual pin. None of these
operations may extract an item. The final transfer still has to
deliver exactly four planks.

| Target | Original | SIU | SIU checks | SIU frames | Paired review |
|---|---|---|---:|---:|---|
| 1.21.1 NeoForge | [52054212988](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054212988) | [52056089251](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056089251) | 222 | 39 | [52057598469](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057598469) |
| 1.21.1 Fabric | [52056921059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056921059) | [52056917993](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056917993) | 199 | 33 | [52057604866](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057604866) |
| 26.1.2 NeoForge | [52056095739](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056095739) | [52056908978](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056908978) | 228 | 43 | [52057990156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057990156) |
| 26.1.2 Fabric | [52056915116](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056915116) | [52056911961](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056911961) | 206 | 37 | [52058267508](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058267508) |

The 1.21.1 NeoForge desktop and the 26.1.2 NeoForge original used
`e602b3fae64ec1183006ffeb57910c46ae4a0e1a`. The earlier 1.21.1
NeoForge original is the order test above. The other runs used
`eae6f232f42c750c3f0f26024d7b79415c898dc8`. All desktop runs
include the move and click within one frame. Pins are available
only in RS 3.

The four reviews found zero caption changes on the player and
fallback cards for the edited, saved, reset and reopened states.
Every changed checkbox pixel fell on a verified sampling tie.
The first pin comparison [52057732030](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057732030) caught 172 differences
out of 194,400 Grid pixels with pins present. All 172 were in
the pulsing pin icon, which RS animates between 30% and 50%
opacity. The final reviewers require the same silhouette and one
consistent opacity change across every color channel. Both
26.1.2 pairs matched all other Grid pixels, the attached controls,
the automatic and manual pin stacks and the two empty second
rows after removal.

### Live grid gestures and detached inventory

The publisher checks the player slot under its own screen for Shift-wheel.
Separating Inventory removed that hit target. The initial packaged
[51955839392](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955839392) and [51955847031](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955847031) runs stopped at the first deposit
from Inventory. Their matching originals [51955843091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955843091) and [51955850392](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51955850392)
passed the same search, split, single-item, scroll and restore sequence.

Core's optional `DesktopNativeInventoryScroll` resolves a physical main
inventory or hotbar slot through the window actually under the pointer.
The focused menu can handle it. With Inventory focused, only a single
visible eligible menu can receive it. An occupied, active, unlocked player
slot must match a slot in that menu. On RS 2 and 3, Compatibility invokes
the publisher's inventory handler only with Shift and passes the same horizontal/vertical
choice. The server checks the slot, pickup permission and resource before
handling targeted scroll requests. Network-cell scrolling retains its
untargeted packet form.

The first correction exposed a second issue in [52024358705](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024358705) and
[52024361967](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024361967). The network held zero and the cursor held 32 after
withdrawal, but the last row stayed visible. Refined Storage pauses sorting
during a wheel gesture. Inventory or another focused control can receive
the modifier release. Compatibility releases that pause when both modifiers
are up and only sorts if the repository requests it.

Ordinary wheel input on `e56cb8d81` remained available to
[Mouse Tweaks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024352146). The chest moved from 32 to 33
and player stock from four to three. [Without Mouse Tweaks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024355326)
the stacks remained unchanged and the selected hotbar index advanced.

The extended grid check moves Inventory over the grid to prove the covered
slot cannot transfer, then moves it to one side before explicitly focusing
the grid. It checks slot 9 and a detached hotbar slot, Ctrl-wheel pickup,
right-click splitting and reinsertion, an empty search, right-click clear
and the final full withdrawal. A second phase inserts two units of each
of 432 block items through the server storage API. The first smooth scroll
moves 34 pixels, placing the third row under the original pointer. Discrete
scroll moves one row. Checking the settled offset avoids mistaking a
transient animation frame for the final resource. The check withdraws and
returns one unit of that exact item, verifies every server count, then
drains the network. This exercises queued updates across 48 rows. It does
not measure frame time.

The original and SIU runs at `4db79ff475749108a531347352545ca60a8525a2`
exercise the same network and quantity order. Releasing Ctrl promotes the
new single item to the first position. The test checks its new rank and
then checks the original pointed row after reinsertion. Each original
has 44 frames. Each SIU client passed 302 checks with 45 frames.

| Target | Original | SIU |
|---|---|---|
| NeoForge 1.21.1 | [52028829794](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028829794) | [52028826054](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028826054) |
| NeoForge 26.1.2 | [52028836975](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028836975) | [52028833564](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028833564) |
| Fabric 1.21.1 | [52028843665](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028843665) | [52028840496](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028840496) |
| Fabric 26.1.2 | [52028850596](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028850596) | [52028847036](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028847036) |

For placement review use the search and wheel captures. The Inventory
begins to the right of the grid. The overlap test moves it left to
restore access, then deliberately relocks it. The default reset-on-lock
setting returns it to the screen center, so the subsequent load captures
have a focused grid in front of it. The 26.1.2 NeoForge withdrawal pair
shows the same scrolled row, thumb, counts and cell clipping. SIU hides
the resource tooltip while carrying the withdrawn block.

Hosted image comparisons at `dd23e020e4f04dd4b5a04b5e28eb7e0ee196b0e1`
used the above captures for NeoForge 1.21.1 [52030244571](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030244571),
NeoForge 26.1.2 [52030247855](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030247855), Fabric 1.21.1 [52030251670](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030251670)
and Fabric 26.1.2 [52030255240](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030255240). Aligning each original 18 pixels
right and six up gave zero changed pixels across the cells and scroll
area (194,400 sampled), first cell (1,296) and buttons (7,168) for
search, clear, stow and both directions of wheel transfer. The populated
search field matched over 1,332 samples. These comparisons exclude the
desktop frame and detached inventory.

### Grid shortcuts and autocrafter names

The publisher checks the configured physical search key on the screen.
Offering keys only to an already focused text box meant a detached grid
could never receive that shortcut. SIU now forwards the registered key
to the live Grid or Autocrafter Manager. It also forwards the two clear
keys to crafting grids on loaders that register them. The publisher's
Fabric builds omit both clear keys. The tests check that distinction,
temporarily rebind the available shortcuts, press the keys and restore
the user's mappings. Each search box gains and loses focus. On NeoForge,
four stone travel from inventory to the matrix, then into storage,
back through the matrix and finally into inventory. Server and cursor
checks confirm both destinations.

Autocrafter screens also handle Enter and Escape themselves. Delivering
those keys only to the name field lost the save or cancel action. The
base screen, Cable Tiers and Extra Storage now receive the event while
their editor has focus. The tests type “Discard”, cancel and verify the
old title, then save “Copper 19” and verify the client and server titles.

| Target at `6fd3ba5ad1c1a1bc33b81a188fa1deff8a294e43` | Original | SIU | Paired review | SIU checks / frames |
|---|---|---|---|---:|
| 1.21.1 NeoForge | [52043459458](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043459458) | [52043456126](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043456126) | [52044248628](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044248628) | 331 / 50 |
| 26.1.2 NeoForge | [52043466098](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043466098) | [52043462612](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043462612) | [52044252355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044252355) | 331 / 50 |
| 1.21.1 Fabric | [52043473162](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043473162) | [52043469598](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043469598) | [52044698135](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044698135) | 318 / 48 |
| 26.1.2 Fabric | [52043479886](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043479886) | [52043476435](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043476435) | [52044701989](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044701989) | 318 / 48 |

The 1.21.1 NeoForge tier desktop [52043483009](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043483009) passed 511 checks
with 69 frames at the same revision. The paired review [52044713305](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044713305)
uses [52042543181](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042543181) as its original. It includes both add-on name
editors, both advanced filter sockets and the Nether grid's three
tabs. Each tab matches its 1,024-pixel original in all three states.

### Closing the Crafting Grid

Both modern releases support leaving the matrix populated, clearing it
to network storage or returning items to the player. The original
screen does this in `onClose`. Calling `removed` only handles teardown.
The detached route used to ignore the two non-default preferences.

For a user close, the crafting template reads the real RS setting. Its
default (`NONE`) leaves the matrix intact. For either clear destination,
Core waits for earlier slot gestures, verifies the same visible menu and
session and runs one publisher clear in its native input scope. This
sends the registered clear packet before closing the session. Hiding a
persistent window, replacing it or losing the session cancels any waiting
action. The server retains responsibility for item movement. A blocked
mutation queue cannot accept a final edit and is reported to diagnostics.

The original clients at `59f1bfa64` passed all five closes and reopens.
On NeoForge [52045053689](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045053689) and [52045060539](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045060539) captured 54 frames
each. On Fabric [52045067484](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045067484) and [52045074769](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045074769) captured 52
each. The corresponding SIU checks stopped at persistent hiding on
[52045050374](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045050374), [52045057042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045057042), [52045063786](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045063786) and
[52045070962](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045070962). The test sent Escape directly to the screen,
bypassing the keyboard handler that recognizes release. The hold
timer therefore permanently closed the window. The updated probe
sends a physical key press and release on the hosted display and
checks window identity through hide and restore.

The physical key test exposed a separate restore failure at `7755a14d8`.
The server still held the four stone in the hidden matrix, then
discarded the session on resume in both NeoForge runs
[52046340168](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046340168) and [52046343820](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046343820) and Fabric runs
[52046346697](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046346697) and [52046349599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046349599). RS opens the block entity
in `AbstractBaseBlock`. Its block state supplies no reusable menu provider.
The server previously required that provider even when the exact
original block, menu and player were still available.

RS now opts those placed menus into the retained block check. Core
still requires the original block entity, live menu, reach and access.
Grid, Crafting Grid and Pattern Grid also match the menu's grid object.
The network nodes repeat their current `canOpen` checks. The placed
Portable Grid and Autocrafter use their own block validity checks.
Item, card and wireless openings do not gain block access through this
route. The drive probe compares access for a second, non-operator actor
before and after connecting a Security Manager, then replaces the drive
with one of the same type to check that the old session cannot return.

All four desktops passed at `d502b2999dcc84ae76d5ecb351c09ce3703cc89a`.
NeoForge [52048356388](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048356388) on 1.21.1 and [52048359834](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048359834)
on 26.1.2 recorded 400 checks and 55 frames each. Fabric
[52048363346](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048363346) and [52048366727](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048366727) recorded 387 checks
and 53 frames each in the same order. Each retained the exact window
through a physical Escape and restore, then used the configured
destination on X and Escape. In the last trial the first X waited
for the placement acknowledgement. A second X preserved the same
pending request. The server and reopened menu agreed on all four stone.
The three additional placed menus resumed. The real Security Manager
denied the second actor, the old drive could not resume after replacement
and the new drive opened in a fresh session.

Paired reviews at `e2acc9c3d` compared all five reopened states on
each target. NeoForge [52048992378](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048992378) and [52048995921](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048995921),
and Fabric [52048999121](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048999121) and [52049002265](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049002265), each found zero
differences across the 12,960 storage and rail pixels and 28,080 matrix,
arrow and output pixels per state after alignment. The stored stone
changed 686 pixels relative to a neighboring empty cell. The retained
matrix stack changed 722. The inventory return left both cells empty
and the four stone appeared in the hotbar.

### Restoring add-on block menus

The same opening pattern appears in 20 add-on menu classes. The
explicit target list covers seven Cable Tiers machine classes, four
Extra Storage machines, five Step Crafter menus, three Flow Analytics
menus and the Network Energizer. Each checks the corresponding live
block via its server menu. The network providers also apply their
current OPEN permissions. The held upgrade and local editor classes
are excluded.

At `d677b8ca01b89bc3f9b804f28197e9315c366fd3` the 1.21.1 NeoForge
tier profile [52049244288](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049244288) passed 529 checks with 69 frames.
The hidden Elite Interface passed the full server restore check at
the original location, rejected the same actor 32 blocks away, then
passed at the original location again. A Security Manager denied the
guest after connection. Replacing the machine with the same type
invalidated its old window, and using the new block opened a fresh
session. The Elite and Gold Autocrafters retained their own windows.
The 26.1.2 NeoForge add-on profile [52049247470](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049247470) passed 260 checks
with 48 frames, including the Flow Grid, Flow Monitor and Network
Energizer restores. Step Crafter and Step Crafter Manager resumed in
[52049250832](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049250832) with 175 checks and 32 frames.
The matching 1.21.1 NeoForge Step Crafter run [52051738491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051738491)
at `c149dc129786b80c466348b91ce0f5d2a1daa3fd` passed 175 checks and
32 frames. Both machine windows resumed. The pending order of 37
was present on disk and in the restored machine, with four planks
still in the player's inventory.

### Wireless ownership and add-ons

The publisher uses a disabled player-slot index on one menu and a direct
item reference on another. Inferring the item from fields made entering
the Magnet editor fail even though the server received the correct click.
The [source declaration](../versions/native-shared/src/main/java/com/salts_inventory_update/api/desktop/DesktopNativeItemSource.java)
now identifies that exact inventory object. The desktop still checks stack
identity and lock ownership. The tests install Insert, Export and Magnet,
open each editor, select a target, return and inspect the server's item.
They also check all four Pattern Grid modes, Flow Detector, Flow Monitor,
the Flow Grid initial response, and the Quartz Arsenal crafting grid.
NeoForge also opens the Refined Types network energizer.

These SIU runs used `84ad49ed78ea0fae1f8074ff1afbbde465fa6cfa`.
The NeoForge originals used `560c8c14860f5ad5aa7c40b7e75a31073bac9e44`.
The Fabric originals used `98534934f10ac1e6df2356e34fcb068f15a7ba3a`.

| Client | Original add-ons | SIU add-ons | SIU checks and PNGs | SIU held and mounted routes |
|---|---|---|---|---|
| 1.21.1 NeoForge | [51214048884](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214048884) | [51218855347](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218855347) | 118 and 21 | [51218961082](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218961082) |
| 26.1.2 NeoForge | [51214075626](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214075626) | [51218860692](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218860692) | 118 and 21 | [51218979239](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218979239) |
| 1.21.1 Fabric | [51214695414](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214695414) | [51218954589](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218954589) | 109 and 20 | [51218967557](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218967557) |
| 26.1.2 Fabric | [51214688414](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51214688414) | [51218973528](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218973528) | 109 and 20 | [51218985228](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218985228) |

The source lock checks passed on [51218841909](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218841909) and [51218847365](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51218847365).
In the [1.21.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220262553) and
[26.1.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220267606) the marked selector cells,
equipment choices and upgrade rail remain visible. Magnet's Pickup Filter
label and Back both fit. Residual native borders at the equipment junction
and right edge prompted a trim. Both NeoForge clients passed again at
`bb4836db852bc0a408f06c99d6eb738960c2671b`
([51220835454](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220835454) and [51220851430](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51220851430)).
Full-size review caught a two-pixel strip beside each 6×6 mass selector.
The follow-up crop excludes those strips and keeps both hit regions.
At `9e5868ebf1570cd5d5d9fc056a71f09730259120`, NeoForge 1.21.1
([51222786301](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222786301)) and 26.1.2 ([51222792017](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51222792017)) each passed 118
checks and produced 21 PNGs. The enlarged Insert and Export frames show
both blue controls against the neutral panel without the dark strips.

### Linked Construction Sticks

At `8ac1e387e1546fc9c2f97183d359cc169f8a99c8` NeoForge 1.21.1
[52038231579](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038231579) and [52038228085](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038228085) and 26.1.2 [52038237972](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038237972)
and [52038234771](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038234771) exercised the native options and world preview.
The originals captured 20 frames each. SIU captured 21 with 157
and 156 checks respectively. Crouch while binding on 1.21.1 only.
Shift shows the controller link. Change Left/Right and reopen the
six-button dialog before looking at an L-shaped cobblestone wall.

Three blocks are available only through the network. The original
and SIU outlines mark exactly the two horizontal targets. Using the
stick placed both, left the upper neighbor empty and kept one in
storage. Undo, temporarily bound to F7 for the check, returned two
to inventory. The controller link and restriction survived. This route
keeps the publisher's non-container interface and HUD. Comparisons
[52039350399](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039350399) and [52039354126](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039354126) at
`c2f2305f984a9f5cd6cf9ed2fead0b47fa3eeb8d` pair all six stick states.

Both publisher versions store preview positions in a static map keyed
by the player object. Their tick handler drops entries when the stick
is no longer in use. No logout handler was found in the archives.
Retention on disconnect during a live preview remains a possible
upstream issue. The placement checks do not measure retained memory.

### Flow navigation, substitution and the Network Energizer

The 26.1.2 graph capture [52029608235](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029608235) showed only the bottom
half of the Stone icon and title. On a list, SIU removes the original
title to avoid repeating it. In graph detail, that rectangle instead
contains the resource header. Keep the header unmasked while the
publisher is showing details. Route Escape to the graph's own close
action in that state, returning to the list. Mouse Back and Forward
continue through the publisher's controls. The list's Done button is
hidden in details. Clicking its old location was an invalid test.

At `5e56318c46d684d55468c27182737c90827c48a0` the 1.21.1 pair
[52031508779](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031508779) and [52031504906](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031504906) and 26.1.2 pair
[52031515775](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031515775) and [52031512088](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031512088) each captured 28 original
frames and passed 191 SIU checks with 39 frames. The test adds 32 stone
to a live storage network, switches from changed resources to all stored,
opens the graph, goes back, returns to detail with Forward, then leaves
with Escape. The graph shows the full icon, name, axis and Inflow and
Outflow panels. The line shape and estimates vary as the sample ages.
The Pattern Grid also shows the wet sponge recipe and fluid substitution
badge in the tooltip at the encoded result.

Replays [52034882774](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034882774) and [52034885646](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034885646)
at `f074fd5d7e36763b9353c7c53081011b42aa5518` compared the details and
Forward views. Both versions matched every pixel of the 128×40 item
and name rectangle and 300×28 fixed legend after shifting the original
18 pixels right and 162 up. The Stone text has 252 foreground and 204
shadow pixels. The first comparison [52033951154](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033951154) had required pure
white on 1.21.1, which draws the original glyphs in `#fcfcfc`. The
check now recognizes both measured palettes, verifies both exact pixel
counts and still requires every SIU pixel to match its own original.

On NeoForge the Network Energizer's left redstone button changes from
High to Low in a world with no signal. Both the block and the client
control are checked. On 1.21.1 the red bar and tooltip report 1,000
when active and zero while inactive. On 26.1.2 this network has no
energy disk and reports zero in both states. These are publisher
readouts. This fixture does not measure power throughput.

The Fabric comparisons [52039754427](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039754427) on 1.21.1 and [52039751189](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039751189)
on 26.1.2 at `67eb25862274624faadf68c7ec0fac635d11bcca` matched
the item, name and legend on both detail views. The 1.21.1 **list**
was blank even though the Stone button opened the correct graph.
The same problem appears in NeoForge [52036492961](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036492961). The publisher
clips rows against the entire game's pixel height. In an offscreen
panel the resulting scissor hides visible, clickable entries.
SIU now converts the publisher's original viewport into the active
capture's pixel coordinates on 1.21.1. Ordinary screens retain the
publisher's calculation. The 26.1.2 version already draws the rows.

The corrected 1.21.1 desktop at `6fd3ba5ad` passed [52043435673](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043435673)
on NeoForge and [52043439389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043439389) on Fabric. Paired reviews
[52044224514](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044224514) and [52044228218](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044228218) showed zero differences
in the Stone tile (2,300 pixels) and border (2,400 pixels) on first
opening, after Back and after Escape. The rate text drew 192 ink
pixels on both sides. Both detail views preserved the original 5,120
item and label pixels and 8,400 legend pixels.

The same comparisons on 26.1.2 passed for NeoForge
[52044232176](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044232176) and Fabric [52044235322](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044235322). Both retained the
complete tile on each visit and matching detail artwork. This
version uses the publisher's own clipping on both loaders.

| Flow and fluid pattern | Original | SIU | SIU revision | Checks / frames |
|---|---|---|---|---:|
| 1.21.1 NeoForge | [52034866650](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034866650) | [52043435673](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043435673) | `6fd3ba5ad` | 254 / 48 |
| 1.21.1 Fabric | [52038908647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038908647) | [52043439389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043439389) | `6fd3ba5ad` | 236 / 45 |
| 26.1.2 NeoForge | [52034873010](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034873010) | [52040720685](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040720685) | `31e990536` | 254 / 48 |
| 26.1.2 Fabric | [52038901972](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038901972) | [52040727526](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040727526) | `31e990536` | 236 / 45 |

Each SIU run transferred nine iron ingot samples into the Pattern Grid
through JEI. A second transfer used the test recipe for a wet sponge.
It replaced the first two cells with water bucket and sponge samples
and cleared the remaining seven. Clicking the publisher's encode button
consumed one blank medium. The server checked the substitution marker
at ingredient zero, both samples and empty cursor. Cancelling a transfer
into a second grid and then filling it left this encoded pattern intact.
The original comparison starts with the wet sponge samples already set.
It covers encoding, tooltip and visual layout. Only the desktop runs
exercise JEI hover and replacement of all nine samples.

### Block Picker amount and Quartz Arsenal crafting

The Block Picker's +10 button takes an initial value of 1 to 10.
Its amount screen corrects the first delta. The failed checks in
[52033909751](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033909751) and [52033913210](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033913210) expected 11 after one click.
Both fixtures now press +10, check 10, press +1, check 11, then use
Set and read the upgrade on the server. In `rs-block_picker-amount`
the value, six increment and decrement buttons, Reset, Set and Cancel
are visible together. The original amount dialog keeps its own layout.

On 26.1.2 [52034869833](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034869833) taking four planks closed the Wireless
Crafting Grid. The NeoForge energy capability removed the stack and
inserted an updated copy. This invalidated the desktop's exact source
lock. The optional RS 3 integration now follows the publisher debit
for that open menu and inventory reference. It preserves the source
object only when count and every other component match, the exact
requested charge was deducted up to the available amount and the
replacement still occupies that slot. A different item or an
unrelated copy still ends the session. Equipped items keep their
separate Curios tracking.

Originals at `f074fd5d7e36763b9353c7c53081011b42aa5518` captured 33
frames each on 1.21.1 [52034866650](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034866650) and 26.1.2 [52034873010](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034873010).
At `a2c1471119b1d783eaef789208d9e98fb7cea58d` desktop runs
[52036492961](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036492961) and [52036489537](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036489537) passed 229 checks each with 44
frames. Both reopen the charged device, replace it with an identical
copy and verify closure, lock release and the four delivered planks.
In the 1.21.1 comparison [52035725430](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035725430) and 26.1.2
`rs-quartz-store`, the full title, storage rows, crafting matrix, result
and four upgrade sockets fit next to a separate inventory. The 26.1.2
equipment regression [52036496541](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036496541) passed all 176 checks with 15 frames.

The 1.21.1 and 26.1.2 comparisons [52037457054](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037457054) and
[52037453461](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037453461) at `7eb0a402213c41ae3507bcf343713e87e4750c01`
paired the amount and storage frames. Both also repeated the exact
Flow item, label and legend checks with zero differing pixels.

At `b02cd90d5658df5a6dddb44a26d0993228739899` Fabric 1.21.1
[52037663599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037663599) passed 211 checks with 41 captures. On 26.1.2
[52037669765](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037669765) the debit still closed the wireless crafting grid.
The mixin selector had required the Curios integration even for an
inventory item. The Fabric transaction also exchanges the source.
Apply the RS 3 debit wrapper whenever that publisher class exists.
The separate equipment writer continues to require Curios.

### Refined Types storage

The Network Energizer is a separate menu. Refined Types adds four
storage menu IDs over these two versions. Each uses the RS storage
layout and resource update channel. SIU now registers the exact IDs
when available. A missing provider leaves its entry unregistered.
The `rstypes` profile inserts a real resource through the network before
opening the block, so the client sees a half-full gauge on the initial
snapshot. It checks all 45 slots, hovers the gauge, opens Priority,
uses +1 and confirms the change on the server.

| NeoForge | Loaded providers and amount | Original | SIU |
|---|---|---|---|
| 1.21.1, Refined Types 0.3.2 | 32,000 energy, 512 souls, 32,000 Ars Nouveau source | [52040413879](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040413879) | [52040410419](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040410419) |
| 26.1.2, Refined Types 1.0.3 | 32,000 energy, 512 souls, 32,000 Thaumaturge essentia | [52040421129](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040421129) | [52040417725](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040417725) |

At `153b89eea6a1aa7ce388b4f4c98e3ad42de253c7` each original captured
10 frames and each desktop passed 72 checks with 11 frames. These
runs cover one capacity for each provider. The 26.1.2 soul fixture
uses the separately pinned Industrial Foregoing release. These
measurements cover menu behavior, without benchmarking throughput.

The 26.1.2 release supplies translations under `item.refinedtypes.*`
but uses missing `block.refinedtypes.*` keys for storage titles.
Both the original and SIU showed raw keys in [52039729790](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039729790)
and [52039726676](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039726676). On that version SIU uses the matching item
translation only when the block key has no translation or fallback.
Resource-pack overrides and custom names keep precedence. The title
cache follows the active language. The longest label in this set,
“64K Essentia Storage Block”, fits before both title controls.
The related chemical storage regression [52039745257](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039745257) at
`67eb25862274624faadf68c7ec0fac635d11bcca` passed 252 checks with
37 captures using the same gauge fixture.

The explicit title-hover checks [52041006810](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041006810) and [52041009952](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041009952)
at `b85c5d5c5e618ede9db4ee084a35b43034a417f8` passed 81 checks with
14 frames each. Each title fits in full. Hovering the caption, controls
or adjacent artwork produces no clipped-title hint. In
`rs-type-essentia-title` the translated name ends 24 pixels before
the first button and the old translation key stays hidden.

The first comparisons [52042122125](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042122125) and [52042118996](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042118996) found 56
different pixels on the gauge rim in the initial view. The original
cursor was already over the bar and its tooltip covered that strip.
Moving the pointer onto empty space for that capture kept the separate
hover case intact. With originals [52042775874](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042775874) and [52042779036](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042779036),
reviews [52043312773](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043312773) and [52043492372](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043492372) matched all six provider
views. The 11,664 filter pixels, 5,184 initial gauge pixels and 4,896
visible gauge pixels under hover matched exactly. Every fill sample
showed 70 blue pixels in the lower region and zero in the upper one.

### Worn sources and chemical storage

The Curios integration stores the group and slot on the grid's slot
reference. Resolve that reference through the publisher's API and bind a
lease to the exact equipped stack on the server. The monitor publishes
only tasks to its client, so its equipment lock comes from the server's
network item context. Never infer an item from another slot with equal
components. The hosted cases use the second slot, verify the first slot
and selected hotbar slot stay free, close, check release, unequip and
inspect the original item. The publisher's 1.21.1 tag omits the wireless
monitor. Its 26.1.2 tag includes it.

The two SIU clients and the 26.1.2 original used
`fc9aa3d70c5f29ac40d0f171e65bd9d1f3b54f7a`.
The 1.21.1 original used `b248f388a2d3896c359271bf1dea8595055c02a1`.

| NeoForge client | Original | SIU | SIU checks | SIU captures |
|---|---|---|---:|---:|
| 1.21.1 | [51237388745](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51237388745) | [51236438326](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236438326) | 79 | 8 |
| 26.1.2 | [51236428290](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236428290) | [51236433474](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236433474) | 60 | 5 |

The portable battery moves to the right of the grid and the search
field no longer competes with the title. The monitor keeps its separate
scrollable task and detail panes, Cancel and Cancel all. The 1.21.1
chemical blocks share the publisher's chemical menu, including Extra
Disks' 65536B and Infinite variants. Their six buttons, nine filters
and gauge remain intact. No populated chemical network was exercised.
In the 1.21.1 [gauge follow-up](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239082682) at
`0614a539ae5f9ec2b1da53fd20eaac7803678e14`, 83 checks and 12 captures
included hovering each meter. The 65536B tooltip reported 0B of 65,536B
and 0%. Infinite reported 0B without an artificial capacity or percentage.

### JEI recipe transfers

The original publisher handlers know which ingredients are available
on the network and whether the target uses ghost ingredients. Invoke
the approved handler that JEI chose, including its universal adapter
for processing patterns. Preview does not send a request. Clicking
rechecks the live window and runs only within that menu's native input
scope. This also supplies the correct parent for a Ctrl-transfer
autocrafting preview. It does not grant new packet types or permissions.
The native action lifetime checks [51236532534](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236532534) passed at
`ae9aa71fcb1443b107ff43d566db7e1ddd9b3c50`. The integration suite
[51236691069](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236691069) passed at `8159e045a400e77e5f886315cf957a997749cfa9`.

At `00ff89574ef6cbce5c771e9be0565c2f26983f0b`, the hosted browser
selected the iron block recipe, hovered and clicked the transfer button.
The server confirmed nine ghost ingredients with no iron in stock and
nine real ingots taken from inventory for the wireless crafting grid.
The original wireless source remained locked. These actions exercised
the crafting recipe type. They do not establish the other recipe types
or the modifier path.

| Client | 1.21.1 | 26.1.2 | Checks per client | Captures per client |
|---|---|---|---:|---:|
| NeoForge | [51236842737](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236842737) | [51236848839](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236848839) | 132 | 25 |
| Fabric | [51236854111](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236854111) | [51236859441](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51236859441) | 123 | 24 |

In the initial captures, returning from an upgrade editor and opening
the browser again obscured the rightmost upgrade sockets. Automatic
placement now considers both footprints, including tabs, and allows
a left shift that only uncovers more of an already overlapping inventory.
The placement tests [51238352553](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238352553) and NeoForge reruns
[51238357600](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238357600) and [51238362927](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51238362927) passed at
`7922d12a62c7fe98c4bbdd214978980f537dbbd3`. Each client passed 134
checks with 25 captures. Both grid and browser had eight GUI units
of clear space between their outermost edges, including after returning
from all three editors. The inventory behind the terminal could still
overlap, with its right side exposed to bring it forward.

The crafting grid tries network storage first, then scans inventory
directly. That second path bypassed menu slot locks. For the matrix of
the active desktop grid only, skip each locked inventory slot while
preserving the publisher's order. A free copy with identical components
is still a valid ingredient. Ordinary crafting screens keep their
original inventory path.

Additional runs exercised smelting through the processing handler,
stonecutting and smithing, then consumed the spare stack and rejected
the exact source. The fluid pattern uses a water bucket and a sponge
in a test recipe. The server marked the ingredient for substitution.
The hosted image retained the fluid badge and the wet sponge tooltip.
Ctrl-transfer remains outside this check. Original captures at
`0614a539ae5f9ec2b1da53fd20eaac7803678e14` are [51239077551](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239077551)
and [51239072442](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239072442).

| SIU revision | Loader | 1.21.1 | 26.1.2 | Checks per client | Captures per client |
|---|---|---|---|---:|---:|
| `282bd0f99c1c430f6c47e2efda6f517a92d5dccb` | NeoForge | [51240881131](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240881131) | [51240886237](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240886237) | 165 | 32 |
| `4ddabb49ac1646efaa38d9ecc7dc557791422ded` | Fabric | [51242077885](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242077885) | [51242082846](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51242082846) | 156 | 31 |

The newer desktop route leaves the encoded wet sponge in the first
Pattern Grid, opens a second grid and hovers the iron block transfer.
Close the browser without clicking and check that the second matrix
stays empty. Reopen and click. Only the second grid gets nine ghost
ingots. The first still holds the original media and fluid inputs.
At this screen size the browser overlaps the second grid's upper rows
when two grids are visible. Both crafting matrices and the transfer
button remain visible. The single-grid clearance checks still apply.

At `482a4123c8a0bfad7e49474b3ab46cba3e531fd1` Fabric 1.21.1
[52038905186](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038905186) and 26.1.2 [52038898446](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038898446) passed 227 checks each
with 43 captures, including the two-grid checks and powered Quartz
grid debits without Curios. Their originals [52038908647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038908647) and
[52038901972](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038901972) captured 30 frames each. The original client can
only display one grid at a time. NeoForge 26.1.2 [52038912013](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038912013)
passed 245 checks with 46 frames on the same revision.

### Ctrl-transfer from the wireless crafting grid

The `rsaddons` case opens the Quartz Arsenal wireless crafting grid,
closes it, installs an oak pattern on the same network and reopens the
handheld. The initial runs [52052516493](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052516493) and
[52052520077](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052520077) waited for a new craftable
entry on an already open Grid. RS supplies those entries through
`GridData` when the Grid opens. Its live stock updates alone did not
expose the new pattern on these pins.

On NeoForge at `e8e030bfe67e47fccb3576dee1dddfc9d96bc753`,
[52053590536](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053590536) on 1.21.1 and [52053593323](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053593323)
on 26.1.2 each passed 327 checks and saved 55 captures. Ctrl-clicking
the JEI transfer button for a chest opened one request for eight oak
planks. Both previews show two missing logs and Start disabled. Cancel
returned to the same wireless Grid. The server checked the held item's
identity and slot lock, each inventory stack and its components, both
cursors, the empty crafting matrix and empty storage through a second
wired Grid. The ordinary iron block transfer ran afterward. This
probes the SIU browser and publisher handler together. It does not
measure the standalone JEI recipe screen.

Fabric [52055028922](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055028922) on 1.21.1 and [52055031991](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055031991)
on 26.1.2 at `f365ad2af7dc05c5e37d2af5cca29332d7efd4e1`
each passed 307 checks and saved 52 frames. The Ctrl previews showed
the same eight planks, two missing logs and disabled Start. Both
the live owner and server inventory checks passed after cancellation.

### Processing Pattern ingredients

Refined Storage saves an edited ingredient with two operations. The
amount update resets the accepted tags. The second packet restores
the choices from the editor. Rejecting that packet while the amount
was awaiting acknowledgment silently lost the selection. The desktop
now queues the publisher's alternatives packet behind the amount
update on the same live menu. Other amounts keep their usual path.

At `7bbe35614d56831e68a7d77fcdb25264e1b8fa1b` each NeoForge SIU
run passed 315 checks with 53 frames. The two original clients
captured 38 frames each. The original fixture seeds the sand-to-glass
ghost slots. SIU transfers the recipe from JEI. Both then click the
actual ingredient, type the amount, search for `minecraft:sand`
and use the native checkbox and Set button or Escape.

| Minecraft | Original | SIU |
|---|---|---|
| 1.21.1 | [52050768844](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050768844) | [52050765624](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050765624) |
| 26.1.2 | [52050775156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050775156) | [52050771858](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050771858) |

Escape discarded a draft of four with the tag checked, leaving the
original single input and no alternatives. Setting seven with the
tag selected then changing to three retained that selection. Setting
two removed it. A final amount-only change to five kept the tag list
empty. Each operation checked the server amount, exact tag set and
empty cursor independently, then compared the reopened editor state
or resulting client values. In both clients the checked row showed
sand, red sand and suspicious sand under the same tag. The Set,
Reset and Cancel controls stayed clear of the results.

Paired reviews [52051949046](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051949046) and [52051952497](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051952497)
at `f8036de823077b4ef6971cf77b8614e1226f2b71` recorded zero
differences in the amount box, sand icon, query before the caret,
checkbox, tag text, three variants and action buttons in all ten
frames. Each tag label had 628 ink pixels. The check mark had 19
when selected and zero when clear. The first reviewer incorrectly
counted a white focus outline as a check mark. The corrected review
compares the entire outline and counts the tick only inside it.

### Forge 1.20.1

[1.12.4](https://www.curseforge.com/minecraft/mc-mods/refined-storage/files/4844585)
uses a Forge channel, global client parameters and callbacks queued by
screen class. These assumptions are specific to a single current menu.
The [Forge adapter](versions/1.20.1/forge/src/main/java/com/salts_inventory_update/compat/refined/)
binds individual message types to compatible menu classes and routes
them through the authenticated session. Ordered actions use the original
decoders and handlers. Controller authorization still runs in Refined
Storage. Observer callbacks carry the menu that owns the listener even
if another window triggered the update. Each menu keeps its own parameter
values, queued snapshot bytes and screen reference. Ordered snapshots use
24 KiB fragments with a 16 MiB reassembly ceiling per receiving window.
The client can show a local priority or amount page only when its parent
matches the live menu. Delayed crafting responses must match that same
grid and the still-open amount page.

The `rsclassic-1.20.1` fixture uses item placement so Forge reports real
node placement to Refined Storage. It crouches for portable grid placement
and clicks the actual downward connector head on cabled blocks. Its
ordinary grid path inserts 32 stone and takes them back out. Both transitions
check the server's storage cache and cursor. The priority path confirms
the server value and opens a second 1k store without closing the first.
Each must retain its own synchronized priority. The independent original
client exercises the single-window path. The initial Forge layout and
fragment tests passed in [51221792626](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51221792626) at
`9842f1948d242df590258c6f4fdffba41d070280`.

The original Forge run [51223033258](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51223033258)
at `5e59f7cac04a5c352dbd08f472ac210687dcf9a2` and the packaged
run [51224507983](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51224507983) at
`eae463a1b849a2adbf36022ad76f7fc5524d6d7a` passed the 26 block routes.
The latter passed 267 checks. The paired sheets [51225845396](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225845396)
show the 32-stone deposit, extraction and resource tooltip, storage
priority editor, disk rails, constructor controls and grid layouts.
The Forge Grid client factory originally returned no slots while the
server sent 40. It now creates the same initial slots as the server
before the publisher resizes them at screen initialization. The review
also identified an untranslated Interface title and a missing Import
label. The corrected Interface keeps both operation labels. The stepped
lower-right corners of the Crafting and Pattern Grids required an
additional crop beyond these first comparisons.

The expanded original run [51224874076](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51224874076) at
`bc63ac0fa76091ba469f7341f3bf98a0a6b98fe7` captured 35 frames.
The packaged run [51225829664](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225829664) at
`390085693d693225451474917536d39caa167f9e` captured 37 frames and
passed 331 checks. The five additional items were the Filter, Portable
Grid, Wireless Grid, Wireless Fluid Grid and Wireless Crafting Monitor.
Both clients checked the original items after closing. SIU also verified
source locks and that changing one of two identical storage windows to
priority 1 left the independent window at priority 0.

A second Forge pass [51227650597](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227650597) at
`8e16341b503479fdeba29efa6c71da687c05a5ea` passed all 331 checks.
The paired review [51229065945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229065945) covered all 35 original
frames, including the Interface labels, five held items and the
Grid's amount dialog. The remaining stepped frame edge on two
Grid variants prompted a further two-pixel trim in the empty margin
below their controls. The earlier review does not verify that trim.

At `fccb54ae7a21636615f8d341c01d96a2e2b8f937`,
the original [52030047386](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030047386) captured 48 frames and SIU
[52030044094](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030044094) passed 408 checks with 50 frames. The Crafting
and Pattern Grid frames show a continuous bottom edge with the four-slot
upgrade rail, output slot and pattern switches intact. The extended
powered Grid sequence checks search and clear, split and reinsertion,
then Shift-wheel over detached player stock (17 stored to 18 and back)
and Ctrl-wheel over that slot to and from the carried stack (16 stored
and one carried, then 17 and none). A final Ctrl-wheel over the resource
extracts one of 32 stone and a click returns it. RS 1.12.4’s direction flag
for the player-slot message follows the original client, which uses the
opposite sign to the modern protocol. Comparison [52032075454](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032075454)
pairs all 48 original views. The two extra SIU frames record priority
isolation between windows and the final world.

The classic release checks its clear shortcut (Ctrl+X by default) in
every Grid screen tick. That approach assumes one visible menu. A second
grid could react while Inventory or another editor held the keyboard.
The hosted grid skips that physical poll and sends one clear request
through the selected Crafting or Pattern Grid's authenticated input
scope. A focused search field keeps its editing shortcuts. Ordinary
RS screens keep the publisher's poll. The Grid and Crafter Manager also
receive the configured search shortcut (Tab by default) before a text
box has focus.

The expanded Forge profile places four stone in the Crafting Grid,
then holds Ctrl+X while Inventory has focus. The stack must remain.
Repeating with the grid focused must store all four. The first original
[52046310744](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046310744) confirmed the Crafting Grid clear. Its following
Pattern Grid screenshot showed the same four stone still in storage
alongside four newly seeded in inventory. Both grids share a controller.
The revised profile withdraws the original four through the Pattern
Grid's first cell. The clear shortcut then clears a sample and must
leave all four stone in player inventory. Both outcomes use the
publisher's server menu.

The matching SIU failure [52046307432](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046307432) also reached the duplicate
Pattern Grid seed after both Crafting Grid focus and clear checks.
With one shared stack, [52047455389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047455389) passed 439 checks with 54
frames and the original [52047458534](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047458534) captured 52 at
`d4aaceb411dbd18c103b3a92b7094f7579275dd5`. Both loaded Pattern
Grid frames show one stone sample, the button result, Processing and
Exact options and four real stone in Inventory. The SIU inventory
is separate, leaving the publisher's side controls and upgrade strip
attached to the grid. Clearing the sample preserved all four stone.

Paired review [52048775622](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048775622) at `d64483807` found zero
differences across the 28,080 matrix and output pixels in each of four
states. The loaded first cells differed from their empty neighbors by
722 pixels in Crafting and 672 in Pattern. Both fell to zero on clear.
The aligned storage row, Pattern processing and exact-match controls,
encoding button and slots also matched.

### Cable Tiers, Extra Storage, Extra Disks and Universal Grid

`rstiers` covers seven machine families at each of four Cable Tiers
levels on NeoForge and Fabric. NeoForge also opens Extra Storage's two
advanced transfer machines, four crafter levels and one storage block
of each resource type, plus Extra Disks' item and fluid blocks. All
clients bind and open the creative Wireless Universal Grid. The
observer records the actual base wireless menu and Extra Disks' base
storage menus. The Extra Storage 6.1.0 archive is a separate release
for 26.1.2 and is absent from ATM11's lock. Eight separately registered
Extra Storage capacity variants use the same two storage designs.

The original runs [51225570015](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225570015), [51225576492](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225576492),
[51225581243](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225581243) and [51225586921](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51225586921)
failed the expected menu check after completing their captures. In both
Cable Tiers 0.7.1 and 1.0.3 the Disk Interface server constructor and
screen factory have the disk type, but its client constructor passes the
same tier's Destructor type. The original observer now asserts both the
exact wrong client ID and the real Disk Interface screen. SIU corrects
only that constructor lookup and requires the actual Disk Interface ID.
The correction stops applying when the publisher removes the wrong lookup.
The initial cross-target unit checks [51227156650](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51227156650)
passed at `fa275be4bc11d51a198efaf5e1ca79f439718b25`.

The first SIU trial showed that the constructor selector had reached
only the server overload. The corrected selector covers both overloads,
limited to one matching invocation. NeoForge 1.21.1 [51229511172](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229511172)
and 26.1.2 [51229516322](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229516322) at
`757916105682895bbe98f103cc291b2fd1ef0341` each passed 376 checks
with 44 captures. The original 1.21.1 [51229931512](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51229931512) at
`38c705688beda1f58ee1628d1d60bdca12a4931d` passed after moving
the actual pointer over the filter before clicking. The Elite Disk
Interface retains both labeled transfer stacks, direction arrow, filter
rows, buttons and right upgrade sockets. Creative has no upgrade sockets.

The Elite Importer exercise first copies stone to a ghost filter,
returns the source, opens the tag editor with an empty cursor, checks a
real tag and presses Done. The editor runs as a native temporary
dialog. Only its named server response may start that dialog on an
active owning window. Confirm sends the selection before restoring
that window so the packet has the same owner as the original filter.
The packaged runs checked both the selected tag on the server and
the unchanged 32 stone. The 1.21.1 checkbox view matches the original,
including the publisher's clipping of the long first English tag name.

The 26.1.2 original [51231054347](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231054347) at
`3233a9856024ca3d80cd69a8ced186f04700c0a1` confirms the missing upgrade
sockets on the Creative Disk Interface are intentional. The Gold Crafter
keeps the scrollable custom name and Edit control, pattern sockets and
all three side buttons. The Fabric runs on 1.21.1 [51231162969](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231162969)
and 26.1.2 [51231168853](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231168853) at `cd875672dac2a46ca7fb8d2b4b0ad32079ce7f98`
each passed 286 checks with 34 captures.

The Elite Disk Interface check inserts an empty 1K disk, waits for
the network to put it in the output and shift-clicks it back. On
NeoForge the sequence also inserts the 256K Extra Disks and Extra
Storage disks. The server verifies one copy of each output and
compares the returned items, including their components. The
player slots at the same horizontal position are excluded when
finding the input. In [52038918588](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038918588) the driver had tried to click
a detached player slot instead of the machine.

On 1.21.1 NeoForge [52039748360](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039748360) at
`67eb25862274624faadf68c7ec0fac635d11bcca` passed 469 checks with 59
captures. Its original [52040473191](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040473191) at
`153b89eea6a1aa7ce388b4f4c98e3ad42de253c7` captured 56 frames.
On the latter revision 26.1.2 Fabric [52040466948](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040466948) passed 349
checks with 45 frames and [52040470107](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040470107) captured 42 originals.

At `509a84543`, 26.1.2 NeoForge [52044217517](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044217517) passed 511 checks
with 69 frames and Fabric [52044221027](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044221027) passed 359 checks with 48
frames. Both Elite Autocrafter captures show the saved “Copper 19”
caption beside Edit, the separate chain indicator, two rows of nine
pattern slots and the full side strips. On NeoForge the advanced
importer and exporter retain the sample in their last filter socket
without consuming the stack during copy or clear.

Tier originals at `628d778ec` captured the same name editing states
on 26.1.2 NeoForge [52045531152](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045531152) with 66 frames, 26.1.2 Fabric
[52045534216](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045534216) and 1.21.1 Fabric [52045540623](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045540623) with 45 each.

The 1.21.1 Fabric desktop [52045537349](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045537349) at the same revision
passed 359 checks with 48 frames. Cancel preserved the former name,
save changed it on the server and the final tier retained its disk
output and all three wireless transfer checks.

The remaining paired reviews at `2dd67f5ea` cover 26.1.2
NeoForge [52046580326](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046580326), 26.1.2 Fabric [52046583497](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046583497) and
1.21.1 Fabric [52046586262](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52046586262). They include the name edits,
disk output and both states of each of the three Universal Grid views.
Each tab icon matched its original in all 1,024 compared pixels.

### Forge tier and upgrade add-ons

The Forge 1.20.1 path binds 21 Cable Tiers, 14 Extra Storage, 13 Extra
Disks and two Insert/Export editor menu IDs. Universal Grid uses the
shared Grid menu with its own settings and tag packets. The Insert and
Export factories use an empty opening buffer for a held upgrade and
carry the grid and socket when launched from the grid. Only that empty
case becomes a standalone editor. Both editors need the inventory row
selectors in their content. Removing those rows also removes the
controls for assigning destinations.

The originals [51231092914](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51231092914) at
`cd875672dac2a46ca7fb8d2b4b0ad32079ce7f98` and [51232333481](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51232333481)
at `b2fae70afd11413b5d323f17bf5254d97f065d0d` include the selected
Insert and Export controls in the second run. The packaged check
[51233402803](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233402803) and focused suite [51233408998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51233408998) passed at
`3ae48c1576fbc986925a96cd43967586f57a30f8`. The packaged client
recorded 363 checks and 42 captures. Both held editors locked their
sources and persisted the first selector. Export's green number and
Insert's green check, the disabled red crosses, NBT toggles and
separate upgrade sockets match the original screens. The Requester's
amount field remains below its filters. The wider Ultra Interface
keeps its four upgrade sockets outside the right edge. The Elite
Interface copy and edit action changed the server-side ghost amount
from 32 to 33 without taking any of the 32 stone in inventory.
The extended original [51235076650](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51235076650) at
`e45d4e350c5105b96110eb826454a68cc21aae23` recorded 41 captures.
The open amount dialog matched the field, focus, value 33, item icon,
six increment and decrement buttons, Set and Cancel.

The Forge Universal Grid mode button previously closed the desktop at
the first switch [52031042277](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031042277). After applying settings, its publisher
closed the current grid and looked for a wireless item again with a
separate hotkey search. The desktop already owns an exact inventory
slot. Reopen that item on the server in the current session transition,
retaining the publisher's binding and access checks. Suppress the extra
client hotkey only for this detached inventory route. Compare the three
modes in the original [52030661250](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030661250) and on SIU
[52033888626](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033888626) at `39c3238429b2311185803f2420af144b241105d5`.
The desktop passed 384 checks and captured 46 frames. The crafting
view has a full 3×3 matrix and result, the sorting and mode controls on
the left, and the four upgrade and two additional sockets on the right.

With two bound Universal Grids in the hotbar [52036500487](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036500487) at
`a2c1471119b1d783eaef789208d9e98fb7cea58d` passed 415 checks and
captured 50 frames. Pressing 2 selects the second grid on the server.
It keeps the lock and receives each mode change. The equally bound
first item stays unchanged and unlocked. After closing, pressing 1
restores the first slot on the server.

The first Forge disk test [52039337833](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039337833) found that direct block
placement skipped the Forge placement event for Cable Tiers subclasses.
Using the same placement path as their RS base also powered all three
destructors. Each mined one dirt support. Both [52040463517](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040463517)
and [52040460041](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52040460041) already show three dirt in storage before the
wireless travel check. The out-of-range message appeared correctly.
The test stopped because storage had to be empty before sending stone.
The three specific destructor fixtures now use bedrock, keeping the
empty-storage requirement intact.

Forge original [52041936917](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041936917) at `f97c3368a` captured 57 frames.
Desktop [52042910015](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042910015) at `8b608eadb` passed 470 checks with 58
captures. With the transmitter disabled, the Nether player was refused
and the server confirmed storage stayed empty. Restoring power allowed
the same bound grid to deposit and recover all 32 stone. The disk
output and return checks also passed. In Extra Storage's advanced
importer and exporter, copying the carried stack into the bottom-right
filter and clearing the sample retained all 32 items. Both captures
show the full two rows of filter sockets and four upgrade sockets.

Paired Forge review [52043935092](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043935092) includes disk output, both
advanced filter states, the three Universal Grid layouts, both
long-range transfers and the selected slots of the two upgrades.

On Forge 1.20.1 the 1.1 transmitter add-on checks power and range
when `NetworkItemManager.open` runs. Its mixin does not continuously
revoke an open session. Universal Grid 1.1 inherits the publisher's
`WirelessGrid`, whose network lookup still requires a loaded dimension,
chunk and node. SIU keeps that distinction. The Nether run exercised
disabled opening and recovery. The open-session behavior follows from
the publisher code and was not measured by cutting power mid-transfer.

The initial Forge JUnit discovery [52031487990](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52031487990) used the patched
Minecraft archive. The legacy compatibility test task now uses the full
source-built ModDevGradle artifact. [52034415117](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034415117) at
`593073be2ba1fcf850c0c5be7198bf99dce72ba3` ran 12 RefinedClassicTest
checks on Forge and 16 RefinedLayoutTest checks on each of Fabric
and NeoForge for both 1.21.1 and 26.1.2. All 76 passed, none skipped.

### Interdimensional Wireless Transmitter

The add-on handles active status with its own menu and update path.
A scoped update binds that data to its matching desktop session. The
original 1.21.1 reference shows the inactive state. In the powered
fixture the SIU window shows Infinite and the publisher's antenna.
The redstone control remains on the left. With no signal, choosing
High and then Low stopped and restarted the transmitter. Both the
client menu and the server block were checked after each change.

The later tier runs carry a bound Universal Grid into the Nether while
keeping the Overworld network loaded. Deposit 32 stone through the
long-range antenna, remove the antenna and try to take the stack. Even
while the original list still displays its cached stone, the server
must leave the inventory and cursor empty and keep all 32 in storage.
Replace the antenna, withdraw the stack, return it to inventory, switch
to crafting, then monitoring, then the normal grid and return home.

Before the fix, reopening a tab could toggle the source closed
[52029623530](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029623530). A later attempt [52033891714](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033891714) opened the monitor
but left the player without tabs. The monitor receives only tasks on
open. Request its source once the native input frame can queue the
publisher's ordered update after the previous switch. Resolve the tab
request against the original item on the server. Check ownership of
that same physical stack on both sides before checking the tab layout.

| NeoForge | Original at `ca4ee272f2f90106a68e77d0c0b9bfef36b62c9a` | Desktop at `33d03808fd38341a32464831aa6fd935673afdc7` | Comparison at `a2c1471119b1d783eaef789208d9e98fb7cea58d` |
| --- | --- | --- | --- |
| 1.21.1 | [52029619805](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029619805) | [52035324095](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035324095) | [52036530391](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036530391) |
| 26.1.2 | [52029628308](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52029628308) | [52035320687](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035320687) | [52036533600](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036533600) |

Both desktops passed 455 checks and captured 57 frames each. All three
32×32 tab icons matched their originals in the deposit, offline and
reconnected views after a shift of 34 pixels right and 182 up. The
crafting frame keeps the complete matrix and result while the monitor
keeps the scrollable task list and both cancellation buttons. In both
layouts the tab rail ends above or beside the separate player inventory.

The additional comparisons [52038255199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038255199) and [52038258240](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038258240) at
`8ac1e387e1546fc9c2f97183d359cc169f8a99c8` measured the same icons
in the crafting, monitor and regular grid views. All three icons
matched in each view after offsets of (+34, −178), (+226, −154) and
(+34, −182) respectively. Fabric desktops [52037430674](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037430674) and
[52037438647](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037438647) at `7eb0a402213c41ae3507bcf343713e87e4750c01`
passed 341 checks with 43 frames each. Their 1.21.1 and 26.1.2
originals [52038221753](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038221753) and [52038224759](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038224759) at
`8ac1e387e1546fc9c2f97183d359cc169f8a99c8` captured 40 frames each.

Fabric comparisons [52039369413](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039369413) and [52039373249](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52039373249) at
`c2f2305f984a9f5cd6cf9ed2fead0b47fa3eeb8d` repeated the six
transmitter and tab checks. Each of the three 32×32 icons matched in
all six states on both targets.

The NeoForge tier runs also changed priority from zero to one on the four
finite item and fluid blocks from Extra Storage and Extra Disks. Each
dialog opens over its own menu, confirms and returns to the same
session, and the server reads the chosen priority. Forge 1.20.1 at
`f074fd5d7e36763b9353c7c53081011b42aa5518` passed the corresponding
original [52034879477](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034879477) and desktop [52034876221](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034876221) with
49 original frames, 408 SIU checks and 50 desktop frames. The paired
review [52036536959](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036536959) includes the four Priority screens with the
value, increments, decrements, Set and Cancel visible.

Originals at `78053380fe60f9fba4619533549d9c14936e9eb5` cover
the [Forge creative variant](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239574893),
[51239565114](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239565114) on 1.21.1 and [51239570022](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51239570022) on 26.1.2.
The Forge client [51240437813](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240437813) at
`c85f290e981bf51823a6388a138c7aa17a345a89` passed 372 checks and
saved 43 captures for the older tier profile. It opens the separate
creative transmitter. Redstone transitions apply to the newer add-on.

| Tier suite at `282bd0f99c1c430f6c47e2efda6f517a92d5dccb` | 1.21.1 | 26.1.2 | Checks per client | Captures per client |
|---|---|---|---:|---:|
| NeoForge | [51240890951](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240890951) | [51240895348](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240895348) | 392 | 47 |
| Fabric | [51240900216](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240900216) | [51240905102](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51240905102) | 302 | 37 |

## Step Crafter and player inventory placement

The initial NeoForge runs [51253790906](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253790906) and [51253796078](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253796078)
reproduced a player inventory covering the middle of a populated Crafting Grid.
The default drag lock had kept the new inventory out of position selection.
An unpinned inventory can now use free space beside the grid when first added,
including the case where the new container itself opens the inventory.
The fit uses visible rectangles including attachments, the detached hotbar
and offhand transforms. It keeps the ordinary centered inventory when there
is no collision or no complete alternative position. It never moves an
already visible inventory to accommodate a new grid. Explicit pinning,
moving and locking still override automatic placement.

The [placement tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51253786087) on `e0f26198`
cover edge clearance, transformed HUD, competing attachments, no-space
fallback and the ordinary centered inventory. The checks run in real
clients are what caught the default lock outside that geometry helper.
Revision `f4d0a3790bf72ccf33dc640e38b7f4a94eacf39d` passed
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255026209) and
[26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255031768), each with 151 checks
and 32 captures. The `rs-step-delivered` frames show all crafting
cells, the left toolbar, the order tooltip and four oak planks in the
separate inventory. Both clients leave eight GUI pixels between windows.

Fabric at `5fa1b9f644d1cb9287c32105613b38a9e09203b6` passed the same
151 SIU checks and 32 captures per client, with 31 captures per original.
On 1.21.1 [52028652401](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028652401) and [52028648672](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028648672) show the oak pattern's
11/48 thresholds, the Set button and the delivered four planks. On
26.1.2 [52028659641](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028659641) and [52028656087](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028656087) show the 37-plank task,
unavailable ingredient warning and both cancellation controls. The latter
SIU pattern editor capture caught a dark backdrop without the fields
despite successful input and a confirmed update. The follow-up check
waits for rendering and requires visible numeric text inside the two
pattern fields and all three requester fields. On the repeat runs at
`dd23e020e4f04dd4b5a04b5e28eb7e0ee196b0e1` both Fabric clients
passed 156 checks with 32 frames each. The pattern editors in 1.21.1
[52030241228](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030241228) and 26.1.2 [52030237708](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030237708) show 11 and 48,
the oak planks icon and the complete Set button. Comparisons
[52032082180](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032082180) and [52032078784](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52032078784) at
`ff104faee7498dd95622f7b2b79f3c5f2f10474a` each pair all 31
original views. The sheets show the 11/48 pattern, 11/48/7 requester,
37-plank order with a missing log, both cancellation controls and the
complete upgrade bank outside the detached inventory.

### Saving orders and reopening a world

The first restart runs [52033327495](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033327495) and [52033330875](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033330875)
lost the 37-plank order. Another run [52035329714](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035329714) restored
the already finished order for four instead. The monitor still offered
Cancel in that case. Counting rows alone would have missed the stale job.

At `a2c1471119b1d783eaef789208d9e98fb7cea58d` the original
1.21.1 [52036507171](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036507171) and desktop 26.1.2 [52036510454](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036510454)
both had one pending order of 37 before disconnect. The server marked
the chunk clean. After shutdown, reading the saved region before the
next login showed zero tasks. Both clients then loaded zero. In the
original 26.1.2 [52036513829](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036513829) the region contained 37 and
the same order was restored. Desktop 1.21.1 [52036503907](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52036503907) had
37 pending in memory, 4 on disk and the stale quantity after rejoin.
The discrepancy was already present before the next login.

Step Crafter encodes its task list into the machine's block data.
Changing the network queue did not flag the owning chunk for a save.
The optional integration now marks the server block changed when
adding, cancelling or removing a job, changing its state or producing
an output. It leaves repeated waits for the same missing ingredient
alone. The publisher still owns the order, serialization and crafting.

For a repeatable desktop check, finish the first batch, withdraw its
four planks and flush the world while the second order is still a
preview. Require a clean chunk, then press Start. No new machine,
pattern or material is supplied. Leave and reload the same save. Read
the server's live queue, the amount in the closed region file and the
restored queue independently. Verify the original player, no stale
sessions, an empty cursor, exactly four delivered planks and no logs.
Finally cancel the 37-plank order through the monitor. The original
comparison follows the ordinary save schedule without the extra flush.

At `7eb0a402213c41ae3507bcf343713e87e4750c01`, NeoForge 1.21.1
[52037397881](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037397881) and 26.1.2 [52037401457](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52037401457) both recorded a clean
checkpoint, one pending order of 37 with the chunk now dirty, one
stored amount of 37 in the region, and the same order after rejoin.
The player still had four planks and zero logs. Storage was empty.
The reopened monitor showed 37 at 0%, a missing input and both
cancellation buttons. The server confirmed cancellation. The shared
save and rejoin utility also passed the Forge Dank regression
[52035358046](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035358046) at `33d03808fd38341a32464831aa6fd935673afdc7`
with 134 checks and 17 frames.

Fabric 1.21.1 [52038240939](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038240939) and 26.1.2 [52038246773](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038246773) at
`8ac1e387e1546fc9c2f97183d359cc169f8a99c8` passed the same clean
checkpoint, disk amount, restored job and cancellation checks. Each
of the four desktop runs passed 171 checks with 32 captures. Original
1.21.1 [52038243734](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038243734) retained 37. Original 26.1.2 [52038249323](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52038249323)
lost the job. It logged 37 pending in a clean chunk, no encoded order
on disk and no job after rejoin. That original reference remains a
failed check and independent reproduction of the publisher defect.

## Limits

These profiles isolate the menu and its direct dependencies. They do not
establish full-pack playability, dedicated-server behavior, performance,
or visual acceptance at other GUI scales. Forge evidence for RS 1.12.4
and its add-ons is confined to the profiles and actions above.
For manual follow-up, drag a filter across the edges of a populated grid.
In two overlapping terminals,
change a storage priority and start and cancel a job. Resize while an
item is selected and inspect the narrowest view, scrollbar limits,
tooltips, task names and resource counts. Verify the original source item
and network state after closing and reopening.
