# AgriTech Evolved

Project 1287394 has five matching releases. The 26.1.2 profile takes file 10132889 from ATM11. Standalone files 10132868, 10132872, 10132891 and 10132897 cover Forge 1.20.1 and NeoForge 1.21.1, 26.2 and 26.3. The pin and release mapping lives in `qa/atm/agritech.py`.

## Production routes

All five releases carry the same six UI textures. `AgritechMenus` preserves the publisher's block-position opening data and server menu. `AgritechWindow` gives each device its own title, original machine face and separate inventory. The nine block variants resolve to seven menu IDs.

| Menu | Layout and action |
| --- | --- |
| `planter_block_menu`, `advanced_planter_block_menu` | Keep both planter layouts, seed input and their different narrow progress strips. |
| `composter_menu` | Keep the composter's distinct progress area and input. |
| `burner_menu` | The fuel well and charge column remain together. The interaction check inserts compacted biomass and waits for positive stored energy on both sides. |
| `capacitor_menu` | Tier 1, 2 and 3 share the original wide meter. |
| `silo_menu` | Keep all 63 extraction cells and the range socket on the right. A click with an upgrade over the last extraction cell must leave the upgrade on the cursor. Slot 99 is the intended socket. |
| `fertilizer_spreader_menu` | Use the full automation grid and right-side charge strip. The check inserts bone meal. |

## Hosted evidence

Initial desktop runs on `afd3e305` covered the nine opening routes and layout selection on [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370194778), [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370187198) and [NeoForge 26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51370180131). The extended interaction checks clear drops from the previous device in the isolated station, use real slot clicks and confirm the resulting state on the integrated server.

The original clients on `2e0ab892` passed the extended sequence on [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51374055646) and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51374062274).

## Missing range upgrades on 26.2 and 26.3

The pinned original releases both reject the first range upgrade in the silo's upgrade socket. [Original 26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51374826218) and [original 26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51374832896) stopped at that click. Both archives declare all three range upgrades in the general module list. Their server socket validator uses the separate `agritechevolved:agritechevolved_range_modules` tag, which is absent in these two files. The corresponding tag in the earlier three releases contains `rm_mk1`, `rm_mk2` and `rm_mk3`.

Compatibility restores those three optional entries on 26.2 and 26.3 NeoForge when AgriTech is present. The tag is additive. It grants no items and makes no changes to recipes, costs or upgrade strengths. Devices checking the same tag can again use the publisher's range bonuses. **Install Compatibility on the authoritative server** as well as the client for this data fix. An unmodified server still decides which upgrades it accepts.

The original-only comparison now checks that the exact tag has no members and the stack remains on the cursor after the rejection, on both sides. Desktop checks still require actual insertion and an empty cursor. Neither check allows an insert into the protected output.

The desktop sequence on `2e3852ba` passed on 1.21.1 [51378264195](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378264195) and 26.1.2 [51378272007](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378272007). At `f2386fbe`, the original rejection and empty tag were confirmed on 26.2 [51378614123](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378614123) and 26.3 [51378621524](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378621524). With Compatibility installed on both sides the same inputs led to successful range-module insertion on 26.2 [51378629075](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378629075) and 26.3 [51378637029](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51378637029). All four desktop runs protected the final extraction cell, verified the burner's charge increase and checked seed and fertilizer inserts.

The [Forge 1.20.1 desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51380398127) at `992122f10` completed 122 checks with 17 captures. It covers the range module, protected extraction cell and burner interaction on the fifth supported target.

## Charging all three capacitor tiers

The powered comparison starts with an empty device, seeds precisely half its capacity and places an AgriTech biomass burner beneath it. The fixture supplies compacted biomass through the burner's own input slot. A pass requires a positive transfer rate, the correct tier and more than half capacity on both server and client. The seeded charge alone cannot pass.

On NeoForge 26.1.2 at `ac468a98b`, [51875285655](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875285655) saved 19 original frames. [51875282124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875282124) passed 134 desktop checks and saved 20 frames. The paired `ate-capacitor_tier3-active` captures show the native striped fill, the complete RF count and percentage. The two images sample a running burner on different ticks at 2,001,250 and 2,001,375 RF. The same revision produced 19 original 1.21.1 frames in [51875279016](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875279016).

## Slot ownership on earlier loaders

The older loader slots use a single placeholder inventory, so equal slot indices in two machines can appear to identify the same stack. Forge 1.20.1 and NeoForge 1.21.1 now register each slot's actual handler. The silo regression checks the backing inventory and individual physical index of each of its 63 extraction cells and the upgrade socket. On 1.21.1 [51875584970](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875584970) at `ce6c20c55` passed 136 checks with 20 captures, including all three powered capacitors. The paired `ate-capacitor_tier1-active` frames preserve the meter, RF and percentage readouts.

