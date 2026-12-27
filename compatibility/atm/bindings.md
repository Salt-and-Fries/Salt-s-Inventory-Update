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
