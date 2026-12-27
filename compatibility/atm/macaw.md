# Macaw Creative categories and search

The shared catalog covers Bridges, Doors, Fences and Walls, Holidays,
Lights and Lamps, Paths and Pavings, Roofs, Stairs and Balconies,
Trapdoors and Windows. Furniture has its own storage cases. These ten
projects contribute blocks, items, tabs and tooltips. The Paths brush
code references equipment slots for using an item in the world. It
does not expose an equipment menu.

[Profile inputs](../../qa/atm/macaw.py) join the audited file IDs to the
SHA-512 pins in [route-files.csv](route-files.csv). Each client loads
the same ten exact archives. Two Roofs filenames on NeoForge say 2.3.3,
but the loader reports 2.3.2. This stopped both original and desktop
jobs on 26.2 and 26.3 ([52074889533](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074889533), [52074892820](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074892820), [52074185492](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074185492),
[52074188671](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074188671)). `de641481c` checks the declared version for files
8286564 and 9007606 while retaining their archive hashes.

## What was compared

* Open Creative and navigate to each publisher category through its
  page controls. [CatalogProbe](../../functional-tests/src/main/java/org/siu/fixture/CatalogProbe.java)
  resolves the primary populated tab using registered item ownership.
  Check the first original page and compare the desktop's complete
  ordered item list with the live category, including entries below the fold.
* Switch to global Search and type a real item name chosen from that
  category. Before the next query, move to the end of the retained text
  and clear it with Backspace. Escape closes the desktop. Hover the first
  matching stack and check that the publisher owns the result.
* In every original and desktop pair the [image check](../../qa/atm/FrameReview.java)
  compares all blue letter pixels after removing translation. It recognizes
  the two measured loader colors. The 120 comparisons recorded 596 to
  1,212 pixels per label with identical shapes. The stack tooltip must
  keep the item and its category together. The desktop search field
  scrolls horizontally and the page arrows sit in the title bar.
* Each desktop passed 85 checks and produced 22 captures at 1280 × 900,
  including the ten category pages, ten searches, inventory after resource
  reload and the final world. The visual check covers the actual sampled
  names and scale. It does not compare every block model or translation.

The shared Creative renderer supplies the source stack for loader tooltip
callbacks and one category line per match. No extra menu registration
is needed. The original and hosted 26.3 NeoForge clients also logged
the publisher's missing window-bar texture. The catalog can display a
missing model for that item independently of the desktop.

## Hosted evidence

| Minecraft | Loader | Original | Desktop | Paired captures |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52072359515](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072359515) | [52074061059](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074061059) | [52074866772](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074866772) |
| 1.20.1 | Fabric | [52074597660](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074597660) | [52074594427](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074594427) | [52075249873](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075249873) |
| 1.21.1 | NeoForge | [52072347412](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072347412) | [52073848685](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073848685) | [52074870008](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074870008) |
| 1.21.1 | Fabric | [52073868755](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073868755) | [52073865488](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073865488) | [52074873535](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074873535) |
| 1.21.11 | NeoForge | [52074196299](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074196299) | [52074192976](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074192976) | [52075247229](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075247229) |
| 1.21.11 | Fabric | [52074886084](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074886084) | [52074882992](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074882992) | [52075755384](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075755384) |
| 26.1.2 | NeoForge | [52073862206](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073862206) | [52073858891](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073858891) | [52074876945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074876945) |
| 26.1.2 | Fabric | [52072353511](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072353511) | [52073852154](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073852154) | [52074879770](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074879770) |
| 26.2 | NeoForge | [52075399394](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075399394) | [52075395556](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075395556) | [52076052632](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076052632) |
| 26.2 | Fabric | [52074899491](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074899491) | [52074896291](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074896291) | [52075420733](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075420733) |
| 26.3 | NeoForge | [52075406621](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075406621) | [52075403134](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075403134) | [52076154214](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076154214) |
| 26.3 | Fabric | [52074905919](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074905919) | [52074902688](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074902688) | [52075759295](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075759295) |
