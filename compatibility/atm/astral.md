# Astral Sorcery

[ATM10’s 2.0.3.59 file](https://www.curseforge.com/minecraft/mc-mods/astral-sorcery/files/9281073) runs with ObserverLib 1.10.3 and Curios 9.6.1+1.21.1. The isolated NeoForge 21.1.268 profiles ran the [original client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295561808) at `471e931c` and the [packaged desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298646894) at `53bcb629`. Each captured eleven Astral frames. The desktop passed 74 Astral checks.

| Opening | Original | Desktop behavior |
| --- | --- | --- |
| Use the Astral Tome | Tome reader | Keeps the native reader and Escape path |
| Sneak-use a tome with Aevitas memorized | 37 menu cells including one learned paper | The brown paper tray retains its original sockets. Taking a paper leaves the learned pattern available and one real sheet in inventory. |
| Use the retrieved sheet | Constellation drawing | Keeps the publisher’s full-screen viewer |
| Illumination and Resonance | 45 and 53 menu slots | The smaller marble table keeps its recipe and side panels above the detached inventory. |
| Luminance and Radiance | 70 slots each | The large marble frame retains the outer pattern and the tier-specific right side. |

The two activations of the tome intentionally have different owners. The paper tray uses a real held-item desktop session and a virtual learned result. The native reader has no inventory transaction. The harness checks both transitions, validates the resulting paper on the server and opens it through ordinary use.

The photographed Resonance table and paper tray retain the same grid positions and artwork as the originals. The detached marble frame needs a bottom bevel where the old player pane overlapped. Its corners and center strip come from the original texture. Each altar probe inserts three iron ingots into the first crafting cell, checks the server and returns them. Desktop title assertions catch raw translation keys.

## Expanded Resonance and attuned crystals

The [original 9ce0d2305](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100611569) and [desktop be658eda3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52101883266) opened the expanded structure, including its 24 read-only relay cells. ObserverLib placed the publisher's pattern. The structure observer activated the 69-slot menu. The first and last occupied relay positions (45 and 68) displayed the emerald and diamond. Clicking each left the real relay inventories and the player's cursor unchanged.

On Luminance and Radiance, the same rock crystal item can carry different attunements and randomly assigned attributes. The fixture lets the publisher initialize each crystal before comparing its components. Both altars rejected the unbound sample in slot 69. A Shift-click transferred the Aevitas sample into the focus and removal returned the original stack. The [first desktop attempt](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52100608221) had Inventory focused and routed to the hotbar. The passing case selects the altar's transfer control explicitly. It checks server and client contents after both operations.

The desktop run recorded 129 passes and 16 frames including two harness frames. The [pixel review at 4da4a4a56](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52102653348) measured 12 work surfaces. It found zero differences in the learned tray, fixed altar art, slots or reconstructed lower bevels. The moving constellation in the 124 × 124 star field had 329 illuminated pixels in the original and 378 on desktop, with 697 pixel differences inside this region. The comparison requires the star field on both sides and matches its frame exactly.

These fixtures do not complete a ritual or a full starlight progression. To check those paths, finish a valid recipe with the resonating wand, then reopen a tome with multiple learned patterns after reconnecting.

## ObserverLib structure preview

With the Radiance altar incomplete, use the resonating wand while crouching in Survival. Creative crouch-use would auto-build the pattern. In the original [52273838686](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273838686) and desktop [52273832599](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273832599) at `55dfc8633`, the mod's server packet triggered the real `SimpleBossInfo` for the Iridescent Crafting Altar. Both clients kept one partial bar through the inventory round trip and removed it when the server removed the altar. The desktop recorded 137 passes and 20 frames. The final expanded Resonance structure and the relay checks still ran afterwards.

The first comparison [52274660952](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52274660952) looked for a marble frame on the new HUD pictures. [52275010833](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275010833) and [52275268172](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275268172) identified the dimmed title and centered hover as distinct from the grid. In [52275718865](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52275718865) the bar spans all 360 sampled columns on both clients before, during and after inventory, then zero on removal. All 1,060 bright title pixels match before and after the inventory. The [inventory comparison](jei.md#inactive-inventory-slots) accounts for the two different hovered rows. The world particles vary. No extra SIU bar or menu is needed.
