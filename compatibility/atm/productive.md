# Productive machines and bee modules

## Publisher scope

The packaged and original profiles use the following CurseForge files. [Productive staging](../../qa/atm/productive.py) reads the ATM locks and adds the identified earlier ports. Productive Farming on 1.21.1 and Modular Bees on 26.1.2 are companion releases outside the respective packs.

| Target | Productive Bees | Productive Trees | Productive Farming | Productive Metalworks | ProductiveLib selected at startup |
| --- | --- | --- | --- | --- | --- |
| Forge 1.20.1 | 12.6.0 • 5566102 | 0.2.6 • 5486574 | — | — | 0.0.4 |
| NeoForge 1.21.1 | 13.14.0 • 8987967 | 1.1.1 • 8841208 | 0.5.3 • 8455057 | 1.15.1 • 8558526 | 0.2.0 |
| NeoForge 26.1.2 | 15.6.0 • 9851867 | 1.3.1 • 8841060 | 0.14.1 • 9629705 | 1.18.1 • 9629687 | 0.4.11 |

Both Forge files embed ProductiveLib, extending the audit's two embedded targets. ProductiveLib supplies the abstract container and, in the NeoForge releases, the abstract upgrade screen. Its controls are exercised through their concrete owners. Trees on 26.1.2 bundles 0.4.8 while the other machines bring 0.4.11. The fixture reports the versions the loader selects. See also [Silent Gear Metalworks](silent-gear.md) for the data-only bridge.

## Window ownership and interactions

* The publisher creates the menu and supplies the block position and expansion state. SIU retains the original machine drawing, input and slot semantics. The detached inventory owns player cells. Hives with an expansion box keep their four upgrade sockets in a separate rail. Forge centers the wider texture on a 176-pixel screen, shifting both the machine and the rail 13 pixels to the left. The fixture installs the simulation upgrade through an actual cursor pickup, confirms one upgrade in the server rail, an empty source and cursor, and captures the resulting hive face.
* The three centrifuges, Bottler, Incubator, Catcher, Honey Generator, Breeding Chamber, Bee Squisher (26.1.2), Sawmill, Stripper and Pollen Sifter preserve the publisher's process arrows, indicators and empty-slot art. The Gene Indexer retains thirteen columns by eight rows. The Feeding Slab and Farming's Feeding Trough center their slot groups. Cryo Stasis on Forge keeps the search field and scroll catalogue beside the cage slots.
* The two NeoForge profiles assemble complete five-by-five controllers with valid interiors and open them by interacting with the controller. The Farm Controller has a lower three-row grid than the processing machines. A dedicated crop preserves the last row. Foundry actions decode the publisher's fluid-order message for the current visible menu and verify controller identity, position, menu validity, availability and index on the server before invoking the original reorder. The fixture fills two equal layers of water and molten iron, clicks the upper layer and confirms order, identity and exact amounts on client and server. Using lava here would trigger the publisher's molten obsidian alloy recipe before the click.

## Unreachable publisher routes

A registered menu can lack a usable block interaction. Both hosted clients validate these cases with a real hit on a placed block, the expected block entity and no open menu. They remain eligible for native layout if another extension supplies a route.

* The Productive Trees Carpentry Bench (`wood_worker`) has no crafting recipe in these releases. The Forge container uses the Stripper menu type and checks for a Stripper on validity, so its own block cannot keep it open. Both NeoForge use handlers require the wrong block entity. The [Forge opening attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336595016) exposed this mismatch.
* Cryo Stasis opens on Forge. Neither NeoForge block has the use handler to open it. See the initial stock attempts on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336581739) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51336588569).
* Inspected the ATM10 8.8 and ATM11 1.0.0 override archives (files 10433859 and 10472650), including nested resources, KubeJS and KubeGroovy. The only matching names were in Brazilian Portuguese asset translations. Neither export adds an activation script or custom opening recipe. These findings apply to the listed builds and default packs.

## Hosted evidence

| Profile | Original | Packaged SIU | Visual comparison |
| --- | --- | --- | --- |
| productive-1.20.1 | [51342231879](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342231879) | [51342370861](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342370861) | [51343696021](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51343696021) |
| productive-1.21.1 | [51342392529](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342392529) | [51342378008](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342378008) | [51343690595](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51343690595) |
| productive-26.1.2 | [51342400676](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342400676) | [51342385307](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342385307) | [51343470610](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51343470610) |

The Forge original ran at `25130ae8`. The other five clients and [layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51342408398) ran at `a647a4ed`. I reviewed all comparison sheets and checked the full-size Gene Indexer and Forge Cryo Stasis frames because the overview crops overlap their top or side edges. Both frames show complete windows. The Feeding Slab title was shortened on all three clients. The follow-up widens its canvas, keeps the slots centered and compares the rendered title against the full localized text.

The follow-up at `6c2f8859` passed [layout tests](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344204451) and all three packaged clients on [Forge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344197449), [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344184649) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344191061). All three new Feeding Slab captures show the complete title beside the controls and three centered slots.

These are isolated GitHub-hosted integrated-server clients. They exercise the listed opening routes, ownership, representative state changes, closure and resource reload. Long production cycles, bee breeding outcomes, every possible upgrade combination, localized text outside the default locale, multiplayer latency and combined pack performance still need broader evidence.

## Modular Bees

The two controllers open after the upstream multiblocks form. The remaining routes cover the extractor, alveary, feeder, treater, dragon hive, both overclockers, centrifuge import, heater, gearbox and the AE2 hatches. The two export hatches share a menu and the two overclockers share another. The 26.1.2 beta has no ME import hatch. Both profiles include Productive Bees, AE2, GuideME and Glodium from the matching pack.

| Release and routes | Original `2663ae1d` | Packaged SIU `5b1c9d50` | Comparison `d7499409` |
| --- | --- | --- | --- |
| ATM10 file 8705124, 15 openings | [51344856653](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344856653) | [51347329128](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347329128) | [51348315452](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348315452) |
| 26.1.2 file 8380989, 14 openings | [51344864404](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51344864404) | [51347321232](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51347321232) | [51348550756](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51348550756) |

All four clients passed. I reviewed every comparison sheet. Each window keeps its full localized name in the title bar, including the shared menus. Controller gauges, upgrade slots, inactive electrode labels, honeycomb cells and the ME import configuration and storage headings remain visible. The populated export screen puts the inventory below the hatch without covering the sample grid or the two buttons.

Hatch display slots represent filters. Treating them as ordinary storage let the desktop intercept clicks with a carried stack. The adapter routes these clicks and publisher controls to the active hatch, and dispatches field updates by menu ID. Both desktop probes enable the beehive export hatch, change its filter mode, set one sample from three honeycombs, verify the player retains all three and clear the sample. The [layout and action checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51343859574) cover bounds and invalid inputs. These runs do not establish sustained production, an operating AE2 network, optional AE2 absence or every possible recipe-browser gesture.
