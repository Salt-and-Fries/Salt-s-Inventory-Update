# Apotheosis and Apothic Enchanting

The `apotheosis-<version>` and `reference-apotheosis-<version>` profiles exercise real
blocks in isolated games. The modern release pairs come from the ATM manifests.
The reference profiles omit SIU. Each run link identifies its checkout.

| Release | Original | Desktop | Geometry and button contracts |
| --- | --- | --- | --- |
| Forge 1.20.1, Apotheosis 7.4.8 | [ad5b508d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256566277) | [43fe6110](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257906366) | [43fe6110](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51257900891) |
| NeoForge 1.21.1, Apotheosis 8.9.0 and Enchanting 1.6.4 | [f1a0976b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256988630) | [ad5b508d](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256571110) | [f4d0a379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255042394) |
| NeoForge 26.1.2, Apotheosis 9.1.0 and Enchanting 2.1.0 | [f1a0976b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256984126) | [f1a0976b](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51256978658) | [f4d0a379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255048467) |

## Opening routes and layout

| Source | Working cells | Original artwork retained in the desktop |
| --- | --- | --- |
| Salvaging table | 18 | Twelve input wells, hammer, six output wells |
| Gem cutting table | 4 | The triangle, gems, materials and hammer |
| Simple and regular reforging tables | 6 | The complete array, three result choices and tier marks |
| Augmenting table | 2 | Affix list, details, sigil and action buttons |
| Library and Ender library | 3 | Wooden panel, search, filter, scroll area and book controls |
| Gem Case and Ender Gem Case on NeoForge | 14 | Gem selector, projected purity counts, upgrade hammers and six exterior material sockets |
| Vanilla enchanting table, plus Apothic and Raven tables on NeoForge | 2 | Animated book, three offers, stat bars and conditional information tab |
| Vanilla fletching table on Forge | 4 | Native fletching recipe grid and result |

The counts exclude the 36 player slots. The engraved panels keep their original
scale and the header uses the existing Zenith frame palettes. The player inventory
lives in its own window. The extra Gem Case panel is attached to the left edge.
Its six material cells remain regular server slots. Only the six projected purity
slots are virtual, which keeps storage and inventory scans out of those counts.

The paired NeoForge profiles exercised 12 block routes each. Their desktop runs
recorded 26 workstation frames and 141 passing checks prefixed `apoth-` each.
They open and close every menu, verify the active socket hit targets, load a
real input, pick it up and return it, and check restoration on the server.
The harness generates an affixed sword and a gem through the active registries.
The salvage button consumes the original and creates output on both sides.
Salvage counts can vary with upstream randomness. The Raven test drags Quanta
to approximately 78 percent and checks the resulting server setting. The
unmodified comparison clicks the equivalent location. The profiles also
check that each available enchantment offer has its native clue data.

The follow-up [1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258502982)
and [26.1.2](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51258508292)
desktop runs at `c8104545` included each pack's Patchouli dependency for the
Chronicle recipe. They additionally selected a gem, compared its ID with the
server and opened and returned from the enchantment information tab. The
original isolated 1.21.1 runs without Patchouli logged a missing guide-book
recipe on both clients. That absence does not apply to the full packs.

On Forge, the desktop run exercised nine block routes, captured 20 workstation
frames and recorded 106 passing checks prefixed `apoth-`. The loaded fletching
table retained its arrow, three input wells and output with a single translated
header. Clicking the information tab opened the publisher's Available Enchantments
screen over the desktop. Closing it restored the same sword and offer data.

## Routing and failure analysis

* Forge 7 bundles the village and enchanting modules. The modern registrations
  resolve each installed mod separately. The menu class, registration, active
  session, visibility and player are checked before handling custom controls.
* In 1.21.1, table opening bytes travel through the caller. In 26.1.2, the
  provider writes them. The [first 26.1.2 desktop run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51255059970)
  opened all three tables outside SIU because the explicit factory received
  no provider bytes. The registered writer now supplies the authoritative
  block position and, for Raven, Eterna, Quanta and Arcana in native order.
  The 26.1.2 desktop run above confirms recapture and interaction.
* A server menu can send stats, clues or an affix result while another window
  is focused. Compatibility intercepts the publisher's send at the originating
  menu, buffers only the current values, forwards them through its session and
  discards the record at close. Unhosted menus keep the original transport.
