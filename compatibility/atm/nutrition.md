# Food overlays, health and tasted foods

[AppleSkin](../../qa/atm/nutrition.json) supplies the active hunger and
saturation preview and the two rows of icons on the food tooltip.
Overloaded Armor Bar colors the first three armor symbols above
20 defense. Spice of Life: Carrot Edition tracks different foods
and adds its own history line and a standalone **Food Book**.
These interactions rely on the publisher receiving the actual item,
the right input modifiers and the current server state.

## Reproduce the comparison

The [nutrition scenario](../../functional-tests/src/main/java/org/siu/fixture/Nutrition.java)
sets hunger to ten and saturation to zero in a disposable Easy world.
Peaceful would refill hunger while the player is reading. With
Overloaded Armor Bar loaded, the fixture raises the armor attribute
to 26 before holding a baked potato. Compare `food-idle`,
`food-armor` where applicable, and `food-preview`. The preview pulses
and can be fully transparent. The solid indicator after eating makes
a stable reference.

The player opens inventory and holds Shift over a second potato,
then closes inventory and consumes the one in hand. Both sides must
agree on 15 hunger, six saturation, an empty hand, one remaining
sample and, with Spice of Life installed, a new entry in the real
history. The SIU receipt requires no open desktop menu session or
carried item. The second hover must report the new state. The book
opens through item use. Its initial page, configuration summary,
tasted list, sole potato and return navigation stay with the original
screen. The fixture restores Peaceful, hunger and armor, then uses
Creative search where [Jade](jade.md) is present.

On both clients the capture checks count 108 gold pixels in three
saturation outlines and 72 gold pixels in the tooltip's smaller
outlines at scale 2. Orange armor contributes 336 pixels and clears
after restoration. The English history line changes from cyan
(1,528 pixels) to green (1,380). Those measurements describe the
locked defaults and graphics settings. Other languages, texture packs
and animation phases can look different.

## A real Creative regression

The first Forge 1.20.1 original [52075998528](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075998528) had the AppleSkin
icons in `food-creative`. Desktop [52075995090](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075995090) passed the
server and text checks at `04972e7ec`, but the same frame showed
zero gold pixels. The other inventory hovers had all 72.
The old five-argument call still rendered the lines while Forge
supplied an empty stack to component providers. The
[Forge draw call](../jade/src/legacy-forge/java/com/salts_inventory_update/compat/nativewindows/LegacyCatalogTooltip.java)
now passes the existing stack to the publisher event. The
[Fabric draw call](../jade/src/legacy-fabric/java/com/salts_inventory_update/compat/nativewindows/LegacyCatalogTooltip.java)
retains its original argument list. The two loader implementations
use separate source roots after [52076980108](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076980108) revealed that
Forge also includes the ordinary Fabric Java sources. This path is
limited to the decorated Creative catalog. It introduces no direct
dependency on any food mod.

The fixed Forge Creative result in [52077870219](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077870219)
matches [52076983307](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076983307). Both have 72 gold pixels under the
single category and history labels. Both inventories keep their
original icon counts, and the book records **1/40** with the same
hover on the tasted page. [Jade](jade.md) also passed separately
without AppleSkin on [52077873290](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077873290).

## Visual review

The two pack-version books show **1/41** foods tasted on 1.21.1
and **1/44** on 26.1.2. Both present one item on page three with
the same icon, hover and back buttons. The configuration summary
keeps its blacklist hint. Page changes add no desktop title bar
or second inventory. On 26.1.2 the Minecraft owner label is under
the food icons during ordinary inventory hover. On 1.21.1 it sits
above them. On Fabric 1.20.1 the desktop survival tooltip places
the owner above the icons and the original places it below. Both
show exactly one label and one set of icons. The Creative result
on each retains the **Food & Drinks** label.

| Minecraft and loader | Revision | Original | SIU | Desktop checks / captures |
|---|---|---|---|---|
| 1.20.1 Forge | `f180bf94e` / `a6663f9b9` | [52076983307](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076983307) | [52077870219](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077870219) | 58 / 16 |
| 1.20.1 Fabric | `f180bf94e` | [52076989874](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076989874) | [52076986574](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076986574) | 45 / 11 |
| 1.21.1 NeoForge | `f180bf94e` | [52076996846](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076996846) | [52076993405](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076993405) | 58 / 16 |
| 26.1.2 NeoForge | `f180bf94e` | [52077003639](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077003639) | [52077000117](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077000117) | 58 / 16 |

These are hosted comparisons of the isolated publisher profiles.
The test covers the book's configuration summary, not editing files
or separate mod-list settings panels. It uses one new food below
the first heart milestone. It does not measure every upgrade or
simulate simultaneous players.
