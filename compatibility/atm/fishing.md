# Starcatcher and wd's Selling Bin

The [fishing profile](../../qa/atm/fishing.py) uses the actual publisher
menus and dependency pins. The [earlier five-target review](verification.md#selling-bin-and-starcatcher-follow-up)
covers the bell, partial sale and emerald payout. The inventory, animated
header and slot art are also compared in [inventory attachments](inventory-attachments.md).

## Currency changes, automatic sales and intentional transfers

The following hosted pairs used `4db79ff47`. Each SIU run recorded 92 checks
and 13 captures. The originals used the same publisher JARs without SIU.

| Release | Original | SIU |
| --- | --- | --- |
| 1.21.1 NeoForge | [52028857908](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028857908) | [52028854214](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028854214) |
| 26.1.2 NeoForge | [52028864991](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028864991) | [52028861385](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52028861385) |

The first two pearls pay 50 credits each. Selecting an emerald block before
collecting the emerald returns all 100 credits to the bin. Turning on instant
sales and transferring another 16 pearls produces exactly one block at 900
credits. Both clients switch back to manual sale and automatic denomination
and collect the payout. Server checks cover currency, credit, input and
output counts, the player's inventory and the cursor.

Selling destroys inputs, so the bin opts out of automatic storage transfers.
With instant sale active SIU tries both Shift+Sort and a directly addressed
sort request. Neither sells the stack. An intentional shift-click into the bin
still works. The screenshots show the check mark, muted bell, disabled Sell
button, progress arrow and block payout at their native positions, with a
separate player panel in SIU. The adjacent tackle box wing retains all three
attachment cells and the tournament journal stays full screen in both pairs.

The older publisher menus reserve a third slot for an optional payment card.
The 26.x menus expose only two cells. These runs cover the built-in emerald
currencies. Neither target pack supplies the optional payment providers.
