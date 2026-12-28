# Relics research and Astral Storage

The [isolated profiles](../../qa/atm/relics.py) load Relics with OctoLib,
Curios and Architectury. Each pair starts a fresh world. The references
use the publisher's screens without SIU.

| Release | Original | Desktop | Visual comparison |
| --- | --- | --- | --- |
| Forge 1.20.1, 0.8.0.13 | [52103293518](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52103293518) | [52103290084](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52103290084), 32 checks and 6 captures | [52104982494](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104982494) |
| NeoForge 1.21.1, 0.12.14 from ATM10 | [52103300238](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52103300238) | [52108540787](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108540787), 114 checks and 16 captures | [52109460436](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52109460436) |

Both originals and the Forge desktop ran at `ae4bc4fe2`. The NeoForge
desktop ran at `7d74b3640`. Review revisions were `d2550e01d` and
`c8d64c935` respectively.

## Research

The prompt follows the hovered player slot. Interrupt the hold, complete
it, inspect the native description and return to the desktop. The same
route runs after rebinding research to K, including a check that the old
binding no longer advances it. The Forge description keeps its intentional
change of scale. Each comparison found 588 slot pixels and 1,196 prompt
pixels for Shift, then 852 for K, with zero differences in the measured
artwork. The two launches can sample different ticks. During a hold, the
original and desktop filled 39 and 23 of 77 columns on Forge and 24 and
30 of 99 on NeoForge. Both started and ended with no progress.

## NeoForge satchels

The desktop resolves the physical player slot and lets the publisher own
the storage operation. The profile covers locked and outside hits, seven
stone deposited, hover, movement, withdrawal, quick transfer, cancellation
and reopening. The offhand checks include single, stack and outside drops.
The rank-five preview leaves the authoritative inventory untouched until
release. The completed distribution accounts for 72 stone as 36 plus 36.
The original and desktop both switch between two different satchels,
putting three diamonds in the second and 36 stone in the first. After
closing, the desktop verifies the two server inventories, clear cursor
and release of the transient client view. Astral drops and the unspread
control have desktop-only frames. The automated pixel checks cover research,
while the bag captures and server receipts document the storage actions.

[An interrupted pickup](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52104640132) targeted the correct
player cell but reached the server after a new player inventory revision.
The [diagnostic run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52106672782) isolated the changes to
`relics:data` on the satchel and necklace. Relics 0.12.14 increments
`retention_time` once per second on each held relic. This can happen
even when the player inventory has no detached menu.

The server now keeps a bounded history of published revisions when a
registered item is present. The [passive metadata rule](../../docs/markdown/api_notes.md#desktopmenubindings)
can account for a single tick on another stack while revalidating an
ordinary pickup. The Relics provider reconstructs only that increment
on a copy and compares the complete result. The hosted probe uses the
publisher's own metric writer on a copy of the populated bag. It accepts
one forward tick and rejects a decrement, two ticks and simultaneous
removal of nested items. Clicked stacks, cursors and quick moves get no
new exemption. These checks use an integrated server and one player.
Independent clients and arbitrary add-on components remain untested here.

The server snapshot suite passed at `e41ad21dc` on
[1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108993984) and [26.3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108990057).
It exercises stale clicked and carried stacks, count and identity changes,
delegate isolation, expiry, rule removal and the absence of extra slot reads
at a stable revision. The initial 26.3 run [52108537432](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52108537432) stopped while
constructing a stone stack with unbound headless defaults. The unrelated
slot witness now uses coal, whose defaults are present in that fixture.

## Artifacts without the replacement goggles

On all eight releases the original and SIU clients select the Artifacts category, search for Night Vision Goggles, copy the result to the hotbar and return to survival. The publisher controls the equipment description. The hosted players bind toggle to F8, hover the real slot, restore the key and use Cancel in the registered Cloth screen. Each test checks the original parent, server slot, menu and cursor. The tab contents match the registered order. Different inventory layouts put the pointer over different items before the search.

* Artifacts 13.2.4 Fabric and 13.2.5 NeoForge skip the hint on the logical client. The original must show zero F8 hints on these two pins. The desktop must show exactly one. Compatibility only binds on those releases and calls the publisher's own formatter for noncosmetic items with an action, respecting the tooltip setting and disabled-by-toggle component. The registration does not edit the binding or enable an ability.
* NeoForge uses Curios, Fabric 1.20.1 uses Trinkets and Fabric 1.21.1 uses Accessories. On the later Fabric clients without a provider the red warning remains visible. The long warning at the leftmost hotbar slot (before [52302336522](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52302336522), after [52304249924](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304249924)) exposed a clipped border. Core now keeps four GUI pixels around default tooltips while the desktop is visible, leaving oversized axes to scroll providers. It does not replace a mod's own positioner.
* Desktop runs on `020fe55ef` passed 33 checks with seven frames each. The originals use `fb24df62c` or `f4a662393` (1.21.1). Comparisons use `b4bd6d038`. The original layout retains its integrated hotbar. SIU places the hint beside the world hotbar and keeps the inventory separate.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52302308334](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52302308334) | [52304285580](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304285580) | [52305506041](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52305506041) |
| 1.21.1 | NeoForge | [52302703167](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52302703167) | [52304261504](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304261504) | [52305511669](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52305511669) |
| 1.21.11 | NeoForge | [52302354613](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52302354613) | [52304279585](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304279585) | [52305517192](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52305517192) |
| 26.1.2 | NeoForge | [52302330832](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52302330832) | [52304255755](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304255755) | [52305523312](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52305523312) |
| 1.20.1 | Fabric | [52302319471](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52302319471) | [52304290915](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304290915) | [52305528867](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52305528867) |
| 1.21.1 | Fabric | [52302716142](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52302716142) | [52304266920](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304266920) | [52305534485](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52305534485) |
| 1.21.11 | Fabric | [52302366027](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52302366027) | [52304274080](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304274080) | [52305539496](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52305539496) |
| 26.1.2 | Fabric | [52302342175](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52302342175) | [52304249924](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304249924) | [52305545756](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52305545756) |

The focused window tests on `020fe55ef` check the top, bottom right and ordinary positions on opening and reopening Character, then check that vanilla Controls retains its default position. Forge 1.20.1 passed [52304207999](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304207999), NeoForge 1.21.1 passed [52304214039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304214039), Fabric 1.21.11 passed [52304219810](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304219810), NeoForge 26.1.2 passed [52304224982](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304224982) and Fabric 26.2 and 26.3 passed [52304232518](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304232518) and [52304239025](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52304239025).
