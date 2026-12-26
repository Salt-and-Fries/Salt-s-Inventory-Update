# GuideME

[GuideMeBook](../../functional-tests/src/main/java/org/siu/fixture/GuideMeBook.java) exercises the publisher’s full-screen reader. Its toolbar, history, document layout, scene rendering and scroll offsets belong to GuideME. It has no container or player item slots. SIU must leave the reader in charge of input instead of creating another inventory window.

The [fixture selection](../../qa/atm/hosted.py) uses one provider per GuideME release. The 1.20.1 Forge and 26.2 NeoForge cases use the [AE2 network profiles](../../qa/atm/aenet.py) with GuideME 20.1.15 and 26.2.2-alpha. The older Fabric build of AE2 has no GuideME dependency. The remaining four releases use Auroral with GuideME 21.1.22, 21.11.1-beta, 26.1.17-beta and 26.3.7-alpha. The [workstation evidence](hosted.md) also covers these stands without GuideME.

## What a pass demonstrates

The server supplies one `ae2:guide` or `auroral:guide`. Auroral 1.21.11 uses `guideme:guide` with its `guideme:guide_id` component set to `auroral:guide`. The player uses that item. The check reads the active page ID and verifies that the publisher’s collection contains the document. The first chapter is selected by clicking the actual rendered link. If needed, the wheel first reveals the link. The check uses the reader’s effective scale and viewport, including its own scroll amount. Back and Forward are real toolbar clicks. Escape must close the screen. The client and server retain the same stack, components and empty cursor. No SIU container session may appear.

* In `guideme-index` and `guideme-back`, compare the table of contents, right scrollbar, enabled toolbar icons and first chapter link.
* In `guideme-chapter` and `guideme-forward`, compare the Introduction or Getting Started page. In both 1.20.1 captures the ME Controller scene is centered over the same meteorite text, with unobstructed navigation on the left.

On 1.21.1 the original and desktop indexes show the same blue crystal, `Start Here` links, sidebar and two-column contents. On 26.1.2 the `guideme-forward` frames retain an expanded introduction tree, highlighted entry and `Cold Biomes` list. On 1.21.11, the long navigation list and the plain index headings match the original. The 26.2 AE2 comparison preserves the logo, illustration and scene controls. Auroral 26.3 displays its expanded category tree, icons and colored headings at the same coordinates in both captures. A transient vanilla Local Brewery advancement toast from the preceding brewing step covers the top-right toolbar in the desktop chapter frame. The history buttons and Escape still work. Toast expiry was not timed.

## Hosted evidence

Each original is a separate run without SIU. Counts include the other workstation or AE2 checks in the same desktop profile.

| Game and loader | Original | Desktop | Desktop checks | Desktop frames |
| --- | --- | --- | ---: | ---: |
| 1.20.1 Forge | [dd735624c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913409042) | [cb2016e42](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912814004) | 54 | 12 |
| 1.21.1 NeoForge | [cac40e9e3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914566939) | [cac40e9e3](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51914571344) | 274 | 51 |
| 1.21.11 NeoForge | [cb2016e42](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912810245) | [dd735624c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913391226) | 150 | 29 |
| 26.1.2 NeoForge | [5c5faf389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913714134) | [5c5faf389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913710189) | 211 | 41 |
| 26.2 NeoForge | [dd735624c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913405006) | [dd735624c](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913400456) | 48 | 11 |
| 26.3 NeoForge | [5c5faf389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913722275) | [5c5faf389](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51913718313) | 56 | 12 |

## Publisher limitations

The [1.21.11 original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51912810245) rejects the `auroral:auroral_guide` and `auroral:glowstone_dust_from_glow_leeks` recipes. Its guide recipe uses old-style ingredient objects. The check opens a valid book carrying the exact component from that recipe. It does not establish that players can craft this item on that release. SIU does not modify the publisher’s data pack. The native log also reports missing Auroral music subtitle text. No sound assets are changed by this integration.
