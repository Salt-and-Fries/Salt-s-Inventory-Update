# Chest boats, rafts and their wood sets

These routes share Minecraft's three-row storage menu. The original uses a single 63-slot screen. SIU keeps the publisher's title and all 27 storage wells above the separate player window. A wood set needs a real inventory owner before either route can work.

## Opening and ownership

The `vessels` profiles use the publisher's boat or raft **item**, let it place an entity on water, check the selected entity type and stabilize its position. The player crouches and interacts from shore, deposits seven emeralds into the opposite corner from eleven diamonds, closes, mounts, opens the ridden inventory and withdraws all eleven diamonds. SIU uses Shift-click for withdrawal, toggles the ridden inventory and checks both physical inventories on the integrated server. Discarding the vessel must leave no SIU session, carried stack or mounted player. The [separate Fireproof Boats cases](occultism.md) also distinguish two owners and move one out of reach.

For each registered pair of signs, the player opens the standing and suspended editors, types, closes and checks the actual sign text on both sides. Witchery, Occultism and Stellaris derive their suspended sign entities from `SignBlockEntity`, so Minecraft uses the ordinary editor there. Forbidden & Arcanus has artwork but no corresponding registered sign blocks on the tested targets.

| Wood or material | Provider | Representative item or exception |
| --- | --- | --- |
| Echo | Deeper and Darker | `echo_chest_boat` and the additional Bloom signs |
| Baobab | Regions Unexplored | `baobab_chest_boat` and the 26.1.2 plain-boat control |
| Canopy | Twilight Forest | `canopy_chest_boat` |
| Grongle | The Undergarden | `grongle_chest_boat` |
| Aurum and Edelwood | Forbidden & Arcanus | `aurum_chest_boat` and a second 26.3 name check for `edelwood_chest_boat` |
| Alder | Witchery | `alder_chest_boat` with actual storage only on the 26.1.2 release |
| Banyin and Jinglestem | Eternal Starlight | `banyin_chest_boat` and `jinglestem_chest_raft` |
| Otherplanks | Occultism | `otherplanks_chest_boat` |
| Lunar | Stellaris | `lunar_chest_boat` |
| Witchwood | Ars Magica Legacy | `witchwood_chest_boat` |
| Skyroot | The Aether | `skyroot_chest_boat` in the existing Aether profiles |

### Regions Unexplored 0.7.0+beta4

Both 26.1.2 builds register separate plain and chest entities. Their `WoodSet.addBoats` item factories select the ordinary entity for **both** items. The original reference first proves that loss of storage, then summons the registered chest entity for UI comparison. SIU must reach the same chest entity from the chest boat item itself.

`RegionsBoatMixin` only intercepts that release's `RUBoatItem.getBoat` supplier result. The held item has to be the current item, its namespace and wood must match the plain type actually selected, and the matching chest type must exist. The publisher still applies stack data, checks placement and consumes the item. Existing plain boats stay plain, including boats placed with affected items before the fix. There is no unambiguous way to distinguish them after saving. Install Compatibility on the server to correct placement.

| 26.1.2 at `dd0717fd1` | Original | SIU | Desktop checks / frames |
| --- | --- | --- | --- |
| NeoForge | [52071932119](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071932119) | [52071929085](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071929085) | 285 / 37 |
| Fabric | [52071943293](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071943293) | [52071940572](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071940572) | 129 / 17 |

The `SIU_VESSEL` receipts show `baobab_boat` with `storage=false` for the normal item in all four runs. The chest item reaches `baobab_boat` on the originals and `baobab_chest_boat` with `storage=true` on both SIU loaders.

### Witchery 1.21.1

NeoForge 0.5.43 and Fabric 0.3.7 register `witchery:custom_chest_boat` as a plain boat with neither `Container` nor `HasCustomInventoryScreen`. Crouching must leave the inventory closed. The boat still mounts, and SIU must decline a ridden inventory. Adding storage would require a new save format and a change to the publisher's entity. On 26.1.2, 0.6.5 registers a true chest boat and the full storage assertions apply.

