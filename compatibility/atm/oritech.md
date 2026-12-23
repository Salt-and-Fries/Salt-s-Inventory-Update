# Oritech

Hosted profiles use the ATM10 and ATM11 pack locks on NeoForge. The separate 1.21.1 Fabric pin is the same 1.2.14 release for that loader. All three execute the publisher’s own opening and rendering code. The ATM11 fixture includes GeckoLib because 2.0.0-exp17 instantiates GeoItem classes even though its dependency declaration alone does not pull them in. The 1.21.1 Fabric run uses the Fabric Config API Port.

## Machine panels

The `oritech` profiles open 27 physical stations per release. They include processing, power generation, storage and charging, drone, block automation, tree harvesting, forge, laser, centrifuge, portable tank, fuel and refinery layouts. The safe assembles with machine cores below the floor. The gantry machines get a real perimeter of frame blocks. The fixture rotates offsets using Oritech’s own geometry and runs normal multiblock validation. The older fertilizer selects the destroyer menu. The newer version also has renamed machine IDs and a fragment forge ID without the usual screen suffix.

* The controller caption identifies the original block, including aliases that share a menu. The original machine face retains native bars, models, animation, recipes, redstone actions and slots above the 83-pixel player tray. Keep the energy output slider’s last row intact on tall windows. The help button, equipment strip and Details panel attach independently. Trimming the covered part of the Details exclusion rectangle prevents a slice of player slots leaking below a taller side panel.
* The publisher sizes the Addons overlay to the entire game. The hosted version sizes it to the actual preview and scroll list. Its outer strip preserves the outside-click dismissal gesture. While open, all underlying slots and controls yield to the modal. A solid dimmer keeps clipped Details text out of the gap between panes. The 26.1.2 picture adapters project Oritech’s own item and block states through their source poses, retaining the model, effects, rotation and clip. [Initial 26.1.2 desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51371188448) demonstrated that just retaining the screen and route was insufficient because the native item renderer needs an explicit picture adapter.
* The tank’s two mouse buttons emit the original fluid container packet. An ordered server binding validates the active session, exact block and tank index and supplies the shared stack to the native handler. The result returns to the same cursor. The first interactive desktop checks caught a missed cursor handoff that left a full bucket untouched. The scenario checks both menu and cursor on each side across filling and emptying, then returns the water bucket to the player.

## Peripherals and controls

The `oriparts` profiles open seven inventory layouts and four full native controls per release. The catalyst, enchanter, particle accelerator, fuel and coolant ports, item filter, and augmentation inventory sit on the desktop. Both reactor ports use the same menu. Center the single well in the caption width and remove the other blank rows. Item Filter keeps the complete outline of the last row of samples, including the right border.

The comparator, inventory proxy, reactor diagram and augmentation selector are control-only screens. Keep these full-size with the original menu and input owner. The proxy sits against a working machine. The reactor uses a real rod and fuel port. A player standing on the augmentation pad gets the selector. Opening from the floor beside it gets the inventory. On 1.21.1 wait for the placed pad to reach the client before stepping onto it. Moving early can trigger the original `entityInside` hook while the client still has the reactor at the same coordinates.

The filter keeps its own settings packet and ghost widgets. The desktop validates the active menu, matching block, position and bounded single-item samples. The original three ingots stay on the cursor after creating one sample. Putting them back and clicking empty clears the filter. The JEI profile also checks canceled and accepted recipe samples, the server filter and subsequent recipe browsing.

## Hosted evidence

Each entry is one isolated game client on GitHub Actions. The release order in the table is fixed.

| Check and revision | 1.21.1 NeoForge | 26.1.2 NeoForge | 1.21.1 Fabric |
| --- | --- | --- | --- |
| Machine originals, `3212ca20` | [51370949928](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370949928) | [51370957087](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370957087) | [51370964151](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370964151) |
| Original Addons and tank, `d35b0325` | [51373332887](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373332887) | [51373348500](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373348500) | [51373362968](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373362968) |
| Desktop Addons and tank, `62abb467` | [51374801113](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51374801113) | [51374809336](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51374809336) | [51374818245](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51374818245) |
| Original peripherals, `89a35fa8` | [51373913346](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373913346) | [51373920537](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373920537) | [51373926822](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51373926822) |

Each `62abb467` desktop has 268 successful checks and 32 captures. The layout regression suite for independent panels, slots and crop bounds passed at `ce207b45` in [51375931205](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51375931205). These checks cover the routes and interactions shown. They do not prove every recipe, powered process, custom translation, resource pack, multiplayer configuration or full-pack performance.
