# Controls, key searches and modifier keys

[Bindings](../../qa/atm/bindings.py) exercises the publisher's key list
through Minecraft Controls. It uses [these files](../../qa/atm/bindings.json)
and the matching Balm dependency. The vanilla buttons, the Controlling
list and Searchables editor remain native. SIU contributes its movement
mode selector in Controls. Its movement key setting returns to that
same native keybinding list, including the installed search controls.

## Clean key list

The fixture supplies a disposable `config/defaultoptions/keybindings.txt`
that assigns J to Jump. This tests how the publisher applies a default
and how a player returns to it after rebinding. ATM11 includes Default
Options without this file. ATM10 includes the search and bundle mods
but the isolated 1.21.1 profile adds Default Options for this check.
The key changes stay inside the GitHub runner's game directory.

On `7388e48ce`, the 1.21.1 NeoForge [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081588239)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081584931)
started without saved bundles. The desktop passed 45 checks and
captured 13 frames. Both lists displayed the package's add-bundle
button above Movement. Purging the movement category cleared Jump
and Forward, left Inventory bound and restored Jump to J on reset.
The Jump search leaves one row. Rebinding it to W brings Jump and
Walk Forwards into Show Conflicts. Escape clears the binding and
Show Unbound reports it. Reset returns the configured J.

On SIU the native list additionally reports the two defaults shared
with other actions. Left Alt appears for Window Movement Control
and Open Bundle radial menu. C appears for Character Window and
Save Hotbar Activator. A list conflict by itself does not establish
whether pressing a key breaks either action. The original screen
retains the search, sort and display-mode buttons. SIU's
`movement control` search finds the same left Alt entry after
the hold/toggle round trip.

The first 26.1.2 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081594942)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081591594)
opened the same list but the test could not locate the purge button.
Publisher files 8432717 and 8432723 prefix their injected button
fields with `keybindsPurger$`. The fixture uses that version's names
to find the actual movement category buttons, then clicks their
rendered coordinates.

## Saved key bundles

On `d39ebce8a`, the 26.1.2 NeoForge [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082658434)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082655136)
passed the movement purge and reset. The desktop passed 66 checks
with 18 captures. The launcher supplied a Motion bundle with Jump
and Sprint. The list showed the Edit button on that row. Binding
it to K opened the two-segment overlay. In the editor a right click
on the top segment swapped the feather and rabbit foot. After
Escape, the saved JSON and the next K press both showed Sprint
first. The unchanged Add action and help text remained visible.
The overlay closed on release. These captures use a bundle without
a bookmark, so they establish K alone and leave Alt untested.

## Bookmark and modifier comparisons

The saved Motion bundle exercises a distinct action after reordering.
Right-clicking the upper wedge while K is down bookmarks Sprint.
K alone now holds Sprint directly and releases it on key-up. Holding
Left Alt before K must instead show the two original wedges with the
bookmark active. The publisher labels this action Open Bundle radial
menu. This prevents a false positive from an unbookmarked K press,
which would always open the same overlay.

Both original 1.21.1 and 26.1.2 clients passed the bookmark cycle on
`6fd5443ae` ([52083713708](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083713708) and
[52083726611](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083726611)). The Forge 1.20.1 publisher copy
of KeybindsPurger 7733191 uses SRG injector targets for the category
buttons without a refmap. The named development client could not
start. The [Forge QA remapper](../../tools/remap-controlify-forge-qa.py)
now maps those targets against the selected release. This affects
only the runner's development copy. The original controls passed
on [52084538079](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084538079). Forge draws a muted grey wheel,
a pink bookmark and a darkened editor backdrop. The newer releases
use colored wedges and retain the world behind the editor. These are
publisher designs.

### Character and Creative presets

