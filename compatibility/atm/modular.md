# Modular Routers and Mekanistic Routers

[Staged versions and menu IDs](../../qa/atm/modular.py) cover the two ATM pins,
Modular Routers 12.1.1 on Forge 1.20.1, and 26.2.0.1 on NeoForge 26.2.
Only ATM10 adds Mekanistic Routers 1.2.0 and Mekanism. The publisher's
energy distributor menu has no underscore after `module`. It has no
equivalent in this Forge release.

## Screens and gestures

Use the server's original router, module or smart filter menu. Keep the
router's buffer, upgrade sockets, module row, warning, eco and redstone
controls. Maintain the module color, ghost positions, targeting buttons,
direction pads and numeric editors. Remove the original inventory rows
and duplicate heading. Move Help and Back from opposite ends of the
heading into a small right gutter, retaining their native hit regions.
Give mounted modules and their filter children the localized installed suffix.

An installed editor must lead back to the same block and module. A held
module locks the actual source stack. Middle-click resolves the slot at
press time, including immediately after dragging, and only opens a real
module or attached smart filter. Validate each transition against its
parent's locator. The 26.x item handler may return a copy, so the
filter's socket identity determines the relationship. A module setting
cannot replace its target or upgrades. A Mod Filter change writes only
the new list to the current source stack and returns that list to the
same authenticated editor. A hidden editor applies its latest reply when
visible. Forge uses the original protocol-2 decoders and NeoForge uses
the typed publisher codecs.

The original hover path draws a highlight followed by a wrapped message.
Let the editor draw its own highlight. The message must pass through the
desktop tooltip layer or the crop cuts it off. Keep the native text,
color, border, line breaks and pointer-relative placement. Flip at the
viewport edge. The hosted driver checks the dark panel and bright text
past the outer edge as well as the actual button state.

## Evidence

* Original `e9b0acf7` [51288746988](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288746988) on Forge, [51288730919](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288730919) on 1.21.1 and
  [51288739553](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288739553) on 26.1.2 captured 26, 31 and 27 frames. The probes use
  block and held openings, install a Puller, enter a nested smart filter,
  return twice, and read the router and filter data on the server.
* The first Forge desktop [51284944269](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51284944269) exposed missing router mixin
  registration in the packaged Forge manifest. At `1d84e2d3`, [51287618797](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51287618797)
  passed 245 checks and captured 27 frames. Comparing `mr-help` with
  the unmodified client revealed the clipped text described above.
* On 26.1.2, desktop [51288722876](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288722876) at `e9b0acf7` passed 259 checks and
  captured 28 frames. The paired help captures show the same complete
  text beside the cyan slot highlight. No player slots bleed through the
  recolored panel. On 1.21.1, [51288715091](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288715091) showed that earlier publisher
  versions use a null list for the highlight. Only the populated call
  should enter the tooltip layer.
* `6b4746c0` confirmed the fix on Forge [51290133639](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51290133639) with 246 checks
  and 27 captures, and on 1.21.1 [51290120643](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51290120643) with 291 checks and 32
  captures including the Mekanistic Routers module editors.
