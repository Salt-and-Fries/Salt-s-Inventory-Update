# Easy Villagers and Easy Piglins

## Opening the blocks

[The hosted profiles](../../qa/atm/villagers.py) use the ATM10 8.8 Easy Villagers file on 1.21.1 and both ATM11 1.0.0 files on 26.1.2. Easy Piglins on 1.21.1 is an extra mod in the isolated profile. Its [file pins](../../qa/atm/piglins.json) and the [other Villagers releases](../../qa/atm/villagers.json) are separate. Either mod can register independently.

The instructions in ATM10’s `kubejs/client_scripts/tooltips.js` and ATM11’s `kubegroovy/client_scripts/tooltips/easy_villagers.groovy` matter to a player opening a Trader. Install a villager and then use a job site block such as a composter on the machine. Use the staffed block with an empty hand to see its trades. [EasyVillagerFixture](../../functional-tests/src/main/java/org/siu/fixture/EasyVillagerFixture.java) checks both types of trader and compares the block’s occupant and workstation with the server before opening.

## Controls and inventory

* [Auto Trader](../easy-villagers/src/main/java/com/salts_inventory_update/compat/nativewindows/VillagerWindows.java) retains the preview row and both arrows above the input and output areas. The earlier 26.3 [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51899668914) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904367358) Next captures show the offer of 20 wheat for an emerald. The player inventory stays separate. [The session handler](../easy-villagers/src/main/java/com/salts_inventory_update/compat/nativewindows/VillagerMenus.java) selects the previous or next trade on the block and updates the open menu. Captures check the preview, while the integrated server checks the selected index.
* The ordinary Trader opens a vanilla merchant. [The reroll attachment](../easy-villagers/src/main/java/com/salts_inventory_update/compat/nativewindows/VillagerCycle.java) uses Easy Villagers’ configured button location, eligibility and key. Press arms the shortcut, release rerolls once and suspension clears it. The desktop exercise types C in an anvil with the merchant still open and checks that the offers stay unchanged. In the 1.21.1 [original purchase](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900118549) and [desktop purchase](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51900113380) frames both players have one emerald, raised merchant experience, empty payment slots and no reroll control. Farmer prices differ between worlds. Each purchase uses the server’s actual offer and checks its use count.
* The Breeder, Converter and Incubator keep the publisher’s input and output panel. The Inventory Viewer keeps equipment slots and is absent from the 1.20.1 release. The Farmer and Iron Farm share an output menu. The production checks pay the selected Auto Trader offer and pass an adult through the Incubator. They seed the final output cell on the Farmer and Iron Farm so the player can collect crops and iron immediately. Each check attempts to put the product back in the output and verifies the final server count.
* The [Barterer](../easy-villagers/src/main/java/com/salts_inventory_update/compat/nativewindows/PiglinBarterer.java) reuses the same 162 by 61 input and output artwork. Its menu remains independent, with no generic storage cells. In the 1.20.1, 1.21.1 and 1.21.11 pairs, one gold ingot turns into enchanted iron boots in the first output and stone stays in the player inventory. Both 1.20.1 and 1.21.1 retrieval pairs show all eight machine slots empty and the boots beside that same stone. Both four-cell rows keep their centered labels above the detached inventory. The checks accept the actual randomized reward and verify its item and count after collection.

## Mouse Tweaks and the trade lock

In [ATM10](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906692772)
and [ATM11](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906697606)
at `21d936e14`, pressing Next failed before the menu could send the
request. During a Mouse Tweaks preview, Core snapshots item stacks,
the cursor, experience and menu data so it can undo the simulated
click before sending the real server action. Auto Trader's data
getter reads the offer from a server block entity. The client menu
has no such entity. It receives a single synchronized value and
stores it as the trade lock.

The [menu binding](../easy-villagers/src/main/java/com/salts_inventory_update/compat/nativewindows/VillagerMenus.java)
now returns that synchronized client value for index zero. A sold-out
offer is 0 and an available offer is 1. Other data slots still use
their normal getters. The preview restores each value through its
original setter, including the lock. Offer selection, payment and
output still run on the server.