### Forbidden & Arcanus 2.8.0 on NeoForge 26.3

The [original comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52079682600) exposed a raw `entity.forbidden_arcanus.aurum_chest_boat` translation key extending beyond the original panel, with 344 of the first 1,344 ink pixels cut off in SIU's title bar. The publisher supplies translated boat items. On 26.3, Compatibility fills missing Aurum and Edelwood boat and chest boat names from those item translations when Minecraft assembles the selected language. A resource pack that supplies its own entity names keeps precedence. No server-side identity or stack data changes.

At `672c5b9f8`, the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081328266) also captured each boat's item tooltip. [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52081325023) passed 142 checks with 18 frames. [Paired review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082661782) matched every white tooltip glyph to the corresponding dark title glyph on opening, mounting and withdrawing. Aurum used 904 ink pixels across 218 physical pixels. Edelwood used 1,084 across 248 pixels. The 34,992 storage pixels matched separately for both boats, Canopy and Otherplanks.

### Deeper and Darker signs on Fabric 1.21.1

The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071937659) and [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071934790) both threw `Invalid block entity` while constructing an Echo sign. CurseForge 7291663 and Modrinth 3MnQb3Tb have the same bytes. In 1.3.3-plus-b the mod overrides `getType()` for saving. Minecraft 1.21.1 validates the type passed to the superclass constructor, which is the vanilla sign or hanging sign type. That type did not recognize the mod's blocks.

The 1.21.1 Fabric initializer now calls Fabric's `addSupportedBlock` only for Echo and Bloom standing, wall, ceiling and wall-hanging boards already accepted by the respective Deeper and Darker type, and only on this release. It handles either registration order. Existing mod factories, saved IDs and Vanilla sign behavior stay in place. Both server and client construct these entities, so both need the fix.

On `897e4d186`, the [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073230352) reproduced the precise failure at all eight block factories, then used oak controls to check the two native editors. This is a comparison of editor behavior only. The [desktop](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073226387) created all eight mod and four oak variants, placed the actual standing and suspended Echo and Bloom signs by hand, edited each, checked both sides and reconstructed the saved entity from full metadata. Its class, registered type and text all survived. The run passed 222 checks over 28 frames. The hanging Echo frame shows the mod's pale board and chains, the typed name and the ordinary Done control.

### Additional hosted evidence

| Profile | Original | SIU | Desktop checks / frames |
| --- | --- | --- | --- |
| Aether 1.21.1 NeoForge `f70d35ceb` | [52071046086](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071046086) | [52071043155](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071043155) | 183 / 34 |
| Twilight 1.21.1 Fabric `d707d07b2` | [52072908843](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072908843) | [52072905757](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072905757) | 152 / 15 |
| Vessels 1.20.1 Forge `488e1d617` | [52072109981](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072109981) | [52072107155](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072107155) | 209 / 27 |
| Vessels 1.20.1 Fabric `488e1d617` | [52072115860](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072115860) | [52072112988](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52072112988) | 106 / 14 |
| Vessels 1.21.1 NeoForge `dd0717fd1` | [52071925952](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071925952) | [52071923298](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071923298) | 294 / 37 |
| Vessels 1.21.1 Fabric `897e4d186` | [52073230352](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073230352) | [52073226387](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073226387) | 222 / 28 |
| Vessels 26.1.2 NeoForge `3b020d4fe` | [52073672114](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073672114) | [52073668215](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073668215) | 295 / 39 |
| Vessels 26.1.2 Fabric `fa60ac6fe` | [52077513644](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077513644) | [52077510132](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077510132) | 139 / 19 |
| Vessels 26.2 NeoForge `85d238446` | [52078297182](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078297182) | [52078293946](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078293946) | 90 / 12 |
| Vessels 26.2 Fabric `85d238446` | [52078303672](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078303672) | [52078300469](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078300469) | 51 / 7 |
| Vessels 26.3 NeoForge `85d238446` | [52078309450](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078309450) | [52078306542](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078306542) | 115 / 15 |

