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

## Tackle Box Boat

The same Starcatcher menu can belong to a block, a held box or an entity.
Runs on `8affcfad6` used a real Tackle Box Boat, a crouched interaction on
foot and the ridden inventory action while mounted.

| Target | Original | SIU |
| --- | --- | --- |
| 1.21.1 NeoForge | [52030626110](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030626110) | [52030622881](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030622881) |
| 26.1.2 NeoForge | [52030633597](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030633597) | [52030629569](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52030629569) |

Each desktop passed 115 checks with 16 frames. In both comparisons the
loaded rod opens all three attachment sockets in their native positions.
The same rod is present when mounting, and the sockets fold away after the
player takes it back. The server verifies the physical boat's container
and conserves one rod across both openings. The viewer count alternates
between one and zero. Removing an occupied boat while the SIU panel is open
dismounts the player and closes the stale route. The original player
inventory and the independent SIU panel show the same empty player grid
when the rod is aboard. On return the native fixture puts it in the main
grid and SIU shift-clicks it into the hotbar.

## Tournament Stand

The book has no inventory cells. It stays on the original screen with the
mod's own controls and packets. Paired frames from `39c323842` show the
gold Start control, the active Cancel control and the reset page at the
same positions, including the score table, ribbons, quill and category
legend. The duration click adds 1,200 ticks. Starting retains the owner
and tournament ID. Cancelling restores the original duration, assigns
a new ID and returns the page to preparation. Both the screen and the
actual stand on the integrated server have to report those transitions.
The desktop profiles each passed 126 checks with 19 frames.

| Target | Original | SIU |
| --- | --- | --- |
| 1.21.1 NeoForge | [52033939111](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033939111) | [52033935750](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033935750) |
| 26.1.2 NeoForge | [52033947124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033947124) | [52033942953](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033942953) |

The Forge 1.20.1 desktop [52033906391](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033906391) also passed the same
owner and duration checks and retained the native journal artwork.
These runs do not simulate multiple players contributing scores.

Hosted comparisons at `f074fd5d7` paired 18 frames each on
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034888729)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034892026).
Only the final return to the world was desktop-only. All three desktop
clients also checked that a partly full Selling Bin stays reserved from
contextual recipe extraction. `fish-sale-reserved`, `fish-sale-authority`,
`fish-sort-protected` and `fish-block-authority` passed together. The
manual sale and intentional instant-sale transfer remained available.

At `de5dc22a9` both newer desktops passed 126 checks with 19 frames.
The [26.2 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035708114)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035704548)
and the [26.3 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035714960)
and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035711512)
show the same three attachment sockets aboard the boat, the journal's
start, active and reset states, and the bin's green instant-sale indicator.
The tournament announcement is visible behind the SIU boat window during
the transition. It does not cover the rod or the sockets.
The [1.20.1 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52035718376)
at the same revision confirms the matching journal, occupied boat layout,
folded sockets on return and instant-sale indicator on Forge.

## Embedded wd's Utils on ATM11

The original [52033947124](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033947124) and SIU [52033942953](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52033942953) both loaded
`wdutils 3.0-NEOFORGE-26.1.2` inside Starcatcher file 10349646.
The tackle box, tournament stand and Selling Bin call the library's
`com.wdiscute.utils.ScreenUtils` drawing helpers. The box menu and
boat also share its `MaybeStack` representation. The journal, stand
controls, expanding box, manual and instant sales in [52034892026](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52034892026)
exercise those consumers. The shared helpers contribute artwork,
tooltips and item data without registering their own window.
The same carrier contains Tiny Multiblock Lib 4.0.0. This evidence
does not establish the standalone 4.0.1 preview behavior.
