# ATM10 and ATM11 compatibility report

Use the [installation notes and downloads](installation.md) to get the two matching JARs for your pack. The downloaded versions are Core 0.1.7 and Compatibility 0.1.4. Use the revision or hashes to identify these particular builds.

## What ran in the packs

GitHub Actions deployed the complete pack exports with their scripts, overrides, bundled dependencies and normal settings. The clients ran in disposable worlds with an integrated server and a test observer. The original clients ran at [`34c944929`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/34c9449292f79093fc47cdadfb291d54ed749c08). The SIU client and frame comparison for ATM10 ran at [`22124c0c8`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/22124c0c8adb0b51b5d5719c4699c88d0071b1bd) with the updated Borderless Window controls and Glass Boots descriptor. ATM11 ran at [`1d7c373ba`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/commit/1d7c373ba6cd42e924e44cfd1439f610ee202346) after a metadata-only change for its version of BiblioCraft. Each client job retained the two installed JARs after checking them against the staged hashes. The installation guide records those hashes.

| Pack | Minecraft and NeoForge | Original | SIU | Checks | SIU captures | Side-by-side frames |
| --- | --- | --- | --- | ---: | ---: | --- |
| ATM10 8.8 | 1.21.1 on 21.1.268 | [52384889277](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384889277) | [52410292039](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410292039) | 819 | 134 | 95 in [52412395832](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52412395832) |
| ATM11 1.0.0 | 26.1.2 on 26.1.2.130 | [52384894806](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384894806) | [52404149316](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52404149316) | 627 | 102 | 87 in [52407059020](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407059020) |