* The older Forge manifest exceeded the line limit when another mixin was
  registered. Standard continuation lines preserve every entry. The unit
  fixture also encountered signed Forge player classes after mapping. The
  pure route and layout contracts are now separate from the live server handler.

## Paid offers and library exchanges

The second set of isolated runs uses nine Forge routes and twelve NeoForge
routes per client. The `apothlatest` profiles run the same actions against the
other two audited files. The 9.2.0 profile uses Placebo 10.0.3, while the ATM11
profile keeps the pack's 10.0.2.

| Release | Tested revision | Original | Desktop | Frame review |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge 7.4.8 | `11098c7fd` | [52104842450](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104842450) | [52104838985](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104838985) | [52106879187](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106879187) |
| 1.21.1 NeoForge 8.9.0 | `17442a4aa` | [52105157988](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52105157988) | [52105154601](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52105154601) | [52108241495](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108241495) |
| 26.1.2 NeoForge 9.1.0 | `17442a4aa` | [52105164504](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52105164504) | [52105161390](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52105161390) | [52108245192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108245192) |
| 1.21.1 NeoForge 8.9.1 | `a0e46a211` | [52106228697](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106228697) | [52106224996](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106224996) | [52108248567](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108248567) |
| 26.1.2 NeoForge 9.2.0 | `a0e46a211` | [52106236441](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106236441) | [52106232470](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106232470) | [52108252734](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108252734) |

Both libraries received a Sharpness II book through the player inventory.
The filter returned no entries for an unmatched query and one for Sharpness.
Two presses spent the two points, first producing Sharpness I and then
upgrading the same output. The server verified an exact copy of the initial
book back in the player slot, a zero balance, no extra book and an empty cursor.
The enchanting tables offered a real choice in survival. An attempt without
lapis left the sword and experience untouched. Supplying three lapis and
repeating the click produced one enchanted sword, deducted the expected
number of lapis and reduced the player's experience.

The Forge comparison uses `662e4171c`. The four NeoForge comparisons use
`57e6eab3c`. At GUI scale two, each library comparison checked 100,632
pixels, or 99,608 with the animated book present. Only its foil cell and
the blinking insertion mark with its shadow were outside the check. The
96 × 112 table sample includes both sockets, the lapis count and stat labels.
Both Gem Cases kept the 352 × 178 selector and 130 × 186 material attachment
in alignment. No static pixels differed in these regions. The case below the
selector can be obscured by the original hammer tooltip.

Animation clocks differ between launches. The reports enumerate changed
animated pixels separately. For example, the selected 9.2.0 case changed
1,004 such pixels. Blood Lord's falling droplet, Inferno and Molten Breach
also change shape. The review checked all three configured silhouettes
against complete frames of the corresponding release's verified sprite
sheets on both clients. The other paired captures remain available for
visual inspection without a whole-screen pixel equality claim.

## Coverage limits

The isolated runs do not establish dedicated-server, full-pack or every
configuration result. Check concurrent table owners, full gem storage,
affix rerolls and recipe transfer in a populated world.
Check non-default scales, translated titles, small viewports and reloading
with the extra panels open. The isolated Forge profile lacks Patchouli,
and the 26.1.2 profiles log a publisher loot-category reference to
`apotheosis:charm`. These recipe and data loading messages are outside the
tested exchanges.

## Placebo's menu base

The Forge 8.6.3 and NeoForge 1.21.1 library pins and both 26.1.2 pins are exercised by the paid offers and library exchanges above. The audit release for 26.1.2 is file 10477815. The ATM11 client additionally exercises 8502256. The recorded fixture digests match the corresponding rows in `route-files.csv`.

Apotheosis extends Placebo's `BlockEntityMenu` for the augmenting, salvaging and reforging tables. Gem cutting uses `PlaceboContainerMenu` and the adventure table screens descend from `PlaceboContainerScreen`. On 1.21.1 and 26.1.2 Apothic Enchanting also supplies the library consumer. The paired empty, loaded and exchange states above exercise the shared slot and screen code. Registering Placebo's bases as extra windows would bypass each concrete menu's own opening data, texture and offer handling.
