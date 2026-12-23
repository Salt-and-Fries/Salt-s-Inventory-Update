# Easy Villagers

The publisher ships two distinct interactions. **Trader** opens a vanilla merchant with a reroll button. **Auto Trader** opens a machine with an offer selector and physical input and output rows. The two buttons have different protocols. Each SIU control addresses just the window that received the gesture.

## Machine shapes

| Route | Original content kept | Hosted checks |
| --- | --- | --- |
| Auto Trader | Both arrows, two payment previews, price arrow, larger result, input and output labels and four slots per row | Forward and back, displayed offers and server index |
| Breeder, Converter, Incubator | Two labeled four-slot rows with the original item restrictions | Bread inserted into Breeder and villager into Converter, empty Incubator |
| Farmer and Iron Farm | Shared output menu, centered label and all four output wells | Both actual block openings and independent titles |
| Inventory Viewer | Two storage rows, equipment label, armor placeholders and equipment cells | Empty and helmet-equipped states. Unavailable on 1.20.1 |
| Trader | Merchant offer list, level and payment area, native Easy Villagers reroll arrow | New offers after button click. SIU additionally exercises the configured key and a simultaneous anvil text field |

The SIU frame supplies the window title. Machine artwork excludes the player's inventory. The independent inventory appears below the machine when needed. The Trader arrow uses the space between the desktop title and merchant details, outside the payment slots and scroll bar. The left and right settings use the same 18 × 14 hit target. The publisher's hidden setting, eligibility, localized tooltip and disabled configuration still apply. A shortcut must start and finish on the foreground owner. A press consumed by another window's editor cannot reroll an offer.

The publisher's cycle handler consults the active merchant on the player. Compatibility resolves the session on the server and invokes that handler with the matching merchant in scope, so the resulting offer update goes to that merchant. Auto Trader arrows call the machine's own previous and next methods after server-side menu and direction checks. No client-provided offer or item stack is accepted.

## Hosted evidence

The `reference-villagers-<version>` and `villagers-<version>` profiles open the installed blocks through player interaction. The two worlds roll different novice offers, so the checks use the chosen index and updated offers within each run. The side-by-side review compares geometry, artwork, control placement and state.

| Minecraft and loader | Easy Villagers release | Original | SIU | Comparison |
| --- | --- | --- | --- | --- |
| 1.21.1 NeoForge | ATM10 1.21.1-1.1.49 | [51268421630](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268421630) | [51267730308](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267730308) | [51269628355](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51269628355) |
| 26.1.2 NeoForge | ATM11 1.1.49+26.1.2 | [51268415477](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268415477) | [51267723998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267723998) | [51269634169](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51269634169) |
| 1.20.1 Forge | 1.20.1-1.1.39 | [51268427155](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51268427155) | [51269897070](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51269897070) | Expanded shortcuts passed at `0c7d199b` |

The two NeoForge reviews paired the original at `d8166668` with SIU at `5d1680bf`. All 15 paired frames per release were inspected. Occupied armor and ingredient slots line up with their wells. Both arrow areas, offer counts and labels remain visible, with enough room for the merchant progress bar. [Layout checks](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51267718512) cover the native hit boundaries, removal of player rows and both merchant button positions.

The 1.21.11, 26.2 and 26.3 NeoForge profiles use separately pinned 1.1.49 releases in [the fixture lock](../qa/atm/villagers.json). These target runs, full-pack coexistence, a completed paid trade, and long-running production and breeding cycles remain separate checks. For a manual follow-up, buy an offer on a novice with the cycle key assigned, verify the button disappears once trades are locked, reopen the block and confirm the same offer and experience. Repeat with the button hidden and with the server option disabled.

## Easy Piglins

The Barterer uses the same two labeled four-slot rows as the Easy Villagers input and output panels. Its independent mod gate allows either project to load alone. The ATM11 release and additional supported builds use the same native input and output artwork. The fixture uses [separate pins](../qa/atm/piglins.json) for non-pack versions.

The ATM11 1.1.9+26.1.2 fixture at `107a4bce` passed on [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51271467467) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51271461269). Both rejected stone, accepted gold, waited for the real barter and moved its exact random result back into the player's inventory. In the [paired review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51272909890) the enchanted boots were in the first output well after barter and in the matching inventory slot after retrieval. All 18 frames were inspected, including the initial empty Barterer and both result states. These launches used individual fixtures. Separate launches for the other Piglins releases and full-pack coexistence remain outstanding.