With SIU installed, the ordinary C binding opened Character immediately,
before Minecraft saw C plus a number. Both NeoForge desktops reproduced
the conflict on `6fd5443ae` ([52083710260](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083710260) and
[52083723700](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52083723700)). The shared shortcut now defers
Character only in Creative when its current binding matches a preset
modifier. The game owns Save and Load. A standalone tap opens Character
on release. A preset, focus loss or screen change cancels the pending
tap. The unmodified clients restore four emeralds and an empty second
slot after the server replaces them with a stick and diamonds.
SIU repeats the same operation and checks both sides. The tests check
the saved hotbar and live player state, without inferring success
from a toast.

All three desktop profiles passed those actions on `3c9bebce5` but
then failed Alt plus K on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086127235),
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086131106)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086135292).
Holding Alt had already opened SIU's standalone hotbar. K arrived
at a screen instead of the world input handler. The client-only
[hotbar chord](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopHotbarChord.java)
lets an integration identify a bound key plus its modifier. A passive
hotbar can yield to the physical event only while the cursor is empty.
The publisher continues to handle bookmarks, opening, drawing and
release. Existing desktop windows retain their movement control.

## Zoom

The [zoom probe](../../functional-tests/src/main/java/org/siu/fixture/ZoomView.java)
places a disposable gold marker twelve blocks away and watches both
its rendered size and the publisher's cached magnification. Z increases
magnification, the wheel reduces it while preserving the selected
hotbar slot, and release restores 1×. Opening inventory during a second
zoom must restore the normal view even before Z is released.
The marker and camera direction are restored. The publisher's own
settings key opens General. Clicks through Advanced and Controls
preserve the native tab and action buttons. Konkrete is present as
a required dependency. The zoom screen belongs to Just Zoom.

The first 26.3 Fabric desktop attempted to read the options before
Fabric had supplied the key mappings. Scheduling after the client
joins the world fixed this ordering error. Desktop
[52085287237](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085287237) passed 63 checks with 19 captures
on `ae18477ab`.

## Pack-family comparisons

The three desktop runs on `4a8a78a35` each passed 115 checks with
32 captures. Each pair used matching upstream files. The editor
art, reorder hint, bookmark, Sprint and Jump wedge positions,
zoom controls and four-emerald hotbar matched their originals.
Alt alone opened the passive hotbar. Alt plus K yielded directly
to the radial without invoking Sprint, and releasing both returned
to the world. In an open inventory the same Alt binding grabbed
and released the camera without opening the bundle.
Controlling's 26.1.2 conflict view includes additional publisher
keys on both clients. The Jump-only filter and SIU movement search
each narrowed to one correct row.

| Target | Original | SIU |
|---|---|---|
| 1.20.1 Forge | [52084538079](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084538079) | [52087771396](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087771396) |
| 1.21.1 NeoForge | [52084541309](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084541309) | [52087774736](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087774736) |
| 26.1.2 NeoForge | [52086139484](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086139484) | [52087778333](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52087778333) |

The corresponding hosted visual comparisons are
[52088530093](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088530093) for Forge,
[52088534491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088534491) for NeoForge 1.21.1 and
[52088538124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088538124) for NeoForge 26.1.2.
The [title and reload comparison](frontmenu.md) covers the
Konkrete layout and progress parsing used by FancyMenu.

## Shared launches with the pack title layouts