The [26.1.2 Fabric comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078330869) matched all 34,992 grid pixels and every title pixel on Baobab, Canopy and Lunar before deposit, while mounted and after withdrawal.

The [1.21.1 Fabric comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078943352) against [52074611580](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074611580) matched Banyin, Baobab, Echo, Jinglestem and both barrel states. Both catalog label masks also matched, with 820 blue pixels for Deeper and Darker and 1,492 for Regions Unexplored. On 26.2, the [NeoForge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52079676096) matched Canopy and Otherplanks. The [Fabric comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52079679170) matched Canopy. These include the opposite-corner stack counts on every open, mount and withdrawal.

The Skyroot and Jinglestem frames show that the full title fits before the SIU controls. The Canopy case runs before seeding Twilight's Skull Chest. In [the earlier sequence](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071946053) replacing a populated chest dropped five diamonds that the player then picked up. Running the cases in this order preserves both exact item-balance assertions.

### Skyroot

The Aether profiles now place and use the chest boat before hatching a baby Moa or replacing the populated Treasure Chest. This keeps the only seat free and prevents five dropped diamonds entering the measured inventory. The [first Forge run](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52084228662) exposed the extra items. The [Fabric rerun](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085304662) stalled on mounting. The fixture checks the empty seat before boarding and retains the exact stock checks.

| Target | Original | Desktop | Checks / frames | Review |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | [52085297576](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085297576) | [52085294271](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52085294271) | 183 / 33 | [52086284941](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086284941) |
| 1.20.1 Fabric | [52088039688](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088039688) | [52086466050](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52086466050) | 186 / 34 | [52088939422](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52088939422) |
| 1.21.1 NeoForge | [52089593079](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089593079) | [52090208901](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090208901) | 187 / 34 | [52091218993](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52091218993) |
| 1.21.1 Fabric | [52089603778](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089603778) | [52089600274](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52089600274) | 187 / 34 | [52090556307](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52090556307) |

