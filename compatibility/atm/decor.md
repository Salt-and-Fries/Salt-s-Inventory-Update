# Furniture storage

## Menu ownership

The [focused profiles](../../qa/atm/decor.py) use normal right-click on placed furniture. The native driver verifies the opened screen, menu, size and return to gameplay. The desktop driver checks the detached inventory, takes 32 items, returns them, and compares the authoritative cursor and block contents on both sides of the transfer. The Macaw drawer counter also checks the centers of the first and last cells, combines two 32-item stacks with the SIU sort control and Shift-transfers the resulting stack. These checks cover both menu implementations.

- **Macaw's Furniture** uses a vanilla three-row chest on Forge and NeoForge. A registered example chest in older sources is not the route opened by the block. Fabric's `FurniturekEntity` instead creates `mcwfurnitures:furnitures`, with `net.kikoz.mcwfurnitures.storage.FurnitureScreen`. It still has the standard homogeneous grid of 27 cells followed by 36 player slots. The native title and grid are sufficient for SIU automatic hosting. The [Fabric comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872874949) and [Forge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872878408) show distinct title framing, the same nine-by-three storage and no second player grid. The Macaw drawer, drawer counter and cupboard counter all accept the same gestures.
- **Handcrafted** uses a vanilla three-row chest for the drawer and a vanilla smoker for the oven. The oven test supplies raw beef and moves coal from the player inventory, waits for the cooked result, then collects it with Shift. The output, flame, recipe book and detached inventory stay in their respective windows.
- **Storage Delight** has separate drawer, glass cabinet, ordinary cabinet variant, small drawers, bookshelf, countertop, drawer with books and drawer with door block entities. The newer releases add a cabinet class used by pale oak. Their menu factories all select the three-row chest. The extended profiles exercise representatives of each class, plus glass-door and single-door variants, and repeat the sort and Shift balance check on a Storage Delight drawer.

## Hosted comparisons

The first four pairs cover Macaw's Furniture 3.4.1 and Handcrafted 3.0.6 on 1.20.1 or 4.0.3 on 1.21.1. Each desktop run reported 102 passing steps and assertions and nine frames. The final two cover Macaw's Furniture 3.4.2 alone, with 65 passing steps and assertions and six frames each.

| Target | Original | Desktop |
| --- | --- | --- |
| 1.20.1 Forge | [21933ba87](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871782224) | [875bdb040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871857801) |
| 1.20.1 Fabric | [e3dbdd894](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872968313) | [e3dbdd894](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872964809) |
| 1.21.1 NeoForge | [e3dbdd894](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872975302) | [e3dbdd894](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51872971680) |
| 1.21.1 Fabric | [21933ba87](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871775050) | [875bdb040](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51871854207) |
| 26.1.2 NeoForge | [81bc1add0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873825611) | [81bc1add0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873822420) |
| 26.1.2 Fabric | [81bc1add0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873832082) | [81bc1add0](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51873828609) |

[ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205339285) previously exercised the Macaw drawer counter, Handcrafted drawer and oven, Storage Delight glass cabinet and drawer together. [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51205345651) exercised the Macaw drawer counter. These are earlier full-pack smoke checks. The focused evidence covers real menus on an integrated server, without asserting every wood finish or multiplayer permissions.

### Extended profiles

Each desktop link is a launch of that exact target. Shared references identify the Storage Delight layout used for comparison. The older nine-block set and the newer ten-block set both open vanilla chest screens. None of the twelve pinned Storage Delight archives defines a custom menu or GUI texture. The Macaw comparison also depends on loader. All twelve Macaw archives have an identical GUI PNG (SHA-256 prefix `a014a8de`). Only Fabric supplies `FurnitureScreen`. For the later releases compare the Macaw frames to the matching loader in the 26.1.2 pair above. For 1.21.1 Fabric use that target’s original Macaw and Handcrafted frames above.