The [port comparisons](frontmenu.md#additional-loaders) include the
same Controls, Jump, conflict, unbound, Reset and Zoom sequence.
Both Fabric 1.20.1 and 26.3 showed the single Jump result and its
J binding, the magnified gold marker and the same General, Advanced
and Controls screens. Fabric 1.20.1 also includes Purge and Restore.
26.3 has no matching Purger release. Neither includes Keybind Bundles.
On the legacy client the native Language screen keeps the original
Minecraft background, while Controlling uses the ATM10 artwork.
This difference was present in both original and desktop runs.

The same comparison covers 1.21.1, 1.21.11, 26.1.2 and 26.2 Fabric,
plus 1.21.11 and 26.3 NeoForge on `47785be32`. The binding list's
background follows the copied layout. The filtered Jump row, wheel
zoom, restored camera and native Controls panel all matched. Purge
and Restore are present on 1.21.1 and 26.1.2 Fabric.
NeoForge 26.2 on `ceae7bd34` retained the same controls and Jump
filter. Its extra check covers the launcher's warnings-only prompt.

### Held keys without optional mods

Raw keyboard repeat events could open and close the Character panel
in alternation while a rebound V was held. Suppression now applies to
the Character and recipe-browser toggles and leaves the original text
events available to focused editors. After a binding reset on older
Minecraft versions, `KeyMapping.click` only sends an event to one
recipient. On Fabric 1.20.1 the Creative preset activator received C
even after switching back to Survival, causing the missing press in
[52088689459](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088689459). The Survival handler now drains both
queues when Character and a preset share a binding. Newer clients
can enqueue both at once, which counts as one press.

With no optional mods on `815679633`, the focused keybinds suites
each returned 94 passes and ten captures. The checks covered
number first, tap, C held while inventory opens, world and desktop
saves and loads, blocked access to a locked source in another hotbar
position, warning text, restoration of server contents, the disabled
desktop path, rebound V and the first Survival C press.

| Target | Hosted keybinds |
|---|---|
| 1.20.1 Fabric | [52089877033](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089877033) |
| 1.21.1 NeoForge | [52089884085](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089884085) |
| 26.3 Fabric | [52089880581](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089880581) |

## Rebind Narrator and its embedded library

The eight published target files on the [route list](route-files.csv) bundle `modder_name_lib` at the same release date. Rebind Narrator relies on its client bootstrap and key modifier support. None of the eight outer archives references the bundled `MyScreenConstructor`, `MenuScreenEntry` or screen registration methods. They register a mapping in the existing Controls list. The `bindings` profile with these files checks the real `options.narrator` row inside Controlling. The test holds and releases Ctrl on the hosted display and checks the exact predicate used by the publisher’s keyboard hook. It assigns K through the row, confirms that B no longer matches, presses Done, checks the saved entry in `options.txt`, reopens and uses Reset. B must be saved again and the Ctrl condition must be restored. No speech device or actual speech output is tested.

The 1.21.1 NeoForge captures have the same filter result, Ctrl+B label and conflict marker on both clients. Assigning K clears that marker and Reset restores it. The Fabric 26.1.2 [first comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115276431) and its [52115280569](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115280569) control reached the end of these interactions but failed the release check. The archive declares `2026.08.31` and Fabric Loader reports the date as `2026.8.31`. Receipt generation now normalizes only the numeric components for this mod on Fabric, retaining the exact archive and version comparison. The [repeated comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52117395864) shows Fabric's shorter B label because the Ctrl condition is implicit in its key registration. On 1.20.1 and 1.21.1 both loaders mark the default binding red. On 1.21.11 and 26.1.2 the marker is yellow, with the same shorter label on Fabric. The changed K row remains unmarked on each client.

| Client | Revision | Original | SIU | SIU checks / frames |
|---|---|---|---|---|
| 1.20.1 Fabric | `9dfa47cdc` | [52118222408](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118222408) | [52118218168](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118218168) | 88 / 32 |
| 1.20.1 Forge | `9dfa47cdc` | [52118214202](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118214202) | [52118210061](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118210061) | 125 / 35 |
| 1.21.1 Fabric | `9dfa47cdc` | [52118190073](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118190073) | [52118186139](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118186139) | 88 / 32 |
| 1.21.1 NeoForge | `1a0a2c5b0` | [52115272147](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115272147) | [52115268004](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52115268004) | 125 / 35 |
| 1.21.11 Fabric | `9dfa47cdc` | [52118198262](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118198262) | [52118194050](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118194050) | 84 / 30 |
| 1.21.11 NeoForge | `9dfa47cdc` | [52118182608](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118182608) | [52118179021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118179021) | 84 / 30 |
| 26.1.2 Fabric | `52eab6c3d` | [52116537156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116537156) | [52116533279](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52116533279) | 88 / 32 |
| 26.1.2 NeoForge | `9dfa47cdc` | [52118206262](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118206262) | [52118202267](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52118202267) | 125 / 35 |