The Forge pair used `ae18477ab`. Fabric 1.20.1 used `e8072287c` for the original and `a07b3d637` for SIU. The 1.21.1 pairs used `e8c5c1b13` except the NeoForge desktop at `d4944419d`. All twelve boat states matched the entire 34,992-pixel grid and every title pixel, including 648 on the shorter 1.20.1 name and 984 on 1.21.1. The [equipment checks](wearables.md#cloud-and-nested-providers) cover each edition's provider behavior separately.

### Long names and controls

The [first paired review](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075762596) exposed two distinct problems. A fixed 280-pixel comparison region included controls for short titles. It also exposed a real truncation of **Otherplanks Boat with Chest** on the desktop. Its last 84 of 1,188 original ink pixels were missing. The reviewer now compares the complete title width measured from the original plus a margin, independently of the 27 storage wells.

SIU usually leaves six logical pixels between its title and controls. If the complete title fits by using a three-pixel gap, SIU now uses that space. Longer names retain the existing ellipsis and hover behavior. No controls move. In `boats-otherplanks-return.png` on [26.1.2 NeoForge](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076465911) at `12a02fdf7`, the full title ends at physical pixel 751, with six clear pixels before the menu hitbox and eight before the artwork at GUI scale two.

The [26.1.2 NeoForge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077496772) against [52073672114](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073672114) measured zero changed pixels across all 34,992 storage pixels, all 1,188 Otherplanks title pixels and all 476 Witchwood title pixels. Global Search matched all 868 blue category pixels.

### Sculk Transmitter

The player crouches and links a Sculk Transmitter to a barrel. Twelve blocks away the player opens the remote barrel, takes eleven diamonds and reopens it. The server checks the exact container identity, player distance, empty cursor and final item count. Removing the linked item must revoke remote access.

Opening a nearby **second** barrel exposed a problem with using one mapping for both windows. On [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075409909), [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075229510) and [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075417231), the transmitter also kept the ordinary barrel accessible after walking out of range. The NeoForge publisher records a single flag per player and clears it on the native container close event. The [original](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075232453) cleared the flag on close. Detached windows bypassed this event, so the flag stayed set. The [Fabric 1.20.1 control](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075413320) already validates the linked position and passed both the local and remote checks.

Only the three affected releases bind the link to the new detached menu opened by the transmitter. Ordinary local windows keep vanilla range checks. During remote validation the publisher only sees a matching linked stack, and the menu also rejects a removed or replaced block entity for inventories backed directly by one. NeoForge no longer sets the player-wide flag for a detached opening. Normal native openings retain their previous behavior. This is server-side behavior. The barrel case exercises the shared chest menu. It does not independently exercise each of the fourteen vanilla menu classes that Deeper and Darker targets.

| Target | Deeper and Darker | SIU | Revision | Checks / frames |
| --- | --- | --- | --- | --- |
| 1.20.1 Forge | 1.3.3 | [52076888443](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076888443) | `923834663` | 252 / 34 |
| 1.20.1 Fabric | 1.3.3-plus-b | [52075413320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075413320) | `de641481c` | 142 / 20 |
| 1.21.1 NeoForge | 1.4.1 | [52076881114](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076881114) | `923834663` | 357 / 46 |
| 1.21.1 Fabric | 1.3.3-plus-b | [52076884809](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52076884809) | `923834663` | 244 / 32 |

The [Fabric 1.20.1 comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077507003) against [52074604517](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52074604517) matched the barrel title and all 27 cells both before and after withdrawal.

The second transmitter checks on `08556c54f` passed on [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077734915) (370 checks, 46 frames) and [Fabric 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077738192) (257 checks, 32 frames). [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52077876472) passed at `a6663f9b9` with 265 checks and 34 frames. Each links an independent item to a second barrel, replaces the original barrel at the same coordinates, confirms loss of the original session and reopens on the replacement inventory. Removing only the first transmitter revokes the new session while the unrelated link remains in slot 12.

### Creative tabs

Deeper and Darker and Regions Unexplored publish categories containing the same boats. The probes select the exact registered tab, verify its contents, then search for the full stack name in global Search. In the 26.1.2 NeoForge captures above, the first five Baobab category rows have the same items in the same order. The single global result is Baobab Boat with Chest with one blue Regions Unexplored category line. SIU uses its common Creative title, tab icons, page buttons and controls. The publisher's 102 × 9 logo appears in the original category header only.

On [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073660402) and [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52073664576), the original Regions Unexplored tab also has its **own** search editor. The tab is a category, so recognizing only Minecraft's Search tab hid this control. SIU now uses each loader's category name and tag indexes, rebuilds the indexes alongside the creative contents and keeps the global query separate. The category probe types `boat`, checks the filtered results, confirms an ordinary secondary click preserves the query and clears it with Backspace.

The [NeoForge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52078939709) found a related issue in global Search. Forge and NeoForge exclude owners with a search bar from blue category labels. The desktop checked only the vanilla tab type. That added 868 pixels of Regions Unexplored lettering below Baobab Boat with Chest. The default SIU tooltip now asks the same loader-specific predicate as the search editor. The paired check requires both white item titles intact and no blue owner label in either scoped or global searches for this tab. Ordinary owners still require the full blue label.

The `fc4895d9e` fixes passed [Forge 1.20.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080569077) and [NeoForge 1.21.1](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080564796) with 265 and 370 checks respectively. The [Forge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082123399) against [52080573379](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080573379) and [NeoForge comparison](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52082126856) against [52075232453](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075232453) matched the 588 scoped and 1,016 global Baobab title pixels exactly. Both had zero blue pixels. The corresponding Echo search retained all 820 blue pixels on each loader.

### Isolation and limits

On Fabric 1.21.1, Twilight Forest 4.8.796's embedded Porting Lib overwrites `ItemStack.applyComponents`, preventing the oωo injection required by Deeper and Darker. Both the [unmodified client](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071033625) and [SIU](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52071030662) failed before gameplay. Canopy therefore runs with Twilight's `uncraft` profile on this target. This confirms individual routes without claiming that the two conflicting Fabric dependencies can coexist.

The runs use integrated servers. They do not cover boat physics, arbitrary resource packs, live migration of previous worlds or separate dedicated servers.

## Regions Unexplored settings and separate distribution files

The two 0.5.6 releases and ATM10's 0.5.9 have no dedicated configuration screen in their archives. Their item, creative, boat and sign checks above use the exact archives. The Forge [52080569077](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080569077) remap lineage matches the published input hash. Fabric [52075413320](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52075413320) uses the identical file to the audited release under a Modrinth coordinate. ATM10 [52080564796](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52080564796) uses file 7492526. The newer standalone 1.21.1 release 0.6.3 and 26.1.2 beta4 include RUConfigScreen. Those four targets have an additional [world generation settings check](../../functional-tests/src/main/java/org/siu/fixture/TerrainSettings.java).

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.21.1 | NeoForge | [52266336869](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266336869) | [52266331896](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266331896) | [52267152911](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52267152911) |
| 26.1.2 | NeoForge | [52266347142](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266347142) | [52266341807](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266341807) | [52267158499](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52267158499) |
| 1.21.1 | Fabric | [52266358513](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266358513) | [52266353280](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266353280) | [52267465768](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52267465768) |
| 26.1.2 | Fabric | [52266369589](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266369589) | [52266363844](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52266363844) | [52267168945](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52267168945) |


The actual registered editor opens at the first row. The player scrolls the list while the title and Done button stay fixed, presses Escape, reopens at zero scroll and clicks Done. The original full-width particle sliders and two-column biome placement controls stay within the scrolling area. The list includes tooltips explaining the additional file-only biome settings. The first paired Fabric 1.21.1 job [52267163520](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52267163520) rejected a still-running input. The successful comparison in the table uses the completed original and SIU jobs. The desktop profiles have 34 and 35 passes on 1.21.1 and 38 and 36 on 26.1.2, in NeoForge and Fabric order.

## The Otherside in ATM10

Deeper and Darker 1.4.1 adds its own loading screen. At `efed33829`, [52268151624](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52268151624) and [52268146225](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52268146225) formed a reinforced deepslate frame, used the mod's portal creation method and entered by collision. The server chose the destination. A second frame tested the reverse trip with only the return cooldown cleared. Both arrivals required the new player's own inventory menu and an empty cursor. SIU passed 20 checks with eight captures.

The two sheets in [52268917859](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52268917859) show the same blue tiled artwork and centered loading text in both directions. They also show the inventory in the Otherside, back in the Overworld and after resource reload. The generated terrain differs between worlds. No replacement loading screen is needed. The three 1.3.3 variants lack this loading screen and portal overlay. The capture timing covers the full loading screen, without measuring the intermediate portal tint frame by frame.

### Registered transmitter shortcut

At `b4f58a8be` the player also uses the registered keyboard binding to reopen the linked barrel, closes it and uses the item again. Forge consumes a key press. Both Fabric builds poll whether the key is down at the client tick, so releasing it in the same tick missed the action in both clients. The hosted driver now holds it across a tick. The mod still owns the binding and the server decides access.

| Minecraft | Loader | Original | Packaged SIU | Paired frames |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge | [52272465857](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52272465857) | [52272460138](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52272460138) | [52273844971](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273844971) |
| 1.21.1 | NeoForge | [52272454872](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52272454872) | [52272449485](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52272449485) | [52273850955](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273850955) |
| 1.20.1 | Fabric | [52272433114](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52272433114) | [52272427512](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52272427512) | [52273856998](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273856998) |
| 1.21.1 | Fabric | [52272443905](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52272443905) | [52272438300](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52272438300) | [52273913870](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/actions/runs/52273913870) |

Both the occupied and emptied grids matched the original on all four targets (zero differing pixels of 34,992 after alignment, and zero of 296 in the title). The Fabric 1.21.1 overview 008 shows the eleven diamonds in the barrel and then in the separate inventory window. Its Regions Unexplored result also retains both blue Creative category labels. See [the portal runs](#the-otherside-in-atm10) for the ATM10 dimension transition and [configuration](configuration.md) for the two Fabric settings pages.