The [1.21.1 NeoForge reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874196068) and [1.21.11 Fabric reference](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51874199260) exposed orphaned pantry assets. All twelve selected archives ship `oak_pantry_cabinet` models but none contains a pantry block registration. The corrected profiles use nine registered Storage Delight blocks on 1.20.1 and 1.21.1 and ten on newer versions.

The initial 1.21.11 Fabric [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875272510) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875268986) reports completed their game interactions but failed the version check. Fabric Loader reports the declared date `26.07.01` as `26.7.1`. The launcher now expects the numeric date while preserving the exact release suffix and archive digest.

| Target | Original | Desktop | Passing steps and assertions | Frames |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Forge | [af13aeaf6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877311229) | [af13aeaf6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877276248) | 244 | 19 |
| 1.20.1 Fabric | [af13aeaf6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877314831) | [af13aeaf6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877280178) | 244 | 19 |
| 1.21.1 NeoForge | [ac468a98b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875265622) | [ac468a98b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875262325) | 244 | 19 |
| 1.21.1 Fabric | Shared [1.20.1 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877314831) | [af13aeaf6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877283957) | 244 | 19 |
| 1.21.11 NeoForge | Shared [1.21.11 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876112939) | [af13aeaf6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877287607) | 222 | 17 |
| 1.21.11 Fabric | [b73a14cb5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876112939) | [b73a14cb5](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876108808) | 222 | 17 |
| 26.1.2 NeoForge | Shared [1.21.11 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876112939) | [af13aeaf6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877290911) | 222 | 17 |
| 26.1.2 Fabric | Shared [1.21.11 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876112939) | [af13aeaf6](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877294262) | 222 | 17 |
| 26.2 NeoForge | Shared [1.21.11 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876112939) | [a38944d4d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877675050) | 222 | 17 |
| 26.2 Fabric | Shared [1.21.11 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876112939) | [a38944d4d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877678039) | 222 | 17 |
| 26.3 NeoForge | Shared [1.21.11 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876112939) | [853f06766](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877398304) | 222 | 17 |
| 26.3 Fabric | Shared [1.21.11 Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876112939) | [853f06766](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877395099) | 222 | 17 |

The first 26.2 [NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877297836) and [Fabric](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51877301268) attempts failed before gameplay because a shared villager fixture used an obsolete entity symbol. Both reruns above completed after that fixture was corrected.

In the extended 1.20.1 Fabric pair the Drawer with Books keeps the full translated title and 27 wells. The desktop moves secondary actions into the overflow button to leave room for that long title. The 26.3 Fabric pale oak Cabinet has enough header space to show the individual actions without crowding. Both desktop captures have aligned long and short edges and a single 32-item stack in the first cell.

In ATM10 8.8 the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932205327) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932201421) at `342b0230b` include the three projects together. Sheet 5 of the [paired review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51934211573) shows Glass Cabinet, Drawer, Oak Drawer and Furniture Inventory. Each retains the title and 27 cells with the matching stack at top left. The side buttons clear the rightmost column, and long titles use the overflow button. The [ATM11 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51932209537) at the same checkout includes Macaw’s Furniture.

## Storage Delight door state

Storage Delight periodically asks whether the visible inventory belongs to
a player. With a detached desktop session its six block counters only saw
the player's inventory menu, so a door could close under an open window.
`StorageOpenersMixin` lets the publisher apply its own identity check to
each of that player's open sessions. The original menu is restored as soon
as the check returns.

At `5fa1b9f64`, the 1.21.1 NeoForge original [52028508231](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028508231) and desktop
[52028504412](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028504412) (280 checks, 19 frames) and the 26.1.2 Fabric original
[52028516490](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028516490) and desktop [52028512309](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028512309) (262 checks, 17 frames) checked
each door on the client and server. The server must count one opener
while the drawer or cabinet is in use and zero after closing. Contents
must survive closing, except for the explicit transfer that empties the
first Glass Cabinet. The 1.21.1 Drawer with Books comparison shows 32
dirt in the upper-left cell in both views. The desktop retains the full
title and puts secondary controls in the overflow menu.
