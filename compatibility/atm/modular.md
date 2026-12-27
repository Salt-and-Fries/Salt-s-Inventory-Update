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

## Limits

These are isolated hosted clients. They do not establish performance
under pack load, dedicated-server simultaneity, all controller bindings,
or every possible filter combination. Forge gameplay uses development
mappings.