The same powered sequence and all 64 silo identity checks passed on Forge 1.20.1 at `ce6c20c55`, [51875581029](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51875581029) with 136 checks and 20 captures. NeoForge [26.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876117514) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51876121689) at `b73a14cb5` each passed 134 checks and saved 20 frames. These modern devices do not use the older slot handlers. Their capacitor increases, silo output protection and range module insertion were all checked.

## Harvest, compost and automation

The two pack-version pairs at `044e07252` use unmodified machine speeds, drops and energy consumption. The basic planter runs passively. The other machines begin empty, with a half-full tier-one capacitor placed below them only after the inputs are present. The test checks real energy transfer and the displayed progress. Both planters use wheat seeds, infused farmland and compacted biomass. The advanced planter has two upgrade sockets between its soil and fertilizer. Both original and desktop clients rejected the original test's attempt to insert fertilizer into the upgrade socket. The corrected path clicks slot 40 on the advanced planter and 38 on the basic one. The composter consumes 24 wheat seeds to produce one biomass.

| Target | Original | Desktop | Desktop checks and frames |
| --- | --- | --- | --- |
| NeoForge 1.21.1 | [51946854155](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946854155) | [51946850156](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946850156) | 179 and 35 |
| NeoForge 26.1.2 | [51946861965](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946861965) | [51946857945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51946857945) | 177 and 35 |

The silo draws from a working planter at the inclusive range of 32 blocks with the Mk 1 upgrade. A second planter at 33 must harvest but keep its wheat. The spreader sends all 16 bone meal to the planter at 16 and none to the planter at 17. Keeping both targets in loaded vertical sections avoids dependence on view distance. A normal close and fresh interaction reopen the partially filled silo, retaining the upgrade. Each harvest and compost result is shift-clicked into the player inventory. The server compares quantities using the actual wheat yield, which can vary.

The `-running` captures retain the narrow green progress and red power strips. In `-finished` the planters have used the fertilizer and the composter displays its product in the output column. In `ate-silo-reopened` and `ate-silo-collected` the range module stays on the right and the harvested wheat leaves the grid. Vanilla shows the hotbar at the bottom of the original inventory. SIU keeps its separate hotbar and inventory, preserving the actual transfer destination.

The same work cycles passed on Forge 1.20.1 at `da5dfb80e` ([51948542934](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948542934), 179 checks and 35 captures). NeoForge 26.2 ([51947619038](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947619038)) and 26.3 ([51947622483](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51947622483)) at `7426236e9` each passed 177 checks with 35 captures. Both planters' working views show the same seed, soil, fertilizer and output columns across these releases. The automation frames confirm the rightmost module well and power strip remain clear of the inventory.

The unmodified 26.2 ([51949921704](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949921704)) and 26.3 ([51949925095](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949925095)) clients at `993d87127` each saved 34 frames. Both refused the upgrade. After the player returned the module to inventory, the silo harvested at 16 blocks and left the planter at 17 untouched. Compare `ate-silo-reopened` and `ate-silo-collected` with the desktop runs above. Only the repaired desktops show the module in its side socket after reopening. In both cases the underlying wheat reaches the player.

## JEI from the progress strips

The advanced planter and composter count the lower edge of their clickable rectangles. The painted bars end at row 71. The click handlers accept rows through 73 and 72 respectively. The previous crop discarded those final rows. The desktop now retains the complete interactive area while still excluding the original inventory caption.

| NeoForge | Original | Desktop at `da5dfb80e` | Desktop checks and frames |
| --- | --- | --- | --- |
| 1.21.1 | [51949024042](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51949024042) | [51948510560](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948510560) | 191 and 38 |
| 26.1.2 | [51948934464](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948934464) | [51948518799](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51948518799) | 189 and 38 |

During a real cycle the clients click the final accepted row on each machine. Both planters open AgriTech's shared planter category. The composter opens Composting. The three visible recipe cards, left tabs and right catalog match each original on its own release. The first native observer assumed that every JEI screen belonged to the player's inventory. It now verifies the same live machine under the recipe viewer. Both clients return to that menu, finish work and collect the server-confirmed result.

The hosted comparisons for 1.21.1 ([51950057157](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950057157)) and 26.1.2 ([51950060513](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51950060513)) pair each JEI frame with the same machine on the same mod and catalog versions. These checks cover ordinary closes and reopens within a connection. Reconnect and full-pack behavior require separate evidence.
