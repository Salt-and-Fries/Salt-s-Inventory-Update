# FancyMenu, Drippy Loading Screen and Konkrete

## What the packs actually request

Both ATM10 8.8 and ATM11 1.0.0 ship three enabled layouts in
`overrides/config/fancymenu/customization`. The title layout changes
the vanilla buttons, adds a logo and five custom buttons. Language
is a custom action. Options retains a vanilla widget but the pack
moves it. The other custom buttons leave the game for external sites.
The universal layout supplies the pack background to other eligible
screens. The loading layout hides the stock Mojang logo and progress
display, then draws its own centered 512 by 122 image and a 513 by 21
progress bar. The two packs keep the same widget anchors and use
different background art.

The 28 names in each `customizablemenus.txt` include Options, Language,
Controls, Controlling's binding list and the bundle editor. Neither
the player inventory nor SIU's desktop is on that list. Neither
export places a slot, HUD control or inventory button in a layout.
Both enable modpack mode and turn off the welcome and editing overlays.
`custom_gui_screens.txt` declares `menu.allthemods.main_menu` but the
pack layouts and scripts have no action to open it. The ATM11
Undergarden quest chapter also refers to FancyMenu's packaged
`textures/dialog/icons/warning.png`. FTB Quests uses it as a static icon.

The publisher's `MixinAbstractContainerScreen` handles clicks in
customized container screens. FancyMenu files 10203525 and 10203580
additionally test for a vanilla `AbstractContainerScreen` in
`HoveredInventoryItemPlaceholder`, `IsCursorHoldingInventoryItemRequirement`
and `IsItemHoveredInInventoryRequirement`. On SIU's independent desktop
these queries have no vanilla container, so a third-party layout
built around them can return an empty value or false. This limitation
does not affect either supplied layout. No desktop emulation of a
vanilla screen was added.

## Verification method

The standalone `frontmenu` profiles for NeoForge 1.21.1 and 26.1.2
use the four exact pack JARs. The fixture validates the authenticated
export, copies just `config/fancymenu` including local assets, then
uses the same files on the original and desktop clients. This isolates
the renderer and controls from the rest of each pack. External links,
publisher editing tools and custom third-party scripts are outside
the exercise.

The fixture checks the 1280 by 900 window at GUI scale two, locates
the repainted Options widget at the pack's center-relative anchor,
hovers and clicks it, then returns to the title. It uses the matching
instance identifier and bounds for the pack's custom Language button.
On resource reload the Drippy overlay hosts two renderer widgets.
The custom bar reads the `game_loading_progress` placeholder as a
percentage. FancyMenu 3.11.2's `ProgressBarElement.getCurrentProgress`
calls Konkrete's `MathUtils.isFloat` on this path. Layout deserialization
uses the same library's numeric conversions and
`PropertiesParser.deserializeSetFromFancyString` uses its
`StringUtils.splitLines`. Konkrete supports these live controls.
Its optional general-purpose widgets need no separate layout.

The initial 1.21.1 pair [52088056325](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088056325)
and [52088052682](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088052682), plus 26.1.2
[52088063272](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088063272) and [52088059878](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088059878),
show matching title art, Options hover and navigation, the returned
title, and later inventory entry. In both packs the first positive
reload progress can still display the title underneath the fade.
These initial frames do not establish a visible progress bar. The
revised probe requires a real in-progress sample, waits at least
the publisher's 500 ms fade-in and requires both overlay and
progress element opacity of at least 80 percent before capturing.
The reloaded title must respond again before world entry.

Forge 1.20.1 uses standalone `frontmenu` to preserve its independent
bundle comparison. Other ports run the same pre-world sequence inside
`bindings`. They already load Konkrete and enter the world for Controls,
Zoom and inventory checks. A 1.x port uses the ATM10 layout, a 26.x
port the ATM11 layout, with that target's own publisher JARs. These
are controlled layout comparisons. They do not imply either modpack
can run on those other Minecraft versions or loaders.