The checks include stage completion and state assertions. Capture totals include extra SIU interactions. A paired frame requires the same label on both clients. The comparison jobs produce contact sheets for visual review. Some also check specific artwork, including the [Trees book after a resource reload](productive.md#the-big-book-of-trees-in-atm11). A frame count alone says nothing about visual quality. The counts describe representative gameplay in each complete pack. Many other routes use focused fixtures with the mod's own dependencies.

* ATM10 loaded AE2 19.2.20 and CC: Tweaked 1.120.2. The [override wins](cc.md) over the older 1.113.1 in the manifest. `results.json` records the selected file. The printer keeps its paper grid and the turtle retains the Lua display, pointer input and equipment. In `pack-quest` the Spatial IO description wraps in the same panel. `tabs-accessories` shows the equipment grid above Character with the recipe browser, FTB sidebar, trash and Dark Mode still accessible.
* ATM11 loaded AE2 26.1.16-beta. Its [patch check](verification.md#ae2-and-terminal-addons) covers the changed client methods and rejects an altered menu. CC: Tweaked is absent from this pack. The paired ME Drive keeps the two cell columns, the help and network controls stay outside the grid, and the creative search and Guidebook controls stay clear of the window buttons. The tank tooltip shows 1,000 mB of water out of 8,000 on both sides with the bucket in the separate inventory.
* [Pack interactions](pack-checks.md) covers the failures that required the full installation or a combination of UI providers. [Performance measurements](pack-performance.md) separate software-rendered frame timing from CPU time and allocation. See [menu ownership](route-evidence.md) for the registry snapshots. A registered menu or handshake by itself does not earn a gameplay pass.

### Same-runner frame samples

In a separate timing run each runner started with the stock pack and then ran SIU in a fresh directory. The measurements at `b1b88791b` include the recipe and artwork repairs and precede the loader metadata and Borderless Window settings fixes. The inventory scene lasted at least 20 seconds in each installation. Lower values indicate shorter frame intervals or fewer bytes allocated per frame.

| Profile | Median ms, stock → SIU | p95 ms, stock → SIU | Render thread KiB/frame, stock → SIU |
| --- | ---: | ---: | ---: |
| ATM10 [52403675049](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52403675049) | 66.64 → 66.36 | 83.18 → 84.20 | 1,788 → 1,273 |
| ATM11 [52403680274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52403680274) | 48.64 → 46.46 | 59.47 → 60.91 | 1,822 → 1,446 |

Both inventory views used less CPU time and allocated fewer bytes per render frame. Median frame intervals were slightly lower, while p95 intervals rose by 1.02 ms in ATM10 and 1.44 ms in ATM11. ATM11 spent 165 ms in garbage collection with SIU and none in the stock sample. World p95 fell from 124.05 to 123.69 ms in ATM10 and from 62.48 to 59.57 ms in ATM11. Earlier samples varied, and the second installation can benefit from warmed caches. These short runs do not establish a general frame rate improvement.

## Scope and evidence

The [frozen inventory](projects.csv) at `a874d400` contains 563 manifest projects and 27 embedded modules. ATM10 has 493 + 22 and ATM11 has 317 + 16. The totals overlap by 247 + 11. Multiple archives, nested modules and resource packs make these counts different from a launcher's file count.

| Installed target | Gameplay or shared behavior verified | No UI of its own | Total project and embedded rows |
| --- | ---: | ---: | ---: |
| ATM10 8.8 | 483 | 32 | 515 |
| ATM11 1.0.0 | 310 | 23 | 333 |

For cross-version coverage, join the [3,392 original combinations](targets.csv) and [12 additional ports](ports.csv) to [the decisions and supporting evidence](progress.csv) by project, Minecraft version and loader. The additional rows cover Create Fly and the Cumulus and Nitrogen modules. The original queue spans 188 projects and 836 combinations. A verified row may use a dedicated window, an inherited menu, an automatic route, a native editor, a shared control or a HUD. See each row for the exact scope. Some versions share a publisher archive and a check. The evidence spans revisions and does not represent 3,404 independent launches of the delivery revision.

### Outcomes by target

| Minecraft | Loader | Verified | No own UI | Unavailable | Total |
| --- | --- | ---: | ---: | ---: | ---: |
| 1.20.1 | Fabric | 226 | 20 | 0 | 246 |
| 1.20.1 | Forge | 437 | 30 | 1 | 468 |
| 1.21.1 | Fabric | 230 | 24 | 0 | 254 |
| 1.21.1 | NeoForge | 541 | 36 | 0 | 577 |
| 1.21.11 | Fabric | 150 | 17 | 1 | 168 |
| 1.21.11 | NeoForge | 194 | 21 | 5 | 220 |
| 26.1.2 | Fabric | 208 | 19 | 0 | 227 |
| 26.1.2 | NeoForge | 407 | 30 | 2 | 439 |
| 26.2 | Fabric | 154 | 16 | 0 | 170 |
| 26.2 | NeoForge | 207 | 21 | 4 | 232 |
| 26.3 | Fabric | 153 | 17 | 0 | 170 |
| 26.3 | NeoForge | 211 | 21 | 1 | 233 |
| **All** | | **3,118** | **272** | **14** | **3,404** |

The 3,118 verified rows reference 1,705 distinct GitHub runs as primary evidence. With two more runs for passive entries, there are 1,707 primary evidence runs. Adding both sides of the 22 paired reviews brings that set to 1,751 successful packaged workflows. The [GitHub run index](evidence.csv) also includes two original clients, four SIU clients, four frame comparisons, four timing runs and five earlier display and equipment profiles. Including these nineteen additional runs, it covers 1,770 workflows across 602 revisions. All ran via `workflow_dispatch` on `compatibility/atm10-atm11` using [remote.yml](../../.github/workflows/remote.yml). A comparison job's SHA identifies the comparison code. Use the two run IDs in its profile to find the original and desktop revisions. The index records workflow outcomes and does not turn an inspection or image comparison into a gameplay test.

The linked notes include additional originals, desktop runs, visual comparisons, failures and follow-ups. The 272 [passive entries](passive.md) have an archive and ownership review. They are excluded from gameplay passes. The 14 upstream exceptions fall outside the two installed configurations.

| Original group | Verified | No own UI | Unavailable |
| --- | ---: | ---: | ---: |
| Port | 2 | 0 | 0 |
| Surface | 23 | 0 | 0 |
| Input | 169 | 0 | 1 |
| Design | 426 | 0 | 0 |
| Addon | 215 | 0 | 0 |
| Hold | 4 | 0 | 8 |
| Host | 158 | 0 | 2 |
| Native | 735 | 0 | 1 |
| Shared | 890 | 0 | 2 |
| Present | 123 | 0 | 0 |
| Inspect | 163 | 41 | 0 |
| None | 198 | 231 | 0 |
| Additional ports | 12 | 0 | 0 |

The first five groups make up the original queue. Of 836 target pairs, 835 have gameplay evidence. [Crafting on a Stick](verification.md) excludes 1.21.11 NeoForge from its actual release descriptors. The twelve dependency holds were tracked separately. [Create Fly](create-fly.md) resolved four on Fabric. Reopen the following entries if the upstream inputs change.

* Seven [Sophisticated Create bridges](../sophisticated-storage-mobile.md) require the NeoForge Create parent. The missing versions cover Backpacks on 1.21.11, 26.1.2, 26.2 and 26.3, and Storage on the first three of those. [Refined Construction Sticks](README.md) requires Refined Storage on NeoForge 26.2.
* The listed files for [BBL Core](fieldnet.md) on Forge 1.20.1, [Mama's Herbs and Harvest and The Undergarden](hosted.md) on NeoForge 1.21.11 and [Repeatable Trial Vaults](catalog-items.md) on NeoForge 26.2 do not load on the advertised target. [Spider Overhaul](status-layers.md) fails its own client injection on Fabric 1.21.11.

### What changed for players

| Area | Behavior to expect and evidence |
| --- | --- |
| Inventory and attachments | [Inventory controls](inventory-attachments.md) stay with the player. [FTB](ftb-sidebar.md) and equipment attachments avoid duplicate controls on a machine. [Creative](creative-focus.md) and [JEI](jei.md) keep their own selection and search behavior. |
| Storage and travel | [Tanks and mobile storage](../sophisticated-storage-mobile.md) preserve mechanical controls and bucket transfers. [Waystones](waystones.md) keeps the publisher editor, fees and cooldown checks. |
| Terminals | [ExtendedAE and MEGA Cells](extended-ae.md) preserve real slots and keep page changes from growing AE2's slot groups. [Wireless terminals](ae-network.md) retain grid, range and equipment checks. See [the AE2 atlas](ae-atlas.md) for supported views. |
| Machinery | [Powah](../powah-all-targets.md) includes NeoForge 26.2 and 26.3 with eleven layouts and twelve opening routes. [Immersive Engineering](engineering.md) retains the stored crate name after reopening. [Draconic Evolution](draconic.md) and [PneumaticCraft](pneumatic.md) cover powered work and interrupted use. |
| Native screens | Editors, configuration pages and some keyboard-driven screens retain the original implementation. See [FTB filters](ftb-filter.md), [CC: Tweaked](cc.md) and [shared libraries](library-hooks.md). Native screens can intentionally replace the workspace until return. |

### Original-client exceptions

The unmodified client cannot reach some affected states. The following cases use narrower visual references. The linked profiles retain the original failures.

* In ATM10 the stock [Undergarden Infuser](hosted.md#atm10-infuser-recipes-in-jei) fails JEI registration. SIU displays both conversion and armor infusion recipes with the publisher's own category. In ATM11 [the Big Book of Trees](productive.md#the-big-book-of-trees-in-atm11) fails to compile in stock Patchouli. SIU restores the Pollen Sieve entry and the rest of the guide. The two new recipe screenshots and three Trees guide screenshots have no equivalent frame in the original runs.
* On Forge 1.20.1, stock Omni Cells 1.1.6 with AE2 15.4.12 times out at the first portable cell in [52385698987](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52385698987). The [installed Forge comparison](../../functional-tests/atm-reference/README.md#installed-forge-check-of-omni-cells) uses the original AE2 template and the working NeoForge Omni menu. SIU [52387014503](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52387014503) passed 1,054 checks with 163 captures across the add-ons, including the authoritative iron and water exchanges.
* On NeoForge 26.2, [Configured 2.7.5](configuration.md#configured-275-on-neoforge-262) references an obsolete mod list class. SIU [52112845164](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52112845164) passed the editor and shortcut checks. The Fabric reference only covers the Furniture editor.
* On NeoForge 26.3, Magic Particles Lib 1.11.0 fails shader translation before the menu on both renderers. The [live comparison](library-hooks.md#live-essentia-stream-on-263) uses the earlier working release. SIU [52386228945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52386228945) and [52386234819](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52386234819) show the repaired solid stream and the native configuration page on Vulkan and OpenGL respectively.

### Additional verification on GitHub

These are focused runs on the working branch. Counts across suites overlap.

| Check | Tested revision | Evidence |
| --- | --- | --- |
| Production build and archive audit | `22124c0c8` | 4,891 JUnit cases with no skips, 13 archive tests and all 36 JARs across 12 targets in [52410286698](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52410286698) |
| Core validation | `c7087266b` | 197 Python tests, source feature parity, API docs and 445 JUnit tests in [52407879995](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407879995) |
| Shared regression | `22147976f` | 504 JUnit tests in [52384041669](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384041669) |
| JEI ingredients | `22147976f` | 24 tests each in [52384030414](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384030414) and [52384035841](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52384035841) |
| Compatibility | `eb13359a0` | 239 JUnit tests in [52392848585](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52392848585) |
| Ledger and source references | `c7087266b` | 26 tests in [52407874309](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52407874309), including the Forge list and links between the downloads and reviewed clients |
| No Mouse Tweaks, Core only | `e56cb8d81` | 1.21.1 NeoForge [52024355326](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52024355326) |
| Dedicated server and two clients | `22147976f` | 26.3 Fabric [52383870692](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52383870692), 57 checks covering competing clicks, disconnect, respawn and recipe access |
| Only one peer has SIU | `22147976f` | 26.3 Fabric client only [52383876484](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52383876484), 22 checks and server only [52383881694](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52383881694), 18 checks |
| Dedicated multiplayer integrations | `c95ef2789` and `d1840641e` | Create Fly [51884305503](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51884305503), 35 checks and Lootr [51926965115](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/51926965115), 44 checks on 26.3 Fabric |

### Limits and manual follow-up

* The full-pack runs cover integrated servers. The dedicated client/server cases above use smaller installations. For a private server, install the matching pair on two clients and the appropriate pack server. Have both players access a shared chest, compete for the same stack, disconnect one player while moving an item, then reconnect. Count the items in both inventories, cursor and chest. Repeat with a network terminal and a private loot chest, respecting per-player loot.
* The GitHub runners used Linux and software rendering. No discrete GPU, shader-on FPS, controller hardware or long-running survival-world claim follows from these runs. On your normal graphics settings, compare the same world and viewpoint with and without SIU. Check your GUI scale, resize the game, drag a window against each edge, hover slots on overlapping windows, open the recipe browser and reload resources. Watch for delayed input, cropped controls, duplicated stacks and stale overlays.
* Both packs contain [Oracle Index](oracle-index.md). Its stock files supply Windows search libraries. The wiki opens on Linux, but search needs matching native dependencies. The isolated Linux search check supplied those dependencies temporarily. The SIU downloads do not include them. On Windows, open the guide, bind its search action, search for a known entry and follow a result. Escape should return to search and then gameplay.
* A pass does not mean the stock packs have error-free logs. In ATM10, Curios reports an unregistered example slot in `rsinsertexportupgrade` and Jupiter rejects the `restrictedWaystones` config value. In ATM11, [Configured](configuration.md#atm11-configuration-warnings) lacks a declared provider and JEI ignores obsolete config entries. Both packs also report missing content in data files. SIU leaves the packs' settings and progression data intact.
* Optional settings and release-specific workarounds are described in their own notes. A successful targeted fixture does not establish every locale, resource pack, third-party addon or server configuration. Use [the verification history](verification.md) and the individual ledger links when reproducing a specific case.
