# Ars Nouveau and companion mods

Both hosted profiles install Ars Nouveau, Ars Additions, Ars Elemental, Ars Ocultas and Not Enough Glyphs with their real dependencies, JEI and the SIU sample’s isolated gameplay world. The [fixture pins](../../qa/atm/ars.py) include the Forge files and the exact ATM10 files. The two runs have different numbers of altar captures because the Forge add-on does not register that menu.

| Target | Add-ons in the order above | Original | Packaged SIU | Ars checks / frames |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | 4.12.7, 1.6.7, 0.6.8.0, 1.2.2, 3.2.1.1 | [ce15a9da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295285092) | [53bcb629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298702673) | 205 / 31 |
| 1.21.1 NeoForge | 5.14.0, 21.4.0, 0.7.12.4, 2.6.2, 4.6.4 | [ce15a9da](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51295292266) | [53bcb629](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51298678558) | 209 / 32 |

Counts include checks and captures with the `ars-` prefix only. The carrier uses additional shared Occultism filter checks.

## Lectern ownership and recipe safety

The native screen combines a storage catalogue, side ribbons, search, a scroll track and a recipe table. The desktop keeps these on a single parchment panel and closes its lower edge above the separate player window. The `ars-linked` pairs preserve the two stock entries, all three ribbons, the gold thumb and the two controls beside the crafting grid. The expanded version exchanges the crafting area for extra catalogue rows. The listing remains under Ars control. SIU excludes the positional recipe cells from generic storage sorting, with assertions on both sides.

Normal menu traffic assumes one current screen and one active player menu. The desktop binds broadcasts, settings, text filtering and mutations to the actual lectern session. The Forge receiver updates the owning screen’s visible list when a snapshot arrives. Each fixture checks actual entries, filters for amethyst, withdraws and returns seven shards, expands and collapses, then uses the JEI transfer control and takes the crafted amethyst block. Checks cover both the shared cursor and the authoritative stock.

The lectern now runs the native storage interaction through `withNativeCursor`, which protects the result if a quick move broadcasts before the receiver returns. At `b2a76d9fe`, NeoForge 1.21.1 [51892903512](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892903512) completed 263 checks and 35 frames across the entire profile. Forge 1.20.1 [51892907072](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51892907072) refused both withdrawals and failed both stock checks. Forge already mirrors the cursor for the entire payload handler. Treating that mirror as a nested native receiver blocked the first action. The Forge guard now tracks actual receiver recursion per player and clears it in a `finally` block. The repeat at `268d63f73` [51894060057](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51894060057) completed all 256 checks and 34 captures, including the two withdrawals and authoritative stock readings.

| Access | Proof and lifetime |
| --- | --- |
| Direct | Normal block, range and server validity rules. |
| Linked lectern | A real satellite linked to a remote main lectern must still show the main inventory. The fixture moves six blocks away and checks the list, then nine blocks away and checks automatic closure. Range uses the clicked satellite. Both endpoints must still resolve to the same live pair. |
| Stabilized Warp Index | A different dimension’s inventory is accessed from the held index. An identical index elsewhere in the inventory remains free. A second test opens by the actual key with an equipped index and checks invalidation on removal. The temporary remote chunk is released. |

## Other routes

* **Ars Nouveau.** The repository uses the original generic chest layout. The book, radial selector, glyph screen and guide keep native focus, HUD behavior and return control to the player. The guide differs between Forge Patchouli and the newer native index.
* **Ars Additions.** Sneak-use opens the nine-slot Warp Nexus. An unbound scroll is rejected, the bound scroll is accepted, and ordinary use reaches the native destination selector.
* **Ars Elemental and Not Enough Glyphs.** The two bags retain the original purple trim and the binder keeps its positional gold pages. The probes check every displayed cell, source ownership, insertion and reopen. Offhand bag checks verify the physical offhand instead of treating the publisher’s hand ordinal as a hotbar index.
* **Ars Ocultas.** A jar with a contained spirit opens the corresponding spirit or transporter wrapper. The shared Occultism controls cover real contents, virtual filters and tags. Breaking the source invalidates each session. The ATM10 profile also opens the altar.

## Further checks

These integrated-server runs do not simulate simultaneous players. With two players, change remote stock while one player is filtering, relink a satellite during a withdraw and disconnect with a pending transfer. Confirm matching quantities on both sides, no orphaned equipped source and no response delivered to the other lectern. Repeat the terminal check with many named storage tabs, a narrow viewport and a custom recipe pack.
