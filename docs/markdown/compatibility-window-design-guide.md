# Designing SIU compatibility windows

**A field guide for adding a mod to Salt's Inventory Compatibility**

Source reviewed at [`429f9315`](https://github.com/Salt-and-Fries/Salt-s-Inventory-Update/tree/429f931580d62fe9eb03de29680f870245e8a1e6) on 22 December 2026. Core 0.1.7 and Compatibility 0.1.4.

Start with the player's task. A player who knows the original screen should still recognize where to put an item, what the machine is doing, which control changes it and where the result goes. SIU adds a movable window and a separate Inventory. The mod still owns its work.

This guide compares **14 integrations** across small containers, machines, workstations, storage, equipment and terminals. The review pairs archived non-SIU game views with implemented game views and traces the corresponding layouts, rendering and input in the current source. Older captures include Core 0.1.6 and Compatibility 0.1.3. They establish design intent and visible results at capture time. The source review covers this revision. The captures predate it. The examples favor different design problems over repeated tiers. Follow the user's latest approved design when it differs.

**How to use this guide**

[Choose a route](#choose-a-route) · [Measure the original](#measure-the-original) · [Compose the window](#compose-the-window) · [Study the comparisons](#study-the-comparisons) · [Implement the adapter](#implement-the-adapter) · [Verify the result](#verify-the-result) · [Copy the handoff](#copy-the-handoff)

## Choose a route

First decide what should open. An item icon, a menu class or an inventory key binding alone is weak evidence. Follow the actual opening route and find who owns the items, selection and actions.

| Observation in the original | First choice | Example and deciding constraint |
| --- | --- | --- |
| Reader, destination picker, editor or world tool without an inventory transaction | Keep its native screen, focus and exit behavior | Sortilege's book and the Waystones destination picker. Confirm no extra desktop session opens. |
| Ordinary storage, furnace or trade already handled well by Core | Reuse that implementation or automatic native hosting | BetterEnd's ordinary furnaces. Verify every specialized button and slot before accepting automatic hosting. |
| The working area is intact once the player grid is detached | Retain native fragments in a `DesktopNativeTemplate` | BetterEnd's smelter and ExtendedDrawersAddon. Keep the recipe toggle and inactive previews. |
| A complete native frame already has a usable title strip | Reuse that strip as the management bar | Create's Schematicannon. Preserve asymmetric edges and the footer. |
| The work area needs a new surround | Use an SIU frame with matching material or a recessed opening | Powah's palette follows the machine. Weapon Fusion hides the old rim without shrinking the machine. |
| A tray, book, tab or tool drawer belongs to one menu | Use an exterior region of that window | Tech Reborn and Traveler's Backpack. The parent owns its position and transactions. |
| A related inventory needs separate session, sorting or lifetime rules | Define a linked window and its explicit policy | Quark Backpack and Aircraft cargo have different movement rights. |
| Selection depended on the embedded inventory, or the screen is a custom renderer | Build a `DesktopWindowDefinition` around the native model | Chipped needs a source picker. Simply Swords needs torn edges, pulses and a virtual preview. |
| A parent integration already manages widgets, slots or navigation | Extend that family first | AE2WTLib and ExtendedAE rely on AE2's own style, widget lifecycle and menu semantics. |

These choices combine. A native template can use a custom header, retain the machine and add a tray. A menu can need opening data even when its visible layout is a single rectangle. Choose presentation and transaction handling separately.

## Measure the original

1. **Pin the reference.** Record Minecraft, loader, upstream artifact and dependencies, source or release hash, language, GUI scale, resource pack and relevant configuration. Check the actual installed release. A port with the same screen name can have different sprites or slot positions.
2. **Open it the same way a player would.** Record item in hand, worn item, block face, vehicle, machine tier, permission and multiblock prerequisites. Capture the native screen without SIU. Record menu ID, menu class, screen class, opening bytes and shared registrations. Count distinct layouts separately from routes, modes and tiers.
3. **Capture opposing states.** Empty and useful input, working and finished, rejected input, empty and full tank, locked and unlocked, open and closed trays, both selected tabs, first and last scroll rows, long values, no search results and the largest preview. Include the mouse tooltip separately. A blank idle zone can hold a whole machine animation.
4. **Read the rendering paths.** Trace the atlas background, labels, slot sprites, live item renderer, foreground, widgets, direct fluid or model draws and tooltips. Inspect the original menu's slot constructors, active predicates, quick move, screen callbacks and close behavior. The screenshot cannot tell you if a well is a ghost filter, a real input or a preview.
5. **Make a ledger before cropping.** Give each visible or actionable part one owner. Record source bounds, destination, every state that changes them, clipping parent, draw layer, hit behavior and authority. Mark omissions explicitly. Keep originals immutable, with filenames and hashes.

| Part | What to record | Common mistake |
| --- | --- | --- |
| Real slot | Native menu ID, inventory owner, item origin, full cell, outer artwork, allowed operations and sorting eligibility | Reindexing by visual order or turning a fuel cell into storage |
| Ghost, filter, preview, helper | Who draws it, whether it accepts clicks and which callback owns the action | Giving a virtual result an extractable slot or losing an inactive preview |
| Text, gauge, model | Longest label, full fill range, rotating silhouette, overflow and tooltip area | Sizing from the current value or the center of a sprite |
| Widget | Visible and enabled predicates, tooltip, keyboard focus, press, drag and release | Leaving the original hit box active after moving the icon |
| External part | Attachment edge, maximum footprint, seam overlap, stacking and closing rule | Painting past an edge that placement, input and other overlays cannot see |

**Classify the lower band by purpose.** Remove the repeated player grid, hotbar, Inventory label and obsolete connecting artwork. Keep real player equipment that the machine acts on, configuration help that replaces the grid, and access to inventory-based selection. Decide what happens to a carried stack before switching views. If removing the grid removes the only route to a task, design its replacement before drawing the frame.

## Compose the window

### Work in GUI pixels

Write rectangles as `(x, y, width, height)`, including the left and top edges and excluding the right and bottom. Use the original menu image origin for native coordinates. Left tabs and top lips can have negative coordinates. Record atlas UVs separately. For a screenshot, subtract the physical pixel origin and divide by the actual GUI magnification. If it is a crop, account for the crop offset first. Confirm the scale against repeated slot pitches.

An ordinary item sprite is 16 × 16. A standard cell occupies 18 × 18, often starting one pixel above and left of the item. The illustrated socket, boiler or output frame can extend farther. Keep the union of its artwork and motion, then route clicks to the original intended target. Do not enlarge the real item target to match decoration.

For a source rectangle starting at **S**, destination **D**, native point **P**, layout padding **p**, content viewport origin **C**, window origin **W** and scroll offset **q**, apply these per axis.

```text
ordinary canvas    screen = C + p + D + (P - S) - q
inverse            P = S + screen - C - p - D + q
exterior           screen = W + D + (P - S)
inverse exterior   P = S + screen - W - D
```

Here `C` is the visible content origin before scroll. If the API already supplies a translated origin or a committed placement, use it directly. Applying scroll or padding twice breaks dragging and hover. Clip ordinary hits to the viewport first. Test holes and overlapping fragments in reverse paint order within their layer. The host already handles this for template regions.

**Worked mapping.** Tech Reborn's 1.20.1 upgrade strip starts at `(-21,9)` and lands at `(bodyWidth+10,27)` relative to the outer window. For body width 172, native `(-16,15)` lands at `(187,33)`. At window `(40,60)` the cursor at `(227,93)` must reach that same native point. Scrolling the body must leave this target fixed. A stale content-relative translation would shift it by the frame insets.

### Fit a single header

- Use the localized title once. Preserve the mod's intentional style and emblem. If the old title lies over circuitry or grain, remove its exact bounds and restore the pixels underneath from the atlas. Keep a changing mode or cost visible in its own row when it competes with management controls.
- Measure with the active font. Reserve any native return or identity button first. Use SIU's actual control rectangles for painting, hover, selection, keyboard focus and press feedback. Leave a draggable strip that does not swallow a tab, field or button.
- The default `DesktopChromeMetrics.SALT` uses a 16-pixel bar, title at `(6,5)`, 11 × 11 controls, gap 3, top inset 4 and right inset 2. `controlsWidth(n)` budgets `14n + 2` including the leading gap. The compact template's content insets are **6 left, 20 top, 6 right, 6 bottom**. Individual frames intentionally differ.
- For the compact `MockupNativeTemplate` pattern, minimum **content** width is rendered title width + 30, plus 14 for an emblem. Center the body if the title forces a wider window. Keep exteriors fixed to their edge. Let the manager collapse applicable commands to More and Close on narrow standalone headers. A dependent window may have no Close action. Check a long translation and the largest supported font before allowing truncation.

### Preserve the material and depth

- Use the installed mod's texture and atlas dimensions. Keep native icon scale, corner radii, line weights, alignment and contrast. Nine-slice stretchable frames. Tile or extend plain rails. Preserve the scale of controls, symbols and slot wells. Enlarge pixel-art comparisons with nearest-neighbor display.
- Sample flat material, highlight, shadow, outline and text separately. Match their ordering and contrast. A tinted frame around dark equipment needs a readable title and visible hover state. Test selected, disabled and keyboard-focused controls as well as idle.
- Determine holes from actual sprite alpha or explicit regions. A captured screen may contain dimmed world pixels behind transparent art. Mask the holes in native coordinates. A hole in the capture and a hole through the entire window have different effects. Decide what belongs beneath each.
- Keep native well art, ghost overlays and highlights. Draw the live stack, count, durability and tooltip once. For built-in baked wells use `texturelessSlot` in a custom window. In a template, `nativeSlotBackground=false` requests SIU's standard cell frame and would cover a distinctive socket.
- Keep static edges separate from live values. A full tank needs both end caps. A recipe cost needs room for its longest warning. A 3D preview needs both arms, head, feet and the equipped result. Cache derived masks by resource and region, invalidate on reload and release per-window textures on close. Avoid reading an atlas on every frame.

### Build a complete attachment

A book or tray can be taller than the body. Draw its full exposed border, including the inward edge, bottom gutter and corners. Place the ordinary attachment behind the parent. If the selected tab crosses the top bevel, restore only its short connector above that bevel. Check the seam against both a light sky and a dark background.

Treat **visible**, **interactive** and **constrains placement** as three separate properties. An extended tray needs visible cells and hit targets. A purely decorative model needs no hit target. An expanding panel can reserve its largest footprint with a nonvisual, noninteractive constraint while its current visible piece alone responds. A temporary picker can float without enlarging the permanent window. Include external parts in overlap, occlusion and recipe-browser exclusion rules. Repeat the check after moving the window into a corner.

## Study the comparisons

The following examples use 1.20.1 unless a different version is given. The paired figures show native gameplay on the left and implemented gameplay on the right. Crops, GUI magnification and item state can differ. Use the measured GUI values in the text for implementation. The names in code font identify the current source examples.

### Create · Keep the native frame

**Schematicannon, Fabric 6.0.8.1+build.1744.** The original has a centered gray title strip, divided material pockets, blue playback panel and a footer ending in a point. SIU left-aligns the title and fits its controls in the existing strip. The fuel caps, paper, arrow, settings, playback and pointed confirmation area stay together.

[`SchematicannonChrome`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/create/SchematicannonChrome.java) draws the original 205 × 15 strip from `schematics_2.png`. It spans native y = −2 through 12. `CreateLayouts.cannon` starts the 213 × 128 body at native y = 13. The extra eight horizontal pixels belong to the footer. Extending the title to match the widest row would change the silhouette. The outboard preview keeps a separate noninteractive exterior mapping. Check settings as well as idle and ensure dragging the title never triggers a machine control.

The archived acceptance record reports **99,592 opaque body pixels compared, zero differences**. It excludes the changed caption, SIU controls, transparent background and animated model. That is a precise claim about those captures.

### Powah · Keep the instrument panel, change the shell

**Reactor and Ender Cell, Fabric 5.0.11.** The original Reactor has a central diagram, narrow meters, battery well, separate side columns and three external controls. SIU removes the bottom grid while retaining the space between those parts. The gray shell closes the gaps left by the original transparent atlas. The generation tab remains on the left, face and redstone controls on the right.

Ender Cell has the same window behavior but uses a deep teal shell, pale title, two lightning wells, FE text and a full twelve-position channel strip. Preserve unavailable channels visually and enforce the actual tier limit. Ender Gate shares this screen. An off-screen upgrade helper remains reachable by native quick move without a third visible cell.

[`PowahClient`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/powah/PowahClient.java) uses insets `(7,25,7,7)`. The Reactor body is 176 × 75 and the Ender Cell body is 176 × 73. Outer width is at least 190 and at least title width + 48. The body centers as width grows. External controls overlap the frame by one pixel. The mask merges adjacent transparent runs and translates atlas cuts into native source coordinates. `PowahChrome` derives the teal bevel from Lollipop assets. `PowahFluids` restores immediate-mode fluid rendering missed by capture. The archived Fabric comparison found zero mismatches in 10,820 static Reactor pixels and 4,912 static Ender Cell pixels. Check a half-full tank, active generator and a changed face separately.

**Example layout ledger for the Reactor**
For the minimum title width case, the outer frame is 190 × 107. The last three rows use window coordinates. All four source rectangles are relative to the native menu image, even when the button texture comes from another atlas.

| Part | Source rectangle | Destination | Authority and edge check |
| --- | --- | --- | --- |
| Instrument panel | `(0,0,176,75)` | Canvas `(0,0)` inside `(7,25)` insets | Preserve five native slot roles and masked gaps. Retain the full coolant display. |
| Generation mode | `(-15,6,15,16)` | Exterior `(-14,31)` | Only Reactor accepts the mode action. Right edge intersects the frame by one pixel. |
| Energy faces | `(176,4,23,25)` | Exterior `(189,29)` | Anchor at outer width − 1. Check a face change updates this tile only. |
| Redstone | `(176,30,15,16)` | Exterior `(189,55)` | Keep the one-row gap below the faces button and its own tooltip. |

### Cataclysm · Recess the artwork without shifting the slots

**Weapon Fusion, Forge 3.31.** The original red title sits over a hammer and circuit board. Two special sockets, plus sign, arrow and output form one diagram. SIU puts the red title once on a charcoal header, restores the underlying circuitry and hides the old rounded frame under an inner rim. The invalid-recipe marker still needs its full area.

[`WeaponFusionWindows`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/cataclysm/WeaponFusionWindows.java) keeps a **176 × 71** canvas, takes `(5,5,166,61)` and places it at `(5,5)`. Equal offsets preserve every slot coordinate. Insets `(9,24,9,9)` give a **194 × 104** window. The center of the rim stays transparent. A full opaque preview background would obscure the machine. The shell uses RGB `70,73,79`. Check the hammer head, circuit ends and complete invalid mark. This is a useful treatment when the old border fights the new frame.

### Simply Swords · Let the sides stay irregular

| Native Runic Forge | SIU Runic Forge |
| --- | --- |
| ![Native torn stone and leather inventory](../../output/simply-swords-design/native/native-forge-seeded-crop.png) | ![Two charcoal rails frame the original stone and sockets](../../output/simply-swords-implemented/crops/fabric02-configured.png) |

**Fabric 1.70.2.** The leather bag belongs to player inventory. The torn stone, three upper sockets, eight tablet wells and glowing channels belong to the forge. SIU uses a charcoal header and a blank bottom rail. Filling both sides would destroy the stone outline. The older native fixture disabled a Simply Tooltips mapping hook, so this seeded pair establishes layout only.

[`SimplySwordsLayout`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/simplyswords/SimplySwordsLayout.java) keeps a 200 × 58 band from y = 16 in a 212 × 88 window. `SimplySwordsWindow` cleans the lower bag lip only for the known atlas and preserves gold tablet pixels. A replacement resource pack keeps its own art. Real IDs 0–10 use textureless slots with matched hit rectangles. ID 47 is a virtual preview. The center tooltip reads the synchronized preview. Native removal or closing applies edits and handles refunds. Adding an Apply button or extractable preview would change the workflow.

### ExtendedDrawersAddon · Preserve inactive content

| Native quad drawer, survival | SIU quad drawer, survival |
| --- | --- |
| ![Native drawer previews above the utility controls and player inventory](../../output/project-everything-eight-mockups/drawer-quad-survival-native-crop.png) | ![Compact drawer retaining four paired compartments and the utility row](../../output/project-everything-eight-implemented/crops/fabric-drawer-quad.png) |

**Fabric 1.0.2.** The four preview cells look like inactive wells. They explain what the adjacent upgrades affect. Keep both rows of pairs and the three utilities. A compact title with More and Close leaves the whole apparatus readable.

[`NativeBatchLayouts.drawers`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/NativeBatchLayouts.java) distinguishes 6, 8 and 12 non-player entries. The quad source is `(50,8,76,63)`. Check the single drawer's alternate alignment and creative controls separately. `ExtendedDrawersAddonIntegration` reconstructs the actual one, two or four compartments from validated opening data. The registry ID here is `minecraft:drawer`. Guessing it from the mod name would miss the screen entirely.

### BetterEnd · Keep the book independent of body height

| Native End Stone Smelter | SIU End Stone Smelter |
| --- | --- |
| ![Active native smelter with book and embedded inventory](../../output/project-everything-eight-mockups/end-smelter-book-native-crop.png) | ![Idle compact smelter with a taller book and category rail](../../output/project-everything-eight-implemented/crops/fabric-smelter-book.png) |

**Fabric 4.0.11.** The toggle stays beside the inputs. The output keeps its oversized rim and the flame and arrow retain their original space. The book retains search, filter, category tabs and paging even though it now extends below the machine. The native capture cuts off part of the category rail and has active fuel. Use it for relative layout, not to infer a missing rail or a missing animation.

[`BetterEndNativeUi`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/betterend/BetterEndNativeUi.java) selects only `betterend:end_stone_smelter`. `NativeBatchLayouts.smelter` keeps `(19,16,134,56)` at `(0,0)`. The compact insets produce a 146 × 82 body window before title widening or viewport constraints. Test opening, searching, changing page, recipe placement, closing the book and returning to the same machine.

### SmitherZ · Get the seam and the active tab right

| Native Link Gear | SIU Link Gear after seam refinement |
| --- | --- |
| ![Native tab pair, hammer, gear, action and sockets](../../output/project-everything-eight-mockups/link-gear-native-crop.png) | ![SIU hammer emblem in the header and selected tab joined to the bevel](../../output/project-everything-tab-overlap/link-window.png) |

**Fabric 1.0.4.** The hammer moves into the header as an emblem. The gear, addition and action stay together over the socket strip. The tab pair begins at the window's left edge. Its inactive corner continues behind the round bevel. Its active connector crosses that bevel. The current seam takes precedence over earlier batch screenshots.

`NativeBatchLayouts.linking` takes the union of actual socket IDs from 2 onward and widens for configured counts. `tabbed` attaches `(0,-24,49,28)` at `(0,-24)`, leaving four rows behind the parent. [`TabbedGearTemplate.renderOverlay`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/TabbedGearTemplate.java) restores a 24 × 5 connector at window y = −1 on the selected side only. The overlay stays below later windows. Check both selections, the inactive corner against bright sky, the link action, and the fully equipped preview on the other page.

![Enlarged implemented joins for Reforge, Link and Unlink](../../output/project-everything-tab-overlap/corner-contact.png)

### Tech Reborn · Move a functional group, finish its border

**Alloy Smelter, Fabric 5.8.14.** Originally the four upgrades stack above settings on the left. In SIU the two inputs, inward arrows, large output, power column and charge slot keep their relationship. Settings stay left, upgrades move right. This separates configuration from items without rearranging the machine. It is a deliberate exception to preserving original side placement.

[`TechRebornClient`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/techreborn/TechRebornClient.java) maps the 20 × 74 upgrade region into a 28 × 82 surround at offset `(2,3)`. Only the exposed top, right and bottom frame strips are drawn around the existing cells. A full fill would obscure them. The archived follow-up checked opaque gutters and unchanged cells on 28 screens. Check both short and tall parents, side inspectors and Slot Config. Its help lives in the former grid area. Charging machines opt actual player equipment into `retainPlayerSlot`.

### Traveler's Backpack · Separate duplicate actions from unique ones

**Fabric 9.1.55.** In the native standard bag, five small actions share the title band and upgrade plates project to the right. SIU keeps the real storage pitch, separates management from native actions and leaves Edit Tools accessible. The drawer opens to the left, settings and upgrades to the right. Native Sort, Stack, Move Out and Move In are omitted from both composition and input. Equip, More, abilities and sleeping bag still depend on the actual upstream state.

[`TravelersWindows`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/travelersbackpack/TravelersWindows.java) sizes storage from visible rows and columns. When tanks appear it reserves 44 extra pixels and moves the grid inward by 22. Retain both tank borders, the original scrollbar and the four-pixel upgrade surround. Respect memory settings and exclude locations the mod marks unsortable. Check hand, placed and worn routes, opened tools, extended upgrade tabs, a tall tier's last row and switching to settings and back. Identify a redundant provider by implementation and behavior before suppressing it.

### Chipped · Replace the lost selection step

| Native Mason Table | SIU Mason Table |
| --- | --- |
| ![Native preview and variants above the selected player stack](../../output/project-everything-chipped-design/native-crops/forge-forge-mason-clear.png) | ![Source bar, Choose button, native preview, four modes, search and scrollable catalog](../../output/project-everything-chipped-implemented/crops/forge11-populated.png) |

**3.0.7, populated Forge example.** Seven benches share the workflow. The original highlights a player stack below the variants. A simple crop would leave no way to select that stack. SIU keeps the tan material, live preview, Craft button, four arrangement icons, magnifier and nine-column catalog. A source row identifies the selected stack and count. Choose opens a bounded picker. The decorative hanging tools and duplicate Preview heading give way to working space.

| Native empty result, Fabric | SIU empty result, Fabric |
| --- | --- |
| ![Native filtered grid with no variants](../../output/project-everything-chipped-design/native-crops/fabric-mason-search-no-results.png) | ![SIU retains the chosen stack and explicitly announces no matches](../../output/project-everything-chipped-implemented/crops/fabric10-no-results.png) |

[`ChippedWindow`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/chipped/ChippedWindow.java) uses 270 × 181, with the catalog starting at window `(91,64)`. The visible area is 162 × 108, or 9 × 6 cells at pitch 18. Clip drawing and hits to the same half-open rectangle. At local `(161,107)` and zero scroll, index 53 is reachable. At x = 162 or y = 108 the pointer is outside. For pixel scroll, use the same integer offset for paint and hit calculation. Reject indices beyond the filtered list. Reset scroll on a search change and clamp after a list shrinks.

The picker references an inventory index and expected stack. With two identical materials of different counts, the selected stack still matters. `ChippedIntegration` rechecks the current player stack, eligibility and native result list before crafting. Craft converts in place. Shift + Craft All applies to matching player stacks. A moved or changed source invalidates the selection. Do not create an intermediate item container. Check a click on the popup never selects a result underneath it.

### Immersive Aircraft and Quark · Define who owns each window

**Cargo Airship, Fabric 1.1.5.** The original has equipment and fuel above the player grid, flanked by two pairs of cargo grids. SIU keeps a central equipment window with equal-width Port and Starboard wings. The side grids retain the division between upper and lower cargo. The normal player Inventory is separate.

[`AircraftDesktopMenu`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/aircraft/AircraftDesktopMenu.java) partitions native positions by the vehicle's descriptions. Cargo Airship has **23 + 32 + 32 = 87** distinct positions. Match each pane's local ID to one original index. Reuse the original server slots and permissions. Do not clone storage. Center each grid using the same offset for artwork, slots, hit testing and tooltips. `AircraftPanel` preserves boiler and equipment silhouettes. Sort only actual cargo. A shorter aircraft can have no wings. Warship needs taller wings and three boilers.

**Quark Backpack, Forge 4.0-462 with Oddities.** The original stitched leather rectangle lies between Character and the ordinary inventory. SIU lifts those 27 cells into a fixed 184 × 96 window above Inventory. [`QuarkBackpackWindow`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/quark/QuarkBackpackWindow.java) and `QuarkBackpackLink` retain the stitching and bind the pair's lifetime. This is distinct from Traveler's standalone storage window.

| Policy | Aircraft wing | Quark Backpack |
| --- | --- | --- |
| Opens with | Parent vehicle if that side has cargo | Inventory while the bag is equipped |
| Position | Follows the parent. No independent move, lock, pin, resize or Close | Starts above Inventory. Dragging either title moves both windows. Pin and lock apply to the pair. The bag retains Link and omits Close |
| Actions | Sort out, sort this inventory, focus | Own sorting and focus, subject to the bag's rules |
| End of lifetime | Parent closes, wings close | Inventory closes or an eligible bag is unequipped. Re-equipping creates one child |

Enforce the same policy for the header, handles, controller movement, keyboard and restoration. Hiding the Close sprite alone leaves other ways to break the pair.

### AE2 extensions · Fit the installed generation

**AE2WTLib Trash and Magnet Filter.** The 1.20.1 Fabric reference uses AE2 15.4.11 and AE2WTLib 15.2.1. Three rows sit below a top-right terminal icon with a question button on the left. SIU retains the terminal return tab and help control, reserves management space to the left of the return tab and ends the frame below row three. [`WirelessTerminalDesktop.slotBackgrounds`](../../compatibility/ae2/versions/1.20.1/common/src/main/java/com/salts_inventory_update/compat/ae2/nativeview/WirelessTerminalDesktop.java) copies each complete 162 × 54 grid from its native texture before drawing live contents. The parent terminal uses SIU's separate inventory and equipment. Preserve the installed widget order. Even in 1.20.1, 15.2 and 15.3 place wireless actions differently.

On the ATM releases the Magnet Filter texture adds a border and a small pointer from each bank to its mode button. Copy the [two framed regions](../../compatibility/ae2/versions/1.21.1/neoforge/src/main/resources/assets/ae2/screens/desktop/wtlib/magnet.json) independently, leaving the live buttons between them uncovered. Tiling the top-left cell across both banks loses those pointers and repeats an outer bevel at every seam. The 1.20.1 textures use plain grids and a taller button strip. Their source rectangles were checked against the publisher layouts. The revised legacy grids still need an in-game comparison on Fabric and Forge.

**ExtendedAE Pattern Modifier, 1.21.1 NeoForge 1.21-2.2.35.** The original combines the title and Multiply Mode on one line. SIU promotes the mode to a second line below management controls. The arithmetic buttons, Clear, left toolbar and 27 pattern wells remain grouped. [`ExtendedAeLayout`](../../compatibility/ae2/versions/1.21.1/neoforge/src/main/java/com/salts_inventory_update/compat/ae2/nativeview/ExtendedAeLayout.java) retains native buttons and reserves an extra band. Check all pages because Replace and Clone use different controls.

**ExtendedAE Drive and Interface, 26.1.2 NeoForge 26.1-1.0.3.** Keep the cool gray-violet style, help rail, top-right navigation and native slot ghosts. The Drive has two separated banks of ten. In the later polished view the navigation tab rises above the top edge. [`AEWindow`](../../compatibility/ae2/versions/26.1.2/neoforge/src/main/java/com/salts_inventory_update/compat/ae2/nativeview/AEWindow.java) looks for a clear control band instead of moving slots off their wells. The Interface keeps two paired rows of arrows and wells, a changing configuration label and both external sides. Its archived title is visibly truncated. Treat that as a reason to check title space and access to the full name in a new port. Never copy the vintage crop onto a modern sprite sheet.

## Implement the adapter

### Follow the current boundaries

**Core** owns desktop sessions, the native host, viewport, window manager, slot routing and standard controls. **Compatibility** knows the optional third party, its screen geometry, opening details and action semantics. **The upstream mod** owns its data, recipes and permissions. The optional Controlify companion should see the same managed controls, scroll areas and movement restrictions. Verify the same operation through each supported input path.

1. **Find the active source set.** For the 1.20.1 examples, start at [the adapter root](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/). Some Fabric sources are shared with Forge. Inspect the Gradle source sets, loader entry points and any loader-specific mixins. AE2 uses [separate versioned sources](../../compatibility/ae2/versions/). Check actual upstream availability before adding a port.
2. **Register only when present.** In [`CompatibilityBootstrap`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/CompatibilityBootstrap.java) follow a neighboring integration's gated common and client entries. `CompatibilityRegistrations.initialize` defers class loading and resolves the requested static method. Keep client classes out of dedicated-server startup. Use the public `com.salts_inventory_update.api` contracts. Do not import Core internals, bundle the optional mod or patch unrelated menus. Ensure late registration is idempotent and partial registration can roll back.
3. **Establish ownership.** Identify the exact menu type and source block, item, entity or player. Preserve upstream validity, reach, opening data and native quick move. Use [`NativeMenuSupport`](../../compatibility/versions/1.20.1/fabric/src/main/java/com/salts_inventory_update/compat/nativewindows/NativeMenuSupport.java) for matching native menus. For custom construction, pair `DesktopServerApi.registerOpeningData` with `DesktopMenuFactories.register`. Check lengths, values and ownership. Declare virtual slots, storage eligibility and exceptional gesture rules through `DesktopMenuBindings`. Keep unsupported shapes on a safe native route.
4. **Choose the narrowest renderer.** For one ordinary compact screen, follow `BetterEndNativeUi`. For a family with dynamic predicates, use `DesktopClientApi.registerNativeMatcher` with a unique ID, priority, declared menu types, predicate and template factory. A direct `registerWindow` definition takes precedence over matchers, then JSON profiles. Use `DesktopWindowDefinition` for a genuinely custom workflow. Avoid competing registrations for the same general menu.
5. **Separate temporary state from authority.** Keep focus, pending action, scroll and preview state on the window instance. Identify sessions by source and instance, especially with two machines of one type. Send native buttons through the relevant session. For custom payloads, validate the current session, source, action, range, item or mode and eligibility on the server, then call the native handler and synchronize. A client highlight cannot establish permission. Clear invalid selection, drag and pending state after replacement, rejection or closure.

### Start with a small template

The following 1.20.1-style example illustrates the smelter geometry. The real integration shares `NativeBatchLayouts.smelter`. Substitute your measured layout and ownership checks. This snippet covers client presentation only.

```java
// Called by the optional mod's client initializer in Compatibility.
NativeWindowPolish.installTemplate("betterend", "betterend:end_stone_smelter",
    () -> new MockupNativeTemplate<>(view -> {
        if (view.imageBounds().width() != 176) {
            return NativeWindowPolish.machine(view);
        }
        var panel = new DesktopWindowBounds(19, 16, 134, 56);
        var plan = DesktopNativeLayout.builder()
            .keep("body", panel, 0, 0)
            .build();
        for (var slot : view.slots()) {
            if (slot.player() || !slot.active()) continue;
            var places = plan.placements(slot.bounds());
            if (places.size() != 1 || !places.get(0).interactive()) {
                return NativeWindowPolish.machine(view);
            }
        }
        return plan;
    }));
```

This small guard catches a clipped or duplicated active machine cell. It cannot prove an animation fits, verify a recipe button or protect inactive previews. Add checks for the actual screen family, especially if another mod reuses the same menu. Verify that the intended plan was selected. An automatic fallback that opens successfully still leaves the custom layout unverified.

| Need | Operation and constraint |
| --- | --- |
| Read a fresh screen | `context.nativeView()` gives image and automatic bounds, slots and widgets. Native slot IDs persist for the menu. Widget IDs are local to the current build. Re-resolve by type, label and bounds after resize or page changes. |
| Retain or move | `inherit` seeds the inferred area. `keep` adds an interactive rectangle. `move` cuts the old source before placing it. `moveRegion` relocates a named region. A second `keep` alone can duplicate a live target. |
| Cut a hole or add a mirror | `hide` cuts existing regions in source coordinates. `DesktopNativeRegion.cut` targets one region. Use a noninteractive region for a visual copy. Keep complete cells or omit them completely. |
| Attach | `exterior` takes native source and outer-window destination. It does not scroll or enlarge the body. Use `externalRegions` for custom surrounding art, transient popups and placement constraints as needed. |
| Size and scroll | `canvas` reserves minimum room. `padding` adds space around ordinary placements. Fully fitting content needs no scroll gutters. Keep host scrolling available unless the complete canvas fits. Let native controls consume their own wheel events first. |
| Paint | `renderNativeUnderlay` restores pixels behind fragments. `decoration` and metrics place chrome. `render` can add art above real items. `renderOverlay` can repair a small top seam. Custom `renderBehindFrame` must leave visible native cells uncovered. |
| Route custom input | Share geometry between `prepareLayout`, `slotAt`, rendering and tooltips. Expose text input bounds and scroll regions. Match clipping, draw order, hover, focus and pointer capture. An obscured or closed widget must not receive a click or keystroke. |
| Change layout | Commit a coherent plan per state. Cancel gestures incompatible with the new layout. Revise `layoutRevision` when saved positions would restore an obsolete design. Clear transient resources when closed or reloaded. |

For static geometry the host also accepts `assets/<namespace>/siu/native_windows/<name>.json`. A local override can hide a missing shipped registration. Check a clean hosted instance. Prefer the Java template when width, slot counts, selected tab, mask or a translated label changes the plan.

### Walk through one interaction end to end

Consider opening a storage upgrade, typing a filter and then closing the bag during a drag.

1. Compute the visible storage rows and the upgrade's complete open bounds. Reserve space for its maximum extension if opening it would jump the parent. Paint the expanded panel once.
2. Route the topmost visible control first. Resolve the field after the native widget tree changes. While focused, give it typing, deletion and navigation. Keep inventory shortcuts from stealing its text. Return focus predictably on Escape or collapse.
3. Capture the correct pointer through a drag even when it leaves the original rectangle. If the panel disappears, cancel the obsolete gesture. A release over a newly exposed slot must not perform a second action.
4. Revalidate the source on the server. Synchronize the actual filter or reject the stale action. Close the session and children exactly once. On reopen show authoritative contents, the permitted persistent preferences and no stale hover or drag.

## Verify the result

**Compare the same state and the whole desktop.** Put the native image on the left and the SIU result on the right at comparable GUI scale. Label any mockup or enlarged detail. Also keep an uncropped view with Inventory open, attached parts extended and another window in front. This reveals accidental overlap, disconnected fragments and inaccessible screen edges.

| Check | What must be demonstrated |
| --- | --- |
| Identity and completeness | Account for every original part in the ledger. Check all four edges, last row, bevel, tab join, icon and special well. Compare stable opaque pixels with an explicit mask and offsets. Exclude changed chrome, cursor, animation and background. Review excluded live regions separately. |
| Geometry | Each retained live slot maps once. No partial cells or duplicate hit areas. Verify corners, last included pixel, first excluded pixel, a cutout, overlapping regions and inverse mapping before and after scroll or drag. |
| State | Compare idle, active, full, rejected and disabled states. Switch pages both ways. Open the tallest tray. Try the narrowest window, two GUI scales and a long localized title. Inspect a resource reload and a rebuilt widget tree. |
| Interaction | Test actual clicks, item restrictions, quick move, double-click and drag where applicable. Verify a unique native action, tooltip, text editing, wheel, keyboard focus and controller navigation. No click-through, invisible focus or duplicated input. |
| Ownership | Verify affected slots, counts, cursor and native side effects before and after. Check protected equipment and preview slots. Open two instances. Interrupt a gesture, close a parent, remove the source, reopen and disconnect. Include a server session when ownership or payloads changed. |
| Distribution | Verify matching loader and actual assembled JARs, optional mod absent, presence with dependencies, and a dedicated server when registration changes. Distinguish upstream availability, compiled adapter, exercised route and visually reviewed state. |

**Hosted execution.** Run tests and Minecraft only on GitHub Actions. Push the working branch. Use `remote.yml` with an exact supported suite and profile. Check the [hosted catalog and instructions](../../qa/README.md) before choosing. For example, these commands exercise general header behavior on a specific target.

```powershell
$branch = git branch --show-current
$sha = git rev-parse HEAD
gh workflow run remote.yml --ref $branch -f suite=gameplay -f profile=26.3:fabric:window-controls
gh run list --workflow remote.yml --commit $sha
gh run watch RUN_ID --exit-status
gh run download RUN_ID --dir build/compatibility-review/RUN_ID
```

Replace `RUN_ID` with the matching dispatch. Check the hosted checkout SHA, job steps, artifact receipt, loaded mod versions, selected adapter, assertions and screenshots. A generic header profile cannot verify an upstream machine. Use or add an affected layout test and a real opening route with the pinned mod. If the required mod or state is unavailable, record that missing evidence. Use a packaged profile for distribution-sensitive behavior. Avoid a full cross-product of unrelated mods.

### Diagnose a mismatch

| Symptom | Inspect first |
| --- | --- |
| UI opens but resembles a generic cut-off container | Menu registry key, bootstrap gate, competing registration, missing opening bytes, invalid layout or a local override |
| Correct image, wrong click | Canvas versus window origin, scroll applied twice, stale widget handle, or a copied region still interactive at its old location |
| Empty or duplicated wells | Native slot renderer versus baked background, retained player cells, hidden helpers and duplicate item passes |
| Dark blocks between modules or cut-off glow | Captured world dimming, atlas alpha, atlas UV versus menu origin, or measuring idle artwork only |
| A loose tab, missing corner or slit under a tray | Paint order, selected connector, inactive overlap and exposed gutter at maximum height |
| Header collides with a return icon | Native navigation reservation, actual font width and manager control bounds. Move a mode label to a second row before disturbing aligned slots. |
| Looks correct until resize, reopening or a second machine | Rebuilt controls, stale session identity, persisted layout revision, leaked texture or state shared across windows |

## Copy the handoff

Fill this out once per distinct layout. Add a short route and tier table for variants. Another implementer should be able to reconstruct the design from these measurements.

```text
Mod, pinned builds, loader and dependencies
Routes, prerequisites, shared menu ID and screen class
Original captures and hashes, GUI scale, locale, pack, active states
Chosen host, source of authority and reason for this composition
Part | native bounds | atlas UV | destination + coordinate space | layer | hit owner
Slot ID | role | allowed actions | sorting | visibility | larger artwork bounds
Removed element | original purpose | replacement or reason safe to omit
Frame insets, title budget, palette, native return action and More threshold
Panel | open bounds | seam | placement | close, move and focus policy
Resize, scroll, pending action, rejection, reload and cleanup behavior
Target-specific differences and fallback conditions
Hosted commit, run links, tested JARs, before/after views and remaining gaps
```

**A complete handoff explains the differences.** A reviewer should be able to point to each altered region and name the player task it preserves or the desktop conflict it resolves. Keep decisions that belong to one release separate from rules that apply to the next mod.

### Source and evidence index

The examples above contain the decisions and measurements. These links let a maintainer trace them back to the repository.

- **Host and contracts.** [Native layout](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeLayout.java), [native template](../../versions/native-shared/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopNativeTemplate.java), [chrome metrics](../../versions/common/src/main/java/com/salts_inventory_update/api/client/desktop/DesktopChromeMetrics.java), [registration](../../compatibility/shared/src/main/java/com/salts_inventory_update/compat/CompatibilityRegistrations.java), [working template example](../../api-examples/native-template/src/main/java/example/nativewindow/FurnaceNativeTemplate.java).
- **Window treatments.** [Create](create-native-fidelity-fixes-1.20.1.md), [Powah](../../compatibility/powah-1.20.1.md), [Weapon Fusion](../../compatibility/cataclysm-weapon-fusion-1.20.1.md), [Simply Swords](../../compatibility/simply-swords-1.20.1.md), [compact templates](../../compatibility/next-eight-1.20.1.md), [gear refinements](../../compatibility/gear-window-visual-fixes-1.20.1.md).
- **State and attachments.** [Tech Reborn](../../compatibility/tech-reborn-1.20.1.md), [Traveler's Backpack](../../compatibility/travelers-backpack-1.20.1.md), [Chipped](../../compatibility/chipped-1.20.1.md), [Aircraft](../../compatibility/immersive-aircraft-1.20.1.md), [Quark](../../compatibility/quark-1.20.1.md), [AE2 family](../../compatibility/ae2/README.md), [native-only screens](../../compatibility/native-screen-preservation.md).
- **Provenance.** The repository figures link to archived game crops. The corresponding [batch validation](../../output/project-everything-eight-implemented/validation.json), [seam review](../../output/project-everything-tab-overlap/validation.json), [Chipped captures](../../output/project-everything-chipped-implemented/screenshot-manifest.json) and [Runic Forge native manifest](../../output/simply-swords-design/manifest.json) distinguish fixtures from implemented views. Additional local records under `output/` include `schematicannon-native-frame/acceptance.json`, `powah-implemented/artwork-verification.json`, `tech-reborn-tray-fix/verification.json`, `project-everything-small-design/native-references.json` and `extended-ae-modern-comparisons/manifest.json`. Generated archives may be absent from a fresh checkout.
