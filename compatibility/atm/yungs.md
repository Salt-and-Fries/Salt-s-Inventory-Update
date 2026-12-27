# YUNG's structures

The [YUNG profiles](../../qa/atm/yungs.py) share one launch per client and
target. They use the ten ATM10 files for NeoForge 1.21.1, including YUNG's
API. Other [release pins](../../qa/atm/yungs.json) use the corresponding
published builds. [YUNG's Extras](villages.md) has its own desert oasis
check. Structure generation by itself does not require an SIU adapter.

## In-world routes

| Project | Evidence from the publisher | Player interaction |
| --- | --- | --- |
| Better Desert Temples | `puzzle_big/puzzle_big_1_0`, lectern at 7,10,3 | Read and take the written puzzle book. The black squares on its first page are authored characters. Pages two through fifteen are intentionally empty. |
| Better Strongholds | `rooms/library_md`, lectern at 9,1,6 | Open and take the empty writable book. The blank page is present in both clients. |
| Better Dungeons | `small_nether_dungeon/props/2x1/2x1_20`, barrel at 1,0,0 | Open the barrel with `betterdungeons:small_nether_dungeon/chests/common` loot. |
| Better Jungle Temples | `props/prop_campsite_2`, barrel at 2,0,2 | Pick up and return a stack from `betterjungletemples:chests/campsite`. |
| Better Nether Fortresses | `halls/prop/hall_prop_fireplace_4wide_0`, barrel at 0,0,0 | Restore the contents from `betterfortresses:chests/hall`. |
| Better Witch Huts | `witch_hut_lg`, barrel at 7,3,5 | Open the hut's 27-slot barrel with `betterwitchhuts:chests/hut_0` and return the same stack. |
| Better Ocean Monuments | `start`, chest at 87,26,102 | Open the upper side chamber chest. Placement uses Minecraft's original template and clips it to the chest to avoid placing a 115 by 64 by 126 structure across unloaded chunks. |
| Better Mineshafts | `BigTunnel.generateChestCarts` | Open a generated chest cart, return the picked stack, close and remove the vehicle. |
| Better End Island | The dragon fight controls Minecraft's boss event | Fabric adds a configuration editor. End travel and HUD checks are separate from the initial structure runs. |

[YungSites](../../functional-tests/src/main/java/org/siu/fixture/YungSites.java)
reads the installed mineshaft configuration from the structure registry.
It supplies a fixed seed to the normal generation method and limits the
bounding box to one candidate position. The publisher creates the entity
and assigns its abandoned mineshaft loot. The client sends an entity
interaction. For both barrels and carts, the desktop must return the exact
item, count and components to the original server slot with an empty cursor.
The lecterns require the corresponding book in player storage and a cleared
stand after Take Book. On the puzzle lectern both clients click forward
and back before taking the book. The reader, menu and server lectern
must agree on the page after each click.

The seven templates above were inspected separately in all six sets of
release jars. The stored NBT differs between 1.20.1 and later versions.
The coordinates, book types, barrel tables and monument chest table
(`betteroceanmonuments:chests/upper_side_chamber`) agree across all six.
Both tunnel classes contain the cart generator on each release. Only the
large tunnel is exercised. Each Better End Island jar contains 41 templates.
None contains a chest, barrel, dispenser, lectern or item frame. Its three
Fabric builds expose `BEIModMenu`. No corresponding Forge-family settings
screen was found.

## Advancements and configuration

The fixture grants progress through the temple entrance and small Nether
dungeon nodes, then through `minecraft:nether/find_fortress` and
`minecraft:story/follow_ender_eye`. The last two are publisher replacements
on existing trees. It opens Minecraft's advancements screen and finds each
tab by the actual widget ID. Selecting the tab uses Minecraft's hit test.
The captures show the desert and dungeon tabs and the existing Nether and
Story trees. The node under the pointer can differ between launches.

Fabric settings use each release's AutoConfig screen supplier, as called by
its Mod Menu entry point. The profile captures each editor, clicks Cancel
and checks that the same advancement screen returns. This exercises the
registered settings pages without installing Mod Menu. It does not test the
Mod Menu list, saving changed options or new world generation settings.

## Paired runs

| Target | Commit | Original | Desktop | Desktop checks / frames |
| --- | --- | --- | --- | ---: |
| NeoForge 1.21.1 | `b85c5d5c5` | [52041016458](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041016458) | [52041013114](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041013114) | 72 / 14 |
| Fabric 26.1.2 | `b85c5d5c5` | [52041022757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041022757) | [52041019579](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041019579) | 90 / 23 |

The initial comparisons above cover opening and taking the puzzle book.
Both pilots show the complete 27-cell storage faces and vehicle title
above the separate player inventory area. The original and SIU Fabric
frames show all nine native settings pages with the same text, groups,
values and actions. The shared discovery controls also passed a 1.21.1
regression with Moog's structures and Nullscape, original [52041029468](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041029468)
and desktop [52041025985](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52041025985) with 44 checks and 12 frames.

## Page navigation and release comparisons

| Target | Original and commit | Desktop and commit | Desktop checks / frames |
| --- | --- | --- | ---: |
| Forge 1.20.1 | [52043295271](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043295271) `d2914beb1` | [52044196749](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044196749) `509a84543` | 78 / 16 |
| NeoForge 1.21.1 | [52042557834](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042557834) `a491a971a` | [52042913319](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042913319) `8b608eadb` | 78 / 16 |
| NeoForge 26.1.2 | [52043302055](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043302055) `d2914beb1` | [52044200064](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044200064) `509a84543` | 78 / 16 |
| Fabric 1.20.1 | [52043298617](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043298617) `d2914beb1` | [52044203676](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044203676) `509a84543` | 96 / 25 |
| Fabric 1.21.1 | [52043305519](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043305519) `d2914beb1` | [52044207223](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52044207223) `509a84543` | 96 / 25 |
| Fabric 26.1.2 | [52042565170](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52042565170) `a491a971a` | [52043486009](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52043486009) `6fd3ba5ad` | 96 / 25 |

All six original captures show the 15-page puzzle opening on the authored
grid, a blank second page and the original grid again on return. The
NeoForge 1.21.1 desktop matches the reader, page arrows, Done and Take Book
controls. The four advancement trees keep their publisher and vanilla tabs.
The tooltip under the pointer can differ as the neighboring nodes shift.
The two 1.20.1 clients use Minecraft's older advancement frame. The newer
versions add a centered Done button and the current tab's title. The Fabric
1.20.1 Cloth pages have a dark textured background and two End Island
switches. The later Fabric releases show a translucent background and six
End Island switches. All nine pages have the search field, Cancel and
Save and Quit controls. A gray Save and Quit is expected without edits.
All three Fabric desktops repeat the page transitions and show all
nine settings pages with the same groups, values and actions as the
matching original. The Forge and NeoForge desktops also keep the 15-page book
and native advancement tabs. The mineshaft cart retains its title above 27 cells
without the player's inventory attached.

## Better End Island boss display

All six `ServerLevelMixin` builds check the player's horizontal distance
to the island center. Within 25 blocks, a player can start the first
summoning sequence. The fight mixin controls the visibility of Minecraft's
`dragonEvent`. Its visibility depends on whether the dragon has spawned
and whether it has died. This is a real HUD route despite the absence
of a new container screen.

The travel probe approaches the center from outside that radius and
waits through the publisher's summoning ticks. It checks a hidden bar
before the initial spawn, then checks that the client receives the same
event ID and title as the active server fight with a living dragon.
It opens and closes player gear before returning to the Overworld.
Temporary slow falling and resistance keep the observer safe. The probe
restores position and rotation and checks that the effects and event are
gone. It does not cover killing or resummoning the dragon.

On NeoForge 1.21.1, `628d778ec` completed the
[original run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045505728)
and [desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52045502378)
with 85 desktop checks and 21 frames. The purple Ender Dragon bar
appears at the top after summoning and remains clear of player gear
and both effect labels. The original darkens the world behind the
central inventory. The separate character window leaves the bar bright
above the controls. In both captures the bar disappears on return.

NeoForge 26.1.2 also passed the five travel frames on `11ab2b39e`
in the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047108304)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047105324)
runs with 85 desktop checks and 21 frames. The summoning sequence
precedes the bar, the two effect labels stay beside the character
window, and the bar clears on return to the Overworld.

Forge 1.20.1 on `58767490d` shows the same full-width purple health
indicator, effect layout and cleanup in the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047912330)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52047908935)
captures with 85 desktop checks and 21 frames. See the [paired
comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52049016724).

The three Fabric pairs at `a2c17d3ce` also cover travel to the End and
configuration pages. Each desktop completed 103 checks and stages
and captured 30 frames. The purple bar and Ender Dragon label remain
readable above the separate character controls and disappear on return.
Each original darkens the bar behind the inventory. The End Island
settings retain the two legacy switches or six newer switches.

| Fabric | Original | Desktop |
|---|---|---|
| 1.20.1 | [52058311948](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058311948) | [52058308256](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058308256) |
| 1.21.1 | [52058318190](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058318190) | [52058315126](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058315126) |
| 26.1.2 | [52058323796](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058323796) | [52058321067](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52058321067) |
