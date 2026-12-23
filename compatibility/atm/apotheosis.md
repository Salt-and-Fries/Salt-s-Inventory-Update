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

## Coverage limits

The isolated runs do not establish dedicated-server, full-pack or every
configuration result. Check concurrent table owners, full gem storage and
library operations, affix rerolls and recipe transfer in a populated world.
Check non-default scales, translated titles, small viewports and reloading
with the extra panels open. The two later Apotheosis listings in the audit
are distinct from the modern pack pins. Treat the hosted evidence above as
specific to the listed versions.
