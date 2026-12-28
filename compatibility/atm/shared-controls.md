# Pack selection and reusable controls

The `editors` profiles load the [audited files](route-files.csv) in an integrated world.
Their receipts record the exact files and hashes. The last column links to the paired
screenshots and `sources.json` with the three revisions. A reference contains the
original mods without SIU. The two sides use the same library versions.

| Minecraft and loader | Reference | Desktop | Frame review |
| --- | --- | --- | --- |
| 1.20.1 Forge | [52212706536](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52212706536) | [52213523481](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213523481) | [52214699997](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214699997) |
| 1.21.1 NeoForge | [52215239978](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215239978) | [52215236080](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215236080) | [52215959096](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215959096) |
| 1.21.11 NeoForge | [52213053902](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213053902) | [52213050187](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213050187) | [52214703839](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214703839) |
| 26.1.2 NeoForge | [52212728877](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52212728877) | [52213534022](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213534022) | [52214707711](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214707711) |
| 26.2 NeoForge | [52213062530](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213062530) | [52213057922](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213057922) | [52214711421](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214711421) |
| 26.3 NeoForge | [52214381213](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214381213) | [52214377724](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214377724) | [52215261097](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215261097) |
| 1.20.1 Fabric | [52213046438](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213046438) | [52213042685](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213042685) | [52214715227](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214715227) |
| 1.21.1 Fabric | [52215249568](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215249568) | [52215245828](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215245828) | [52215963194](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215963194) |
| 1.21.11 Fabric | [52213499376](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213499376) | [52213496013](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213496013) | [52214719280](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214719280) |
| 26.1.2 Fabric | [52213506886](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213506886) | [52213503444](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213503444) | [52214723173](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214723173) |
| 26.2 Fabric | [52215257266](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215257266) | [52215253489](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215253489) | [52215966922](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52215966922) |
| 26.3 Fabric | [52213520126](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213520126) | [52213516853](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52213516853) | [52214730594](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214730594) |

## Resource packs and menu ownership

Cobweb supplies pack sources. Its 26.x releases also add presentation hooks to
Minecraft's pack selector. [LibraryEditors](../../functional-tests/src/main/java/org/siu/fixture/LibraryEditors.java)
opens the actual selector over the pause menu, checks that vanilla is visible in the
selected list and refreshes the live presentation on 26.x. Escape returns to the
same parent and leaves selected pack IDs and order intact. Pack names, headings
and button text share the same foreground coordinates on both sides. The gray
description can report a different number of mod files with SIU installed.
This covers normal pack selection, without testing a remote asset server.

Valhelsia Core provides setup and menu creation helpers to other mods.
It doesn't publish a separate storage screen. With the library loaded alone
alongside unrelated editors, the menu and tab registries contain no Valhelsia
entries. On Fabric the common menu factory placeholder isn't a player action.
[Forbidden and Arcanus](forbidden-arcanus.md) exercises an actual consumer with
these same library files on Forge 1.20.1 ([52062362958](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062362958)), NeoForge 1.21.1
([52062369379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52062369379)), 26.1.2 ([52063785092](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063785092)), 26.2 ([52063791248](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063791248)) and 26.3 ([52063782309](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52063782309)).
The 1.21.11 and Fabric evidence here covers standalone registration and coexistence.

## Widget consumers

[LibraryControls](../../functional-tests/src/main/java/org/siu/fixture/LibraryControls.java)
is a test-only screen. It mounts the published controls and routes real input to their
listeners. The screen and callbacks stay in the QA clients. The shipping JAR adds
no test menu or external links.

* Fabric Cyclops Core from 1.21.1 registers an empty default creative category.
  Rebuilding the category lists leaves it empty and hidden. A nine-row list with
  three visible rows receives one wheel step in each direction. The callback
  advances to row one and returns to zero. The rendered thumb matches the
  reference across all 720 pixels at y=378 and y=396. The [first 26.2 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214726906)
  caught a reference frame captured before the row moved. Waiting for rendered
  frames as well as the callback fixed the capture. The pixel requirement is unchanged.
* EpheroLib 1.20.1 supplies working arrows on both loaders. The two clicks move
  the value from zero to one and back. Both 10×10 icon regions agree exactly.
  The 26.x files have no corresponding button classes. Both clients load and decode
  the background, highlight and two arrow PNGs through the resource manager.
  No EpheroLib menu or creative tab appears. There is no audited 1.21.11 target.
* In 1.21.1, both EpheroLib files (5872111 and 6379763) pass standalone texture
  paths to the GUI sprite atlas. The two-state arrow lookup also treats the disabled
  sprite as a direction. Both non-SIU clients draw missing textures in all four
  controls, even though their clicks work. The [optional client mixins](../epherolib/src/main/java/com/salts_inventory_update/compat/nativewindows/mixin)
  use the installed textures, center the 5×5 direction icon on the 9×9 base and
  preserve the original listeners. The green arrow increments and the red arrow
  decrements. Each logo triggers only its own test callback. Neither test opens a URL.
  Both loaders also passed settings runs without EpheroLib on the initial integration
  revision `1c68ad84c` ([52214385256](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214385256) and [52214388953](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52214388953)) and after the final logo
  correction at `a1eef561b` ([52216228910](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216228910) and [52216232605](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52216232605)).

The initial 1.21.1 render used the same logo twice because it compared a basename
against the full resource path. The final `12d203fd7` frames show a blue Discord
mark and a separate Patreon mark. Focus puts a white outline on the selected logo.
[FrameReview](../../qa/atm/FrameReview.java) checks both clients against the
pinned 1.21.1 files at scale two. Each native frame has 1,828 magenta pixels in
these controls. Each SIU frame has zero. The check matched 1,820 opaque pixels
in the idle frame, 2,076 with Discord focused and 2,084 with Patreon focused on
each loader, allowing one level of channel rounding. The Fabric wheel step
preserves the last focused button. These are widget checks, separate from testing
particular content mods or an entire pack.
