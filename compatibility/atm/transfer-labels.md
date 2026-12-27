# Transfer Labels

All four decal types open `transfer_labels:label_addon_container`. An item or fluid label may insert or extract. The block ID alone cannot identify either the decal or the block face. Keep Titanium’s opening data and its server-side locator. A detached menu closes if the locator stops resolving to the same provider, preventing upgrades from remaining bound to an old label after another player replaces it.

The template retains the two left controls, the 5 × 4 filter grid and both upgrade slots. The SIU title shows the face, with the player cells in their own window. Titanium’s addon widgets use the hosted screen for clicks and scrolling in desktop mode. The ordinary Titanium path remains available outside SIU.

## Paired hosted evidence

| NeoForge target | Transfer Labels and Titanium | Original at `c1dce517` | Desktop at `77797819` | Pair at `9c10fbaa` |
| --- | --- | --- | --- | --- |
| 1.21.1, 21.1.268 | ATM10 0.1.9 and 4.0.57 | [51314419757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314419757) | [51312246134](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312246134) | [51315359781](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315359781) |
| 26.1.2, 26.1.2.130 | 0.2.0 beta and ATM11 Titanium 4.0.19 | [51314427223](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51314427223) | [51312218906](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51312218906) | [51315366591](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51315366591) |

Both comparisons show all four original layouts and the configured item and fluid inserts. The blue grid changes to green under the whitelist rule. The coal or water sample stays visible, the original stack returns to the player, and the spare label occupies the matching upgrade slot. The detached inventory has clear space beneath the controls. Each insertion probe also scrolls the mode selector and verifies settings and stack counts on the server.

These isolated launches use the pinned mod files in `qa/atm/labels.py`. The 26.1.2 beta extends coverage beyond the ATM11 lock. The follow-up below covers all four types. A second human player and network latency remain untested.

## Live transfer, replacement and amount labels

Each editor now saves a whitelist, regulating mode, a coal or water sample and a spare decal. Close and reopen with the same face selected, then check both the menu and server. Sampling leaves the three coal or the bucket in the player’s inventory. Both item directions start with six coal and two redstone in the source and one coal at the destination. After 65 ticks only two coal have moved, reaching the configured target of three. For each fluid direction, add nine Amount upgrades to the 100 mB base rate to meet the 1,000 mB minimum exchange between a full and empty vanilla cauldron. The server checks both resulting block states. Replacing an open fluid extractor through the publisher’s removal and installation methods keeps its coordinates and type unchanged. SIU dismisses the obsolete session and the server verifies that the removed decal and ten upgrades return exactly once.

**1.21.1 NeoForge** runs [52089487486](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089487486) (original) and [52089483246](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089483246) (desktop) at `0af954c59` passed these checks. The earlier pair [52088519552](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088519552) measured a mean water color difference of 58 on each 32 × 20 sample. The immediate cutout blit replaced the opaque well’s alpha. `LabelFluidMixin` now preserves that channel during the fluid draw and restores the incoming color mask afterward. Comparison [52089463122](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089463122) measured zero on both samples after that fix. The final transfer comparison [52090219413](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090219413) measured 0 and 1 on animated water. All four reopened control, filter and upgrade regions and the amount glyphs for 3 and 1K matched exactly.