* Upstream [file 8281270](https://www.curseforge.com/minecraft/mc-mods/modular-routers/files/8281270)
  on NeoForge 26.2.0.90 fails before reaching a world. Both isolated
  original [51285698132](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51285698132) and initial desktop [51285991057](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51285991057) fail when the
  event bus tries to reflect `ContainerScreenEvent.Render.Foreground`.
  The 26.2 adapter replaces only the obsolete help registration with
  `ScreenEvent.Render.Foreground`. Embedded screens use the translated
  labels pass and invoke the same help provider. This correction does
  not establish a matched 26.2 original.
* The same file next called the removed `EditBox.setFilter` method in
  [51288707602](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51288707602). Only the publisher's own `TextFieldWidgetMR` regains
  its configured predicate. Replacement, insertion and deletion validate
  the proposed text including selection and length limits. At `1647b2b8`
  [51293021679](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51293021679) passed 263 checks with 29 frames. Flinger rejected malformed
  input and the server received speed 12.5. The help text stayed visible
  past the right edge. The sibling 26.1.2 captures were used to compare
  artwork because the 26.2 original could not start.

At `0027735a` the 1.21.1 run [51299246011](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51299246011) passed 293 checks with
32 frames and the 26.1.2 run [51299253935](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51299253935) passed 261 checks with 28
frames. The taller nested Mod Filter used to cover the top row of the
inventory when opened from an installed Puller. Both runs verify
`mr-inventory-clear` before any user drag. The `mr-nested` captures
show the full inventory below the taller editor. This adjustment applies
to default placement on growth, preserving user positions.

## Smart filter dialogs and Sync Upgrade

The Regex, Inspection and Sync screens have no menu and use the original
publisher UI. A middle-click in the installed Puller must open its current
sample even after moving the parent. Resolve that sample from the
synchronized module slot, retain its hand or router locator, and release the
old parent before presenting the dialog. Escape asks the server for a
fresh module. [52048390112](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52048390112) exposed both the retained and the replacement
parents on 1.21.1. The current check requires zero desktop sessions while
editing, exactly one on return, saved data in the requested slot and an
untouched original filter.

Modular Routers 13.2.7, 26.1.2.2 and 26.2.0.1 use the stack's regex
list as mutable screen state. Clearing the empty default on reply throws
`UnsupportedOperationException` in `RegexFilterScreen.resync`. Start
these editors with an independent mutable list. Forge 12.1.1 already owns
its copy.

* On `c67de9cbf`, Forge 1.20.1 passed [52049815190](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049815190) (41 native captures)
  and [52049811814](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049811814) (305 desktop checks, 42 captures). In the Inspection
  pair, the Durability >7% rule, add and delete controls and Match Any
  remain in place. The Sync Upgrade pair both show 3 selected on reopen.
* On 1.21.1, original [52049789680](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049789680) failed `mr-filter-sync`. The first
  regex row stayed blank after Add on both installed and held filters.
  The independently reopened, populated editor could append a second row.
  Desktop [52049786347](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049786347) passed 350 checks with 47 captures. The first row
  now shows `.*iron.*` and a live delete cross. Both `mr-append` frames
  show iron and gold in order. Both Mekanistic Routers editors also
  changed their stored settings on the server.
* Original 26.1.2 [52049796515](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049796515) calls the new installed Mod Filter
  “Air (installed)” and fails to open the installed regex dialog. The
  client's router block entity lacks the filter that the menu displays.
  Using that menu's copy let SIU open and edit it in [52049793329](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049793329). The
  restored parent still lacked the edit. On the server, 26.x returns
  a snapshot of the installed module. Dirtying the router after changing
  that copy leaves its socket unchanged. On the two 26.x pins the server
  checks permission, reach, socket and item, applies the list to the
  current sample and writes the module back through the live locator.
  The packet cannot replace the underlying module or its other samples.
  At `7bbe35614`, [52050733904](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050733904) (26.1.2, 318 checks and 43 frames) and
  [52050736962](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52050736962) (26.2, 322 checks and 44 frames) passed all three installed
  dialog edits and both held filters, including close and reopen.

### Installed list edits

In [52051310781](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051310781) and [52051317414](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051317414) the independent handheld trial counted
two sets of five diamonds. Resetting its fixture on each tool change
kept the conservation and server assertions intact. On 1.21.1,
[52052696371](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052696371) at `8cfac6568` passed 368 checks with 51 captures. In
`mr-nested-added`, the Minecraft row, delete icon and arrow all sit
inside their original control bounds. The old title bevel had bled
into the transparent margins of Back and Help. The desktop now takes
their whole 16 by 16 source rectangles above the old heading, keeping
their hover outlines. Both first use and reopen check the installed
caption and click the complete original arrow.

On 26.1.2, [52052699257](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52052699257) exposed a separate stale snapshot. Mod and Tag
editors populate their lists and construct outbound edits by copying
the source stack when the screen is created. The client's router
reported Air, so pressing Add failed while encoding the update. The
first correction supplied the real stack at open in [52053570117](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053570117) (336
checks, 47 frames) and [52053572953](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52053572953) (340 checks, 48 frames on 26.2),
both at `e8e030bfe`. The follow-up moved decoding into SIU's own
client menu factory, keeping third-party opening bytes out of scope.
It reads a server-provided sample for an installed editor and leaves
the ordinary held menu with the publisher. Edit replies reflect the
live stack after the server's own save.

The Forge original [52051314087](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52051314087) on `0ba2eff3b` and SIU [52054186534](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054186534) on
`eafdbf394` have 45 and 46 frames respectively. All 323 SIU checks
passed. Both nested Mod Filter editors show the Minecraft entry beside
the red delete cross, five inactive rows and the same sample and Add
button. SIU separates the inventory and shifts the Back arrow into
the gutter. The Filter help text remains legible beyond the right
edge. The same revision passed the installed and held editor checks
after moving decoding to the client menu factory on 26.1.2 in
[52054189780](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054189780) (336 checks and 47 frames) and 26.2 in [52054193027](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52054193027)
(340 checks and 48 frames).

### Sparse filter slots

In [52055022500](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055022500) (26.1.2) and [52055406120](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52055406120) (26.2), a Tag Filter copied
to the fourth cell of a module would not open. A Mod Filter occupied
the first cell, leaving cells two and three empty. The menu still
showed the right positions. Reconstructing the module with
`nonEmptyItemCopyStream` moved the Tag Filter into the second slot.
The server then rejected an open for what it saw as an empty cell.
This could also select a different filter if other entries followed.

The persistent component already records the slot index. Network
serialization also preserves the empty positions. The fix reads all
positions of the FILTER component on releases 26.1.2.2 and 26.2.0.1.
The same handler reads the 54-cell Bulk Filter. The augment component
keeps the publisher's path. Menu authorization still requires an exact
socket match. The server check serializes and decodes the installed
module and compares all nine entries with the live menu. The Bulk
Filter trial places a diamond in slot 17, checks the first slot stays
empty, reopens and clears the filter, and counts the original samples.

The 26.1.2 desktop in [52056641407](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056641407) at `c1a6a3e8b` passed all four
installed Tag and Bulk Filter checks before its later held chooser
failure. The reopened diamond occupies the last cell of row two.
The original five diamonds, Tag Filter and Bulk Filter remain in
the separate inventory. The installed Tag Filter shows all six
diamond options above that inventory.

### Long tag choices

The same check with a diamond sword exposes 11 tags on 1.21.1
([52056638044](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056638044)) and 12 on 26.1.2 ([52056644498](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056644498)). The original menu
draws rows nine onward over the player slots. The sword in the
inventory partially covers the lower choices. Clicking the final
choice still saved `c:tools/melee_weapon` in both originals. These
runs then failed at the unrelated regex reply and installed
Mod Filter update, respectively. SIU [52056635082](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056635082) and [52056641407](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52056641407)
correctly separate inventory, but the final options used to have
no reachable hit target. Wheel input left the list at the top.

The selector now keeps eight complete rows and uses the original
buttons, in order, with a narrow pair of page controls for longer
lists. Wheel input over the list moves one row. Choosing a tag closes
the dropdown and returns to the same Add control. Short lists keep
their full-width buttons. Resizing reattaches the option widgets when
the sample remains unchanged.

At `adf082d5a`, [52057336856](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52057336856) exercised both paging arrows, wheel
input and the bottom choice on 26.1.2. In `mr-tag-bottom` the last
label and its beveled button are completely visible above the lower
border. The server saved that choice. The run then exposed a separate
failure when the player tried to save a seventh distinct tag.

### Filter list capacity

The three NeoForge releases store Tags, Mods and Regex patterns in
`ModDataComponents.FILTER_STRINGS`. Both its persistent list and its
packet codec accept six strings. The Add callbacks built an oversized
copy that failed when encoding `modularrouters:filter_update`. The
screen now disables Add once its sixth row is filled and refreshes
that state on a server reply. Deleting an entry frees the space. The
Regex editor also accepts Enter directly in its text field, so that
path checks the same capacity before sending. The stored lists, their
order and the publisher's wire format stay unchanged. Forge uses a
different protocol and already checks the limit.

The first capacity run [52059252640](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52059252640) still let Add through because
the shared mixin declared a remappable shadow on multiple target
classes. The publisher's `deleteButtons` field now has an explicit
unmapped name. The trial confirmed six tags remained on the server
after the rejected packet, then deletion and replacement worked.

### Inspection comparisons

This list uses a separate component that accepts more than six rows.
In the original 26.1.2 capture [52058885026](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058885026) the text for Durability
above 13% covers Match Any even after scrolling. The later installed
Mod Filter encoder error is unrelated. The same overlap on SIU in
[52059252640](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52059252640) made the sixth Delete control remove the 12% condition
instead of the last one. The original seven conditions had reached
the server before this mismatch.

The Inspection dialog now shows six labels at a time with page controls
next to Match Any or Match All. The wheel acts only over the list.
The displayed rows are a read-only snapshot refreshed on input and
server replies. Delete sends the selected row's absolute index through
the original editor. The underlying comparisons retain their order and
the publisher still owns the match mode and item update.

The 26.1.2 desktop passed 485 checks with 72 frames in [52060229891](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060229891)
at `52cdb886c`. The full Tag, Mod and Regex lists each show six
Delete controls and a disabled Add button. The server kept all six
entries after the extra click and the Regex Enter attempt. Removing
tag six and saving its replacement kept the same sword in inventory.
In `mr-inspect-scroll` the 8–13% rows align with the original six
Delete controls, the match button is clear, and only the up arrow is
active. The trial used both arrows and removed the 13% entry. The
server retained 7–12%, in order, with Match Any still selected.

The other desktops at `52cdb886c` completed the same routes where
available. The Forge original [52060790348](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060790348) on `ba94ddbb6` completed 47
captures. Its four full-width sword choices in `mr-tag-options` remain
legible at the same width on the desktop.
On 1.21.1 the final melee tag is wholly visible above the inventory.
On 26.2 the last inspection condition remains inside the list, aligned
with its Delete control. Both 26.x releases passed the sparse-slot
serialization and installed filter round trips.

| Runtime | SIU | Checks | Frames |
| --- | --- | ---: | ---: |
| Forge 1.20.1 | [52060240148](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060240148) | 334 | 49 |
| NeoForge 1.21.1 with Mekanistic Routers | [52060233463](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060233463) | 450 | 63 |
| NeoForge 26.1.2 | [52060229891](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060229891) | 485 | 72 |
| NeoForge 26.2 | [52060236710](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52060236710) | 489 | 73 |

## Limits

These are isolated hosted clients. They do not establish performance
under pack load, dedicated-server simultaneity, all controller bindings,
or every possible filter combination. Forge gameplay uses development
mappings.
