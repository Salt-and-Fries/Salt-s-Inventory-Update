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
| Better Dungeons | `small_nether_dungeon/props/2x1/2x1_20` | Open the small Nether dungeon barrel with its common loot table. |
| Better Jungle Temples | `props/prop_campsite_2` | Pick up and return a campsite barrel stack. |
| Better Nether Fortresses | `halls/prop/hall_prop_fireplace_4wide_0` | Restore the contents of the fireplace barrel. |
| Better Witch Huts | `witch_hut_lg` | Open the hut's 27-slot barrel and return the same stack. |
| Better Ocean Monuments | `start`, chest at 87,26,102 | Open the upper side chamber chest. Placement uses Minecraft's original template and clips it to the chest to avoid placing a 115 by 64 by 126 structure across unloaded chunks. |
| Better Mineshafts | `BigTunnel.generateChestCarts` | Open a generated chest cart, return the picked stack, close and remove the vehicle. |
| Better End Island | The inspected templates and dragon fight hooks supply no inventory menu | On Fabric the configuration editor is exercised with the other eight. The boss fight and respawn sequence are outside these checks. |

[YungSites](../../functional-tests/src/main/java/org/siu/fixture/YungSites.java)
reads the installed mineshaft configuration from the structure registry.
It supplies a fixed seed to the normal generation method and limits the
bounding box to one candidate position. The publisher creates the entity
and assigns its abandoned mineshaft loot. The client sends an entity
interaction. For both barrels and carts, the desktop must return the exact
item, count and components to the original server slot with an empty cursor.
The lecterns require the corresponding book in player storage and a cleared
stand after Take Book.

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
