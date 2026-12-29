# Display settings

The [display profiles](../../qa/atm/displaymods.py) enter the registered settings factories from an in-world pause screen. These are full-screen editors with no inventory slots. The [controls](../../functional-tests/src/main/java/org/siu/fixture/ModOptions.java) check the original parent, close to the world, then exercise inventory and resource reload.

## Borderless Window

The native **Cancel** callback resets the saved values but leaves the three static `OptionInstance` fields on the previous draft. Its callback takes a new baseline on resize. All three original runs failed the reopen check. On ATM10 the disabled state hides the display-mode row and shows the red explanation. After cancel, the corrected client shows Enabled and the original mode again. It retains the original button positions, native warning below Apply and Cancel, and conditional mode controls.

[The correction](../borderless/src/main/java/com/salts_inventory_update/compat/borderless/mixin/BorderlessScreenMixin.java) captures the configuration once per editor and reconciles the controls with the live values. Apply keeps the publisher's change and window handling. Removing the screen by other routes restores the initial options and configuration, even if the controls were rebuilt after an edit. It only runs on the releases below. The fixed clients exercise Cancel, resize and Cancel, Escape, Apply, reopening after each and a second Apply restoring the initial setting. These are checks of the editor and in-session persistence. They do not test a physical monitor changing modes.

| Version | Mod | Original failing reopen | SIU | Checks and stages | Captures |
| --- | --- | --- | --- | ---: | ---: |
| Forge 1.20.1 | 1.20-1.6.0 | [52260805382](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52260805382) | [52262540621](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52262540621) | 34 | 6 |
| NeoForge 1.21.1 | 1.21.1-1.7.5_1 | [52260795039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52260795039) | [52262530265](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52262530265) | 34 | 6 |
| NeoForge 1.21.11 | 1.21.11-1.7.6 | [52260816189](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52260816189) | [52262535477](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52262535477) | 33 | 6 |

## Model Gap Fix

The Forge and NeoForge releases in the first two rows register configuration data but no dedicated screen with the loader. These checks verify the missing factory in a client with the real mod. Third-party configuration browsers can still provide their own routes.

The two Fabric checks include Mod Menu and YACL 3. Both original clients return no editor. Each corrected client passed 20 checks and stages with five frames, including opening the editor, finding `indent` in the search field, returning to the caller and opening the inventory after reload. The original has no matching editor image. Tests without Model Gap Fix use other mods' settings, search, reopening and world previews.

| Fabric | Mod | Original | SIU | Without Model Gap Fix |
| --- | --- | --- | --- | --- |
| 1.20.1 | 1.15 | [52263107559](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263107559) | [52264255706](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52264255706) | [52263112654](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263112654) |
| 1.21.1 | 1.21-1.6 | [52260784144](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52260784144) | [52260778802](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52260778802) | [52261275542](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52261275542) |

On 1.20.1 the existing Mod Menu entry asks for the legacy YACL 2 interface. The [YACL 3 editor](../model-gap-fix/src/main/java/com/salts_inventory_update/compat/modelfix/ModelFixEditor.java) fills the empty result with both platforms' original defaults, limits, value bindings and save callback. The first run [52263102293](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263102293) passed search but rendered the 0.0001 indent as 0.00. Now the label and editable text preserve the same precision. The hosted check verifies all five fields on two tabs. On 1.21.1 the mod omits its Mod Menu registration and checks the older library ID even though it ships a YACL 3 implementation. [The provided factory](../fabric-modmenu/src/main/java/com/salts_inventory_update/compat/modmenu/SaltsInventoryModMenu.java) opens the publisher's own screen, including its original field names. These tests do not measure changes to individual rendered item models.

## ModernFix and Simple Weather

The [visual settings profiles](../../qa/atm/visualsettings.py) enter the native configuration factory. ModernFix uses its own scrolling list, red or green value buttons and a separate narrow question-mark column. The test clicks a visible help button and returns to the same editor without changing an optimization. The dynamic resources help in the 1.21.1 comparison has the same heading, help text and Done button in both clients. No wiki link is activated.

NeoForge 1.21.1 opens Simple Weather directly. The later versions first offer client and common files. The player selects client, visits Rain Settings and Snow Settings via their matching Edit buttons, then backs out to the parent. The comparisons retain the original fields, sliders and bottom action row. Long labels use the loader's truncation on both sides. There are no player slots on these pages. The profile returns to the game and verifies inventory access before and after reload.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52263936964](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263936964) | [52263931834](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263931834) | [52265259724](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52265259724) |
| 1.21.1 | NeoForge | [52265911982](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52265911982) | [52265906376](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52265906376) | [52266716706](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266716706) |
| 1.21.11 | NeoForge | [52265923128](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52265923128) | [52265917199](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52265917199) | [52266722748](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266722748) |
| 26.1.2 | NeoForge | [52265934288](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52265934288) | [52265928521](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52265928521) | [52266728309](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266728309) |
| 1.20.1 | Fabric | [52263926812](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263926812) | [52263921682](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263921682) | [52264956181](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52264956181) |
| 1.21.1 | Fabric | [52263916403](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263916403) | [52263911077](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263911077) | [52264962170](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52264962170) |


The three ModernFix-only profiles have 21 passes and five frames each. NeoForge 1.21.1 and 26.1.2 cover both mods with 30 and 33 passes respectively. NeoForge 1.21.11 covers Simple Weather alone with 27. The 1.21.11 and 26.1.2 releases require Volumetrics, missing in [52263906033](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263906033) and [52263894754](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263894754). The original runs [52263883524](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52263883524) and [52264950467](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52264950467) exposed two test input errors. The label is a separate widget from Edit, and a nested click must go to the live section. These corrections are confined to the test launcher and driver. The checks cover configuration UI, not rendering performance.

## Cancel after resizing

The earlier fix still allowed the publisher's Cancel callback to write all three configuration values before the screen removal callback restored the opening state. Forge 1.20.1 [52407588784](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407588784) exposed the problem after resizing. The log reports the first Cancel resetting Enabled to true and the second resetting it to false, although the player never pressed Apply. After several file change notifications, reopening showed Disabled. The hook was active in both openings.

The reviewed versions build a fresh Cancel callback during every resize. Each callback closes the screen after writing the values captured at that initialization. A resize can capture the unsaved draft. The [new hook](../borderless/src/main/java/com/salts_inventory_update/compat/borderless/mixin/BorderlessScreenMixin.java) routes Cancel through the same close path as Escape before that write can occur. The screen's removal handler owns restoration from the initial snapshot. Apply still commits through the publisher's original callback.

The hosted case now repeats edit, resize twice, Cancel and reopen after applying the opposite setting. This distinguishes a real per-opening snapshot from a reset to the startup default. It then applies the original value and opens the editor again to verify it.

At `56974de5d` the updated test passed on all three targets. Each run includes six captures. The Forge captures show the disabled view and the restored Enabled view with the mode row. All three logs record successful `display-original`, `display-persist`, `display-reopen-inverse` and `display-restored` stages. The stale publisher write is absent.

| Release | Check | Successful steps and assertions |
| --- | --- | ---: |
| Forge 1.20.1 | [52410016502](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410016502) | 37 |
| NeoForge 1.21.1 | [52410022657](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410022657) | 37 |
| NeoForge 1.21.11 | [52410031414](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410031414) | 36 |