The two focused desktop profiles include their pack's Mouse Tweaks
release, 2.26.1 for ATM10 and 2.31 for ATM11. The test marks the
unused first offer sold out on the server and waits for the client
lock. It then flips the lock inside a local preview and verifies
rollback. After restocking on the server it checks the reverse
transition before clicking Next and Previous and completing a sale.
The SIU-free originals retain the earlier dependency set.

At `1005939c0` both [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909116722)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51909120176)
passed 206 checks and captured 27 frames each. Both sold-out frames
show the red cross over the trade arrow. On 26.1.2 Next switches
from potatoes to wheat, with the arrow clear. Both runs show the
restored lock and completed sale in the server and client checks.
These are the focused profiles with the two pack Mouse Tweaks files.

## Hosted evidence

Links use the tested revision. Counts include setup, assertions and captures in the desktop run. Blank cells have no corresponding run recorded here.

| Minecraft | Loader | Easy Villagers | Easy Piglins | Original | Desktop | Passing | Frames |
| --- | --- | --- | --- | --- | --- | ---: | ---: |
| 1.20.1 | Forge | 1.20.1-1.1.39 | 1.20.1-1.1.0 | [e20ad7f15](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901791834) | [e20ad7f15](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901784108) | 183 | 24 |
| 1.21.1 | NeoForge | 1.21.1-1.1.49 | 1.21.1-1.1.0 | [e20ad7f15](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901788053) | [e20ad7f15](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901773194) | 196 | 26 |
| 1.21.11 | NeoForge | 1.21.11-1.1.49 | 1.21.11-1.1.7 | [a5e21b37b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51905300449) | [51b59c95d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51906009099) | 196 | 26 |
| 26.1.2 | NeoForge | 1.1.49+26.1.2 | 1.1.9+26.1.2 | [b7f167cbf](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904362696) | [b7f167cbf](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904357995) | 196 | 26 |
| 26.2 | NeoForge | 1.1.49+26.2 | 1.1.9+26.2 | [b95a4f925](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937886472) | [b7f167cbf](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51904372721) | 196 | 26 |
| 26.3 | NeoForge | 1.1.49+26.3 | 1.1.9+26.3 | [b95a4f925](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51937889801) | [56f347929](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912671191) | 196 | 26 |

`06f091100` covers both mods through rerolling and barter. `8f28aee71` adds the completed merchant sale. `e20ad7f15` adds the real installation and output exercises. The 1.21.1 Auto Trader pair shows different valid sales. One emerald buys six bread in the original and 15 beetroots buy one emerald on the desktop. Each product appears under Output Items with the payment row empty. Both Farmer frames show eight wheat at the right edge of the fourth cell, with the count visible. Both 1.20.1 Incubators show the adult in the first output directly below the empty input.

On 1.21.11 the original Auto Trader exchanges one emerald for six bread. The desktop offer exchanges 20 wheat for one emerald. Each first output matches the preview and the payment row clears. The Barterer frames agree on the boots in the first output and the stone in the player inventory. [The first desktop rebuild](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51905296258) stopped at an unrelated tooltip harness compilation error. The table records the subsequent in-world run.

The 26.1.2 original and desktop Auto Trader frames show the same potato offer and an emerald in the first output, with both input rows empty. Both Barterer retrieval frames put enchanted boots beside stone and show all eight machine cells empty. The 26.2 Iron Farm count fits at the right edge of its fourth output and the 26.3 Incubator displays the adult directly below the empty input. On these releases the harness must wait until the world is ready to construct sample stacks. [The earlier 26.1.2 launch](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51901779589) stopped before the first menu because the fixture constructed stack components during startup.

Both expanded 26.2 and 26.3 originals at `b95a4f925` have 24 frames. The `villager-auto_trader-product` pairs show the potato preview, an empty four-cell payment row and a single emerald in the first output. The `villager-barterer-retrieved` pairs show eight empty machine cells with the enchanted boots and stone in the first two inventory slots. The desktop keeps the complete slot rims and both labels clear of the title and the separate inventory.

The profiles use an integrated server. They do not time an entire breeding, conversion or harvesting cycle, simulate two players trading at once or establish persistence after a pack restart.
