# Easy Villagers and Easy Piglins

## Opening the blocks

[The hosted profiles](../../qa/atm/villagers.py) use the ATM10 8.8 Easy Villagers file on 1.21.1 and both ATM11 1.0.0 files on 26.1.2. Easy Piglins on 1.21.1 is an extra mod in the isolated profile. Its [file pins](../../qa/atm/piglins.json) and the [other Villagers releases](../../qa/atm/villagers.json) are separate. Either mod can register independently.

The instructions in ATM10’s `kubejs/client_scripts/tooltips.js` and ATM11’s `kubegroovy/client_scripts/tooltips/easy_villagers.groovy` matter to a player opening a Trader. Install a villager and then use a job site block such as a composter on the machine. Use the staffed block with an empty hand to see its trades. [EasyVillagerFixture](../../functional-tests/src/main/java/org/siu/fixture/EasyVillagerFixture.java) checks both types of trader and compares the block’s occupant and workstation with the server before opening.

## Controls and inventory

* [Auto Trader](../easy-villagers/src/main/java/com/salts_inventory_update/compat/nativewindows/VillagerWindows.java) retains the preview row and both arrows above the input and output areas. The 26.3 original and desktop Next captures show the offer of 20 wheat for an emerald. The player inventory stays separate. [The session handler](../easy-villagers/src/main/java/com/salts_inventory_update/compat/nativewindows/VillagerMenus.java) selects the previous or next trade on the block and updates the open menu. Captures check the preview, while the integrated server checks the selected index.
* The ordinary Trader opens a vanilla merchant. [The reroll attachment](../easy-villagers/src/main/java/com/salts_inventory_update/compat/nativewindows/VillagerCycle.java) uses Easy Villagers’ configured button location, eligibility and key. Press arms the shortcut, release rerolls once and suspension clears it. The desktop exercise types C in an anvil with the merchant still open and checks that the offers stay unchanged. In the 1.21.1 purchase screenshots both players have one emerald, one increment of merchant experience, empty payment slots and no reroll control. Farmer prices differ between worlds. Each purchase uses the server’s actual offer and checks its use count.
* The Breeder, Converter and Incubator keep the publisher’s input and output panel. The Inventory Viewer keeps equipment slots and is absent from the 1.20.1 release. The Farmer and Iron Farm share an output menu. The production checks pay the selected Auto Trader offer and pass an adult through the Incubator. They seed the final output cell on the Farmer and Iron Farm so the player can collect crops and iron immediately. Each check attempts to put the product back in the output and verifies the final server count.
* The [Barterer](../easy-villagers/src/main/java/com/salts_inventory_update/compat/nativewindows/PiglinBarterer.java) reuses the same 162 by 61 input and output artwork. Its menu remains independent, with no generic storage cells. In the 1.21.11 pair, one gold ingot turns into enchanted iron boots in the first output and stone stays in the player inventory. The checks accept the actual randomized reward and verify its item and count after collection.

## Hosted evidence

Links use the tested revision. Counts include setup, assertions and captures in the desktop run. Blank cells have no corresponding run recorded here.

| Minecraft | Loader | Easy Villagers | Easy Piglins | Original | Desktop | Passing | Frames |
| --- | --- | --- | --- | --- | --- | ---: | ---: |
| 1.20.1 | Forge | 1.20.1-1.1.39 | 1.20.1-1.1.0 |  |  |  |  |
| 1.21.1 | NeoForge | 1.21.1-1.1.49 | 1.21.1-1.1.0 | [8f28aee71](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900118549) | [8f28aee71](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900113380) | 142 | 22 |
| 1.21.11 | NeoForge | 1.21.11-1.1.49 | 1.21.11-1.1.7 | [06f091100](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899664520) | [06f091100](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899648255) | 131 | 20 |
| 26.1.2 | NeoForge | 1.1.49+26.1.2 | 1.1.9+26.1.2 |  | [8f28aee71](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900122754) | 142 | 22 |
| 26.2 | NeoForge | 1.1.49+26.2 | 1.1.9+26.2 |  | [06f091100](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899652817) | 131 | 20 |
| 26.3 | NeoForge | 1.1.49+26.3 | 1.1.9+26.3 | [06f091100](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899668914) | [06f091100](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899656733) | 131 | 20 |

`06f091100` covers both mods through rerolling and barter. `8f28aee71` adds the completed merchant sale. The later block installation and output exercises require a further run. The profiles use an integrated server. They do not time an entire breeding, conversion or harvesting cycle, simulate two players trading at once or establish persistence after a pack restart.