## Pack releases

On `0af954c59` both desktop clients passed 23 checks with ten
captures each. ATM10 kept the forest behind the title and the
crystal cave behind Options, Language and the reload. ATM11 used
the meadow throughout. The Language and Options icons darkened
under the pointer without moving the adjacent buttons. Both
reloaded clients showed the yellow and red Mojang Studios art
and the first lit stars in the progress strip. Progress varies with
reload speed. The center anchors, scale and return paths matched.

| Target | Original | SIU |
|---|---|---|
| 1.21.1 NeoForge | [52089471254](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089471254) | [52089467187](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089467187) |
| 26.1.2 NeoForge | [52089479330](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089479330) | [52089475104](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089475104) |

## Additional loaders

A layout copied from a specific NeoForge modpack can have unrelated
shortcuts in front of its buttons in a different launcher. The
1.20.1 Forge original [52090042842](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090042842)
places two vanilla controls over the Reddit and Discord row.
26.3 Fabric puts four icons there in both clients. The 26.1.2
NeoForge development builds may display Create Test World over
the title. These publisher and development-runtime overlaps are
visible with SIU absent. They are outside the pack profiles' title
customizations. Language, Options and the reload remained usable.

The first combined NeoForge 1.21.11 runs
[52090066201](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090066201) and [52090062503](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090062503)
had all four title mods but the probe failed to schedule their
frames. Looking up a resource from a different Java module returned
nothing. The shared fixture now resolves the same known renderer
class across modules without initializing it during bootstrap. Both
clients must still capture every title stage.

| Target | Commit | Original | SIU | Checks / frames |
|---|---|---|---|---|
| 1.20.1 Fabric | `33ab23697` | [52090051181](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090051181) | [52090046771](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090046771) | 77 / 29 |
| 26.3 Fabric | `33ab23697` | [52090058718](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090058718) | [52090054803](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090054803) | 73 / 27 |
| 1.20.1 Forge | `33ab23697` | [52090042842](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090042842) | [52090038634](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090038634) | 23 / 10 |
| 1.21.11 NeoForge | `47785be32` | [52091036276](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091036276) | [52091032718](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091032718) | 73 / 27 |
| 26.3 NeoForge | `47785be32` | [52091056194](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091056194) | [52091052874](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091052874) | 73 / 27 |
| 1.21.1 Fabric | `47785be32` | [52091062969](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091062969) | [52091059362](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091059362) | 77 / 29 |
| 1.21.11 Fabric | `47785be32` | [52091069629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091069629) | [52091066299](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091066299) | 73 / 27 |
| 26.1.2 Fabric | `47785be32` | [52091076544](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091076544) | [52091072864](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091072864) | 77 / 29 |
| 26.2 Fabric | `47785be32` | [52091083286](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091083286) | [52091079815](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091079815) | 73 / 27 |
| 26.2 NeoForge | `ceae7bd34` | [52092057419](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092057419) | [52092053656](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52092053656) | 74 / 27 |

The exact publisher archive hashes match the applicable target list
in both clients for every row above. The versions with 77 checks add
the binding purger. The 26.3 NeoForge title has the same shortcut
collision as 26.3 Fabric under the transplanted pack layout.
Fabric omits the loader's Mods button. The three observed cases
all retain the custom Language route. The Drippy captures have
different counts of lit stars as each resource reload advances.
For the 1.20.1 Forge sequence the two vanilla options screens retain
their legacy backgrounds while the reload shows the ATM10 crystal cave.

NeoForge 26.2 initially stopped before title setup in
[52091046187](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091046187). Eight publisher metadata warnings about
`logoFile` required a click on Proceed. The fixture checks the
warning list and requires zero loading errors before doing so.
Both captures show the same shortcut icons at the lower edge of
the GitHub and Rent a Server row. Language highlighting, the ATM11
reload, the Jump filter and zoom controls matched across clients.
